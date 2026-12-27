package com.educorp.career.telemetry

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

const val TELEMETRY_SCHEMA_VERSION = 1

@Serializable
data class TelemetryEvent(
  val eventId: String,
  val sessionId: String,
  val challengeRunId: String,
  val challengeId: String,
  val challengeVersion: String,
  val sequenceNumber: Long,
  val eventType: String,
  val elapsedMs: Long,
  val timestamp: Long,
  val payload: String,
  val schemaVersion: Int = TELEMETRY_SCHEMA_VERSION
)

@Entity(tableName = "telemetry_events")
data class TelemetryEventEntity(
  @PrimaryKey val eventId: String,
  val sessionId: String,
  val challengeRunId: String,
  val challengeId: String,
  val challengeVersion: String,
  val sequenceNumber: Long,
  val eventType: String,
  val elapsedMs: Long,
  val timestamp: Long,
  val payload: String,
  val schemaVersion: Int
)

@Entity(tableName = "questionnaire_responses")
data class QuestionnaireResponseEntity(
  @PrimaryKey val id: String, // e.g. sessionId_challengeId
  val sessionId: String,
  val challengeId: String,
  val challengeRunId: String,
  val timestamp: Long,
  val strategyDescription: String,
  val adaptReasoning: String,
  val satisfactionRating: Int,
  val schemaVersion: Int = TELEMETRY_SCHEMA_VERSION
)

@Dao
interface TelemetryDao {
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: TelemetryEventEntity)

  @Query("SELECT * FROM telemetry_events WHERE sessionId = :sessionId ORDER BY sequenceNumber ASC")
  fun observeEventsBySession(sessionId: String): Flow<List<TelemetryEventEntity>>

  @Query("SELECT * FROM telemetry_events WHERE sessionId = :sessionId ORDER BY sequenceNumber ASC")
  suspend fun getEventsBySession(sessionId: String): List<TelemetryEventEntity>

  @Query("SELECT * FROM telemetry_events WHERE challengeRunId = :challengeRunId ORDER BY sequenceNumber ASC")
  suspend fun getEventsByChallengeRun(challengeRunId: String): List<TelemetryEventEntity>

  @Query("SELECT MAX(sequenceNumber) FROM telemetry_events WHERE sessionId = :sessionId")
  suspend fun getMaxSequenceNumber(sessionId: String): Long?

  @Query("DELETE FROM telemetry_events WHERE sessionId = :sessionId")
  suspend fun deleteEventsBySession(sessionId: String)

  // Questionnaire DAOs
  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertQuestionnaireResponse(response: QuestionnaireResponseEntity)

  @Query("SELECT * FROM questionnaire_responses WHERE sessionId = :sessionId AND challengeId = :challengeId")
  suspend fun getQuestionnaireResponse(sessionId: String, challengeId: String): QuestionnaireResponseEntity?

  @Query("SELECT * FROM questionnaire_responses WHERE sessionId = :sessionId")
  suspend fun getQuestionnaireResponsesBySession(sessionId: String): List<QuestionnaireResponseEntity>

  @Query("DELETE FROM questionnaire_responses WHERE sessionId = :sessionId")
  suspend fun deleteQuestionnaireBySession(sessionId: String)
}

fun TelemetryEvent.toEntity() = TelemetryEventEntity(
  eventId = eventId,
  sessionId = sessionId,
  challengeRunId = challengeRunId,
  challengeId = challengeId,
  challengeVersion = challengeVersion,
  sequenceNumber = sequenceNumber,
  eventType = eventType,
  elapsedMs = elapsedMs,
  timestamp = timestamp,
  payload = payload,
  schemaVersion = schemaVersion
)

fun TelemetryEventEntity.toModel() = TelemetryEvent(
  eventId = eventId,
  sessionId = sessionId,
  challengeRunId = challengeRunId,
  challengeId = challengeId,
  challengeVersion = challengeVersion,
  sequenceNumber = sequenceNumber,
  eventType = eventType,
  elapsedMs = elapsedMs,
  timestamp = timestamp,
  payload = payload,
  schemaVersion = schemaVersion
)
