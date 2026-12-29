package com.educorp.career.ai

object DeterministicInsightGenerator {

  fun generateActionInsight(
    grade: String,
    age: Int,
    gameId: String,
    actionType: String,
    objectName: String,
    actionDescription: String,
    decisionContext: String,
    remainingResources: String
  ): ActionInsightResponse {
    val gradeLower = grade.lowercase()
    val isSenior = age >= 15 || gradeLower.contains("grade 10") || gradeLower.contains("grade 11") || gradeLower.contains("grade 12") || gradeLower.contains("university")
    val isJunior = !isSenior && (age <= 11 || gradeLower.contains("kg") || Regex("\\bgrade [1-5]\\b").containsMatchIn(gradeLower))

    return when (actionType) {
      "ELEMENT_PLACED" -> {
        val obs = "You placed $objectName on the layout."
        val ins = if (isJunior) {
          "You are thinking about where $objectName belongs to make the space fun and comfortable!"
        } else if (isSenior) {
          "Positioning $objectName demonstrates spatial arrangement and functional zoning within the design context."
        } else {
          "Placing $objectName near this area shows spatial planning and consideration for people using the space."
        }
        val skills = listOf(
          ActionSkillEvidence("Spatial Planning", "Placed $objectName in $decisionContext", 0.78, "Early sign"),
          ActionSkillEvidence("Environmental Design", "Integrated $objectName into layout", 0.65, "Early sign")
        )
        val pos = if (isJunior) "Great placement! Keep designing your park!" else "Good spatial layout decision."
        val growth = if (isJunior) "Think about how people will walk from here to the playground." else "Consider accessibility pathways and proximity to utility points."
        val next = "What object would complete this section of your design?"
        ActionInsightResponse(obs, ins, skills, pos, growth, next)
      }

      "ELEMENT_RESIZED" -> {
        val obs = "You resized $objectName to fit your scene."
        val ins = if (isJunior) {
          "Changing the size helps make sure everyone has enough room!"
        } else {
          "Adjusting element scale reflects visual hierarchy and proportion management."
        }
        val skills = listOf(
          ActionSkillEvidence("Visual Proportion", "Modified size of $objectName", 0.75, "Early sign"),
          ActionSkillEvidence("Resource Optimization", "Adjusted spatial footprint", 0.70, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "Nice adjustment to spatial balance.",
          growth_suggestion = "Check if larger objects crowd walkways or open areas.",
          next_prompt = "Does this size balance well with nearby objects?"
        )
      }

      "ELEMENT_ROTATED" -> {
        val obs = "You rotated $objectName to orient it differently."
        val ins = "Orienting elements shows attention to layout flow and user perspective."
        val skills = listOf(
          ActionSkillEvidence("Perspective Thinking", "Rotated $objectName for alignment", 0.72, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "Thoughtful orientation adjustment.",
          growth_suggestion = "Ensure seating and entrances face welcoming directions.",
          next_prompt = "Which direction makes this item most accessible?"
        )
      }

      "ELEMENT_COLOR_CHANGED" -> {
        val obs = "You updated the color scheme of $objectName."
        val ins = "Selecting specific colors demonstrates aesthetic design and mood creation."
        val skills = listOf(
          ActionSkillEvidence("Creative Aesthetic", "Selected custom color for $objectName", 0.74, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "Creative visual styling!",
          growth_suggestion = "Consider how colors harmonize across the whole scene.",
          next_prompt = "How does this color theme affect the feeling of the space?"
        )
      }

      "ELEMENT_REMOVED" -> {
        val obs = "You removed $objectName from the scene."
        val ins = "Removing items indicates willingness to declutter and refine your initial design."
        val skills = listOf(
          ActionSkillEvidence("Design Refinement", "Removed $objectName to improve balance", 0.70, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "Pruning unnecessary elements improves clarity.",
          growth_suggestion = "Evaluate whether another utility element should take its place.",
          next_prompt = "Would replacing this with a different item improve the layout?"
        )
      }

      "UNDO_OPERATION" -> {
        val obs = "You undid your previous action."
        val ins = "Undoing an action shows self-correction and reflective decision-making."
        val skills = listOf(
          ActionSkillEvidence("Self-Correction", "Reverted layout change", 0.82, "Early sign"),
          ActionSkillEvidence("Iterative Improvement", "Tested and revised decision", 0.76, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "It is great to test alternatives and revise your work!",
          growth_suggestion = "Reflect on what didn't work before trying a new configuration.",
          next_prompt = "What new direction will you try now?"
        )
      }

      "RESOURCE_ALLOCATION_CHANGE" -> {
        val obs = "You adjusted budget allocation for $objectName."
        val ins = if (isJunior) {
          "You are choosing how to spend your budget carefully!"
        } else if (isSenior) {
          "Reallocating capital across $objectName demonstrates financial prioritization under resource constraints."
        } else {
          "Modifying budget allocations shows cost evaluation and trade-off management."
        }
        val skills = listOf(
          ActionSkillEvidence("Budget Management", "Updated allocation for $objectName", 0.80, "Early sign"),
          ActionSkillEvidence("Prioritization", "Rebalanced spending priorities", 0.75, "Early sign")
        )
        val pos = "Active budget optimization in progress."
        val growth = "Watch your remaining funds ($remainingResources) to avoid overspending."
        val next = "How will this change impact your remaining project goals?"
        ActionInsightResponse(obs, ins, skills, pos, growth, next)
      }

      "MID_TASK_EVENT_RESPONSE" -> {
        val obs = "You responded to a sudden event: $actionDescription."
        val ins = if (isJunior) {
          "You adapted quickly when unexpected news arrived! That shows great flexibility."
        } else {
          "Acknowledging and adapting to dynamic events demonstrates resilience and risk management."
        }
        val skills = listOf(
          ActionSkillEvidence("Adaptability & Resilience", "Responded to mid-task crisis", 0.88, "Early sign"),
          ActionSkillEvidence("Crisis Management", "Adjusted plan after disruption", 0.82, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "Excellent response to unexpected circumstances!",
          growth_suggestion = "Review your allocations to ensure emergency minimums are maintained.",
          next_prompt = "Are all essential safety standards now satisfied?"
        )
      }

      "TASK_COMPLETION" -> {
        val obs = "You completed and submitted the activity."
        val ins = "Completing the challenge demonstrates task commitment and goal execution."
        val skills = listOf(
          ActionSkillEvidence("Goal Execution", "Finalized project submission", 0.90, "Early sign")
        )
        ActionInsightResponse(
          observation = obs,
          insight = ins,
          skills = skills,
          positive_feedback = "Congratulations on finishing the activity!",
          growth_suggestion = "Review your summary report to discover your key demonstrated strengths.",
          next_prompt = "Ready to explore your comprehensive assessment report?"
        )
      }

      else -> {
        ActionInsightResponse(
          observation = "Action recorded: $actionDescription.",
          insight = "Every choice helps build your unique problem-solving profile.",
          skills = listOf(ActionSkillEvidence("Active Exploration", "Engaged with scenario", 0.60, "Early sign")),
          positive_feedback = "Good progress!",
          growth_suggestion = "Continue refining your approach.",
          next_prompt = "What is your next goal?"
        )
      }
    }
  }
}
