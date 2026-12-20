package com.phoneuse.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.phoneuse.security.SecretBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import com.phoneuse.agent.FakeUserGate
import com.phoneuse.agent.withAutoApproval
import com.phoneuse.risk.RiskCategory
import org.junit.Test

class ConfirmationSettingsTest {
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
            org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
                runBlocking { settings.setStepLimit(limit) }
            }
        }
        assertEquals(1000, settings.stepLimit.first())
    }

    @Test fun optOutIsExplicitAndSurvivesReopening() = runBlocking {
        prefs.edit { it[booleanPreferencesKey("confirm_send")] = false }
        assertEquals(emptySet<RiskCategory>(), settings.autoApproved.first())
        for (risk in RiskCategory.entries) settings.setConfirmation(risk, ask = false)
        val reopened = SettingsStore(prefs, box)
        assertEquals(RiskCategory.entries.toSet(), reopened.autoApproved.first())
        reopened.setConfirmation(RiskCategory.SECURITY, ask = true)
        assertEquals(RiskCategory.entries.toSet() - RiskCategory.SECURITY, settings.autoApproved.first())
    }

    @Test fun liveReviewChoicesAreIndependent() = runBlocking {
        assertEquals(true, settings.confirmLiveSteps.first())
        assertEquals(true, settings.confirmSkydive.first())
        settings.setConfirmLiveSteps(false)
        assertEquals(true, settings.confirmSkydive.first())
        settings.setConfirmSkydive(false)
        val reopened = SettingsStore(prefs, box)
        assertEquals(false, reopened.confirmLiveSteps.first())
        assertEquals(false, reopened.confirmSkydive.first())
        assertEquals(emptySet<RiskCategory>(), reopened.autoApproved.first())
    }

    @Test fun everyCombinationPreservesOtherPromptsAndHandoffs() = runBlocking {
        val all = RiskCategory.entries
        for (mask in 0 until (1 shl all.size)) {
            val disabled = all.filterTo(mutableSetOf()) { mask and (1 shl it.ordinal) != 0 }
            val inner = FakeUserGate().apply { confirmResult = false }
            val gate = inner.withAutoApproval(disabled)
            for (category in all) assertEquals(category in disabled, gate.confirm(category, "test"))
            assertEquals(all.filterNot { it in disabled }, inner.confirms.map { it.first })
            gate.ask("Which?", emptyList())
            gate.handToUser("Password")
            assertEquals(listOf("Which?" to emptyList<String>()), inner.asks)
            assertEquals(listOf("Password"), inner.handoffs)
        }
    }
}
