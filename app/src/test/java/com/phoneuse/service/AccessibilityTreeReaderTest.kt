package com.phoneuse.service

import com.phoneuse.BuildConfig
import com.phoneuse.screen.Bounds
import com.phoneuse.screen.ScreenSnapshot
import com.phoneuse.screen.TreeCompressor
import com.phoneuse.screen.UiNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityTreeReaderTest {
    @Test fun excludesBothTheInstalledDevAppAndTheReleaseApp() {
        assertTrue(AccessibilityTreeReader.isOwnWindow(BuildConfig.APPLICATION_ID))
        assertTrue(AccessibilityTreeReader.isOwnWindow("com.phoneuse"))
    }

    @Test fun keepsOtherApplicationsAndSystemDialogs() {
        assertFalse(AccessibilityTreeReader.isOwnWindow("com.phoneuse.example"))
        assertFalse(AccessibilityTreeReader.isOwnWindow("com.android.systemui"))
        assertFalse(AccessibilityTreeReader.isOwnWindow(null))
    }

    @Test fun passwordValuesNeverReachScreenTextOrLabels() {
        for (value in listOf("dummy-secret", "••••x", "Z", "••••••••")) {
            val text = snapshotText(value, password = true, showingHint = false)
            assertEquals("••••", text)
            val field = UiNode(1, listOf(0), "EditText", text, null, "Password", null,
                Bounds(0, 0, 200, 80), editable = true, password = true)
            val screen = TreeCompressor.compress(ScreenSnapshot("example", 480, 800, listOf(field)))
            assertTrue(screen.text.contains("password"))
            assertFalse(screen.text.contains(value))
            assertFalse(screen.fullLabels.values.any { it.contains(value) })
        }
    }

    @Test fun preservesEmptyFieldsHintsAndOrdinaryText() {
        assertEquals(null, snapshotText(null, true, false))
        assertEquals("", snapshotText("", true, false))
        assertEquals("PIN", snapshotText("PIN", true, true))
        assertEquals("Search", snapshotText("Search", false, false))
    }
}
