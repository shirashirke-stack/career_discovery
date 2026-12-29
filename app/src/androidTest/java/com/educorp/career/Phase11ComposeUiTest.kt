package com.educorp.career

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.educorp.career.ai.AiActionInsightEntity
import com.educorp.career.ai.AiInsightPanel
import org.junit.Rule
import org.junit.Test

class Phase11ComposeUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun testAiInsightPanel_DisplaysObservationAndInsight() {
    val sampleInsight = AiActionInsightEntity(
      insightId = "ins_1",
      eventId = "evt_1",
      sessionId = "sess_1",
      gameId = "challenge_scene_arrangement",
      actionType = "ELEMENT_PLACED",
      observation = "Placed Art Easel at center grid.",
      insight = "Demonstrates thoughtful workspace zoning.",
      skillsJson = "[]",
      positiveFeedback = "Great job on spatial design!",
      growthSuggestion = "Consider adding lighting near the easel.",
      nextPrompt = "What item will you place next?",
      isOfflineFallback = false,
      providerId = "NVIDIA Nemotron",
      promptVersion = "1.0",
      timestamp = System.currentTimeMillis()
    )

    composeTestRule.setContent {
      AiInsightPanel(
        latestInsight = sampleInsight,
        allInsights = listOf(sampleInsight),
        isLoading = false
      )
    }

    composeTestRule.onNodeWithText("NVIDIA AI Real-Time Insight").assertIsDisplayed()
    composeTestRule.onNodeWithText("Placed Art Easel at center grid.").assertIsDisplayed()
    composeTestRule.onNodeWithText("Demonstrates thoughtful workspace zoning.").assertIsDisplayed()
  }
}
