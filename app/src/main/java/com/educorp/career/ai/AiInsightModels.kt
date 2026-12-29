package com.educorp.career.ai

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

// --- Room Entities for Phase 11 ---

@Entity(tableName = "player_action_events")
data class PlayerActionEventEntity(
  @PrimaryKey val eventId: String,
  val sessionId: String,
  val challengeRunId: String,
  val gameId: String,
  val actionType: String,
  val actionDescription: String,
  val actionSequence: Int,
  val timestamp: Long,
  val elapsedTimeMs: Long,
  val previousStateJson: String,
  val currentStateJson: String,
  val selectedObject: String,
  val decisionContext: String,
  val challengeContext: String,
  val outcome: String,
  val availableResources: String,
  val remainingResources: String
)

@Entity(tableName = "ai_action_insights")
data class AiActionInsightEntity(
  @PrimaryKey val insightId: String,
  val eventId: String,
  val sessionId: String,
  val gameId: String,
  val actionType: String,
  val observation: String,
  val insight: String,
  val skillsJson: String, // Serialized List<ActionSkillEvidence>
  val positiveFeedback: String,
  val growthSuggestion: String,
  val nextPrompt: String,
  val isOfflineFallback: Boolean,
  val providerId: String,
  val promptVersion: String,
  val timestamp: Long
)

@Entity(tableName = "game_assessments")
data class GameAssessmentEntity(
  @PrimaryKey val assessmentId: String,
  val sessionId: String,
  val gameId: String,
  val challengeRunId: String,
  val studentGrade: String,
  val studentAge: Int,
  val overallSummary: String,
  val skillsJson: String, // Serialized List<SkillAssessmentItem>
  val strongPointsJson: String, // Serialized List<String>
  val developmentAreasJson: String, // Serialized List<String>
  val interestsJson: String, // Serialized List<String>
  val recommendationsJson: String, // Serialized List<String>
  val careerExplorationJson: String, // Serialized List<CareerExplorationItem>
  val confidenceBreakdownJson: String, // Serialized Map<String, Double>
  val timestamp: Long
)

@Entity(tableName = "student_interests")
data class StudentInterestEntity(
  @PrimaryKey val id: String,
  val sessionId: String,
  val interestName: String,
  val isStated: Boolean,
  val frequency: Int,
  val lastObservedAt: Long
)

// --- Domain & JSON Transfer Models ---

@Serializable
data class ActionSkillEvidence(
  val name: String,
  val evidence: String,
  val confidence: Double = 0.75,
  val evidenceStrength: String = "Early sign"
)

@Serializable
data class RiasecProfile(
  val realisticScore: Int = 0,
  val investigativeScore: Int = 0,
  val artisticScore: Int = 0,
  val socialScore: Int = 0,
  val enterprisingScore: Int = 0,
  val conventionalScore: Int = 0,
  val primaryCode: String = "A",
  val secondaryCode: String = "E"
)

@Serializable
data class ActionInsightResponse(
  val observation: String,
  val insight: String,
  val skills: List<ActionSkillEvidence> = emptyList(),
  val positive_feedback: String = "",
  val growth_suggestion: String = "",
  val next_prompt: String = "",
  val assessment_scope: String = "This action only"
)

@Serializable
data class SkillAssessmentItem(
  val skillName: String,
  val evidence: String,
  val supportingObservationsCount: Int,
  val confidenceLevel: String, // High, Medium, Low
  val explanation: String
)

@Serializable
data class CareerExplorationItem(
  val careerArea: String,
  val relevantObservedSkills: List<String>,
  val supportingInterests: List<String>,
  val validationActivities: List<String>,
  val rationale: String
)

@Serializable
data class CumulativeSkillItem(
  val skillName: String,
  val sceneBuilderEvidence: String = "No data",
  val budgetManagerEvidence: String = "No data",
  val thirdGameEvidence: String = "No data",
  val overallRating: String = "Emerging" // Emerging strength, Demonstrated, Developing
)

@Serializable
data class CumulativeAssessmentReport(
  val sessionId: String,
  val studentGrade: String,
  val studentAge: Int,
  val overallSummary: String,
  val skillMatrix: List<CumulativeSkillItem>,
  val topStrengths: List<String>,
  val developmentAreas: List<String>,
  val recommendedCareers: List<CareerExplorationItem>,
  val timestamp: Long
)

// --- Room DAO for AI Insights & Action Logs ---

@Dao
interface AiInsightDao {
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertActionEvent(event: PlayerActionEventEntity)

  @Query("SELECT * FROM player_action_events WHERE sessionId = :sessionId AND (gameId = :gameId OR gameId LIKE '%' || :gameId || '%') ORDER BY actionSequence ASC")
  suspend fun getActionEvents(sessionId: String, gameId: String): List<PlayerActionEventEntity>

  @Query("SELECT * FROM player_action_events WHERE sessionId = :sessionId AND gameId = :gameId ORDER BY actionSequence ASC")
  suspend fun getActionEventsForGame(sessionId: String, gameId: String): List<PlayerActionEventEntity>

  @Query("SELECT * FROM player_action_events WHERE sessionId = :sessionId ORDER BY actionSequence ASC")
  suspend fun getAllActionEvents(sessionId: String): List<PlayerActionEventEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInsight(insight: AiActionInsightEntity)

  @Query("SELECT * FROM ai_action_insights WHERE sessionId = :sessionId AND gameId = :gameId ORDER BY timestamp ASC")
  fun observeInsightsForGame(sessionId: String, gameId: String): Flow<List<AiActionInsightEntity>>

  @Query("SELECT * FROM ai_action_insights WHERE sessionId = :sessionId AND gameId = :gameId ORDER BY timestamp ASC")
  suspend fun getInsightsForGame(sessionId: String, gameId: String): List<AiActionInsightEntity>

  @Query("SELECT * FROM ai_action_insights WHERE sessionId = :sessionId ORDER BY timestamp ASC")
  suspend fun getAllInsightsForSession(sessionId: String): List<AiActionInsightEntity>

  @Query("SELECT * FROM ai_action_insights WHERE eventId = :eventId")
  suspend fun getInsightForEvent(eventId: String): AiActionInsightEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGameAssessment(assessment: GameAssessmentEntity)

  @Query("SELECT * FROM game_assessments WHERE sessionId = :sessionId AND gameId = :gameId")
  suspend fun getGameAssessment(sessionId: String, gameId: String): GameAssessmentEntity?

  @Query("SELECT * FROM game_assessments WHERE sessionId = :sessionId")
  suspend fun getAssessmentsForSession(sessionId: String): List<GameAssessmentEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertInterest(interest: StudentInterestEntity)

  @Query("SELECT * FROM student_interests WHERE sessionId = :sessionId")
  suspend fun getInterestsForSession(sessionId: String): List<StudentInterestEntity>

  @Query("DELETE FROM player_action_events WHERE sessionId = :sessionId")
  suspend fun deleteActionEvents(sessionId: String)

  @Query("DELETE FROM ai_action_insights WHERE sessionId = :sessionId")
  suspend fun deleteInsights(sessionId: String)

  @Query("DELETE FROM game_assessments WHERE sessionId = :sessionId")
  suspend fun deleteGameAssessments(sessionId: String)

  @Query("DELETE FROM student_interests WHERE sessionId = :sessionId")
  suspend fun deleteInterests(sessionId: String)
}
