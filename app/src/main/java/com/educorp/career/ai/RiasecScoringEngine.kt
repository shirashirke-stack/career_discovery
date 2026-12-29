package com.educorp.career.ai

object RiasecScoringEngine {

  fun calculateRiasecProfile(
    events: List<PlayerActionEventEntity>
  ): RiasecProfile {
    var realistic = 30
    var investigative = 30
    var artistic = 30
    var social = 30
    var enterprising = 30
    var conventional = 30

    events.forEach { event ->
      when (event.actionType) {
        "ELEMENT_PLACED" -> {
          realistic += 5
          if (event.selectedObject.lowercase().contains("easel") || event.selectedObject.lowercase().contains("plant")) {
            artistic += 8
          }
          if (event.selectedObject.lowercase().contains("chair") || event.selectedObject.lowercase().contains("water")) {
            social += 6
          }
        }
        "ELEMENT_RESIZED", "ELEMENT_ROTATED" -> {
          artistic += 6
          realistic += 4
        }
        "UNDO_OPERATION" -> {
          investigative += 5
          artistic += 4
        }
        "RESOURCE_ALLOCATION_CHANGE", "TASK_COMPLETION" -> {
          enterprising += 5
          conventional += 5
          if (event.selectedObject.lowercase().contains("reserve")) {
            conventional += 8
          }
          if (event.selectedObject.lowercase().contains("marketing") || event.selectedObject.lowercase().contains("dev")) {
            enterprising += 8
          }
          if (event.selectedObject.lowercase().contains("hospital") || event.selectedObject.lowercase().contains("district")) {
            social += 8
          }

          // Parse leftover budget behavioral indicator
          if (event.remainingResources.contains("AED")) {
            val amountStr = event.remainingResources.replace(Regex("[^0-9-]"), "")
            val remAmount = amountStr.toIntOrNull() ?: 0
            if (remAmount > 2000) {
              conventional += 8 // Conservative / Risk-averse reserve saver
            } else if (remAmount in 0..1000) {
              enterprising += 8 // Maximum capital deployment & investment
            }
          }
        }
        "MID_TASK_EVENT_RESPONSE" -> {
          enterprising += 8
          social += 6
          investigative += 4
        }
        "HESITATION_INTERVAL" -> {
          investigative += 6
        }
      }
    }

    val r = realistic.coerceIn(0, 100)
    val i = investigative.coerceIn(0, 100)
    val a = artistic.coerceIn(0, 100)
    val s = social.coerceIn(0, 100)
    val e = enterprising.coerceIn(0, 100)
    val c = conventional.coerceIn(0, 100)

    val scores = listOf(
      "R" to r, "I" to i, "A" to a, "S" to s, "E" to e, "C" to c
    ).sortedByDescending { it.second }

    val primary = scores.getOrNull(0)?.first ?: "A"
    val secondary = scores.getOrNull(1)?.first ?: "E"

    return RiasecProfile(
      realisticScore = r,
      investigativeScore = i,
      artisticScore = a,
      socialScore = s,
      enterprisingScore = e,
      conventionalScore = c,
      primaryCode = primary,
      secondaryCode = secondary
    )
  }

  fun determineEvidenceStrength(observationCount: Int): String {
    return if (observationCount >= 3) "Seen in several games" else "Early sign"
  }
}
