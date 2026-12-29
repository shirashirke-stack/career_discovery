package com.educorp.career.assessment

import com.educorp.career.ai.RiasecProfile
import com.educorp.career.careers.CareerEntity
import com.educorp.career.careers.toModel
import com.educorp.career.core.Stage
import com.educorp.career.telemetry.QuestionnaireResponseEntity
import com.educorp.career.telemetry.TelemetryEventEntity
import kotlin.math.roundToInt

data class ValidationResult(
  val isValid: Boolean,
  val reasonCodes: List<String>,
  val confidenceModifier: Double
)

data class SkillScore(
  val skillId: String,
  val skillName: String,
  val score: Double, // 0.0 to 100.0
  val confidence: Double, // 0.0 to 1.0
  val evidenceCount: Int,
  val ruleVersion: String = "1.0"
)

data class CareerHypothesis(
  val careerId: String,
  val title: String,
  val matchPercentage: Int, // 0 to 100
  val domain: String,
  val specialization: String,
  val requiredSkillMatch: Double,
  val rationale: String,
  val qualificationPathway: String
)

data class AssessmentResult(
  val sessionId: String,
  val validation: ValidationResult,
  val skillScores: List<SkillScore>,
  val careerHypotheses: List<CareerHypothesis>,
  val llmAssessmentInsight: String = "",
  val riasecProfile: RiasecProfile = RiasecProfile(),
  val timestamp: Long
)

class AssessmentEngine {

  fun validateTelemetry(events: List<TelemetryEventEntity>): ValidationResult {
    val reasons = mutableListOf<String>()
    var modifier = 1.0

    if (events.isEmpty()) {
      return ValidationResult(
        isValid = false,
        reasonCodes = listOf("NO_TELEMETRY_RECORDED"),
        confidenceModifier = 0.0
      )
    }

    // Check minimum interaction evidence
    if (events.size < 3) {
      reasons.add("LOW_INFORMATION_PATTERN")
      modifier -= 0.4
    }

    // Check for sequence continuity
    var prevSeq = 0L
    var seqGap = false
    events.forEach { e ->
      if (prevSeq > 0 && e.sequenceNumber != prevSeq + 1) {
        seqGap = true
      }
      prevSeq = e.sequenceNumber
    }
    if (seqGap) {
      reasons.add("SEQUENCE_DISCONTINUITY")
      modifier -= 0.2
    }

    // Check for completion
    val hasCompletion = events.any { it.eventType == "TASK_COMPLETION" || it.eventType == "SUBMIT" }
    if (!hasCompletion) {
      reasons.add("INCOMPLETE_CHALLENGE")
      modifier -= 0.3
    }

    val isValid = reasons.none { it == "NO_TELEMETRY_RECORDED" } && modifier >= 0.3
    return ValidationResult(
      isValid = isValid,
      reasonCodes = reasons,
      confidenceModifier = modifier.coerceIn(0.0, 1.0)
    )
  }

