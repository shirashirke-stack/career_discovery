package com.educorp.career.catalogue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class CatalogueTab { JOBS, COURSES }

class CatalogueViewModel(private val repository: CatalogueRepository) : ViewModel() {
  val selectedTab = MutableStateFlow(CatalogueTab.JOBS)

  val jobQuery = MutableStateFlow("")
  val selectedJobCategory = MutableStateFlow("")

  val courseQuery = MutableStateFlow("")
  val selectedCourseCategory = MutableStateFlow("")

  val selectedJobDetail = MutableStateFlow<JobPostingEntity?>(null)
  val selectedCourseDetail = MutableStateFlow<CourseProgrammeEntity?>(null)

  init {
    viewModelScope.launch {
      repository.initDatabase()
    }
  }

  val jobCategories: StateFlow<List<String>> = repository.getJobCategories()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val courseCategories: StateFlow<List<String>> = repository.getCourseCategories()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  @OptIn(ExperimentalCoroutinesApi::class)
  val jobsList: StateFlow<List<JobPostingEntity>> = combine(jobQuery, selectedJobCategory) { query, category ->
    query to category
  }.flatMapLatest { (query, category) ->
    repository.searchJobs(query, category)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  @OptIn(ExperimentalCoroutinesApi::class)
  val coursesList: StateFlow<List<CourseProgrammeEntity>> = combine(courseQuery, selectedCourseCategory) { query, category ->
    query to category
  }.flatMapLatest { (query, category) ->
    repository.searchCourses(query, category)
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun selectJob(job: JobPostingEntity?) {
    selectedJobDetail.value = job
  }

  fun selectCourse(course: CourseProgrammeEntity?) {
    selectedCourseDetail.value = course
  }
}
