package com.phoneuse.routine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineServiceTest {
    private val start = ZonedDateTime.parse("2026-12-31T08:59:59Z")
    private val routine = Routine(
        id = 1, title = "Morning", trigger = Trigger.Time(8, 59),
        action = RoutineAction.OpenApp("example"),
        conditions = Conditions(timeFrom = LocalTime.of(8, 0), timeTo = LocalTime.of(9, 0)),
    )

    @Test fun oneTickSharesTheReconnectWaitAcrossTimeAndCalendarRuns() = runTest {
        val connected = MutableStateFlow(false)
        val due = listOf(1L, 2L).map { RoutinePlan.Due(it, start, late = false) }
        val fire = EventFire(3, 0, "Meeting", "Office", 60_000)
        val attempts = mutableListOf<Long>()
        val cooldowns = mutableMapOf<Long, Long>()
        dispatchTick(due, listOf(fire), 0, { testScheduler.currentTime }) { event, deadline ->
            val r = when (event) {
                is RoutineEvent.TimeDue -> routine.copy(id = event.routineId)
                is RoutineEvent.EventSoon -> routine.copy(id = event.routineId, trigger = Trigger.BeforeEvent(1))
                else -> error("Unexpected event")
            }
            val decision = routineDecision(r, event, false, { start }, { EngineState() }) {
                attempts += r.id
                awaitRoutineService(connected, deadline - testScheduler.currentTime) { true }
            }
            if (decision == Decision.RUN) cooldowns[r.id] = testScheduler.currentTime
            assertEquals(null, decision)
        }
        assertEquals(listOf(1L, 2L, 3L), attempts)
        assertEquals(4_500L, testScheduler.currentTime)
        assertTrue(cooldowns.isEmpty())
    }

    @Test fun deferredRunRechecksItsWindowAfterReconnectExceptForManualRuns() = runTest {
        val launches = mutableListOf<RoutineEvent>()
        for (event in listOf(RoutineEvent.TimeDue(1), RoutineEvent.Manual)) {
            val connected = MutableStateFlow(false)
            val began = testScheduler.currentTime
            launch { delay(1_500); connected.value = true }
            val decision = routineDecision(
                routine, event, deferred = true,
                now = { start.plusNanos((testScheduler.currentTime - began) * 1_000_000) },
                state = { EngineState() },
            ) { awaitRoutineService(connected, RECONNECT_WAIT_MS) { true } }
            assertTrue(connected.value)
            if (decision == Decision.RUN) launches += event
        }
        assertEquals(listOf(RoutineEvent.Manual), launches)
    }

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
