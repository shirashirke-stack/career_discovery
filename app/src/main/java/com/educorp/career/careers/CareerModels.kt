package com.educorp.career.careers

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "careers")
data class CareerEntity(
  @PrimaryKey val id: String,
  val title: String,
  val description: String,
  val domain: String,
  val specialization: String,
  val requiredSkillsJson: String, // CSV or JSON array of Skill ID strings
  val preferredSkillsJson: String,
  val minEducationStage: String,
  val qualificationPathway: String,
  val typicalResponsibilities: String,
  val careerProgression: String
)

data class CareerModel(
  val id: String,
  val title: String,
  val description: String,
  val domain: String,
  val specialization: String,
  val requiredSkills: List<String>,
  val preferredSkills: List<String>,
  val minEducationStage: String,
  val qualificationPathway: String,
  val typicalResponsibilities: String,
  val careerProgression: String
)

fun CareerEntity.toModel(): CareerModel {
  val req = requiredSkillsJson.split(",").map { it.trim() }.filter { it.isNotBlank() }
  val pref = preferredSkillsJson.split(",").map { it.trim() }.filter { it.isNotBlank() }
  return CareerModel(
    id = id,
    title = title,
    description = description,
    domain = domain,
    specialization = specialization,
    requiredSkills = req,
    preferredSkills = pref,
    minEducationStage = minEducationStage,
    qualificationPathway = qualificationPathway,
    typicalResponsibilities = typicalResponsibilities,
    careerProgression = careerProgression
  )
}

@Dao
interface CareerDao {
  @Query("SELECT COUNT(*) FROM careers")
  suspend fun getCareerCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCareers(careers: List<CareerEntity>)

  @Query("SELECT * FROM careers")
  suspend fun getAllCareers(): List<CareerEntity>

  @Query("SELECT * FROM careers WHERE id = :id")
  suspend fun getCareerById(id: String): CareerEntity?

  @Query("SELECT * FROM careers WHERE domain = :domain")
  suspend fun getCareersByDomain(domain: String): List<CareerEntity>
}

class CareerInitializer(private val context: Context, private val dao: CareerDao) {
  suspend fun seedIfNeeded() {
    if (dao.getCareerCount() > 0) return
    val jsonString = context.assets.open("careers.json").bufferedReader().use { it.readText() }
    val array = JSONArray(jsonString)
    val list = mutableListOf<CareerEntity>()

    for (i in 0 until array.length()) {
      val obj = array.getJSONObject(i)
      val reqArr = obj.getJSONArray("requiredSkills")
      val reqList = mutableListOf<String>()
      for (r in 0 until reqArr.length()) reqList.add(reqArr.getString(r))

      val prefArr = obj.getJSONArray("preferredSkills")
      val prefList = mutableListOf<String>()
      for (p in 0 until prefArr.length()) prefList.add(prefArr.getString(p))

      list.add(
        CareerEntity(
          id = obj.getString("id"),
          title = obj.getString("title"),
          description = obj.getString("description"),
          domain = obj.getString("domain"),
          specialization = obj.getString("specialization"),
          requiredSkillsJson = reqList.joinToString(","),
          preferredSkillsJson = prefList.joinToString(","),
          minEducationStage = obj.getString("minEducationStage"),
          qualificationPathway = obj.getString("qualificationPathway"),
          typicalResponsibilities = obj.getString("typicalResponsibilities"),
          careerProgression = obj.getString("careerProgression")
        )
      )
    }

    dao.insertCareers(list)
  }
}
