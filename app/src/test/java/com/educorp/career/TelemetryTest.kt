package com.educorp.career

import com.educorp.career.telemetry.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TelemetryTest {

  class FakeTelemetryDao : TelemetryDao {
    private val events = mutableListOf<TelemetryEventEntity>()
    private val questionnaires = mutableListOf<QuestionnaireResponseEntity>()

    override suspend fun insertEvent(event: TelemetryEventEntity) {
      events.add(event)
    }

    override fun observeEventsBySession(sessionId: String): Flow<List<TelemetryEventEntity>> {
      return flowOf(events.filter { it.sessionId == sessionId }.sortedBy { it.sequenceNumber })
    }

    override suspend fun getEventsBySession(sessionId: String): List<TelemetryEventEntity> {
      return events.filter { it.sessionId == sessionId }.sortedBy { it.sequenceNumber }
    }

    override suspend fun getEventsByChallengeRun(challengeRunId: String): List<TelemetryEventEntity> {
      return events.filter { it.challengeRunId == challengeRunId }.sortedBy { it.sequenceNumber }
    }

    override suspend fun getMaxSequenceNumber(sessionId: String): Long? {
      return events.filter { it.sessionId == sessionId }.maxOfOrNull { it.sequenceNumber }
    }

    override suspend fun deleteEventsBySession(sessionId: String) {
      events.removeAll { it.sessionId == sessionId }
    }

    override suspend fun insertQuestionnaireResponse(response: QuestionnaireResponseEntity) {
      questionnaires.removeAll { it.id == response.id }
      questionnaires.add(response)
    }

    override suspend fun getQuestionnaireResponse(sessionId: String, challengeId: String): QuestionnaireResponseEntity? {
      return questionnaires.find { it.sessionId == sessionId && it.challengeId == challengeId }
    }

    override suspend fun getQuestionnaireResponsesBySession(sessionId: String): List<QuestionnaireResponseEntity> {
      return questionnaires.filter { it.sessionId == sessionId }
    }

    override suspend fun deleteQuestionnaireBySession(sessionId: String) {
      questionnaires.removeAll { it.sessionId == sessionId }
    }
  }

  @Test
  fun testEventSerializationAndSequenceNumber() = runBlocking {
    val dao = FakeTelemetryDao()
    val repository = TelemetryRepository(dao)

    val event1 = repository.recordEvent(
      sessionId = "session_123",
      challengeRunId = "run_abc",
      challengeId = "challenge_scene_arrangement",
      challengeVersion = "1.0",
      eventType = "SELECTION_ORDER",
      elapsedMs = 1200L,
      payload = "{\"selectedElementId\":\"easel\"}"
    )

    val event2 = repository.recordEvent(
      sessionId = "session_123",
      challengeRunId = "run_abc",
      challengeId = "challenge_scene_arrangement",
      challengeVersion = "1.0",
      eventType = "ELEMENT_PLACED",
      elapsedMs = 3400L,
      payload = "{\"elementId\":\"easel\",\"gridX\":0,\"gridY\":0}"
    )

    assertEquals(1L, event1.sequenceNumber)
    assertEquals(2L, event2.sequenceNumber)

    val sessionEvents = repository.getEventsBySession("session_123")
    assertEquals(2, sessionEvents.size)
    assertEquals("SELECTION_ORDER", sessionEvents[0].eventType)
    assertEquals("ELEMENT_PLACED", sessionEvents[1].eventType)
  }

  @Test
  fun testQuestionnaireAndTelemetrySeparation() = runBlocking {
    val dao = FakeTelemetryDao()
    val repository = TelemetryRepository(dao)

    repository.recordEvent(
      sessionId = "session_123",
      challengeRunId = "run_abc",
      challengeId = "challenge_budget_manager",
      challengeVersion = "1.0",
      eventType = "RESOURCE_ALLOCATION_CHANGE",
      elapsedMs = 5000L,
      payload = "{\"categoryId\":\"cat_dev\",\"deltaUnits\":1}"
    )

    val qResponse = QuestionnaireResponseEntity(
      id = "session_123_challenge_budget_manager",
      sessionId = "session_123",
      challengeId = "challenge_budget_manager",
      challengeRunId = "run_abc",
      timestamp = System.currentTimeMillis(),
      strategyDescription = "Focused on dev and design",
      adaptReasoning = "Reallocated from reserves during cost spike",
      satisfactionRating = 5
    )

    repository.saveQuestionnaireResponse(qResponse)

    val savedQ = repository.getQuestionnaireResponse("session_123", "challenge_budget_manager")
    assertNotNull(savedQ)
    assertEquals("Focused on dev and design", savedQ?.strategyDescription)

    // Test session deletion
    repository.deleteTelemetryForSession("session_123")

    val eventsAfterDelete = repository.getEventsBySession("session_123")
    val qAfterDelete = repository.getQuestionnaireResponse("session_123", "challenge_budget_manager")

    assertEquals(0, eventsAfterDelete.size)
    assertNull(qAfterDelete)
  }
}
