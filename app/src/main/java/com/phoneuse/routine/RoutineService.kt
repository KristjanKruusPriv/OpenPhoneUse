package com.phoneuse.routine

import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

internal const val RECONNECT_WAIT_MS = 4_500L

/** Leave time for the rest of the alarm receiver. Never launch on a stale connection. */
internal suspend fun awaitRoutineService(
    connected: StateFlow<Boolean>,
    remainingMs: Long,
    live: () -> Boolean,
): Boolean {
    if (connected.value && live()) return true
    return withTimeoutOrNull(remainingMs) { connected.first { it && live() } } == true
}
