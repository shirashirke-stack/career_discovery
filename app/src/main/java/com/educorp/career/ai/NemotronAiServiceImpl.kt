package com.educorp.career.ai

import com.educorp.career.careers.CareerDao
import com.educorp.career.catalogue.CatalogueDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

class NemotronAiServiceImpl(
  private val keystoreManager: KeystoreManager,
  private val careerDao: CareerDao,
  private val catalogueDao: CatalogueDao
) : NemotronAiService {

  private val jsonFormatter = Json { ignoreUnknownKeys = true }

  override suspend fun explainCareerHypothesis(careerTitle: String, skills: List<String>): Result<String> {
    if (!isAiAvailable()) {
      return Result.success(FallbackTemplates.explainCareerHypothesis(careerTitle, skills))
    }

    val prompt = "Explain in 2 sentences why a candidate with skills (${skills.joinToString(", ")}) is suitable for the role of $careerTitle."
    return executeNvidiaRequest(prompt).fold(
      onSuccess = { Result.success(it) },
      onFailure = { Result.success(FallbackTemplates.explainCareerHypothesis(careerTitle, skills)) }
    )
  }

  override suspend fun summarizeBehavior(eventSummary: String): Result<String> {
    if (!isAiAvailable()) {
      return Result.success(FallbackTemplates.summarizeBehavior(eventSummary))
    }

    val prompt = "Summarize the following problem-solving interaction log in 2 objective sentences: $eventSummary"
    return executeNvidiaRequest(prompt).fold(
      onSuccess = { Result.success(it) },
      onFailure = { Result.success(FallbackTemplates.summarizeBehavior(eventSummary)) }
    )
  }

  override suspend fun explainJobCourseMatch(jobTitle: String, courseTitle: String): Result<String> {
    if (!isAiAvailable()) {
      return Result.success(FallbackTemplates.explainJobCourseMatch(jobTitle, courseTitle))
    }

    val prompt = "Explain in 2 sentences how the university course '$courseTitle' prepares a student for the position of '$jobTitle'."
    return executeNvidiaRequest(prompt).fold(
      onSuccess = { Result.success(it) },
      onFailure = { Result.success(FallbackTemplates.explainJobCourseMatch(jobTitle, courseTitle)) }
    )
  }

  override suspend fun generateActionInsight(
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
  ): Result<ActionInsightResponse> {
    val fallback = DeterministicInsightGenerator.generateActionInsight(
      grade, age, gameTitle, actionType, objectName, actionDescription, decisionContext, remainingResources
    )

    if (!isAiAvailable()) {
      return Result.success(fallback)
    }

    val systemPrompt = """
      You are an age-appropriate educational AI career counselor observing a student playing an interactive career game.
      Generate a JSON object with EXACTLY this structure:
      {
        "observation": "1 sentence observation of what the student did",
        "insight": "1-2 sentence age-appropriate educational insight tailored for $grade (Age $age)",
        "skills": [
          { "name": "Skill Name", "evidence": "Short evidence text", "confidence": 0.75 }
        ],
        "positive_feedback": "1 encouraging sentence",
        "growth_suggestion": "1 constructive suggestion for improvement",
        "next_prompt": "1 engaging question about what to explore next",
        "assessment_scope": "This action only"
      }
      Do NOT include markdown formatting or extra commentary outside the raw JSON object.
    """.trimIndent()

    val userPrompt = """
      Student Grade: $grade, Age: $age, Interests: ${interests.joinToString(", ")}
      Game: $gameTitle ($challengeDescription)
      Action Type: $actionType
      Object Involved: $objectName
      Description: $actionDescription
      Previous State: $previousState
      Current State: $currentState
      Context: $decisionContext
      Remaining Budget/Resources: $remainingResources
    """.trimIndent()

    return executeNvidiaRequestCustom(systemPrompt, userPrompt).fold(
      onSuccess = { jsonText ->
        try {
          val cleanJson = extractJson(jsonText)
          val parsed = jsonFormatter.decodeFromString<ActionInsightResponse>(cleanJson)
          if (parsed.observation.isNotBlank() && parsed.insight.isNotBlank()) {
            Result.success(parsed)
          } else {
            Result.success(fallback)
          }
        } catch (_: Exception) {
          Result.success(fallback)
        }
      },
      onFailure = { Result.success(fallback) }
    )
  }

  override suspend fun generateGameSummary(
    grade: String,
    age: Int,
    gameTitle: String,
    actionEvents: List<PlayerActionEventEntity>,
    insights: List<AiActionInsightEntity>
  ): Result<String> {
    val defaultSummary = "Completed $gameTitle demonstrating structured decision-making across ${actionEvents.size} gameplay actions."
    if (!isAiAvailable()) {
      return Result.success(defaultSummary)
    }

    val actionSummaryText = actionEvents.takeLast(10).joinToString("\n") { "- ${it.actionType}: ${it.actionDescription}" }
    val prompt = "Summarize the student's performance in '$gameTitle' for a student in $grade (Age $age) in 3 encouraging, insightful sentences based on these actions:\n$actionSummaryText"

    return executeNvidiaRequest(prompt).fold(
      onSuccess = { Result.success(it) },
      onFailure = { Result.success(defaultSummary) }
    )
  }

  override suspend fun generateLlmAssessmentInsight(
    grade: String,
    age: Int,
    stage: String,
    interests: List<String>,
    topSkills: List<String>,
    questionnaireReflection: String,
    hypotheses: List<String>
  ): Result<String> {
    val defaultInsight = "Assessment Evaluation: Demonstrated top skills in ${topSkills.joinToString(", ")}. Reflection highlights thoughtful decision-making aligning with potential pathways in ${hypotheses.joinToString(", ")}."
    if (!isAiAvailable()) {
      return Result.success(defaultInsight)
    }

    val prompt = """
      You are an expert educational career counselor analyzing a student's assessment results.
      Student Grade: $grade (Age $age, Stage: $stage)
      Stated Interests: ${interests.joinToString(", ")}
      Top Demonstrated Skills: ${topSkills.joinToString(", ")}
      Reflection Answers: $questionnaireReflection
      Top Career Hypotheses: ${hypotheses.joinToString(", ")}

      Provide a 3-paragraph encouraging, highly insightful assessment summary explaining:
      1. What their gameplay choices & reflection reveal about their problem-solving style.
      2. Why their demonstrated skills align with the suggested career hypotheses.
      3. Practical recommendations for next steps on their educational journey.
    """.trimIndent()

    return executeNvidiaRequest(prompt).fold(
      onSuccess = { Result.success(it) },
      onFailure = { Result.success(defaultInsight) }
    )
  }

  private fun extractJson(text: String): String {
    val start = text.indexOf('{')
    val end = text.lastIndexOf('}')
    return if (start != -1 && end != -1 && end > start) {
      text.substring(start, end + 1)
    } else {
      text
    }
  }

  private suspend fun executeNvidiaRequestCustom(systemMessage: String, userMessage: String): Result<String> = withContext(Dispatchers.IO) {
    try {
      val apiKey = keystoreManager.getApiKey() ?: return@withContext Result.failure(IllegalStateException("No API key"))

      val requestBody = ChatCompletionRequest(
        model = "nvidia/nemotron-4-340b-instruct",
        messages = listOf(
          ChatMessage(role = "system", content = systemMessage),
          ChatMessage(role = "user", content = userMessage)
        ),
        temperature = 0.4,
        max_tokens = 400
      )

      val url = URL("https://integrate.api.nvidia.com/v1/chat/completions")
      val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 5000
        readTimeout = 5000
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Authorization", "Bearer $apiKey")
        doOutput = true
      }

      val jsonInput = jsonFormatter.encodeToString(requestBody)
      connection.outputStream.use { os ->
        os.write(jsonInput.toByteArray(Charsets.UTF_8))
      }

      val responseCode = connection.responseCode
      if (responseCode == 200) {
        val responseJson = connection.inputStream.bufferedReader().use { it.readText() }
        val responseObj = jsonFormatter.decodeFromString<ChatCompletionResponse>(responseJson)
        val content = responseObj.choices.firstOrNull()?.message?.content
        if (!content.isNullOrBlank()) {
          Result.success(content.trim())
        } else {
          Result.failure(IllegalStateException("Empty choices response"))
        }
      } else {
        Result.failure(IllegalStateException("HTTPS Error code $responseCode"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  private fun isAiAvailable(): Boolean {
    return keystoreManager.isAiEnabled() && !keystoreManager.getApiKey().isNullOrBlank()
  }

  private suspend fun executeNvidiaRequest(promptText: String): Result<String> = withContext(Dispatchers.IO) {
    try {
      val apiKey = keystoreManager.getApiKey() ?: return@withContext Result.failure(IllegalStateException("No API key"))

      val requestBody = ChatCompletionRequest(
        model = "nvidia/nemotron-4-340b-instruct",
        messages = listOf(
          ChatMessage(role = "system", content = "You are a career counseling assistant. Provide objective, concise 2-sentence responses."),
          ChatMessage(role = "user", content = promptText)
        ),
        temperature = 0.3,
        max_tokens = 200
      )

      val url = URL("https://integrate.api.nvidia.com/v1/chat/completions")
      val connection = (url.openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        connectTimeout = 5000
        readTimeout = 5000
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Authorization", "Bearer $apiKey")
        doOutput = true
      }

      val jsonInput = jsonFormatter.encodeToString(requestBody)
      connection.outputStream.use { os ->
        os.write(jsonInput.toByteArray(Charsets.UTF_8))
      }

      val responseCode = connection.responseCode
      if (responseCode == 200) {
        val responseJson = connection.inputStream.bufferedReader().use { it.readText() }
        val responseObj = jsonFormatter.decodeFromString<ChatCompletionResponse>(responseJson)
        val content = responseObj.choices.firstOrNull()?.message?.content
        if (!content.isNullOrBlank()) {
          Result.success(content.trim())
        } else {
          Result.failure(IllegalStateException("Empty choices response"))
        }
      } else {
        Result.failure(IllegalStateException("HTTPS Error code $responseCode"))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
