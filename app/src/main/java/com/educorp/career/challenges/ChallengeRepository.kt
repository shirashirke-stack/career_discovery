package com.educorp.career.challenges

import android.content.Context
import org.json.JSONObject

class ChallengeRepository(
  private val context: Context,
  private val dao: ChallengeDao
) {

  fun loadConfig(assetFileName: String): ChallengeConfig {
    val jsonString = context.assets.open(assetFileName).bufferedReader().use { it.readText() }
    val root = JSONObject(jsonString)

    val midEvents = mutableListOf<MidTaskEventConfig>()
    if (root.has("midTaskEvents")) {
      val arr = root.getJSONArray("midTaskEvents")
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        midEvents.add(
          MidTaskEventConfig(
            triggerTimeSeconds = o.getInt("triggerTimeSeconds"),
            id = o.getString("id"),
            title = o.getString("title"),
            message = o.getString("message")
          )
        )
      }
    }

    val elements = mutableListOf<SceneElementConfig>()
    if (root.has("elements")) {
      val arr = root.getJSONArray("elements")
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        elements.add(
          SceneElementConfig(
            id = o.getString("id"),
            name = o.getString("name"),
            icon = o.getString("icon"),
            category = o.getString("category")
          )
        )
      }
    }

    val categories = mutableListOf<BudgetCategoryConfig>()
    if (root.has("categories")) {
      val arr = root.getJSONArray("categories")
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        categories.add(
          BudgetCategoryConfig(
            id = o.getString("id"),
            name = o.getString("name"),
            minAllocation = o.getInt("minAllocation"),
            initialCostPerUnit = o.getInt("initialCostPerUnit")
          )
        )
      }
    }

    return ChallengeConfig(
      id = root.getString("id"),
      version = root.getString("version"),
      title = root.getString("title"),
      description = root.getString("description"),
      durationSeconds = root.getInt("durationSeconds"),
      type = ChallengeType.valueOf(root.getString("type")),
      elements = elements,
      totalBudget = root.optInt("totalBudget", 0),
      categories = categories,
      midTaskEvents = midEvents
    )
  }

  suspend fun getChallengeState(challengeId: String): ChallengeStateEntity? {
    return dao.getChallengeState(challengeId)
  }

  suspend fun saveChallengeState(state: ChallengeStateEntity) {
    dao.saveChallengeState(state)
  }

  suspend fun deleteChallengeState(challengeId: String) {
    dao.deleteChallengeState(challengeId)
  }

  suspend fun logAction(action: ChallengeActionLogEntity) {
    dao.logAction(action)
  }

  suspend fun getActionLogs(challengeId: String): List<ChallengeActionLogEntity> {
    return dao.getActionLogs(challengeId)
  }
}
