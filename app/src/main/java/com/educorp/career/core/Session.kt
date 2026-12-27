package com.educorp.career.core

enum class SessionState { CREATED, CONSENTED, ONBOARDING, CHALLENGES, QUESTIONNAIRE, PROCESSING, REPORT_READY, PAUSED, FAILED, CANCELLED, DELETED }
enum class Stage(val label: String, val detail: String) {
  SCHOOL("School student", "Class or grade"),
  UNIVERSITY("University student", "Course and year"),
  PROFESSIONAL("Graduate / Working professional", "Qualification or current role")
}
data class Status(val state: SessionState, val resume: SessionState? = null)

object Transitions {
  private val flow = SessionState.entries.take(7)
  fun next(s: SessionState) = flow.getOrNull(flow.indexOf(s) + 1).takeIf { s in flow }
  fun progress(s: SessionState) = flow.indexOf(s).coerceAtLeast(0) / 6f

  fun move(from: Status, to: SessionState): Status {
    val s = from.state
    val active = s in flow && s != SessionState.REPORT_READY
    val stopped = s == SessionState.PAUSED || s == SessionState.FAILED
    val ok = when (to) {
      SessionState.DELETED -> s != SessionState.DELETED
      SessionState.CANCELLED -> active || stopped
      SessionState.PAUSED, SessionState.FAILED -> active
      else -> if (stopped) to == from.resume else to == next(s)
    }
    require(ok) { "Cannot move from $s to $to" }
    val keep = to == SessionState.PAUSED || to == SessionState.FAILED
    return Status(to, if (keep) s else null)
  }
}
