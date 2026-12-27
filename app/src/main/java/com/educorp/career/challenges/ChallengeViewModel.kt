package com.educorp.career.challenges

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.educorp.career.telemetry.TelemetryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class ChallengeStatus {
  NOT_STARTED, RUNNING, PAUSED, COMPLETED, TIMEOUT
}

data class PlacedElement(
  val elementId: String,
  val gridX: Int,
  val gridY: Int
)

data class BudgetState(
  val allocations: Map<String, Int>,
  val costMultipliers: Map<String, Double>
)

data class ChallengeUiState(
  val config: ChallengeConfig? = null,
  val challengeRunId: String = "",
  val status: ChallengeStatus = ChallengeStatus.NOT_STARTED,
  val remainingSeconds: Int = 0,
  val elapsedSeconds: Int = 0,
  val activeMidTaskEvent: MidTaskEventConfig? = null,
  val triggeredEventIds: Set<String> = emptySet(),
  val editCount: Int = 0,

  // Scene Challenge State
  val selectedElementId: String? = null,
  val placedElements: List<PlacedElement> = emptyList(),
  val undoStack: List<List<PlacedElement>> = emptyList(),

  // Budget / Configurable Challenge State
  val budgetAllocations: Map<String, Int> = emptyMap(),
  val costMultipliers: Map<String, Double> = emptyMap(),
  val minAllocations: Map<String, Int> = emptyMap(),

  val isCompleted: Boolean = false
)

