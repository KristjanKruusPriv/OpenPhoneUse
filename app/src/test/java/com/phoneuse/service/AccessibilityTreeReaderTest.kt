package com.phoneuse.service

import com.phoneuse.BuildConfig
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
}
