package com.educorp.career

import com.educorp.career.catalogue.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogueRepositoryTest {

  class FakeCatalogueDao : CatalogueDao {
    private val jobs = mutableListOf<JobPostingEntity>()
    private val courses = mutableListOf<CourseProgrammeEntity>()

    override suspend fun getJobCount(): Int = jobs.size

    override suspend fun insertJobs(jobs: List<JobPostingEntity>) {
      this.jobs.addAll(jobs)
    }

    override suspend fun insertCourses(courses: List<CourseProgrammeEntity>) {
      this.courses.addAll(courses)
    }

    override fun searchJobs(query: String, category: String): kotlinx.coroutines.flow.Flow<List<JobPostingEntity>> {
      val filtered = jobs.filter {
        (query.isEmpty() || it.title.contains(query, ignoreCase = true) || it.company.contains(query, ignoreCase = true)) &&
            (category.isEmpty() || it.category == category)
      }
      return kotlinx.coroutines.flow.flowOf(filtered)
    }

    override suspend fun getJobById(id: String): JobPostingEntity? = jobs.find { it.id == id }

    override fun getJobCategories(): kotlinx.coroutines.flow.Flow<List<String>> {
      return kotlinx.coroutines.flow.flowOf(jobs.map { it.category }.distinct().filter { it.isNotEmpty() }.sorted())
    }

    override fun searchCourses(query: String, category: String): kotlinx.coroutines.flow.Flow<List<CourseProgrammeEntity>> {
      val filtered = courses.filter {
        (query.isEmpty() || it.programme.contains(query, ignoreCase = true) || it.university.contains(query, ignoreCase = true)) &&
            (category.isEmpty() || it.category == category)
      }
      return kotlinx.coroutines.flow.flowOf(filtered)
    }

    override suspend fun getCourseById(id: String): CourseProgrammeEntity? = courses.find { it.id == id }

    override fun getCourseCategories(): kotlinx.coroutines.flow.Flow<List<String>> {
      return kotlinx.coroutines.flow.flowOf(courses.map { it.category }.distinct().filter { it.isNotEmpty() }.sorted())
    }
  }

  @Test
  fun testSearchJobsAndFilter() = runBlocking {
    val dao = FakeCatalogueDao()
    dao.insertJobs(
      listOf(
        JobPostingEntity("1", "Data Scientist", "SAP", "Dubai", "IT / AI", "LinkedIn", "Retrieved", "", "3 yrs", "Senior", "BSc", "CS", "AI", "Python", "Full-time", "On-site", "Desc", "Fit"),
        JobPostingEntity("2", "Teacher", "School A", "Abu Dhabi", "Education", "LinkedIn", "Retrieved", "", "2 yrs", "Mid", "BEd", "Teaching", "Edu", "Teaching", "Full-time", "On-site", "Desc", "Fit")
      )
    )

    val results = dao.searchJobs("Data", "").first()
    assertEquals(1, results.size)
    assertEquals("Data Scientist", results[0].title)

    val categories = dao.getJobCategories().first()
    assertEquals(2, categories.size)
    assertEquals(listOf("Education", "IT / AI"), categories)
  }

  @Test
  fun testSearchCourses() = runBlocking {
    val dao = FakeCatalogueDao()
    dao.insertCourses(
      listOf(
        CourseProgrammeEntity("CRS_001", "Education", "UAEU", "Bachelor of Education", "4 Years", "120", "37", "117"),
        CourseProgrammeEntity("CRS_002", "IT / AI", "ZU", "BSc Computer Science", "4 Years", "120", "40", "120")
      )
    )

    val results = dao.searchCourses("Education", "").first()
    assertEquals(1, results.size)
    assertEquals("Bachelor of Education", results[0].programme)
  }
}
