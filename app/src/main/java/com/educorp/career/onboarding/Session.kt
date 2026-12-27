package com.educorp.career.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.educorp.career.core.*
import java.util.UUID
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SessionRepository(private val db: AppDb) {
  private val sessionDao = db.sessionDao()
  private val profileDao = db.userProfileDao()
  private val consentDao = db.consentDao()
  private val telemetryDao = db.telemetryDao()
  val session = sessionDao.observe()

  suspend fun create(name: String, stage: Stage, detail: String) = db.withTransaction {
    val id = UUID.randomUUID().toString()
    sessionDao.deleteAll()
    profileDao.deleteAll()
    consentDao.deleteAll()
    sessionDao.insert(SessionEntity(id, SessionState.CREATED, null, System.currentTimeMillis()))
    profileDao.insert(UserProfileEntity(id, name.trim(), stage, detail.trim()))
  }
  suspend fun consent(s: SessionEntity) = db.withTransaction {
    consentDao.insert(ConsentEntity(s.id, CONSENT_VERSION, System.currentTimeMillis()))
    move(s, SessionState.CONSENTED)
  }
  suspend fun move(s: SessionEntity, to: SessionState) {
    val n = Transitions.move(Status(s.state, s.resume), to)
    sessionDao.update(s.copy(state = n.state, resume = n.resume, updatedAt = System.currentTimeMillis()))
  }
  suspend fun delete() = db.withTransaction {
    consentDao.deleteAll()
    profileDao.deleteAll()
    sessionDao.deleteAll()
  }
}

sealed interface UiState {
  data object Loading : UiState
  data class Ready(val session: SessionEntity?) : UiState
  data class Error(val message: String) : UiState
}

class SessionViewModel(private val repo: SessionRepository) : ViewModel() {
  val state: StateFlow<UiState> = repo.session
    .map<SessionEntity?, UiState> { UiState.Ready(it) }
    .catch { emit(UiState.Error("Could not load your session. Restart the app.")) }
    .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)
  val error = MutableStateFlow<String?>(null)

  private fun run(block: suspend SessionRepository.() -> Unit) = viewModelScope.launch {
    runCatching { repo.block() }
      .onSuccess { error.value = null }
      .onFailure { error.value = "That did not save. Try again." }
  }
  fun create(n: String, s: Stage, d: String) = run { create(n, s, d) }
  fun consent(s: SessionEntity) = run { consent(s) }
  fun move(s: SessionEntity, to: SessionState) = run { move(s, to) }
  fun delete() = run { delete() }
}
