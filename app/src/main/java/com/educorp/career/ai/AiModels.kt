package com.educorp.career.ai

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
  val role: String,
  val content: String
)

@Serializable
data class ChatCompletionRequest(
  val model: String = "nvidia/nemotron-4-340b-instruct",
  val messages: List<ChatMessage>,
  val temperature: Double = 0.5,
  val max_tokens: Int = 400
)

@Serializable
data class ChatChoice(
  val index: Int,
  val message: ChatMessage,
  val finish_reason: String? = null
)

@Serializable
data class ChatCompletionResponse(
  val id: String? = null,
  val choices: List<ChatChoice> = emptyList()
)

@Serializable
data class DynamicQuestion(
  val questionId: String,
  val questionText: String,
  val type: String = "TEXT",
  val options: List<String> = emptyList()
)

@Serializable
data class DynamicQuestionnaireResponse(
  val title: String,
  val questions: List<DynamicQuestion>
)

@Serializable
data class RoadmapMilestone(
  val phaseTitle: String,
  val timeframe: String,
  val keyActions: List<String>,
  val recommendedCourses: List<String>,
  val targetSkillFocus: List<String>
)

@Serializable
data class DynamicRoadmapResponse(
  val targetCareer: String,
  val summary: String,
  val milestones: List<RoadmapMilestone>
)

interface NemotronAiService {
  suspend fun explainCareerHypothesis(careerTitle: String, skills: List<String>): Result<String>
  suspend fun summarizeBehavior(eventSummary: String): Result<String>
  suspend fun explainJobCourseMatch(jobTitle: String, courseTitle: String): Result<String>
  suspend fun generateActionInsight(
    grade: String,
    age: Int,
    interests: List<String>,
    gameTitle: String,
    challengeDescription: String,
    actionType: String,
    objectName: String,
    actionDescription: String,
    previousState: String,
    currentState: String,
    decisionContext: String,
    remainingResources: String
  ): Result<ActionInsightResponse>
  suspend fun generateGameSummary(
    grade: String,
    age: Int,
    gameTitle: String,
    actionEvents: List<PlayerActionEventEntity>,
    insights: List<AiActionInsightEntity>
  ): Result<String>
  suspend fun generateLlmAssessmentInsight(
    grade: String,
    age: Int,
    stage: String,
    interests: List<String>,
    topSkills: List<String>,
    questionnaireReflection: String,
    hypotheses: List<String>
  ): Result<String>
  suspend fun generateDynamicQuestionnaire(
    gameTitle: String,
    actionsSummary: String
  ): Result<DynamicQuestionnaireResponse>
  suspend fun generateDynamicRoadmap(
    studentProfile: String,
    targetCareer: String,
    topTraits: List<String>
  ): Result<DynamicRoadmapResponse>
}
