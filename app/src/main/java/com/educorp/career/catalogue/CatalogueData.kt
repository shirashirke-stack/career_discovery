package com.educorp.career.catalogue

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

@Entity
data class JobPostingEntity(
  @PrimaryKey val id: String,
  val title: String,
  val company: String,
  val location: String,
  val category: String,
  val sourcePlatform: String,
  val retrievalStatus: String,
  val salary: String,
  val experienceRequired: String,
  val seniority: String,
  val qualification: String,
  val branchOfStudy: String,
  val domain: String,
  val keySkills: String,
  val employmentType: String,
  val workMode: String,
  val jobDescription: String,
  val fitReason: String
)

@Entity
data class CourseProgrammeEntity(
  @PrimaryKey val id: String,
  val category: String,
  val university: String,
  val programme: String,
  val duration: String,
  val totalCredits: String,
  val moduleCount: String,
  val totalListedCredits: String
)

@Dao
interface CatalogueDao {
  @Query("SELECT COUNT(*) FROM JobPostingEntity")
  suspend fun getJobCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertJobs(jobs: List<JobPostingEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCourses(courses: List<CourseProgrammeEntity>)

  @Query("SELECT * FROM JobPostingEntity WHERE (:query = '' OR title LIKE '%' || :query || '%' OR company LIKE '%' || :query || '%' OR keySkills LIKE '%' || :query || '%') AND (:category = '' OR category = :category)")
  fun searchJobs(query: String, category: String): Flow<List<JobPostingEntity>>

  @Query("SELECT * FROM JobPostingEntity WHERE id = :id")
  suspend fun getJobById(id: String): JobPostingEntity?

  @Query("SELECT DISTINCT category FROM JobPostingEntity WHERE category != '' ORDER BY category ASC")
  fun getJobCategories(): Flow<List<String>>

  @Query("SELECT * FROM CourseProgrammeEntity WHERE (:query = '' OR programme LIKE '%' || :query || '%' OR university LIKE '%' || :query || '%') AND (:category = '' OR category = :category)")
  fun searchCourses(query: String, category: String): Flow<List<CourseProgrammeEntity>>

  @Query("SELECT * FROM CourseProgrammeEntity WHERE id = :id")
  suspend fun getCourseById(id: String): CourseProgrammeEntity?

  @Query("SELECT DISTINCT category FROM CourseProgrammeEntity WHERE category != '' ORDER BY category ASC")
  fun getCourseCategories(): Flow<List<String>>
}

class CatalogueInitializer(private val context: Context, private val dao: CatalogueDao) {
  suspend fun seedIfNeeded() {
    if (dao.getJobCount() > 0) return
    val jsonString = context.assets.open("catalogue_data.json").bufferedReader().use { it.readText() }
    val root = JSONObject(jsonString)

    val jobsArray = root.getJSONArray("jobs")
    val jobsList = mutableListOf<JobPostingEntity>()
    for (i in 0 until jobsArray.length()) {
      val obj = jobsArray.getJSONObject(i)
      jobsList.add(
        JobPostingEntity(
          id = obj.optString("id"),
          title = obj.optString("title"),
          company = obj.optString("company"),
          location = obj.optString("location"),
          category = obj.optString("category"),
          sourcePlatform = obj.optString("sourcePlatform"),
          retrievalStatus = obj.optString("retrievalStatus"),
          salary = obj.optString("salary"),
          experienceRequired = obj.optString("experienceRequired"),
          seniority = obj.optString("seniority"),
          qualification = obj.optString("qualification"),
          branchOfStudy = obj.optString("branchOfStudy"),
          domain = obj.optString("domain"),
          keySkills = obj.optString("keySkills"),
          employmentType = obj.optString("employmentType"),
          workMode = obj.optString("workMode"),
          jobDescription = obj.optString("jobDescription"),
          fitReason = obj.optString("fitReason")
        )
      )
    }

    val coursesArray = root.getJSONArray("courses")
    val coursesList = mutableListOf<CourseProgrammeEntity>()
    for (i in 0 until coursesArray.length()) {
      val obj = coursesArray.getJSONObject(i)
      coursesList.add(
        CourseProgrammeEntity(
          id = obj.optString("id"),
          category = obj.optString("category"),
          university = obj.optString("university"),
          programme = obj.optString("programme"),
          duration = obj.optString("duration"),
          totalCredits = obj.optString("totalCredits"),
          moduleCount = obj.optString("moduleCount"),
          totalListedCredits = obj.optString("totalListedCredits")
        )
      )
    }

    dao.insertJobs(jobsList)
    dao.insertCourses(coursesList)
  }
}
