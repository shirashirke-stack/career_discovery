package com.educorp.career.core

import androidx.room.*
import com.educorp.career.ai.AiActionInsightEntity
import com.educorp.career.ai.AiInsightDao
import com.educorp.career.ai.GameAssessmentEntity
import com.educorp.career.ai.PlayerActionEventEntity
import com.educorp.career.ai.StudentInterestEntity
import com.educorp.career.careers.CareerDao
import com.educorp.career.careers.CareerEntity
import com.educorp.career.catalogue.CatalogueDao
import com.educorp.career.catalogue.CourseProgrammeEntity
import com.educorp.career.catalogue.JobPostingEntity
import com.educorp.career.challenges.ChallengeActionLogEntity
import com.educorp.career.challenges.ChallengeDao
import com.educorp.career.challenges.ChallengeStateEntity
import com.educorp.career.telemetry.QuestionnaireResponseEntity
import com.educorp.career.telemetry.TelemetryDao
import com.educorp.career.telemetry.TelemetryEventEntity
import kotlinx.coroutines.flow.Flow

const val CONSENT_VERSION = "1.0"

class CoreConverters {
  @TypeConverter fun sessionStateToString(value: SessionState?): String? = value?.name
  @TypeConverter fun stringToSessionState(value: String?): SessionState? =
    value?.let { SessionState.valueOf(it) }

  @TypeConverter fun stageToString(value: Stage?): String? = value?.name
  @TypeConverter fun stringToStage(value: String?): Stage? =
    value?.let { Stage.valueOf(it) }
}

@Entity data class SessionEntity(@PrimaryKey val id: String, val state: SessionState, val resume: SessionState?, val updatedAt: Long)
@Entity(foreignKeys = [ForeignKey(SessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE)])
data class UserProfileEntity(
  @PrimaryKey val sessionId: String,
  val name: String,
  val stage: Stage,
  val detail: String,
  val age: Int = 14,
  val interests: String = "Creativity, Problem Solving"
)
@Entity(foreignKeys = [ForeignKey(SessionEntity::class, ["id"], ["sessionId"], onDelete = ForeignKey.CASCADE)])
data class ConsentEntity(@PrimaryKey val sessionId: String, val version: String, val acceptedAt: Long)

@Dao interface SessionDao {
  @Query("SELECT * FROM SessionEntity LIMIT 1") fun observe(): Flow<SessionEntity?>
  @Insert suspend fun insert(s: SessionEntity)
  @Update suspend fun update(s: SessionEntity)
  @Query("DELETE FROM SessionEntity") suspend fun deleteAll()
}

@Dao interface UserProfileDao {
  @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(profile: UserProfileEntity)
  @Query("SELECT * FROM UserProfileEntity WHERE sessionId = :sessionId")
  suspend fun get(sessionId: String): UserProfileEntity?
  @Query("SELECT * FROM UserProfileEntity LIMIT 1") fun observe(): Flow<UserProfileEntity?>
  @Query("DELETE FROM UserProfileEntity") suspend fun deleteAll()
}

@Dao interface ConsentDao {
  @Insert suspend fun insert(consent: ConsentEntity)
  @Query("SELECT * FROM ConsentEntity WHERE sessionId = :sessionId")
  suspend fun get(sessionId: String): ConsentEntity?
  @Query("DELETE FROM ConsentEntity") suspend fun deleteAll()
}

@Database(
  entities = [
    SessionEntity::class,
    UserProfileEntity::class,
    ConsentEntity::class,
    JobPostingEntity::class,
    CourseProgrammeEntity::class,
    ChallengeStateEntity::class,
    ChallengeActionLogEntity::class,
    TelemetryEventEntity::class,
    QuestionnaireResponseEntity::class,
    CareerEntity::class,
    PlayerActionEventEntity::class,
    AiActionInsightEntity::class,
    GameAssessmentEntity::class,
    StudentInterestEntity::class
  ],
  version = 6,
  exportSchema = false
)
@TypeConverters(CoreConverters::class)
abstract class AppDb : RoomDatabase() {
  abstract fun sessionDao(): SessionDao
  abstract fun userProfileDao(): UserProfileDao
  abstract fun consentDao(): ConsentDao
  abstract fun catalogueDao(): CatalogueDao
  abstract fun challengeDao(): ChallengeDao
  abstract fun telemetryDao(): TelemetryDao
  abstract fun careerDao(): CareerDao
  abstract fun aiInsightDao(): AiInsightDao
}
