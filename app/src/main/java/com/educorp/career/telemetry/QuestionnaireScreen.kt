package com.educorp.career.telemetry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

data class QuestionnaireUiState(
  val strategyDescription: String = "",
  val adaptReasoning: String = "",
  val satisfactionRating: Int = 3,
  val isSaved: Boolean = false
)

class QuestionnaireViewModel(
  private val repository: TelemetryRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow(QuestionnaireUiState())
  val uiState: StateFlow<QuestionnaireUiState> = _uiState

  fun loadExistingResponse(sessionId: String, challengeId: String) {
    viewModelScope.launch {
      val existing = repository.getQuestionnaireResponse(sessionId, challengeId)
      if (existing != null) {
        _uiState.value = QuestionnaireUiState(
          strategyDescription = existing.strategyDescription,
          adaptReasoning = existing.adaptReasoning,
          satisfactionRating = existing.satisfactionRating,
          isSaved = true
        )
      }
    }
  }

  fun updateStrategy(text: String) {
    _uiState.value = _uiState.value.copy(strategyDescription = text)
  }

  fun updateAdaptReasoning(text: String) {
    _uiState.value = _uiState.value.copy(adaptReasoning = text)
  }

  fun updateRating(rating: Int) {
    _uiState.value = _uiState.value.copy(satisfactionRating = rating)
  }

  fun saveResponse(sessionId: String, challengeId: String, challengeRunId: String, onSaved: () -> Unit) {
    viewModelScope.launch {
      val s = _uiState.value
      val response = QuestionnaireResponseEntity(
        id = "${sessionId}_${challengeId}",
        sessionId = sessionId,
        challengeId = challengeId,
        challengeRunId = challengeRunId,
        timestamp = System.currentTimeMillis(),
        strategyDescription = s.strategyDescription.trim(),
        adaptReasoning = s.adaptReasoning.trim(),
        satisfactionRating = s.satisfactionRating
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
        title = { Text("Post-Activity Reflection") },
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
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Text(
        "Reflect on your strategy and decisions:",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
      )

      OutlinedTextField(
        value = uiState.strategyDescription,
        onValueChange = { viewModel.updateStrategy(it) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("What was your primary strategy during this activity?") },
        placeholder = { Text("e.g. Prioritized development and design first...") },
        minLines = 3
      )

      OutlinedTextField(
        value = uiState.adaptReasoning,
        onValueChange = { viewModel.updateAdaptReasoning(it) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("How did you adapt when mid-task changes occurred?") },
        placeholder = { Text("e.g. Reallocated resources from reserves...") },
        minLines = 3
      )

      Text("How satisfied are you with your final decision?", style = MaterialTheme.typography.titleSmall)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        for (star in 1..5) {
          IconButton(onClick = { viewModel.updateRating(star) }) {
            Icon(
              imageVector = Icons.Default.Star,
              contentDescription = "$star Stars",
              tint = if (star <= uiState.satisfactionRating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            )
          }
        }
      }

      Button(
        onClick = {
          viewModel.saveResponse(sessionId, challengeId, challengeRunId, onNavigateBack)
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = uiState.strategyDescription.isNotBlank() && uiState.adaptReasoning.isNotBlank()
      ) {
        Text(if (uiState.isSaved) "Update Reflection" else "Save Reflection")
      }
    }
  }
}
