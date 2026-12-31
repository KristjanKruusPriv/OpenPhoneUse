package com.phoneuse.routine

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalTime
import java.time.ZonedDateTime

@OptIn(ExperimentalCoroutinesApi::class)
class RoutineServiceTest {
    @get:Rule val folder = TemporaryFolder()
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
            val decision = routineDecision(r, event, false, { start }, { EngineState() }, { r }) {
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
                saved = { routine },
            ) { awaitRoutineService(connected, RECONNECT_WAIT_MS) { true } }
            assertTrue(connected.value)
            if (decision == Decision.RUN) launches += event
        }
        assertEquals(listOf(RoutineEvent.Manual), launches)
    }

    @Test fun disableOrDeleteDuringReconnectPreventsLaunchAndCooldown() = runTest {
        val store = RoutineStore(folder.root.resolve("routines.json"))
        val event = RoutineEvent.DeviceChanged(DeviceKind.CHARGER_CONNECTED, null)
        val launches = mutableListOf<Long>()
        for (deferred in listOf(false, true)) for (delete in listOf(false, true)) {
            val r = store.save(routine.copy(id = 0, trigger = Trigger.Device(event.kind), conditions = Conditions()))
            val connected = MutableStateFlow(false)
            launch {
                delay(500)
                if (delete) store.delete(r.id) else store.update(r.id) { it.copy(enabled = false) }
                delay(1_000)
                connected.value = true
            }
            val decision = routineDecision(r, event, deferred, { start }, { EngineState() }, store::get) {
                awaitRoutineService(connected, RECONNECT_WAIT_MS) { true }
            }
            assertTrue(connected.value)
            if (decision == Decision.RUN) {
                store.update(r.id) { it.copy(cooldownFrom = testScheduler.currentTime) }
                launches += r.id
            }
            assertEquals(Decision.SKIP_CONDITION, decision)
            assertEquals(null, store.get(r.id)?.cooldownFrom)
        }
        assertTrue(launches.isEmpty())
    }

    @Test fun reconnectRejectsChangedDefinitionsButAllowsUnchangedRuns() = runTest {
        val event = RoutineEvent.TimeDue(routine.id)
        for (deferred in listOf(false, true)) {
            for (edited in listOf(
                routine, routine.copy(trigger = Trigger.Time(9, 0)),
                routine.copy(action = RoutineAction.OpenApp("other")),
                routine.copy(conditions = Conditions()), routine.copy(safety = RoutineSafety.STRICT),
                routine.copy(sendWithoutConfirm = true), routine.copy(sendTo = "other"), routine.copy(sendBody = "other"),
            )) {
                var saved = routine
                val decision = routineDecision(routine, event, deferred, { start }, { EngineState() }, { saved }) {
                    delay(1_500)
                    saved = edited
                    true
                }
                assertEquals(if (edited == routine) Decision.RUN else Decision.SKIP_CONDITION, decision)
            }
        }
    }

    @Test fun manualAndPreviewRunsKeepTheirRequestedDefinition() = runTest {
        for (r in listOf(routine.copy(enabled = false), routine.copy(id = 0))) {
            val decision = routineDecision(
                r, RoutineEvent.Manual, false, { start }, { EngineState() }, { error("Unexpected lookup") },
            ) { delay(1_500); true }
            assertEquals(Decision.RUN, decision)
        }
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
