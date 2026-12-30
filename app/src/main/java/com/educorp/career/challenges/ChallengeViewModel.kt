package com.educorp.career.challenges

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.educorp.career.ai.*
import com.educorp.career.core.UserProfileDao
import com.educorp.career.telemetry.TelemetryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class ChallengeStatus {
  NOT_STARTED, RUNNING, PAUSED, COMPLETED, TIMEOUT
}

data class PlacedElement(
  val elementId: String,
  val gridX: Int,
  val gridY: Int,
  val size: String = "Medium",
  val rotation: Int = 0,
  val color: String = "Default"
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
  val selectedGridPos: Pair<Int, Int>? = null,

  // Budget / Configurable Challenge State
  val budgetAllocations: Map<String, Int> = emptyMap(),
  val costMultipliers: Map<String, Double> = emptyMap(),
  val minAllocations: Map<String, Int> = emptyMap(),

  // Phase 11 Real-Time AI Insights
  val latestInsight: AiActionInsightEntity? = null,
  val allInsights: List<AiActionInsightEntity> = emptyList(),
  val isInsightLoading: Boolean = false,
  val actionSequence: Int = 0,

  val isCompleted: Boolean = false
)

class ChallengeViewModel(
  private val repository: ChallengeRepository,
  private val telemetryRepository: TelemetryRepository,
  private val aiInsightDao: AiInsightDao? = null,
  private val aiService: NemotronAiService? = null,
  private val userProfileDao: UserProfileDao? = null,
  private val keystoreManager: KeystoreManager? = null
) : ViewModel() {

  private val _uiState = MutableStateFlow(ChallengeUiState())
  val uiState: StateFlow<ChallengeUiState> = _uiState

  private var timerJob: Job? = null
  private var lastTickMonotonicTime: Long = 0
  private var lastInteractionMonotonicTime: Long = 0
  private val jsonFormatter = Json { ignoreUnknownKeys = true }

  fun loadChallenge(assetFileName: String, sessionId: String, resetIfCompleted: Boolean = false) {
    viewModelScope.launch {
      val config = repository.loadConfig(assetFileName)
      val savedState = repository.getChallengeState(config.id)
      val runId = UUID.randomUUID().toString()

      val savedInsights = aiInsightDao?.getInsightsForGame(sessionId, config.id) ?: emptyList()
      val latest = savedInsights.lastOrNull()

      val initialMins = config.categories.associate { it.id to it.minAllocation }
      val initialAllocs = config.categories.associate { it.id to it.minAllocation }
      val initialMults = config.categories.associate { it.id to 1.0 }

      if (savedState != null && !resetIfCompleted) {
        val triggered = savedState.triggeredEventIds.split(",").filter { it.isNotBlank() }.toSet()
        val status = try { ChallengeStatus.valueOf(savedState.status) } catch (e: Exception) { ChallengeStatus.NOT_STARTED }

        var placed = emptyList<PlacedElement>()
        var allocs = initialAllocs
        var multipliers = initialMults

        if (config.type == ChallengeType.SCENE && savedState.stateJson.isNotBlank()) {
          placed = parsePlacedElements(savedState.stateJson)
        } else if ((config.type == ChallengeType.BUDGET || config.type == ChallengeType.CONFIGURABLE) && savedState.stateJson.isNotBlank()) {
          val parsedBudget = parseBudgetState(savedState.stateJson, config)
          allocs = parsedBudget.allocations
          multipliers = parsedBudget.costMultipliers
        }

        val effectiveStatus = if (status == ChallengeStatus.PAUSED) ChallengeStatus.RUNNING else status

        _uiState.value = ChallengeUiState(
          config = config,
          challengeRunId = runId,
          status = effectiveStatus,
          remainingSeconds = savedState.remainingSeconds,
          elapsedSeconds = savedState.elapsedSeconds,
          triggeredEventIds = triggered,
          placedElements = placed,
          budgetAllocations = allocs,
          costMultipliers = multipliers,
          minAllocations = initialMins,
          latestInsight = latest,
          allInsights = savedInsights,
          actionSequence = savedInsights.size,
          isCompleted = effectiveStatus == ChallengeStatus.COMPLETED || effectiveStatus == ChallengeStatus.TIMEOUT
        )

        if (effectiveStatus == ChallengeStatus.RUNNING) {
          startTimer()
        }
      } else {
        _uiState.value = ChallengeUiState(
          config = config,
          challengeRunId = runId,
          status = ChallengeStatus.NOT_STARTED,
          remainingSeconds = config.durationSeconds,
          elapsedSeconds = 0,
          budgetAllocations = initialAllocs,
          costMultipliers = initialMults,
          minAllocations = initialMins,
          latestInsight = latest,
          allInsights = savedInsights
        )
      }
    }
  }

  fun startChallenge(sessionId: String) {
    val s = _uiState.value
    if (s.config == null || s.status == ChallengeStatus.RUNNING) return

    _uiState.value = s.copy(status = ChallengeStatus.RUNNING, isCompleted = false)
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
    stopTimer()
    val s = _uiState.value

    _uiState.value = s.copy(
      status = ChallengeStatus.COMPLETED,
      isCompleted = true
    )
    recordTelemetry(sessionId, "TASK_COMPLETION", serializeStateJson())
    persistState(sessionId)

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "TASK_COMPLETION",
      objectName = s.config?.title ?: "Activity",
      actionDescription = "Submitted challenge activity",
      previousState = "Activity in progress",
      currentState = "Activity completed",
      decisionContext = "Final submission",
      remainingResources = getRemainingBudgetSummary()
    )
  }

  fun resetChallenge(sessionId: String) {
    stopTimer()
    val config = _uiState.value.config ?: return
    val runId = UUID.randomUUID().toString()

    val initialMins = config.categories.associate { it.id to it.minAllocation }
    val initialAllocs = config.categories.associate { it.id to it.minAllocation }
    val initialMults = config.categories.associate { it.id to 1.0 }

    _uiState.value = ChallengeUiState(
      config = config,
      challengeRunId = runId,
      status = ChallengeStatus.NOT_STARTED,
      remainingSeconds = config.durationSeconds,
      elapsedSeconds = 0,
      activeMidTaskEvent = null,
      triggeredEventIds = emptySet(),
      editCount = 0,
      selectedElementId = null,
      placedElements = emptyList(),
      undoStack = emptyList(),
      selectedGridPos = null,
      budgetAllocations = initialAllocs,
      costMultipliers = initialMults,
      minAllocations = initialMins,
      latestInsight = null,
      allInsights = emptyList(),
      isCompleted = false
    )

    viewModelScope.launch {
      repository.deleteChallengeState(config.id)
      recordTelemetry(sessionId, "RESET_ACTIVITY", JSONObject().apply { put("gameId", config.id) }.toString())
    }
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

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "MID_TASK_EVENT_RESPONSE",
      objectName = event.title,
      actionDescription = event.message,
      previousState = "Standard gameplay",
      currentState = "Adapted after event",
      decisionContext = "Responded to ${event.title}",
      remainingResources = getRemainingBudgetSummary()
    )
  }

  // --- Scene Challenge Actions ---
  fun selectSceneElement(elementId: String?, sessionId: String) {
    checkInteractionHesitation(sessionId)
    _uiState.value = _uiState.value.copy(selectedElementId = elementId, selectedGridPos = null)
    recordTelemetry(sessionId, "SELECTION_ORDER", JSONObject().apply { put("selectedElementId", elementId) }.toString())
  }

  fun selectGridSpace(gridX: Int, gridY: Int) {
    val existing = _uiState.value.placedElements.find { it.gridX == gridX && it.gridY == gridY }
    if (existing != null) {
      _uiState.value = _uiState.value.copy(selectedGridPos = Pair(gridX, gridY), selectedElementId = null)
    } else {
      _uiState.value = _uiState.value.copy(selectedGridPos = null)
    }
  }

  fun placeSceneElement(gridX: Int, gridY: Int, sessionId: String) {
    var s = _uiState.value
    if (s.status != ChallengeStatus.RUNNING || s.isCompleted) {
      _uiState.value = s.copy(status = ChallengeStatus.RUNNING, isCompleted = false)
      lastTickMonotonicTime = SystemClock.elapsedRealtime()
      lastInteractionMonotonicTime = SystemClock.elapsedRealtime()
      recordTelemetry(sessionId, "START", JSONObject().toString())
      startTimer()
      s = _uiState.value
    }

    checkInteractionHesitation(sessionId)
    val elementId = s.selectedElementId ?: return

    val elementConfig = s.config?.elements?.find { it.id == elementId }
    val objectName = elementConfig?.name ?: elementId

    val newUndoStack = s.undoStack + listOf(s.placedElements)
    val filtered = s.placedElements.filterNot { it.gridX == gridX && it.gridY == gridY }
    val newPlaced = filtered + PlacedElement(elementId, gridX, gridY)
    val newEditCount = s.editCount + 1

    val prevCount = s.placedElements.size
    val currentCount = newPlaced.size

    _uiState.value = s.copy(
      placedElements = newPlaced,
      undoStack = newUndoStack,
      selectedElementId = null,
      selectedGridPos = Pair(gridX, gridY),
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

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "ELEMENT_PLACED",
      objectName = objectName,
      actionDescription = "Placed $objectName at grid ($gridX, $gridY)",
      previousState = "$prevCount elements placed",
      currentState = "$currentCount elements placed",
      decisionContext = "Grid location ($gridX, $gridY)",
      remainingResources = "${16 - currentCount} open grid spaces"
    )
  }

  fun resizePlacedElement(gridX: Int, gridY: Int, newSize: String, sessionId: String) {
    val s = _uiState.value
    val index = s.placedElements.indexOfFirst { it.gridX == gridX && it.gridY == gridY }
    if (index == -1) return

    val target = s.placedElements[index]
    val elementConfig = s.config?.elements?.find { it.id == target.elementId }
    val objectName = elementConfig?.name ?: target.elementId

    val updated = s.placedElements.toMutableList().apply {
      this[index] = target.copy(size = newSize)
    }
    val newEditCount = s.editCount + 1

    _uiState.value = s.copy(placedElements = updated, editCount = newEditCount)
    recordTelemetry(sessionId, "ELEMENT_RESIZED", JSONObject().apply {
      put("elementId", target.elementId)
      put("newSize", newSize)
    }.toString())

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "ELEMENT_RESIZED",
      objectName = objectName,
      actionDescription = "Resized $objectName to $newSize",
      previousState = "Size ${target.size}",
      currentState = "Size $newSize",
      decisionContext = "Visual hierarchy at ($gridX, $gridY)",
      remainingResources = "${s.placedElements.size} active elements"
    )
  }

  fun rotatePlacedElement(gridX: Int, gridY: Int, sessionId: String) {
    val s = _uiState.value
    val index = s.placedElements.indexOfFirst { it.gridX == gridX && it.gridY == gridY }
    if (index == -1) return

    val target = s.placedElements[index]
    val newRotation = (target.rotation + 90) % 360
    val elementConfig = s.config?.elements?.find { it.id == target.elementId }
    val objectName = elementConfig?.name ?: target.elementId

    val updated = s.placedElements.toMutableList().apply {
      this[index] = target.copy(rotation = newRotation)
    }

    _uiState.value = s.copy(placedElements = updated)
    recordTelemetry(sessionId, "ELEMENT_ROTATED", JSONObject().apply {
      put("elementId", target.elementId)
      put("newRotation", newRotation)
    }.toString())

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "ELEMENT_ROTATED",
      objectName = objectName,
      actionDescription = "Rotated $objectName to ${newRotation}°",
      previousState = "Rotation ${target.rotation}°",
      currentState = "Rotation ${newRotation}°",
      decisionContext = "Orientation adjustment at ($gridX, $gridY)",
      remainingResources = "${s.placedElements.size} active elements"
    )
  }

  fun changeColorPlacedElement(gridX: Int, gridY: Int, newColor: String, sessionId: String) {
    val s = _uiState.value
    val index = s.placedElements.indexOfFirst { it.gridX == gridX && it.gridY == gridY }
    if (index == -1) return

    val target = s.placedElements[index]
    val elementConfig = s.config?.elements?.find { it.id == target.elementId }
    val objectName = elementConfig?.name ?: target.elementId

    val updated = s.placedElements.toMutableList().apply {
      this[index] = target.copy(color = newColor)
    }

    _uiState.value = s.copy(placedElements = updated)
    recordTelemetry(sessionId, "ELEMENT_COLOR_CHANGED", JSONObject().apply {
      put("elementId", target.elementId)
      put("newColor", newColor)
    }.toString())

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "ELEMENT_COLOR_CHANGED",
      objectName = objectName,
      actionDescription = "Changed color of $objectName to $newColor",
      previousState = "Color ${target.color}",
      currentState = "Color $newColor",
      decisionContext = "Aesthetic modification",
      remainingResources = "${s.placedElements.size} active elements"
    )
  }

  fun removePlacedElement(gridX: Int, gridY: Int, sessionId: String) {
    val s = _uiState.value
    val target = s.placedElements.find { it.gridX == gridX && it.gridY == gridY } ?: return

    val elementConfig = s.config?.elements?.find { it.id == target.elementId }
    val objectName = elementConfig?.name ?: target.elementId

    val newUndoStack = s.undoStack + listOf(s.placedElements)
    val updated = s.placedElements.filterNot { it.gridX == gridX && it.gridY == gridY }

    _uiState.value = s.copy(
      placedElements = updated,
      undoStack = newUndoStack,
      selectedGridPos = null
    )

    recordTelemetry(sessionId, "ELEMENT_REMOVED", JSONObject().apply { put("elementId", target.elementId) }.toString())

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "ELEMENT_REMOVED",
      objectName = objectName,
      actionDescription = "Removed $objectName from grid ($gridX, $gridY)",
      previousState = "${s.placedElements.size} elements",
      currentState = "${updated.size} elements",
      decisionContext = "Declutter layout",
      remainingResources = "${16 - updated.size} open spaces"
    )
  }

  fun undoSceneAction(sessionId: String) {
    checkInteractionHesitation(sessionId)
    val s = _uiState.value
    if (s.undoStack.isEmpty()) return

    val previousPlaced = s.undoStack.last()
    val newUndoStack = s.undoStack.dropLast(1)

    _uiState.value = s.copy(
      placedElements = previousPlaced,
      undoStack = newUndoStack,
      selectedGridPos = null
    )

    recordTelemetry(sessionId, "UNDO_OPERATION", JSONObject().apply { put("remainingUndoCount", newUndoStack.size) }.toString())
    persistState(sessionId)

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "UNDO_OPERATION",
      objectName = "Previous Layout",
      actionDescription = "Reverted last change",
      previousState = "${s.placedElements.size} elements",
      currentState = "${previousPlaced.size} elements",
      decisionContext = "Design revision",
      remainingResources = "${16 - previousPlaced.size} open spaces"
    )
  }

  // --- Budget Challenge Actions ---
  fun updateBudgetCategoryAllocation(categoryId: String, deltaUnits: Int, sessionId: String) {
    var s = _uiState.value
    if (s.status != ChallengeStatus.RUNNING || s.isCompleted) {
      _uiState.value = s.copy(status = ChallengeStatus.RUNNING, isCompleted = false)
      lastTickMonotonicTime = SystemClock.elapsedRealtime()
      lastInteractionMonotonicTime = SystemClock.elapsedRealtime()
      recordTelemetry(sessionId, "START", JSONObject().toString())
      startTimer()
      s = _uiState.value
    }

    if (s.status == ChallengeStatus.NOT_STARTED) {
      _uiState.value = s.copy(status = ChallengeStatus.RUNNING)
      lastTickMonotonicTime = SystemClock.elapsedRealtime()
      lastInteractionMonotonicTime = SystemClock.elapsedRealtime()
      recordTelemetry(sessionId, "START", JSONObject().toString())
      startTimer()
      s = _uiState.value
    }

    checkInteractionHesitation(sessionId)
    val categoryConfig = s.config?.categories?.find { it.id == categoryId }
    val catName = categoryConfig?.name ?: categoryId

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

    triggerActionInsight(
      sessionId = sessionId,
      actionType = "RESOURCE_ALLOCATION_CHANGE",
      objectName = catName,
      actionDescription = "${if (deltaUnits > 0) "Increased" else "Decreased"} allocation for $catName by ${Math.abs(deltaUnits)} units",
      previousState = "$currentAlloc units",
      currentState = "$newAlloc units",
      decisionContext = "Allocation update",
      remainingResources = getRemainingBudgetSummary()
    )
  }

  private fun getRemainingBudgetSummary(): String {
    val s = _uiState.value
    val config = s.config ?: return "N/A"
    if (config.type == ChallengeType.SCENE) return "${16 - s.placedElements.size} open grid spaces"

    val totalBudget = config.totalBudget
    val totalSpent = config.categories.sumOf { cat ->
      val units = s.budgetAllocations[cat.id] ?: 0
      val mult = s.costMultipliers[cat.id] ?: 1.0
      (units * cat.initialCostPerUnit * mult).toInt()
    }
    val rem = totalBudget - totalSpent
    return "AED $rem remaining"
  }

  private fun triggerActionInsight(
    sessionId: String,
    actionType: String,
    objectName: String,
    actionDescription: String,
    previousState: String,
    currentState: String,
    decisionContext: String,
    remainingResources: String
  ) {
    val s = _uiState.value
    val config = s.config ?: return
    val newSeq = s.actionSequence + 1
    val eventId = UUID.randomUUID().toString()
    val timestamp = System.currentTimeMillis()
    val elapsedMs = s.elapsedSeconds * 1000L

    val actionEvent = PlayerActionEventEntity(
      eventId = eventId,
      sessionId = sessionId,
      challengeRunId = s.challengeRunId,
      gameId = config.id,
      actionType = actionType,
      actionDescription = actionDescription,
      actionSequence = newSeq,
      timestamp = timestamp,
      elapsedTimeMs = elapsedMs,
      previousStateJson = previousState,
      currentStateJson = currentState,
      selectedObject = objectName,
      decisionContext = decisionContext,
      challengeContext = s.activeMidTaskEvent?.title ?: "Standard gameplay",
      outcome = "Action executed",
      availableResources = config.totalBudget.toString(),
      remainingResources = remainingResources
    )

    _uiState.value = s.copy(actionSequence = newSeq, isInsightLoading = true)

    viewModelScope.launch(Dispatchers.IO) {
      aiInsightDao?.insertActionEvent(actionEvent)

      val profile = userProfileDao?.get(sessionId)
      val grade = profile?.detail?.ifBlank { "Grade 8" } ?: "Grade 8"
      val age = profile?.age ?: 14
      val interests = profile?.interests?.split(",")?.map { it.trim() } ?: listOf("Creativity", "Technology")

      val fallback = DeterministicInsightGenerator.generateActionInsight(
        grade, age, config.id, actionType, objectName, actionDescription, decisionContext, remainingResources
      )

      val response = if (aiService != null) {
        aiService.generateActionInsight(
          grade = grade,
          age = age,
          interests = interests,
          gameTitle = config.title,
          challengeDescription = config.description,
          actionType = actionType,
          objectName = objectName,
          actionDescription = actionDescription,
          previousState = previousState,
          currentState = currentState,
          decisionContext = decisionContext,
          remainingResources = remainingResources
        ).getOrDefault(fallback)
      } else {
        fallback
      }

      val isAiEnabled = keystoreManager?.isAiEnabled() == true && !keystoreManager.getApiKey().isNullOrBlank()

      val insightEntity = AiActionInsightEntity(
        insightId = UUID.randomUUID().toString(),
        eventId = eventId,
        sessionId = sessionId,
        gameId = config.id,
        actionType = actionType,
        observation = response.observation,
        insight = response.insight,
        skillsJson = jsonFormatter.encodeToString(response.skills),
        positiveFeedback = response.positive_feedback,
        growthSuggestion = response.growth_suggestion,
        nextPrompt = response.next_prompt,
        isOfflineFallback = !isAiEnabled,
        providerId = "NVIDIA Nemotron",
        promptVersion = "1.0",
        timestamp = System.currentTimeMillis()
      )

      aiInsightDao?.insertInsight(insightEntity)
      val updatedInsights = aiInsightDao?.getInsightsForGame(sessionId, config.id) ?: (s.allInsights + insightEntity)

      withContext(Dispatchers.Main) {
        _uiState.value = _uiState.value.copy(
          latestInsight = insightEntity,
          allInsights = updatedInsights,
          isInsightLoading = false
        )
      }
    }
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

    val pendingEvent = s.config?.midTaskEvents?.find { event ->
      newElapsed >= event.triggerTimeSeconds && !s.triggeredEventIds.contains(event.id) && s.activeMidTaskEvent?.id != event.id
    }

    _uiState.value = s.copy(
      elapsedSeconds = newElapsed,
      remainingSeconds = 0,
      activeMidTaskEvent = pendingEvent ?: s.activeMidTaskEvent
    )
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
          put("size", p.size)
          put("rotation", p.rotation)
          put("color", p.color)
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
              gridY = o.getInt("gridY"),
              size = o.optString("size", "Medium"),
              rotation = o.optInt("rotation", 0),
              color = o.optString("color", "Default")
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

    val totalSpent = config.categories.sumOf { c ->
      val units = allocs[c.id] ?: c.minAllocation
      val mult = mults[c.id] ?: 1.0
      (units * c.initialCostPerUnit * mult).toInt()
    }

    val isInvalid = totalSpent > config.totalBudget || allocs.values.any { it < 0 }

    config.categories.forEach { c ->
      if (isInvalid || !allocs.containsKey(c.id)) {
        allocs[c.id] = c.minAllocation
      }
      if (!mults.containsKey(c.id)) {
        mults[c.id] = 1.0
      }
    }

    return BudgetState(allocs, mults)
  }
}
