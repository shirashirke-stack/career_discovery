package com.educorp.career.assessment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface AssessmentUiState {
  data object Loading : AssessmentUiState
  data class Success(val result: AssessmentResult) : AssessmentUiState
  data class Error(val message: String) : AssessmentUiState
}

class AssessmentViewModel(
  private val repository: AssessmentRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow<AssessmentUiState>(AssessmentUiState.Loading)
  val uiState: StateFlow<AssessmentUiState> = _uiState

  fun loadAssessment(sessionId: String) {
    viewModelScope.launch {
      _uiState.value = AssessmentUiState.Loading
      try {
        val result = repository.generateAssessment(sessionId)
        _uiState.value = AssessmentUiState.Success(result)
      } catch (e: Exception) {
        _uiState.value = AssessmentUiState.Error("Failed to calculate assessment: ${e.message}")
      }
    }
  }
}
