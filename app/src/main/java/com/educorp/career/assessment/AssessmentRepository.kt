package com.educorp.career.assessment

import com.educorp.career.careers.CareerDao
import com.educorp.career.careers.CareerInitializer
import com.educorp.career.core.UserProfileDao
import com.educorp.career.telemetry.TelemetryDao

class AssessmentRepository(
  private val telemetryDao: TelemetryDao,
  private val profileDao: UserProfileDao,
  private val careerDao: CareerDao,
  private val careerInitializer: CareerInitializer,
  private val engine: AssessmentEngine = AssessmentEngine()
) {

  suspend fun generateAssessment(sessionId: String): AssessmentResult {
    careerInitializer.seedIfNeeded()

    val profile = profileDao.get(sessionId)
    val stage = profile?.stage ?: com.educorp.career.core.Stage.SCHOOL
    val events = telemetryDao.getEventsBySession(sessionId)
    val careers = careerDao.getAllCareers()

    val validation = engine.validateTelemetry(events)
    val skillScores = engine.inferSkills(events, validation)
    val hypotheses = engine.generateCareerHypotheses(skillScores, careers, stage, validation)

    return AssessmentResult(
      sessionId = sessionId,
      validation = validation,
      skillScores = skillScores,
      careerHypotheses = hypotheses,
      timestamp = System.currentTimeMillis()
    )
  }
}
