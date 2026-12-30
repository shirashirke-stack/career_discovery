package com.educorp.career.telemetry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.educorp.career.ai.AiInsightDao
import com.educorp.career.ai.DynamicQuestion
import com.educorp.career.ai.NemotronAiService
import com.educorp.career.ai.PlayerActionEventEntity
import com.educorp.career.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

data class QuestionnaireUiState(
  val title: String = "Think it over",
  val dynamicQuestions: List<DynamicQuestion> = emptyList(),
  val textAnswer: String = "",
  val selectedOptions: Map<String, String> = emptyMap(),
  val isLoading: Boolean = false,
  val isSaved: Boolean = false
)

class QuestionnaireViewModel(
  private val repository: TelemetryRepository,
  private val aiInsightDao: AiInsightDao? = null,
  private val aiService: NemotronAiService? = null
) : ViewModel() {

  private val _uiState = MutableStateFlow(QuestionnaireUiState())
  val uiState: StateFlow<QuestionnaireUiState> = _uiState

  fun loadExistingResponse(sessionId: String, challengeId: String) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isLoading = true)

      val actions: List<PlayerActionEventEntity> = withContext(Dispatchers.IO) {
        aiInsightDao?.getActionEvents(sessionId, challengeId) ?: emptyList()
      }

      val actionsSummary = if (actions.isNotEmpty()) {
        actions.takeLast(10).joinToString("\n") { "- ${it.actionType}: ${it.actionDescription} (${it.remainingResources})" }
      } else {
        "Completed game challenge activity."
      }

      val gameTitle = when (challengeId) {
        "game_scene_park", "challenge_scene.json" -> "Park Design Challenge"
        "game_budget_plan", "challenge_budget.json" -> "Budget Planning Challenge"
        else -> "Emergency Dispatch Challenge"
      }

      val dynamicResult = aiService?.generateDynamicQuestionnaire(gameTitle, actionsSummary)?.getOrNull()

      val defaultQuestions = listOf(
        DynamicQuestion("q1", "What specific strategy or trade-off guided your decisions during $gameTitle?", "TEXT"),
        DynamicQuestion("q2", "Which element of $gameTitle did you find most engaging?", "CHOICE", listOf("Planning & Strategy", "Resource Balancing", "Creative Execution")),
        DynamicQuestion("q3", "Would you enjoy tackling real-world problems similar to $gameTitle in your career?", "CHOICE", listOf("Yes, absolutely", "Maybe", "Not really"))
      )

      val questions = dynamicResult?.questions?.ifEmpty { defaultQuestions } ?: defaultQuestions
      val existing = repository.getQuestionnaireResponse(sessionId, challengeId)

      val initialSelections = mutableMapOf<String, String>()
      questions.forEach { q ->
        if (q.options.isNotEmpty()) {
          initialSelections[q.questionId] = q.options.first()
        }
      }

      if (existing != null && existing.adaptReasoning.isNotBlank()) {
        initialSelections["q2"] = existing.adaptReasoning
      }

      _uiState.value = QuestionnaireUiState(
        title = dynamicResult?.title ?: "Reflection on $gameTitle",
        dynamicQuestions = questions,
        textAnswer = existing?.strategyDescription ?: "",
        selectedOptions = initialSelections,
        isLoading = false,
        isSaved = existing != null
      )
    }
  }

  fun updateTextAnswer(text: String) {
    _uiState.value = _uiState.value.copy(textAnswer = text)
  }

  fun updateQuestionOption(questionId: String, option: String) {
    val updated = _uiState.value.selectedOptions.toMutableMap().apply {
      put(questionId, option)
    }
    _uiState.value = _uiState.value.copy(selectedOptions = updated)
  }

  fun saveResponse(sessionId: String, challengeId: String, challengeRunId: String, onSaved: () -> Unit) {
    viewModelScope.launch {
      val s = _uiState.value
      val prefChoice = s.selectedOptions["q3"] ?: "Yes"
      val rating = when {
        prefChoice.contains("Yes", ignoreCase = true) || prefChoice.contains("absolutely", ignoreCase = true) -> 5
        prefChoice.contains("Maybe", ignoreCase = true) -> 3
        else -> 1
      }

      val adaptChoice = s.selectedOptions["q2"] ?: s.selectedOptions.values.firstOrNull() ?: "Strategy & Execution"

      val response = QuestionnaireResponseEntity(
        id = "${sessionId}_${challengeId}",
        sessionId = sessionId,
        challengeId = challengeId,
        challengeRunId = challengeRunId,
        timestamp = System.currentTimeMillis(),
        strategyDescription = s.textAnswer.trim(),
        adaptReasoning = adaptChoice,
        satisfactionRating = rating
      )
      repository.saveQuestionnaireResponse(response)
      _uiState.value = s.copy(isSaved = true)
      onSaved()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionnaireScreen(
  sessionId: String,
  challengeId: String,
  challengeRunId: String,
  onNavigateBack: () -> Unit,
  viewModel: QuestionnaireViewModel = koinViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(sessionId, challengeId) {
    viewModel.loadExistingResponse(sessionId, challengeId)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(uiState.title) },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .padding(padding)
        .fillMaxSize()
        .padding(horizontal = 16.dp)
        .padding(top = 24.dp, bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        StepHeader(
          stepNumber = 2,
          title = uiState.title
        )

        if (uiState.isLoading) {
          InfoCard {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.padding(12.dp)
            ) {
              CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
              Text("Generating dynamic reflection questions with AI...", style = DesignTokens.typeBody)
            }
          }
        } else {
          uiState.dynamicQuestions.forEach { q ->
            InfoCard {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text(q.questionText, style = DesignTokens.typeBodyBold)
              }
              Spacer(Modifier.height(4.dp))

              if (q.type == "TEXT" || q.options.isEmpty()) {
                OutlinedTextField(
                  value = uiState.textAnswer,
                  onValueChange = { viewModel.updateTextAnswer(it) },
                  modifier = Modifier.fillMaxWidth(),
                  placeholder = { Text("Describe your thoughts based on your gameplay choices...") },
                  minLines = 3
                )
              } else {
                q.options.forEach { option ->
                  val isSelected = uiState.selectedOptions[q.questionId] == option
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      viewModel.updateQuestionOption(q.questionId, option)
                    },
                    label = {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Text(option, style = DesignTokens.typeBody)
                        if (isSelected) {
                          Icon(Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(16.dp))
                        }
                      }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = DesignTokens.minTouchTarget)
                  )
                }
              }
            }
          }
        }
      }

      Button(
        onClick = {
          viewModel.saveResponse(sessionId, challengeId, challengeRunId, onNavigateBack)
        },
        shape = DesignTokens.cornerButton,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = DesignTokens.minTouchTarget),
        enabled = uiState.textAnswer.isNotBlank() || !uiState.isLoading
      ) {
        Text("See my insights", style = DesignTokens.typeBodyBold)
      }
    }
  }
}
