package com.educorp.career

import com.educorp.career.assessment.AssessmentEngine
import com.educorp.career.careers.CareerEntity
import com.educorp.career.core.Stage
import com.educorp.career.telemetry.TelemetryEventEntity
import org.junit.Assert.*
import org.junit.Test

class AssessmentEngineTest {

  private val engine = AssessmentEngine()

  @Test
  fun testTelemetryValidation_EmptyEvents() {
    val validation = engine.validateTelemetry(emptyList())
    assertFalse(validation.isValid)
    assertTrue(validation.reasonCodes.contains("NO_TELEMETRY_RECORDED"))
  }

  @Test
  fun testTelemetryValidation_LowInformationAndSequenceGaps() {
    val events = listOf(
      TelemetryEventEntity("e1", "s1", "r1", "c1", "1.0", 1L, "START", 0L, 1000L, "{}", 1),
      TelemetryEventEntity("e2", "s1", "r1", "c1", "1.0", 3L, "EDIT_COUNT", 1000L, 2000L, "{}", 1)
    )

    val validation = engine.validateTelemetry(events)
    assertTrue(validation.reasonCodes.contains("LOW_INFORMATION_PATTERN"))
    assertTrue(validation.reasonCodes.contains("SEQUENCE_DISCONTINUITY"))
    assertTrue(validation.reasonCodes.contains("INCOMPLETE_CHALLENGE"))
  }

  @Test
  fun testSkillInference_ReproducibilityAndRange() {
    val events = listOf(
      TelemetryEventEntity("e1", "s1", "r1", "c1", "1.0", 1L, "START", 0L, 1000L, "{}", 1),
      TelemetryEventEntity("e2", "s1", "r1", "c1", "1.0", 2L, "RESOURCE_ALLOCATION_CHANGE", 1000L, 2000L, "{}", 1),
      TelemetryEventEntity("e3", "s1", "r1", "c1", "1.0", 3L, "MID_TASK_EVENT_RESPONSE", 2000L, 3000L, "{}", 1),
      TelemetryEventEntity("e4", "s1", "r1", "c1", "1.0", 4L, "TASK_COMPLETION", 3000L, 4000L, "{}", 1)
    )

    val validation = engine.validateTelemetry(events)
    assertTrue(validation.isValid)

    val skills = engine.inferSkills(events, validation)
    assertEquals(7, skills.size)

    skills.forEach { skill ->
      assertTrue(skill.score in 0.0..100.0)
      assertTrue(skill.confidence in 0.0..1.0)
      assertEquals("1.0", skill.ruleVersion)
    }

    val adaptSkill = skills.find { it.skillId == "ADAPTABILITY" }
    assertNotNull(adaptSkill)
    assertEquals(90.0, adaptSkill!!.score, 0.1)
  }

  @Test
  fun testCareerHypothesisGeneration_RankingAndMaxLimit() {
    val events = listOf(
      TelemetryEventEntity("e1", "s1", "r1", "c1", "1.0", 1L, "START", 0L, 1000L, "{}", 1),
      TelemetryEventEntity("e2", "s1", "r1", "c1", "1.0", 2L, "RESOURCE_ALLOCATION_CHANGE", 1000L, 2000L, "{}", 1),
      TelemetryEventEntity("e3", "s1", "r1", "c1", "1.0", 3L, "MID_TASK_EVENT_RESPONSE", 2000L, 3000L, "{}", 1),
      TelemetryEventEntity("e4", "s1", "r1", "c1", "1.0", 4L, "TASK_COMPLETION", 3000L, 4000L, "{}", 1)
    )

    val validation = engine.validateTelemetry(events)
    val skills = engine.inferSkills(events, validation)

    val careers = listOf(
      CareerEntity("c1", "AI Systems Architect", "Desc", "IT", "AI", "PLANNING, ADAPTABILITY", "RESOURCE_ALLOCATION", "UNIVERSITY", "BSc", "Resp", "Prog"),
      CareerEntity("c2", "FinTech Product Manager", "Desc", "Finance", "PM", "PRIORITIZATION, ADAPTABILITY", "PLANNING", "UNIVERSITY", "BSc", "Resp", "Prog"),
      CareerEntity("c3", "EdTech Designer", "Desc", "Education", "EdTech", "ITERATIVE_THINKING, PLANNING", "ADAPTABILITY", "SCHOOL", "BEd", "Resp", "Prog"),
      CareerEntity("c4", "3D Art Director", "Desc", "Creative", "3D", "ITERATIVE_THINKING, DECISION_CONSISTENCY", "PLANNING", "SCHOOL", "BFA", "Resp", "Prog")
    )

    val hypotheses = engine.generateCareerHypotheses(skills, careers, Stage.UNIVERSITY, validation)

    assertTrue(hypotheses.size in 1..3)
    // Check deterministic ranking (highest match percentage first)
    for (i in 0 until hypotheses.size - 1) {
      assertTrue(hypotheses[i].matchPercentage >= hypotheses[i + 1].matchPercentage)
    }
  }
}
