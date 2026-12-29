package com.educorp.career

import com.educorp.career.ai.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class Phase11InteractiveAiTest {

  private val jsonFormatter = Json { ignoreUnknownKeys = true }

  @Test
  fun testDeterministicActionInsightGeneration_AgeAdapted() {
    val juniorResponse = DeterministicInsightGenerator.generateActionInsight(
      grade = "Grade 3",
      age = 8,
      gameId = "challenge_scene_arrangement",
      actionType = "ELEMENT_PLACED",
      objectName = "Tree",
      actionDescription = "Placed Tree at (1,1)",
      decisionContext = "Grid (1,1)",
      remainingResources = "15 open grid spaces"
    )

    assertNotNull(juniorResponse)
    assertTrue(juniorResponse.insight.contains("fun and comfortable") || juniorResponse.insight.contains("belongs"))
    assertEquals("This action only", juniorResponse.assessment_scope)

    val seniorResponse = DeterministicInsightGenerator.generateActionInsight(
      grade = "Grade 11",
      age = 16,
      gameId = "challenge_scene_arrangement",
      actionType = "ELEMENT_PLACED",
      objectName = "Tree",
      actionDescription = "Placed Tree at (1,1)",
      decisionContext = "Grid (1,1)",
      remainingResources = "15 open grid spaces"
    )

    assertNotNull(seniorResponse)
    assertTrue(seniorResponse.insight.contains("spatial arrangement") || seniorResponse.insight.contains("zoning"))
  }

  @Test
  fun testActionInsightResponseJsonValidation() {
    val rawJson = """
      {
        "observation": "Placed Art Easel at center workspace.",
        "insight": "Demonstrates creative spatial organization.",
        "skills": [
          { "name": "Spatial Planning", "evidence": "Central easel placement", "confidence": 0.85, "evidenceStrength": "Early sign" }
        ],
        "positive_feedback": "Great focus on workspace ergonomics!",
        "growth_suggestion": "Ensure lighting is near the easel.",
        "next_prompt": "What lighting would you add?",
        "assessment_scope": "This action only"
      }
    """.trimIndent()

    val parsed = jsonFormatter.decodeFromString<ActionInsightResponse>(rawJson)
    assertEquals("Placed Art Easel at center workspace.", parsed.observation)
    assertEquals("Demonstrates creative spatial organization.", parsed.insight)
    assertEquals(1, parsed.skills.size)
    assertEquals("Spatial Planning", parsed.skills[0].name)
    assertEquals("Early sign", parsed.skills[0].evidenceStrength)
  }

  @Test
  fun testRiasecProfileCalculation() {
    val events = listOf(
      PlayerActionEventEntity(
        eventId = "e1", sessionId = "s1", challengeRunId = "r1", gameId = "scene",
        actionType = "ELEMENT_PLACED", actionDescription = "Placed Art Easel", actionSequence = 1,
        timestamp = 1000L, elapsedTimeMs = 1000L, previousStateJson = "{}", currentStateJson = "{}",
        selectedObject = "Art Easel", decisionContext = "(0,0)", challengeContext = "", outcome = "",
        availableResources = "", remainingResources = ""
      ),
      PlayerActionEventEntity(
        eventId = "e2", sessionId = "s1", challengeRunId = "r1", gameId = "budget",
        actionType = "RESOURCE_ALLOCATION_CHANGE", actionDescription = "Allocated to Dev", actionSequence = 2,
        timestamp = 2000L, elapsedTimeMs = 2000L, previousStateJson = "{}", currentStateJson = "{}",
        selectedObject = "Dev", decisionContext = "", challengeContext = "", outcome = "",
        availableResources = "", remainingResources = ""
      )
    )

    val profile = RiasecScoringEngine.calculateRiasecProfile(events)
    assertNotNull(profile)
    assertTrue(profile.artisticScore > 30)
    assertTrue(profile.enterprisingScore > 30)
  }

  @Test
  fun testGameAssessmentGeneration() {
    val events = listOf(
      PlayerActionEventEntity(
        eventId = "e1",
        sessionId = "s1",
        challengeRunId = "run1",
        gameId = "challenge_scene_arrangement",
        actionType = "ELEMENT_PLACED",
        actionDescription = "Placed Tree at (0,0)",
        actionSequence = 1,
        timestamp = 1000L,
        elapsedTimeMs = 1000L,
        previousStateJson = "{}",
        currentStateJson = "{}",
        selectedObject = "Tree",
        decisionContext = "Grid (0,0)",
        challengeContext = "Standard",
        outcome = "Success",
        availableResources = "16",
        remainingResources = "15"
      ),
      PlayerActionEventEntity(
        eventId = "e2",
        sessionId = "s1",
        challengeRunId = "run1",
        gameId = "challenge_scene_arrangement",
        actionType = "ELEMENT_RESIZED",
        actionDescription = "Resized Tree to Large",
        actionSequence = 2,
        timestamp = 2000L,
        elapsedTimeMs = 2000L,
        previousStateJson = "{}",
        currentStateJson = "{}",
        selectedObject = "Tree",
        decisionContext = "Grid (0,0)",
        challengeContext = "Standard",
        outcome = "Success",
        availableResources = "16",
        remainingResources = "15"
      )
    )

    val skillsJson = jsonFormatter.encodeToString(
      listOf(ActionSkillEvidence("Spatial Planning", "Placed tree", 0.80, "Early sign"))
    )

    val insights = listOf(
      AiActionInsightEntity(
        insightId = "i1",
        eventId = "e1",
        sessionId = "s1",
        gameId = "challenge_scene_arrangement",
        actionType = "ELEMENT_PLACED",
        observation = "Placed Tree",
        insight = "Good spatial layout",
        skillsJson = skillsJson,
        positiveFeedback = "Great!",
        growthSuggestion = "Explore lighting",
        nextPrompt = "Next?",
        isOfflineFallback = true,
        providerId = "NVIDIA Nemotron",
        promptVersion = "1.0",
        timestamp = 1000L
      )
    )

    val assessment = GameAssessmentEngine.generateGameAssessment(
      sessionId = "s1",
      gameId = "challenge_scene_arrangement",
      gameTitle = "Scene Arrangement",
      challengeRunId = "run1",
      studentGrade = "Grade 8",
      studentAge = 13,
      statedInterests = listOf("Creativity"),
      actionEvents = events,
      insights = insights
    )

    assertNotNull(assessment)
    assertEquals("Grade 8", assessment.studentGrade)
    assertTrue(assessment.overallSummary.contains("Scene Arrangement"))
    assertTrue(assessment.skillsJson.contains("Spatial Planning"))
  }

  @Test
  fun testCumulativeReportAggregation() {
    val assessment1 = GameAssessmentEntity(
      assessmentId = "a1",
      sessionId = "s1",
      gameId = "challenge_scene_arrangement",
      challengeRunId = "r1",
      studentGrade = "Grade 8",
      studentAge = 13,
      overallSummary = "Scene completed",
      skillsJson = "[]",
      strongPointsJson = jsonFormatter.encodeToString(listOf("Creative planning")),
      developmentAreasJson = jsonFormatter.encodeToString(listOf("Check lighting")),
      interestsJson = jsonFormatter.encodeToString(listOf("Design")),
      recommendationsJson = jsonFormatter.encodeToString(listOf("Build CAD model")),
      careerExplorationJson = jsonFormatter.encodeToString(
        listOf(
          CareerExplorationItem(
            careerArea = "Architecture",
            relevantObservedSkills = listOf("Spatial Planning"),
            supportingInterests = listOf("Design"),
            validationActivities = listOf("Build model"),
            rationale = "Strong spatial placement"
          )
        )
      ),
      confidenceBreakdownJson = "{}",
      timestamp = 1000L
    )

    val assessment2 = GameAssessmentEntity(
      assessmentId = "a2",
      sessionId = "s1",
      gameId = "challenge_budget_manager",
      challengeRunId = "r2",
      studentGrade = "Grade 8",
      studentAge = 13,
      overallSummary = "Budget completed",
      skillsJson = "[]",
      strongPointsJson = jsonFormatter.encodeToString(listOf("Resource management")),
      developmentAreasJson = jsonFormatter.encodeToString(listOf("Reserve buffer")),
      interestsJson = jsonFormatter.encodeToString(listOf("Finance")),
      recommendationsJson = jsonFormatter.encodeToString(listOf("Plan club event")),
      careerExplorationJson = jsonFormatter.encodeToString(
        listOf(
          CareerExplorationItem(
            careerArea = "Financial Operations",
            relevantObservedSkills = listOf("Budgeting"),
            supportingInterests = listOf("Finance"),
            validationActivities = listOf("Simulate portfolio"),
            rationale = "Balanced budget allocations"
          )
        )
      ),
      confidenceBreakdownJson = "{}",
      timestamp = 2000L
    )

    val cumulative = GameAssessmentEngine.generateCumulativeReport(
      sessionId = "s1",
      studentGrade = "Grade 8",
      studentAge = 13,
      assessments = listOf(assessment1, assessment2)
    )

    assertNotNull(cumulative)
    assertEquals(3, cumulative.skillMatrix.size)
    assertEquals(2, cumulative.recommendedCareers.size)
    assertTrue(cumulative.overallSummary.contains("2 interactive activities"))
  }
}
