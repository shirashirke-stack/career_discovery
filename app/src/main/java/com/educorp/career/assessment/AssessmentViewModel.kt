package com.educorp.career.assessment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.educorp.career.ai.AiActionInsightEntity
import com.educorp.career.ai.CumulativeAssessmentReport
import com.educorp.career.ai.GameAssessmentEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface AssessmentUiState {
  data object Loading : AssessmentUiState
  data class Success(
    val result: AssessmentResult,
    val gameAssessments: List<GameAssessmentEntity> = emptyList(),
    val cumulativeReport: CumulativeAssessmentReport? = null
  ) : AssessmentUiState
  data class Error(val message: String) : AssessmentUiState
}

class AssessmentViewModel(
  private val repository: AssessmentRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow<AssessmentUiState>(AssessmentUiState.Loading)
  val uiState: StateFlow<AssessmentUiState> = _uiState

  private val _selectedGameAssessment = MutableStateFlow<Pair<GameAssessmentEntity, List<AiActionInsightEntity>>?>(null)
  val selectedGameAssessment: StateFlow<Pair<GameAssessmentEntity, List<AiActionInsightEntity>>?> = _selectedGameAssessment

  fun loadAssessment(sessionId: String) {
    viewModelScope.launch {
      _uiState.value = AssessmentUiState.Loading
      try {
        val result = repository.generateAssessment(sessionId)
        val gameAssessments = repository.getGameAssessments(sessionId)
        val cumulative = repository.getCumulativeAssessmentReport(sessionId)
        _uiState.value = AssessmentUiState.Success(
          result = result,
          gameAssessments = gameAssessments,
          cumulativeReport = cumulative
        )
      } catch (e: Exception) {
        _uiState.value = AssessmentUiState.Error("Failed to calculate assessment: ${e.message}")
      }
    }
  }

  fun selectGameAssessment(sessionId: String, gameAssessment: GameAssessmentEntity) {
    viewModelScope.launch {
      val insights = repository.getActionInsightsForGame(sessionId, gameAssessment.gameId)
      _selectedGameAssessment.value = Pair(gameAssessment, insights)
    }
  }

  fun clearSelectedGameAssessment() {
    _selectedGameAssessment.value = null
  }
}