  fun inferSkills(
    events: List<TelemetryEventEntity>,
    validation: ValidationResult
  ): List<SkillScore> {
    if (!validation.isValid) return emptyList()

    val baseConfidence = validation.confidenceModifier
    val evidenceCount = events.size

    val editsCount = events.count { it.eventType == "EDIT_COUNT" || it.eventType == "ELEMENT_PLACED" || it.eventType == "RESOURCE_ALLOCATION_CHANGE" }
    val undoCount = events.count { it.eventType == "UNDO_OPERATION" }
    val hesitationCount = events.count { it.eventType == "HESITATION_INTERVAL" }
    val constraintViolations = events.count { it.eventType == "CONSTRAINT_VIOLATION" }
    val adaptResponses = events.count { it.eventType == "MID_TASK_EVENT_RESPONSE" }

    // Planning: Higher if lower hesitation and initial selection structured
    val planningScore = (85.0 - (hesitationCount * 10)).coerceIn(20.0, 95.0)

    // Resource Allocation: Higher if active allocation changes made with low constraint violations
    val resourceScore = (75.0 + (editsCount * 2) - (constraintViolations * 15)).coerceIn(10.0, 98.0)

    // Adaptability: High if mid-task event response acknowledged and adapted
    val adaptScore = if (adaptResponses > 0) 90.0 else 60.0

    // Prioritization: Evaluates structured progression
    val priorityScore = (80.0 - (constraintViolations * 10)).coerceIn(30.0, 95.0)

    // Attention to Constraints: Directly penalized by constraint violations
    val constraintScore = (100.0 - (constraintViolations * 25)).coerceIn(0.0, 100.0)

    // Iterative Thinking: Supported by edits and constructive undos
    val iterativeScore = (60.0 + (editsCount * 3) + (undoCount * 5)).coerceIn(30.0, 95.0)

    // Decision Consistency: Penalized by excessive hesitation
    val consistencyScore = (90.0 - (hesitationCount * 12)).coerceIn(20.0, 95.0)

    return listOf(
      SkillScore("PLANNING", "Planning & Strategy", planningScore, baseConfidence, evidenceCount),
      SkillScore("RESOURCE_ALLOCATION", "Resource Allocation", resourceScore, baseConfidence, evidenceCount),
      SkillScore("ADAPTABILITY", "Adaptability & Resilience", adaptScore, baseConfidence, evidenceCount),
      SkillScore("PRIORITIZATION", "Prioritization", priorityScore, baseConfidence, evidenceCount),
      SkillScore("ATTENTION_TO_CONSTRAINTS", "Attention to Constraints", constraintScore, baseConfidence, evidenceCount),
      SkillScore("ITERATIVE_THINKING", "Iterative Thinking", iterativeScore, baseConfidence, evidenceCount),
      SkillScore("DECISION_CONSISTENCY", "Decision Consistency", consistencyScore, baseConfidence, evidenceCount)
    )
  }

  fun generateCareerHypotheses(
    skillScores: List<SkillScore>,
    careers: List<CareerEntity>,
    userStage: Stage,
    validation: ValidationResult
  ): List<CareerHypothesis> {
    if (!validation.isValid || skillScores.isEmpty()) return emptyList()

    val skillMap = skillScores.associate { it.skillId to it.score }
    val hypotheses = mutableListOf<CareerHypothesis>()

    for (careerEntity in careers) {
      val career = careerEntity.toModel()

      // Stage Eligibility Filter
      if (userStage == Stage.SCHOOL && career.minEducationStage == "UNIVERSITY_GRADUATE") {
        continue
      }

      // Calculate Required Skill Match
      val reqScores = career.requiredSkills.map { skillMap[it] ?: 50.0 }
      val avgReqMatch = if (reqScores.isNotEmpty()) reqScores.average() else 50.0

      // Calculate Preferred Skill Match
      val prefScores = career.preferredSkills.map { skillMap[it] ?: 50.0 }
      val avgPrefMatch = if (prefScores.isNotEmpty()) prefScores.average() else 50.0

      val overallMatch = ((avgReqMatch * 0.7) + (avgPrefMatch * 0.3)).roundToInt().coerceIn(0, 100)

      if (overallMatch >= 60) {
        hypotheses.add(
          CareerHypothesis(
            careerId = career.id,
            title = career.title,
            matchPercentage = overallMatch,
            domain = career.domain,
            specialization = career.specialization,
            requiredSkillMatch = avgReqMatch,
            rationale = "Strong alignment with required skills (${career.requiredSkills.joinToString(", ")}) observed during interactive challenges.",
            qualificationPathway = career.qualificationPathway
          )
        )
      }
    }

    // Rank order hypotheses deterministically by matchPercentage descending
    val ranked = hypotheses.sortedByDescending { it.matchPercentage }

    // Return up to 3 recommendations without fabricating a 3rd if evidence is insufficient
    return ranked.take(3)
  }
}
