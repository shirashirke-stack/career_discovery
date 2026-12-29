package com.educorp.career.telemetry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.educorp.career.ui.components.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

data class QuestionnaireUiState(
  val strategyDescription: String = "",
  val favoriteChallenge: String = "Park design",
  val futurePreference: String = "Yes",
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
          favoriteChallenge = existing.adaptReasoning.ifBlank { "Park design" },
          futurePreference = if (existing.satisfactionRating >= 4) "Yes" else if (existing.satisfactionRating >= 2) "Maybe" else "Not really",
          isSaved = true
        )
      }
    }
  }

  fun updateStrategy(text: String) {
    _uiState.value = _uiState.value.copy(strategyDescription = text)
  }

  fun updateFavoriteChallenge(choice: String) {
    _uiState.value = _uiState.value.copy(favoriteChallenge = choice)
  }

  fun updateFuturePreference(pref: String) {
    _uiState.value = _uiState.value.copy(futurePreference = pref)
  }

  fun saveResponse(sessionId: String, challengeId: String, challengeRunId: String, onSaved: () -> Unit) {
    viewModelScope.launch {
      val s = _uiState.value
      val rating = when (s.futurePreference) {
        "Yes" -> 5
        "Maybe" -> 3
        else -> 1
      }
      val response = QuestionnaireResponseEntity(
        id = "${sessionId}_${challengeId}",
        sessionId = sessionId,
        challengeId = challengeId,
        challengeRunId = challengeRunId,
        timestamp = System.currentTimeMillis(),
        strategyDescription = s.strategyDescription.trim(),
        adaptReasoning = s.favoriteChallenge,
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

  val favoriteOptions = listOf("Park design", "Budget planning", "Emergency dispatch")
  val preferenceOptions = listOf("Not really", "Maybe", "Yes")

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Reflection") },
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
          stepNumber = 4,
          title = "Think it over"
        )

        InfoCard {
          Text("What did you protect first, and why?", style = DesignTokens.typeBodyBold)
          OutlinedTextField(
            value = uiState.strategyDescription,
            onValueChange = { viewModel.updateStrategy(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Describe your primary choices...") },
            minLines = 3
          )
        }

        InfoCard {
          Text("Which challenge did you enjoy most?", style = DesignTokens.typeBodyBold)
          favoriteOptions.forEach { option ->
            val isSelected = uiState.favoriteChallenge == option
            FilterChip(
              selected = isSelected,
              onClick = { viewModel.updateFavoriteChallenge(option) },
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

        InfoCard {
          Text("More tasks like this?", style = DesignTokens.typeBodyBold)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            preferenceOptions.forEach { pref ->
              val isSelected = uiState.futurePreference == pref
              FilterChip(
                selected = isSelected,
                onClick = { viewModel.updateFuturePreference(pref) },
                label = {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                  ) {
                    Text(pref, style = DesignTokens.typeCaptionBold)
                    if (isSelected) {
                      Icon(Icons.Default.Check, contentDescription = "Selected", modifier = Modifier.size(14.dp))
                    }
                  }
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.weight(1f).heightIn(min = DesignTokens.minTouchTarget)
              )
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
        enabled = uiState.strategyDescription.isNotBlank()
      ) {
        Text("See my insights", style = DesignTokens.typeBodyBold)
      }
    }
  }
}
