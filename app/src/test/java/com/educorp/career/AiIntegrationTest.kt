package com.educorp.career

import com.educorp.career.ai.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

class AiIntegrationTest {

  @Test
  fun testFallbackTemplates_CareerHypothesis() {
    val result = FallbackTemplates.explainCareerHypothesis(
      careerTitle = "AI Systems Architect",
      skills = listOf("Planning", "Adaptability")
    )
    assertTrue(result.contains("AI Systems Architect"))
    assertTrue(result.contains("Planning, Adaptability"))
  }

  @Test
  fun testFallbackTemplates_BehaviorSummary() {
    val result = FallbackTemplates.summarizeBehavior("Reallocated budget during cost spike")
    assertTrue(result.contains("Reallocated budget during cost spike"))
  }

  @Test
  fun testFallbackTemplates_JobCourseMatch() {
    val result = FallbackTemplates.explainJobCourseMatch("Software Engineer", "BSc Computer Science")
    assertTrue(result.contains("Software Engineer"))
    assertTrue(result.contains("BSc Computer Science"))
  }

  @Test
  fun testChatCompletionSerialization() {
    val request = ChatCompletionRequest(
      model = "nvidia/nemotron-4-340b-instruct",
      messages = listOf(
        ChatMessage("system", "Test System"),
        ChatMessage("user", "Test User")
      )
    )

    val json = Json.encodeToString(request)
    assertTrue(json.contains("Test System"))
    assertTrue(json.contains("Test User"))
  }
}