class ChallengeViewModel(
  private val repository: ChallengeRepository,
  private val telemetryRepository: TelemetryRepository
) : ViewModel() {

  private val _uiState = MutableStateFlow(ChallengeUiState())
  val uiState: StateFlow<ChallengeUiState> = _uiState

  private var timerJob: Job? = null
  private var lastTickMonotonicTime: Long = 0
  private var lastInteractionMonotonicTime: Long = 0

  fun loadChallenge(assetFileName: String, sessionId: String) {
    viewModelScope.launch {
      val config = repository.loadConfig(assetFileName)
      val savedState = repository.getChallengeState(config.id)
      val runId = UUID.randomUUID().toString()

      if (savedState != null) {
        val triggered = savedState.triggeredEventIds.split(",").filter { it.isNotBlank() }.toSet()
        val status = try { ChallengeStatus.valueOf(savedState.status) } catch (e: Exception) { ChallengeStatus.NOT_STARTED }

        var placed = emptyList<PlacedElement>()
        var allocs = config.categories.associate { it.id to it.minAllocation }
        var multipliers = config.categories.associate { it.id to 1.0 }
        var mins = config.categories.associate { it.id to it.minAllocation }

        if (config.type == ChallengeType.SCENE && savedState.stateJson.isNotBlank()) {
          placed = parsePlacedElements(savedState.stateJson)
        } else if ((config.type == ChallengeType.BUDGET || config.type == ChallengeType.CONFIGURABLE) && savedState.stateJson.isNotBlank()) {
          val parsedBudget = parseBudgetState(savedState.stateJson, config)
          allocs = parsedBudget.allocations
          multipliers = parsedBudget.costMultipliers
        }

        _uiState.value = ChallengeUiState(
          config = config,
          challengeRunId = runId,
          status = status,
          remainingSeconds = savedState.remainingSeconds,
          elapsedSeconds = savedState.elapsedSeconds,
          triggeredEventIds = triggered,
          placedElements = placed,
          budgetAllocations = allocs,
          costMultipliers = multipliers,
          minAllocations = mins,
          isCompleted = status == ChallengeStatus.COMPLETED || status == ChallengeStatus.TIMEOUT
        )

        if (status == ChallengeStatus.RUNNING) {
          startTimer()
        }
      } else {
        val initialMins = config.categories.associate { it.id to it.minAllocation }
        val initialAllocs = config.categories.associate { it.id to it.minAllocation }
        val initialMults = config.categories.associate { it.id to 1.0 }

        _uiState.value = ChallengeUiState(
          config = config,
          challengeRunId = runId,
          status = ChallengeStatus.NOT_STARTED,
          remainingSeconds = config.durationSeconds,
          elapsedSeconds = 0,
          budgetAllocations = initialAllocs,
          costMultipliers = initialMults,
          minAllocations = initialMins
        )
      }
    }
  }

  fun startChallenge(sessionId: String) {
    val s = _uiState.value
    if (s.config == null || s.status == ChallengeStatus.RUNNING || s.isCompleted) return

    _uiState.value = s.copy(status = ChallengeStatus.RUNNING)
    lastTickMonotonicTime = SystemClock.elapsedRealtime()
    lastInteractionMonotonicTime = SystemClock.elapsedRealtime()

    recordTelemetry(sessionId, "START", JSONObject().toString())
    persistState(sessionId)
    startTimer()
  }

  fun pauseChallenge(sessionId: String) {
    val s = _uiState.value
    if (s.status != ChallengeStatus.RUNNING) return

    stopTimer()
    _uiState.value = s.copy(status = ChallengeStatus.PAUSED)
    recordTelemetry(sessionId, "CHALLENGE_ABANDONMENT", JSONObject().apply { put("reason", "PAUSED") }.toString())
    persistState(sessionId)
  }

  fun resumeChallenge(sessionId: String) {
    startChallenge(sessionId)
  }

  fun submitChallenge(sessionId: String) {
    val s = _uiState.value
    if (s.isCompleted) return

    stopTimer()
    _uiState.value = s.copy(
      status = ChallengeStatus.COMPLETED,
      isCompleted = true
    )
    recordTelemetry(sessionId, "TASK_COMPLETION", serializeStateJson())
    persistState(sessionId)
  }

  fun acknowledgeMidTaskEvent(sessionId: String) {
    val event = _uiState.value.activeMidTaskEvent ?: return
    val triggered = _uiState.value.triggeredEventIds + event.id

    var currentMins = _uiState.value.minAllocations.toMutableMap()
    var currentMults = _uiState.value.costMultipliers.toMutableMap()

    if (event.id == "event_increased_costs") {
      currentMults["cat_ops"] = 1.2
      currentMults["cat_dev"] = 1.2
    } else if (event.id == "event_heatwave") {
      currentMins["sec_central"] = 20
    }

    _uiState.value = _uiState.value.copy(
      activeMidTaskEvent = null,
      triggeredEventIds = triggered,
      minAllocations = currentMins,
      costMultipliers = currentMults
    )

    recordTelemetry(sessionId, "MID_TASK_EVENT_RESPONSE", JSONObject().apply { put("eventId", event.id) }.toString())
    persistState(sessionId)
  }

  // --- Scene Challenge Actions ---
  fun selectSceneElement(elementId: String?, sessionId: String) {
    checkInteractionHesitation(sessionId)
    _uiState.value = _uiState.value.copy(selectedElementId = elementId)
    recordTelemetry(sessionId, "SELECTION_ORDER", JSONObject().apply { put("selectedElementId", elementId) }.toString())
  }

  fun placeSceneElement(gridX: Int, gridY: Int, sessionId: String) {
    checkInteractionHesitation(sessionId)
    val s = _uiState.value
    val elementId = s.selectedElementId ?: return

    val newUndoStack = s.undoStack + listOf(s.placedElements)
    val filtered = s.placedElements.filterNot { it.gridX == gridX && it.gridY == gridY }
    val newPlaced = filtered + PlacedElement(elementId, gridX, gridY)
    val newEditCount = s.editCount + 1

    _uiState.value = s.copy(
      placedElements = newPlaced,
      undoStack = newUndoStack,
      selectedElementId = null,
      editCount = newEditCount
    )

    recordTelemetry(sessionId, "ELEMENT_PLACED", JSONObject().apply {
      put("elementId", elementId)
      put("gridX", gridX)
      put("gridY", gridY)
      put("editCount", newEditCount)
    }.toString())

    recordTelemetry(sessionId, "EDIT_COUNT", JSONObject().apply { put("editCount", newEditCount) }.toString())
    persistState(sessionId)
  }

  fun undoSceneAction(sessionId: String) {
    checkInteractionHesitation(sessionId)
    val s = _uiState.value
    if (s.undoStack.isEmpty()) return

    val previousPlaced = s.undoStack.last()
    val newUndoStack = s.undoStack.dropLast(1)

    _uiState.value = s.copy(
      placedElements = previousPlaced,
      undoStack = newUndoStack
    )

    recordTelemetry(sessionId, "UNDO_OPERATION", JSONObject().apply { put("remainingUndoCount", newUndoStack.size) }.toString())
    persistState(sessionId)
  }

  // --- Budget Challenge Actions ---
  fun updateBudgetCategoryAllocation(categoryId: String, deltaUnits: Int, sessionId: String) {
    checkInteractionHesitation(sessionId)
    val s = _uiState.value
    val currentAlloc = s.budgetAllocations[categoryId] ?: 0
    val newAlloc = (currentAlloc + deltaUnits).coerceAtLeast(0)

    val newMap = s.budgetAllocations.toMutableMap().apply {
      put(categoryId, newAlloc)
    }

    val newEditCount = s.editCount + 1
    _uiState.value = s.copy(budgetAllocations = newMap, editCount = newEditCount)

    recordTelemetry(sessionId, "RESOURCE_ALLOCATION_CHANGE", JSONObject().apply {
      put("categoryId", categoryId)
      put("deltaUnits", deltaUnits)
      put("newUnits", newAlloc)
    }.toString())

    recordTelemetry(sessionId, "EDIT_COUNT", JSONObject().apply { put("editCount", newEditCount) }.toString())

    // Check Constraint Violations
    val minRequired = s.minAllocations[categoryId] ?: 0
    if (newAlloc < minRequired) {
      recordTelemetry(sessionId, "CONSTRAINT_VIOLATION", JSONObject().apply {
        put("type", "MIN_ALLOCATION_VIOLATION")
        put("categoryId", categoryId)
        put("allocated", newAlloc)
        put("minRequired", minRequired)
      }.toString())
    }

    persistState(sessionId)
  }

  private fun checkInteractionHesitation(sessionId: String) {
    val now = SystemClock.elapsedRealtime()
    val deltaMs = now - lastInteractionMonotonicTime
    lastInteractionMonotonicTime = now

    if (deltaMs > 3000 && _uiState.value.status == ChallengeStatus.RUNNING) {
      recordTelemetry(sessionId, "HESITATION_INTERVAL", JSONObject().apply { put("hesitationMs", deltaMs) }.toString())
    }
    recordTelemetry(sessionId, "DECISION_TIME", JSONObject().apply { put("decisionDeltaMs", deltaMs) }.toString())
  }

  private fun recordTelemetry(sessionId: String, eventType: String, payload: String) {
    viewModelScope.launch {
      val s = _uiState.value
      val config = s.config ?: return@launch
      val elapsedMs = (s.elapsedSeconds * 1000L)

      telemetryRepository.recordEvent(
        sessionId = sessionId,
        challengeRunId = s.challengeRunId,
        challengeId = config.id,
        challengeVersion = config.version,
        eventType = eventType,
        elapsedMs = elapsedMs,
        payload = payload
      )
    }
  }

  private fun startTimer() {
    stopTimer()
    timerJob = viewModelScope.launch {
      while (true) {
        delay(1000)
        val now = SystemClock.elapsedRealtime()
        val elapsedMillis = now - lastTickMonotonicTime
        if (elapsedMillis >= 1000) {
          val secondsPassed = (elapsedMillis / 1000).toInt()
          lastTickMonotonicTime = now
          tick(secondsPassed)
        }
      }
    }
  }

  private fun stopTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  private fun tick(secondsPassed: Int) {
    val s = _uiState.value
    if (s.status != ChallengeStatus.RUNNING) return

    val newElapsed = s.elapsedSeconds + secondsPassed
    val newRemaining = (s.remainingSeconds - secondsPassed).coerceAtLeast(0)

    val pendingEvent = s.config?.midTaskEvents?.find { event ->
      newElapsed >= event.triggerTimeSeconds && !s.triggeredEventIds.contains(event.id) && s.activeMidTaskEvent?.id != event.id
    }

    if (newRemaining <= 0) {
      stopTimer()
      _uiState.value = s.copy(
        elapsedSeconds = s.config?.durationSeconds ?: newElapsed,
        remainingSeconds = 0,
        status = ChallengeStatus.TIMEOUT,
        isCompleted = true
      )
    } else {
      _uiState.value = s.copy(
        elapsedSeconds = newElapsed,
        remainingSeconds = newRemaining,
        activeMidTaskEvent = pendingEvent ?: s.activeMidTaskEvent
      )
    }
  }

  private fun persistState(sessionId: String) {
    viewModelScope.launch {
      val s = _uiState.value
      val configId = s.config?.id ?: return@launch

      val stateEntity = ChallengeStateEntity(
        challengeId = configId,
        sessionId = sessionId,
        status = s.status.name,
        elapsedSeconds = s.elapsedSeconds,
        remainingSeconds = s.remainingSeconds,
        triggeredEventIds = s.triggeredEventIds.joinToString(","),
        stateJson = serializeStateJson(),
        updatedAt = System.currentTimeMillis()
      )
      repository.saveChallengeState(stateEntity)
    }
  }

  private fun serializeStateJson(): String {
    val s = _uiState.value
    val config = s.config ?: return "{}"
    val root = JSONObject()

    if (config.type == ChallengeType.SCENE) {
      val arr = JSONArray()
      s.placedElements.forEach { p ->
        arr.put(JSONObject().apply {
          put("elementId", p.elementId)
          put("gridX", p.gridX)
          put("gridY", p.gridY)
        })
      }
      root.put("placedElements", arr)
    } else {
      val allocsObj = JSONObject()
      s.budgetAllocations.forEach { (k, v) -> allocsObj.put(k, v) }
      root.put("allocations", allocsObj)

      val multsObj = JSONObject()
      s.costMultipliers.forEach { (k, v) -> multsObj.put(k, v) }
      root.put("costMultipliers", multsObj)
    }

    return root.toString()
  }

  private fun parsePlacedElements(jsonStr: String): List<PlacedElement> {
    val list = mutableListOf<PlacedElement>()
    try {
      val root = JSONObject(jsonStr)
      if (root.has("placedElements")) {
        val arr = root.getJSONArray("placedElements")
        for (i in 0 until arr.length()) {
          val o = arr.getJSONObject(i)
          list.add(
            PlacedElement(
              elementId = o.getString("elementId"),
              gridX = o.getInt("gridX"),
              gridY = o.getInt("gridY")
            )
          )
        }
      }
    } catch (_: Exception) {}
    return list
  }

  private fun parseBudgetState(jsonStr: String, config: ChallengeConfig): BudgetState {
    val allocs = mutableMapOf<String, Int>()
    val mults = mutableMapOf<String, Double>()

    try {
      val root = JSONObject(jsonStr)
      if (root.has("allocations")) {
        val obj = root.getJSONObject("allocations")
        obj.keys().forEach { k -> allocs[k] = obj.getInt(k) }
      }
      if (root.has("costMultipliers")) {
        val obj = root.getJSONObject("costMultipliers")
        obj.keys().forEach { k -> mults[k] = obj.getDouble(k) }
      }
    } catch (_: Exception) {}

    config.categories.forEach { c ->
      if (!allocs.containsKey(c.id)) allocs[c.id] = c.minAllocation
      if (!mults.containsKey(c.id)) mults[c.id] = 1.0
    }

    return BudgetState(allocs, mults)
  }
}
