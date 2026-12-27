package com.educorp.career.ai

object FallbackTemplates {

  fun explainCareerHypothesis(careerTitle: String, skills: List<String>): String {
    val skillsStr = if (skills.isNotEmpty()) skills.joinToString(", ") else "Core Analytical & Strategic Skills"
    return "The career '$careerTitle' aligns with your observed strengths in $skillsStr. " +
        "Your decision speed and adaptability during interactive activities indicate strong potential in this career domain."
  }

  fun summarizeBehavior(eventSummary: String): String {
    return "Activity summary: Observed interactions showed structured decision steps, $eventSummary. " +
        "Response times and resource reallocations indicate methodical problem solving."
  }

  fun explainJobCourseMatch(jobTitle: String, courseTitle: String): String {
    return "The academic curriculum in '$courseTitle' provides foundational technical competencies required for '$jobTitle'."
  }
}
