package com.educorp.career.challenges

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class ChallengeType {
  SCENE, BUDGET, CONFIGURABLE
}

data class MidTaskEventConfig(
  val triggerTimeSeconds: Int,
  val id: String,
  val title: String,
  val message: String
)

data class SceneElementConfig(
  val id: String,
  val name: String,
  val icon: String,
  val category: String
)

data class BudgetCategoryConfig(
  val id: String,
  val name: String,
  val minAllocation: Int,
  val initialCostPerUnit: Int
)

data class ChallengeConfig(
  val id: String,
  val version: String,
  val title: String,
  val description: String,
  val durationSeconds: Int,
  val type: ChallengeType,
  val elements: List<SceneElementConfig> = emptyList(),
  val totalBudget: Int = 0,
  val categories: List<BudgetCategoryConfig> = emptyList(),
  val midTaskEvents: List<MidTaskEventConfig> = emptyList()
)

// Persistence
@Entity
data class ChallengeStateEntity(
  @PrimaryKey val challengeId: String,
  val sessionId: String,
  val status: String, // NOT_STARTED, RUNNING, PAUSED, COMPLETED, TIMEOUT
  val elapsedSeconds: Int,
  val remainingSeconds: Int,
  val triggeredEventIds: String, // CSV of triggered event IDs
  val stateJson: String, // Serialized scene positions or budget allocations
  val updatedAt: Long
)

@Entity
data class ChallengeActionLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val challengeId: String,
  val sessionId: String,
  val timestamp: Long,
  val elapsedSeconds: Int,
  val actionType: String, // ELEMENT_SELECTED, ELEMENT_PLACED, UNDO, ALLOCATION_CHANGED, EVENT_ACKNOWLEDGED, SUBMIT
  val payloadJson: String
)

@Dao
interface ChallengeDao {
  @Query("SELECT * FROM ChallengeStateEntity WHERE challengeId = :challengeId")
  suspend fun getChallengeState(challengeId: String): ChallengeStateEntity?

  @Query("SELECT * FROM ChallengeStateEntity WHERE challengeId = :challengeId")
  fun observeChallengeState(challengeId: String): Flow<ChallengeStateEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveChallengeState(state: ChallengeStateEntity)

  @Insert
  suspend fun logAction(action: ChallengeActionLogEntity)

  @Query("SELECT * FROM ChallengeActionLogEntity WHERE challengeId = :challengeId ORDER BY timestamp ASC")
  suspend fun getActionLogs(challengeId: String): List<ChallengeActionLogEntity>

  @Query("DELETE FROM ChallengeStateEntity WHERE challengeId = :challengeId")
  suspend fun deleteChallengeState(challengeId: String)
}
