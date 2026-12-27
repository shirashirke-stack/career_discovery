package com.educorp.career

import com.educorp.career.core.*
import com.educorp.career.core.SessionState.*
import org.junit.Assert.assertEquals
import org.junit.Test

class TransitionsTest {
  @Test fun pauseThenResume() {
    val paused = Transitions.move(Status(CHALLENGES), PAUSED)
    assertEquals(Status(CHALLENGES), Transitions.move(paused, CHALLENGES))
  }
  @Test fun progressesInOrder() {
    var status = Status(CREATED)
    val steps = listOf(CONSENTED, ONBOARDING, CHALLENGES, QUESTIONNAIRE, PROCESSING, REPORT_READY)
    steps.forEach { to ->
      status = Transitions.move(status, to)
      assertEquals(to, status.state)
    }
  }
  @Test fun failThenResume() {
    val failed = Transitions.move(Status(ONBOARDING), FAILED)
    assertEquals(Status(ONBOARDING), Transitions.move(failed, ONBOARDING))
  }
  @Test(expected = IllegalArgumentException::class)
  fun cannotPauseStoppedSession() {
    Transitions.move(Status(CANCELLED), PAUSED)
  }
  @Test(expected = IllegalArgumentException::class) fun cannotSkipConsent() { Transitions.move(Status(CREATED), ONBOARDING) }
  @Test(expected = IllegalArgumentException::class) fun cancelledStaysCancelled() { Transitions.move(Status(CANCELLED), CONSENTED) }
}
