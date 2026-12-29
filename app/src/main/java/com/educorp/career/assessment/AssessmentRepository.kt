package com.educorp.career.assessment

import com.educorp.career.ai.*
import com.educorp.career.careers.CareerDao
import com.educorp.career.careers.CareerInitializer
import com.educorp.career.core.UserProfileDao
import com.educorp.career.telemetry.TelemetryDao

class AssessmentRepository(
  private val telemetryDao: TelemetryDao,
  private val profileDao: UserProfileDao,
  private val careerDao: CareerDao,
  private val careerInitializer: CareerInitializer,
  private val aiInsightDao: AiInsightDao? = null,
  private val aiService: NemotronAiService? = null,
  private val engine: AssessmentEngine = AssessmentEngine()
) {

  suspend fun generateAssessment(sessionId: String): AssessmentResult {
    careerInitializer.seedIfNeeded()

    val profile = profileDao.get(sessionId)
    val stage = profile?.stage ?: com.educorp.career.core.Stage.SCHOOL
    val grade = profile?.detail?.ifBlank { "Grade 8" } ?: "Grade 8"
    val age = profile?.age ?: 14
    val interests = profile?.interests?.split(",")?.map { it.trim() } ?: listOf("Creativity", "Technology")

    val events = telemetryDao.getEventsBySession(sessionId)
    val questionnaires = telemetryDao.getQuestionnaireResponsesBySession(sessionId)
    val careers = careerDao.getAllCareers()

    val validation = engine.validateTelemetry(events)
    val skillScores = engine.inferSkills(events, validation)
    val hypotheses = engine.generateCareerHypotheses(skillScores, careers, stage, validation)

    val actionEvents = aiInsightDao?.getAllActionEvents(sessionId) ?: emptyList()
    val riasecProfile = RiasecScoringEngine.calculateRiasecProfile(actionEvents)

    val reflectionSummary = if (questionnaires.isNotEmpty()) {
      questionnaires.joinToString(" | ") { "Strategy: ${it.strategyDescription}. Adaptation: ${it.adaptReasoning}." }
    } else {
      "No reflection responses provided yet."
    }

    val topSkillNames = skillScores.sortedByDescending { it.score }.take(3).map { it.skillName }
    val hypothesisTitles = hypotheses.map { it.title }

    val defaultLlmInsight = "Assessment Synthesis: Your gameplay choices demonstrate top RIASEC traits (${riasecProfile.primaryCode}/${riasecProfile.secondaryCode}) and strengths in ${topSkillNames.joinToString(", ").ifBlank { "Planning & Strategy" }}. Reflections highlight adaptive decision-making aligning with exploratory career areas in ${hypothesisTitles.joinToString(", ").ifBlank { "Engineering & Applied Sciences" }}."

    val llmInsight = if (aiService != null) {
      aiService.generateLlmAssessmentInsight(
        grade = grade,
        age = age,
        stage = stage.name,
        interests = interests,
        topSkills = topSkillNames + listOf("Holland Code: ${riasecProfile.primaryCode}${riasecProfile.secondaryCode}"),
        questionnaireReflection = reflectionSummary,
        hypotheses = hypothesisTitles
      ).getOrDefault(defaultLlmInsight)
    } else {
      defaultLlmInsight
    }

    return AssessmentResult(
      sessionId = sessionId,
      validation = validation,
      skillScores = skillScores,
      careerHypotheses = hypotheses,
      llmAssessmentInsight = llmInsight,
      riasecProfile = riasecProfile,
      timestamp = System.currentTimeMillis()
    )
  }

  suspend fun getGameAssessments(sessionId: String): List<GameAssessmentEntity> {
    if (aiInsightDao == null) return emptyList()

    val existing = aiInsightDao.getAssessmentsForSession(sessionId)
    if (existing.isNotEmpty()) return existing

    // Auto-generate game assessments from stored action events if available
    val actionEvents = aiInsightDao.getAllActionEvents(sessionId)
    val insights = aiInsightDao.getAllInsightsForSession(sessionId)
    val profile = profileDao.get(sessionId)

    val gameIds = actionEvents.map { it.gameId }.distinct()
    val generated = mutableListOf<GameAssessmentEntity>()

    gameIds.forEach { gameId ->
      val gameActions = actionEvents.filter { it.gameId == gameId }
      val gameInsights = insights.filter { it.gameId == gameId }
      val assessment = GameAssessmentEngine.generateGameAssessment(
        sessionId = sessionId,
        gameId = gameId,
        gameTitle = gameId.replace('_', ' ').replaceFirstChar { it.uppercase() },
        challengeRunId = gameActions.firstOrNull()?.challengeRunId ?: "",
        studentGrade = profile?.detail?.ifBlank { "Grade 8" } ?: "Grade 8",
        studentAge = profile?.age ?: 14,
        statedInterests = profile?.interests?.split(",")?.map { it.trim() } ?: listOf("Creativity"),
        actionEvents = gameActions,
        insights = gameInsights
      )
      aiInsightDao.insertGameAssessment(assessment)
      generated.add(assessment)
    }

    return generated
  }

  suspend fun getActionInsightsForGame(sessionId: String, gameId: String): List<AiActionInsightEntity> {
    return aiInsightDao?.getInsightsForGame(sessionId, gameId) ?: emptyList()
  }

  suspend fun getCumulativeAssessmentReport(sessionId: String): CumulativeAssessmentReport {
    val assessments = getGameAssessments(sessionId)
    val profile = profileDao.get(sessionId)
    val grade = profile?.detail?.ifBlank { "Grade 8" } ?: "Grade 8"
    val age = profile?.age ?: 14

    return GameAssessmentEngine.generateCumulativeReport(
      sessionId = sessionId,
      studentGrade = grade,
      studentAge = age,
      assessments = assessments
    )
  }
}
