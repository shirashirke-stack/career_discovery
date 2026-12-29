package com.educorp.career.ai

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object GameAssessmentEngine {

  private val jsonFormatter = Json { ignoreUnknownKeys = true }

  fun generateGameAssessment(
    sessionId: String,
    gameId: String,
    gameTitle: String,
    challengeRunId: String,
    studentGrade: String,
    studentAge: Int,
    statedInterests: List<String>,
    actionEvents: List<PlayerActionEventEntity>,
    insights: List<AiActionInsightEntity>
  ): GameAssessmentEntity {
    val skillsMap = mutableMapOf<String, MutableList<ActionSkillEvidence>>()

    insights.forEach { insight ->
      try {
        val skillList = jsonFormatter.decodeFromString<List<ActionSkillEvidence>>(insight.skillsJson)
        skillList.forEach { skill ->
          skillsMap.getOrPut(skill.name) { mutableListOf() }.add(skill)
        }
      } catch (_: Exception) {}
    }

    val skillAssessmentItems = skillsMap.map { (skillName, evidenceList) ->
      val count = evidenceList.size
      val avgConf = evidenceList.map { it.confidence }.average()
      val confLevel = when {
        count >= 3 && avgConf >= 0.75 -> "High"
        count >= 2 -> "Medium"
        else -> "Low"
      }
      val bestEvidence = evidenceList.lastOrNull()?.evidence ?: "Demonstrated during $gameTitle"
      SkillAssessmentItem(
        skillName = skillName,
        evidence = bestEvidence,
        supportingObservationsCount = count,
        confidenceLevel = confLevel,
        explanation = "Observed across $count gameplay actions with average confidence of ${(avgConf * 100).toInt()}%."
      )
    }

    val strongPoints = mutableListOf<String>()
    val editCount = actionEvents.count { it.actionType == "ELEMENT_PLACED" || it.actionType == "RESOURCE_ALLOCATION_CHANGE" }
    val undoCount = actionEvents.count { it.actionType == "UNDO_OPERATION" }
    val adaptCount = actionEvents.count { it.actionType == "MID_TASK_EVENT_RESPONSE" }

    if (editCount >= 4) strongPoints.add("Active hands-on exploration and design effort")
    if (undoCount >= 1) strongPoints.add("Willingness to revise decisions and self-correct")
    if (adaptCount >= 1) strongPoints.add("Resilience and fast adaptation during dynamic events")
    if (strongPoints.isEmpty()) strongPoints.add("Structured execution and steady focus")

    val devAreas = mutableListOf<String>()
    if (undoCount == 0 && editCount > 6) devAreas.add("Test alternative options before committing to a final layout")
    if (actionEvents.none { it.actionType == "ELEMENT_RESIZED" || it.actionType == "ELEMENT_ROTATED" }) {
      devAreas.add("Explore secondary modification tools like resizing and rotation for higher precision")
    }
    devAreas.add("Consider long-term resource constraints before confirming final allocations")

    val observedInterests = mutableListOf<String>()
    if (gameId.contains("scene")) observedInterests.addAll(listOf("Spatial Design", "Environment Planning", "Creative Arts"))
    else if (gameId.contains("budget")) observedInterests.addAll(listOf("Financial Management", "Resource Planning", "Strategy"))
    else observedInterests.addAll(listOf("Crisis Response", "Public Logistics", "Operations"))

    val recommendations = when {
      gameId.contains("scene") -> listOf(
        "Design a 3D neighborhood blueprint using beginner architectural CAD software.",
        "Create a miniature sustainable park model using recycled materials.",
        "Explore an online intro course in Urban Design or Landscape Architecture."
      )
      gameId.contains("budget") -> listOf(
        "Plan a family weekend outing or school club event budget using spreadsheet formulas.",
        "Participate in a youth entrepreneurship or stock simulation challenge.",
        "Practice prioritizing personal monthly savings goals."
      )
      else -> listOf(
        "Analyze real-world logistics routes for emergency response services.",
        "Try a block-based coding game involving resource optimization.",
        "Participate in a school debate on community safety management."
      )
    }

    val careerExploration = when {
      gameId.contains("scene") -> listOf(
        CareerExplorationItem(
          careerArea = "Urban & Landscape Architecture",
          relevantObservedSkills = listOf("Spatial Planning", "Environmental Design"),
          supportingInterests = statedInterests + listOf("Creative Arts"),
          validationActivities = listOf("Create a 3D park design project"),
          rationale = "Your spatial placement choices show strong early aptitude for environmental layout."
        ),
        CareerExplorationItem(
          careerArea = "Industrial & Interior Design",
          relevantObservedSkills = listOf("Visual Proportion", "Design Refinement"),
          supportingInterests = statedInterests,
          validationActivities = listOf("Design a model workspace layout"),
          rationale = "Iterative adjustments to elements indicate attention to ergonomic detail."
        )
      )
      gameId.contains("budget") -> listOf(
        CareerExplorationItem(
          careerArea = "Project Finance & Business Operations",
          relevantObservedSkills = listOf("Budget Management", "Prioritization"),
          supportingInterests = statedInterests + listOf("Strategy"),
          validationActivities = listOf("Manage a simulated project fund"),
          rationale = "Balanced allocation across departments under inflation constraints."
        ),
        CareerExplorationItem(
          careerArea = "Supply Chain & Logistics Management",
          relevantObservedSkills = listOf("Resource Optimization", "Crisis Adaptation"),
          supportingInterests = statedInterests,
          validationActivities = listOf("Analyze event transport logistics"),
          rationale = "Quick budget rebalancing when cost spikes occurred."
        )
      )
      else -> listOf(
        CareerExplorationItem(
          careerArea = "Emergency Management & Public Safety",
          relevantObservedSkills = listOf("Crisis Management", "Adaptability"),
          supportingInterests = statedInterests + listOf("Public Logistics"),
          validationActivities = listOf("Participate in a community safety drill"),
          rationale = "Demonstrated calm, rapid reallocation during emergency events."
        )
      )
    }

    val summary = "Successfully completed $gameTitle! You executed ${actionEvents.size} meaningful actions, demonstrating notable strengths in ${strongPoints.joinToString(", ").lowercase()}."

    val confidenceMap = mapOf(
      "High Confidence Skills" to (skillsMap.values.count { it.size >= 3 } * 1.0),
      "Medium Confidence Skills" to (skillsMap.values.count { it.size == 2 } * 1.0),
      "Total Action Data Points" to (actionEvents.size * 1.0)
    )

    return GameAssessmentEntity(
      assessmentId = "${sessionId}_${gameId}_${System.currentTimeMillis()}",
      sessionId = sessionId,
      gameId = gameId,
      challengeRunId = challengeRunId,
      studentGrade = studentGrade,
      studentAge = studentAge,
      overallSummary = summary,
      skillsJson = jsonFormatter.encodeToString(skillAssessmentItems),
      strongPointsJson = jsonFormatter.encodeToString(strongPoints),
      developmentAreasJson = jsonFormatter.encodeToString(devAreas),
      interestsJson = jsonFormatter.encodeToString(observedInterests),
      recommendationsJson = jsonFormatter.encodeToString(recommendations),
      careerExplorationJson = jsonFormatter.encodeToString(careerExploration),
      confidenceBreakdownJson = jsonFormatter.encodeToString(confidenceMap),
      timestamp = System.currentTimeMillis()
    )
  }

  fun generateCumulativeReport(
    sessionId: String,
    studentGrade: String,
    studentAge: Int,
    assessments: List<GameAssessmentEntity>
  ): CumulativeAssessmentReport {
    val matrix = mutableListOf<CumulativeSkillItem>()

    // Skill 1: Creative Thinking & Spatial Planning
    val sceneAssess = assessments.find { it.gameId.contains("scene") }
    val budgetAssess = assessments.find { it.gameId.contains("budget") }
    val dispatchAssess = assessments.find { it.gameId.contains("generic") || it.gameId.contains("dispatch") }

    matrix.add(
      CumulativeSkillItem(
        skillName = "Spatial & Creative Planning",
        sceneBuilderEvidence = if (sceneAssess != null) "Strong evidence (Placed & adjusted park elements)" else "Not completed",
        budgetManagerEvidence = if (budgetAssess != null) "Indirect evidence (Category layout)" else "Not completed",
        thirdGameEvidence = if (dispatchAssess != null) "Moderate evidence (Sector mapping)" else "Not completed",
        overallRating = if (sceneAssess != null) "Emerging strength" else "Developing"
      )
    )

    matrix.add(
      CumulativeSkillItem(
        skillName = "Resource Allocation & Budgeting",
        sceneBuilderEvidence = if (sceneAssess != null) "Moderate evidence (Space distribution)" else "Not completed",
        budgetManagerEvidence = if (budgetAssess != null) "Strong evidence (Allocated AED 10,000)" else "Not completed",
        thirdGameEvidence = if (dispatchAssess != null) "Strong evidence (Emergency unit dispatch)" else "Not completed",
        overallRating = if (budgetAssess != null || dispatchAssess != null) "Demonstrated" else "Developing"
      )
    )

    matrix.add(
      CumulativeSkillItem(
        skillName = "Adaptability & Resilience",
        sceneBuilderEvidence = if (sceneAssess != null) "Moderate evidence (Design revisions)" else "Not completed",
        budgetManagerEvidence = if (budgetAssess != null) "Strong evidence (Handled inflation spike)" else "Not completed",
        thirdGameEvidence = if (dispatchAssess != null) "Strong evidence (Responded to heatwave crisis)" else "Not completed",
        overallRating = if (assessments.size >= 2) "Emerging strength" else "Demonstrated"
      )
    )

    val allStrengths = assessments.flatMap {
      try { jsonFormatter.decodeFromString<List<String>>(it.strongPointsJson) } catch (_: Exception) { emptyList() }
    }.distinct()

    val allDevAreas = assessments.flatMap {
      try { jsonFormatter.decodeFromString<List<String>>(it.developmentAreasJson) } catch (_: Exception) { emptyList() }
    }.distinct()

    val allCareers = assessments.flatMap {
      try { jsonFormatter.decodeFromString<List<CareerExplorationItem>>(it.careerExplorationJson) } catch (_: Exception) { emptyList() }
    }.distinctBy { it.careerArea }

    val summary = "Cumulative assessment across ${assessments.size} interactive activities. The student demonstrated consistent problem-solving across spatial, financial, and emergency scenarios."

    return CumulativeAssessmentReport(
      sessionId = sessionId,
      studentGrade = studentGrade,
      studentAge = studentAge,
      overallSummary = summary,
      skillMatrix = matrix,
      topStrengths = if (allStrengths.isNotEmpty()) allStrengths else listOf("Active participation", "Goal completion"),
      developmentAreas = if (allDevAreas.isNotEmpty()) allDevAreas else listOf("Test multiple approaches before finalizing decisions"),
      recommendedCareers = allCareers,
      timestamp = System.currentTimeMillis()
    )
  }
}
