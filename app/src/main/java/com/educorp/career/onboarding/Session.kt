package com.educorp.career.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.educorp.career.catalogue.CatalogueRepository
import com.educorp.career.core.*
import java.util.UUID
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SessionRepository(
  private val db: AppDb,
  private val catalogueRepository: CatalogueRepository? = null
) {
  private val sessionDao = db.sessionDao()
  private val profileDao = db.userProfileDao()
  private val consentDao = db.consentDao()
  private val telemetryDao = db.telemetryDao()
  val session = sessionDao.observe()
  val profile = profileDao.observe()

  val dbCourses: Flow<List<String>> = db.catalogueDao().searchCourses("", "")
    .map { list -> list.map { it.programme }.distinct() }
    .catch { emit(emptyList()) }

  val dbJobs: Flow<List<String>> = db.catalogueDao().searchJobs("", "")
    .map { list -> list.map { it.title }.distinct() }
    .catch { emit(emptyList()) }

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
    db.aiInsightDao().deleteActionEvents("")
    db.aiInsightDao().deleteInsights("")
    db.aiInsightDao().deleteGameAssessments("")
    db.aiInsightDao().deleteInterests("")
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

  val userProfile: StateFlow<UserProfileEntity?> = repo.profile
    .stateIn(viewModelScope, SharingStarted.Eagerly, null)

  private val defaultCourses = listOf(
    "B.Sc Computer Science", "B.Tech Software Engineering", "B.Sc Data Science & AI",
    "B.Sc Artificial Intelligence", "B.Sc Information Technology", "Bachelor of Business Administration (BBA)",
    "B.Sc Mechanical Engineering", "B.Sc Electrical & Electronics Engineering", "B.Sc Civil & Urban Engineering",
    "Bachelor of Architecture (B.Arch)", "B.Sc Biomedical Engineering", "B.Sc Financial Economics",
    "B.Sc Cyber Security", "B.Sc Environmental Science", "Bachelor of Design (B.Des)", "Bachelor of Fine Arts (BFA)",
    "B.Sc Media & Journalism", "Bachelor of Laws (LL.B)", "MBBS / Medical Sciences", "B.Sc Psychology"
  )

  private val defaultJobs = listOf(
    "Software Engineer", "Data Scientist", "AI / Machine Learning Engineer", "UI/UX Designer",
    "Product Manager", "Business Analyst", "Marketing Specialist", "Financial Analyst",
    "Operations Manager", "Civil / Urban Planning Engineer", "Mechanical Engineer", "Electrical Engineer",
    "Biomedical Researcher", "ESG & Sustainability Consultant", "Cybersecurity Analyst",
    "Architect / Landscape Designer", "Content Strategist / Journalist", "Corporate Counsel / Legal Advisor",
    "Healthcare Administrator", "Graphic Designer / Creative Lead"
  )

  val courseOptions: StateFlow<List<String>> = repo.dbCourses
    .map { list -> (defaultCourses + list).distinct() }
    .stateIn(viewModelScope, SharingStarted.Eagerly, defaultCourses)

  val jobOptions: StateFlow<List<String>> = repo.dbJobs
    .map { list -> (defaultJobs + list).distinct() }
    .stateIn(viewModelScope, SharingStarted.Eagerly, defaultJobs)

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
