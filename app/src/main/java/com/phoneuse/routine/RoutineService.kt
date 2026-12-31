package com.phoneuse.routine

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.time.ZonedDateTime

internal const val RECONNECT_WAIT_MS = 4_500L

internal suspend fun dispatchTick(
    due: List<RoutinePlan.Due>,
    fires: List<EventFire>,
    nowMs: Long,
    elapsed: () -> Long,
    handle: suspend (RoutineEvent, Long) -> Unit,
) {
    val deadline = elapsed() + RECONNECT_WAIT_MS
    for (d in due) {
        if (!d.late) handle(RoutineEvent.TimeDue(d.routineId), deadline)
    }
    for (f in fires) {
        if (nowMs - f.at <= RoutinePlan.LATE_MAX_MS && f.startsAt > nowMs) {
            handle(RoutineEvent.EventSoon(f.routineId, f.title, f.location, f.startsAt), deadline)
        }
    }
}

/** Null means the service timed out before the routine could start. */
internal suspend fun routineDecision(
    r: Routine,
    event: RoutineEvent,
    deferred: Boolean,
    now: () -> ZonedDateTime,
    state: () -> EngineState,
    saved: (Long) -> Routine?,
    awaitService: suspend () -> Boolean,
): Decision? {
    fun evaluate(candidate: Routine): Decision {
        val time = now()
        val current = state()
        // Deferred runs already passed the trigger and cooldown checks, but their window can expire.
        if (deferred && event != RoutineEvent.Manual && !RoutineEngine.conditionsStillHold(candidate, time, current)) {
            return Decision.SKIP_CONDITION
        }
        return RoutineEngine.shouldRun(candidate, if (deferred) RoutineEvent.Manual else event, time, current)
    }
    val decision = evaluate(r)
    if (decision != Decision.RUN || !r.needsDevice) return decision
    val ready = awaitService()
    // A user edit can complete during reconnection. Never apply the old event to a replacement action.
    val latest = if (deferred || event != RoutineEvent.Manual) {
        val current = saved(r.id) ?: return Decision.SKIP_CONDITION
        if (!current.enabled || current.trigger != r.trigger || current.conditions != r.conditions ||
            current.action != r.action || current.safety != r.safety || current.sendWithoutConfirm != r.sendWithoutConfirm ||
            current.sendTo != r.sendTo || current.sendBody != r.sendBody
        ) return Decision.SKIP_CONDITION
        current
    } else r
    return if (ready) evaluate(latest) else null
}

/** Leave time for the rest of the alarm receiver. Never launch on a stale connection. */
internal suspend fun awaitRoutineService(
    connected: StateFlow<Boolean>,
    remainingMs: Long,
    live: () -> Boolean,
): Boolean {
    if (connected.value && live()) return true
    return withTimeoutOrNull(remainingMs) { connected.first { it && live() } } == true
}
