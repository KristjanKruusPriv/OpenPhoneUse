package com.phoneuse.routine

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineServiceTest {
    @Test fun acceptsAnExistingOrDelayedConnection() = runTest {
        val connected = MutableStateFlow(false)
        launch { delay(1500); connected.value = true }
        assertTrue(awaitRoutineService(connected, RECONNECT_WAIT_MS) { true })
        assertTrue(awaitRoutineService(connected, RECONNECT_WAIT_MS) { true })
    }

    @Test fun expiredBudgetStillAcceptsALiveService() = runTest {
        assertTrue(awaitRoutineService(MutableStateFlow(true), 0) { true })
        assertFalse(awaitRoutineService(MutableStateFlow(false), 0) { true })
    }

    @Test fun unavailableOrStaleServiceSkipsTheRun() = runTest {
        assertFalse(awaitRoutineService(MutableStateFlow(false), RECONNECT_WAIT_MS) { true })
        assertFalse(awaitRoutineService(MutableStateFlow(true), RECONNECT_WAIT_MS) { false })
    }
}
