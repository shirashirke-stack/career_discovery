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
