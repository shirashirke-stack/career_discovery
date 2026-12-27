package com.educorp.career.telemetry

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class TelemetryRepository(private val dao: TelemetryDao) {

  private val jsonFormatter = Json { ignoreUnknownKeys = true }

  suspend fun recordEvent(
    sessionId: String,
    challengeRunId: String,
    challengeId: String,
    challengeVersion: String,
    eventType: String,
    elapsedMs: Long,
    payload: String
  ): TelemetryEvent {
    require(sessionId.isNotBlank()) { "sessionId cannot be blank" }
    require(challengeId.isNotBlank()) { "challengeId cannot be blank" }
    require(eventType.isNotBlank()) { "eventType cannot be blank" }

    val currentMaxSeq = dao.getMaxSequenceNumber(sessionId) ?: 0L
    val nextSeq = currentMaxSeq + 1L

    val event = TelemetryEvent(
      eventId = UUID.randomUUID().toString(),
      sessionId = sessionId,
      challengeRunId = challengeRunId,
      challengeId = challengeId,
      challengeVersion = challengeVersion,
      sequenceNumber = nextSeq,
      eventType = eventType,
      elapsedMs = elapsedMs,
      timestamp = System.currentTimeMillis(),
      payload = payload,
      schemaVersion = TELEMETRY_SCHEMA_VERSION
    )

    // Validate Kotlin serialization
    val serialized = jsonFormatter.encodeToString(event)
    val validatedEvent = jsonFormatter.decodeFromString<TelemetryEvent>(serialized)

    dao.insertEvent(validatedEvent.toEntity())
    return validatedEvent
  }

  suspend fun getEventsBySession(sessionId: String): List<TelemetryEvent> {
    return dao.getEventsBySession(sessionId).map { it.toModel() }
  }

  fun observeEventsBySession(sessionId: String): Flow<List<TelemetryEventEntity>> {
    return dao.observeEventsBySession(sessionId)
  }

  suspend fun deleteTelemetryForSession(sessionId: String) {
    dao.deleteEventsBySession(sessionId)
    dao.deleteQuestionnaireBySession(sessionId)
  }

  // Questionnaire Operations
  suspend fun saveQuestionnaireResponse(response: QuestionnaireResponseEntity) {
    require(response.sessionId.isNotBlank()) { "sessionId cannot be blank" }
    require(response.challengeId.isNotBlank()) { "challengeId cannot be blank" }
    dao.insertQuestionnaireResponse(response)
  }

  suspend fun getQuestionnaireResponse(sessionId: String, challengeId: String): QuestionnaireResponseEntity? {
    return dao.getQuestionnaireResponse(sessionId, challengeId)
  }

  suspend fun getQuestionnaireResponsesBySession(sessionId: String): List<QuestionnaireResponseEntity> {
    return dao.getQuestionnaireResponsesBySession(sessionId)
  }
}
