package com.phoneuse.agent

import com.phoneuse.risk.RiskCategory

internal fun UserGate.withAutoApproval(categories: Set<RiskCategory>): UserGate {
    if (categories.isEmpty()) return this
    return object : UserGate by this {
        override fun autoApproves(category: RiskCategory) = category in categories
        override suspend fun confirm(category: RiskCategory, summary: String): Boolean =
            autoApproves(category) || this@withAutoApproval.confirm(category, summary)
    }
}

interface UserGate {
    fun autoApproves(category: RiskCategory): Boolean = false
    suspend fun confirm(category: RiskCategory, summary: String): Boolean
    suspend fun ask(question: String, options: List<String>): String

    /** Returns once the user presses the done button. */
    suspend fun handToUser(reason: String)
}
