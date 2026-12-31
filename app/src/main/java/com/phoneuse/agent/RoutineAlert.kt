package com.phoneuse.agent

import com.phoneuse.i18n.tr
import com.phoneuse.routine.RoutineSafety
import com.phoneuse.screen.ScreenSnapshot
import com.phoneuse.screen.UiNode
import kotlinx.coroutines.CancellationException

/** Propagate through tool and batch error recovery. Only the outer agent loop reports this stop. */
internal class RoutineStop(val alert: RoutineAlert, pkg: String?) : CancellationException() {
    val reason = alert.reason(pkg)
}

internal enum class RoutineAlert(private val en: String, private val ko: String, pattern: String) {
    VERIFICATION("Human verification", "본인 확인",
        """(?:complete the |solve the )?captcha\b|(?:verify|confirm|prove) (?:that )?you(?: are|'re) (?:a )?(?:human|not a robot)\b|i'm not a robot|verify your identity|본인 인증이 필요|로봇이 아닙니다|사람인지 확인"""),
    ACCOUNT("Account restriction", "계정 제한",
        """(?:your |this )?account (?:(?:is |has been )?(?:temporarily )?(?:restricted|locked|suspended|disabled|limited)|warning)\b|we(?:'ve| have) (?:restricted|locked|suspended|disabled) your account\b|action blocked\b|계정이 (?:일시적으로 )?(?:정지|제한|잠겼|잠금|비활성화)"""),
    ACTIVITY("Suspicious activity", "의심스러운 활동",
        """(?:(?:we |we've |we have )?(?:detected|suspect) )?(?:automated (?:behaviou?r|activity)|suspicious (?:activity|login)|unusual (?:traffic|activity))\b|의심스러운 (?:활동|로그인)|비정상적인 (?:활동|트래픽)"""),
    RATE("Rate limit", "사용 한도 초과",
        """rate limit (?:exceeded|reached)|too many (?:requests|attempts|tries)\b|we limit how often\b|요청이 너무 많|시도 횟수 초과"""),
    SENSITIVE("Sensitive content warning", "민감한 콘텐츠 경고",
        """(?:potentially )?sensitive content(?: warning)?[.!:]?$|(?:this (?:post|media|image|video) )?(?:may )?contains? (?:potentially )?sensitive content\b|민감한 콘텐츠(?: 경고)?$|민감한 콘텐츠가 포함"""),
    TWO_FACTOR("Two-step verification", "2단계 인증",
        """(?:two[- ](?:factor authentication|step verification)|2fa|2-step verification)(?: required)?[.!:]?$|enter (?:the |your )?(?:\d[- ]digit )?(?:verification|authentication|security|one-time) code\b|2단계 인증(?:이 필요|$)|인증 코드를 입력""");

    private val label = Regex(pattern, RegexOption.IGNORE_CASE)

    fun reason(pkg: String?): String {
        val app = pkg?.let { " ($it)" }.orEmpty()
        return tr("$en$app. Review the screen before continuing.", "$ko$app. 계속하기 전에 화면을 확인하세요.")
    }

    companion object {
        fun detect(tree: ScreenSnapshot, safety: RoutineSafety): RoutineAlert? {
            if (safety == RoutineSafety.OFF) return null
            var challenge = false
            fun match(value: String?): RoutineAlert? {
                if (value.isNullOrBlank()) return null
                // Match prompts at the start of a label, never a keyword buried in a post or settings hint.
                val text = value.take(256).trim().removePrefix("⚠️").trimStart().replace('’', '\'')
                for (alert in entries) {
                    if (alert == SENSITIVE && safety != RoutineSafety.STRICT) continue
                    if (!alert.label.matchesAt(text, 0)) continue
                    if (alert != TWO_FACTOR) return alert
                    challenge = true
                }
                return null
            }
            fun inspect(node: UiNode): RoutineAlert? {
                if (node.covered) return null
                if (node.visibleToUser && !node.password && !node.editable) {
                    match(node.text)?.let { return it }
                    match(node.contentDescription)?.let { return it }
                }
                return node.children.firstNotNullOfOrNull(::inspect)
            }
            // A hard stop elsewhere on the screen takes precedence over a verification handoff.
            return tree.appRoots.firstNotNullOfOrNull(::inspect) ?: TWO_FACTOR.takeIf { challenge }
        }
    }
}
