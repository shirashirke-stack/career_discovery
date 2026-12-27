package com.educorp.career.catalogue

import kotlinx.coroutines.flow.Flow

class CatalogueRepository(
  private val dao: CatalogueDao,
  private val initializer: CatalogueInitializer
) {
  suspend fun initDatabase() {
    initializer.seedIfNeeded()
  }

  fun searchJobs(query: String, category: String): Flow<List<JobPostingEntity>> {
    return dao.searchJobs(query.trim(), category)
  }

  suspend fun getJobById(id: String): JobPostingEntity? {
    return dao.getJobById(id)
  }

  fun getJobCategories(): Flow<List<String>> {
    return dao.getJobCategories()
  }

  fun searchCourses(query: String, category: String): Flow<List<CourseProgrammeEntity>> {
    return dao.searchCourses(query.trim(), category)
  }

  suspend fun getCourseById(id: String): CourseProgrammeEntity? {
    return dao.getCourseById(id)
  }

  fun getCourseCategories(): Flow<List<String>> {
    return dao.getCourseCategories()
  }
}
