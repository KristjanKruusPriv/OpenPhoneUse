package com.phoneuse.agent

import com.phoneuse.i18n.tr

/** Recovery is advice for the next decision. Never dispatch a second action from a tool result. */
internal fun recoveryHint(tool: String, fact: ActionFact): String = when {
    fact === ActionFact.TargetChanged || fact === ActionFact.TargetMissing ->
        "\nTarget was not dispatched. Find the intended control again on the fresh screen. Retry navigation if safe."
    (tool == "tap" || tool == "long_press") && fact is ActionFact.Dispatched ||
        fact is ActionFact.Batch && fact.sent > 0 ->
        "\nFor navigation, inspect the new screen and continue. For changes, verify read-only. Do not replay an uncertain action."
    else -> ""
}

/** Keep stage results in the saved reply even when the last stage only summarizes the run. */
internal class StageReport(private val total: Int) {
    private val rows = mutableListOf<String>()

    fun add(summary: String, ok: Boolean = true) {
        val text = if (ok) summary.trim() else summary.trim().removePrefix("[CONFIRMED]").trimStart()
        val tagged = text.startsWith("[CONFIRMED]") || text.startsWith("[SKIPPED]") || text.startsWith("[UNCERTAIN]")
        val entry = if (tagged) text else "[UNCERTAIN] $text"
        rows += "${rows.size + 1}. $entry"
    }

    fun finish(summary: String, ok: Boolean = true): String {
        if (total == 1) return summary
        add(summary, ok)
        return render()
    }

    fun interrupted(reason: String): String =
        if (rows.isEmpty()) reason else reason + "\n\n" + render()

    private fun render(): String =
        tr("Stage results reported by the model", "모델이 보고한 단계별 결과") +
            " (${rows.size}/$total)\n" + rows.joinToString("\n")
}
