package com.phoneuse.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.phoneuse.security.SecretBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StepLimitSettingsTest {
    private class MemoryPrefs : DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())
        private val lock = Mutex()
        override val data: Flow<Preferences> = state
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            lock.withLock { transform(state.value).also { state.value = it } }
    }

    private val box = object : SecretBox {
        override fun seal(plain: String) = plain
        override fun open(sealed: String): String? = sealed
    }
    private val prefs = MemoryPrefs()
    private val settings = SettingsStore(prefs, box)

    @Test fun stepLimitDefaultsTo150AndPersistsOnlyValidValues() = runBlocking {
        assertEquals(150, settings.stepLimit.first())
        for (limit in listOf(1, 275, 1000)) {
            settings.setStepLimit(limit)
            assertEquals(limit, SettingsStore(prefs, box).stepLimit.first())
        }
        for (limit in listOf(0, -1, 1001)) {
            assertThrows(IllegalArgumentException::class.java) {
                runBlocking { settings.setStepLimit(limit) }
            }
        }
        assertEquals(1000, settings.stepLimit.first())
    }

    @Test fun invalidSavedLimitFallsBackToDefault() = runBlocking {
        prefs.edit { it[intPreferencesKey("agent_step_limit")] = 1001 }
        assertEquals(150, settings.stepLimit.first())
    }
}
