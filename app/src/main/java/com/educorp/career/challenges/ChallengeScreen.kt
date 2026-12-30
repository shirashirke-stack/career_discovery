package com.educorp.career.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.educorp.career.ai.AiInsightPanel
import com.educorp.career.ui.components.*
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeHubScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  onOpenQuestionnaire: (challengeId: String, challengeRunId: String) -> Unit,
  viewModel: ChallengeViewModel = koinViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var currentChallengeAsset by remember { mutableStateOf("challenge_scene.json") }
  var showLeaveDialog by remember { mutableStateOf(false) }

  LaunchedEffect(currentChallengeAsset) {
    viewModel.loadChallenge(currentChallengeAsset, sessionId)
  }

  if (showLeaveDialog) {
    AlertDialog(
      onDismissRequest = { showLeaveDialog = false },
      title = { Text("Leave activity?", style = DesignTokens.typeSubtitle) },
      text = { Text("Your progress in this activity will be saved locally on this device.", style = DesignTokens.typeBody) },
      confirmButton = {
        TextButton(onClick = { showLeaveDialog = false; onNavigateBack() }) {
          Text("Leave", style = DesignTokens.typeBodyBold, color = MaterialTheme.colorScheme.primary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLeaveDialog = false }) {
          Text("Stay", style = DesignTokens.typeBody)
        }
      }
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(uiState.config?.title ?: "Challenge") },
        navigationIcon = {
          IconButton(onClick = {
            if (uiState.status == ChallengeStatus.RUNNING) {
              showLeaveDialog = true
            } else {
              onNavigateBack()
            }
          }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = {
            viewModel.resetChallenge(sessionId)
          }) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset activity progress", tint = MaterialTheme.colorScheme.primary)
          }
        }
      )
    }
  ) { padding ->
    Box(Modifier.padding(padding).fillMaxSize()) {
      ChallengeRunnerView(
        sessionId = sessionId,
        viewModel = viewModel,
        onNextChallenge = { nextAsset ->
          currentChallengeAsset = nextAsset
        },
        onOpenQuestionnaire = onOpenQuestionnaire
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChallengeRunnerView(
  sessionId: String,
  viewModel: ChallengeViewModel,
  onNextChallenge: (String) -> Unit,
  onOpenQuestionnaire: (challengeId: String, challengeRunId: String) -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val config = uiState.config ?: return

  val stepNumber = when (config.type) {
    ChallengeType.SCENE -> 1
    ChallengeType.BUDGET -> 2
    ChallengeType.CONFIGURABLE -> 3
  }

  val stepTitle = when (config.type) {
    ChallengeType.SCENE -> "Design a park"
    ChallengeType.BUDGET -> "Plan the budget"
    ChallengeType.CONFIGURABLE -> "Send help"
  }

  var selectedPlacedGridPos by remember { mutableStateOf<Pair<Int, Int>?>(null) }
  var showItemBottomSheet by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Reset activity?", style = DesignTokens.typeSubtitle) },
      text = { Text("This will clear your current layout or budget choices so you can start this challenge completely fresh.", style = DesignTokens.typeBody) },
      confirmButton = {
        TextButton(onClick = {
          showResetDialog = false
          viewModel.resetChallenge(sessionId)
        }) {
          Text("Reset", style = DesignTokens.typeBodyBold, color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) {
          Text("Cancel", style = DesignTokens.typeBody)
        }
      }
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .padding(top = 24.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      StepHeader(
        stepNumber = stepNumber,
        title = stepTitle
      )

      // Persistent Mid-Task Event Banner
      if (uiState.activeMidTaskEvent != null || uiState.triggeredEventIds.isNotEmpty()) {
        val eventMessage = when (config.type) {
          ChallengeType.SCENE -> "Add shade near the play area to protect visitors from direct heat!"
          ChallengeType.BUDGET -> "Mid-project inflation spike! Operations and Software costs increased by 20%."
          ChallengeType.CONFIGURABLE -> "Heatwave warning in Central Hospital! Required minimum units raised from 10 to 20."
        }
        EventBanner(
          title = uiState.activeMidTaskEvent?.title ?: "Mid-Task Alert",
          message = eventMessage
        )
      }

      // Top Header Info Row (No time limit - displays time spent + reset & undo controls)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val mins = uiState.elapsedSeconds / 60
        val secs = uiState.elapsedSeconds % 60
        Text(
          text = String.format("Time spent %02d:%02d", mins, secs),
          style = DesignTokens.typeBodyBold,
          color = MaterialTheme.colorScheme.onSurface
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
          if (config.type == ChallengeType.SCENE) {
            IconButton(
              onClick = { viewModel.undoSceneAction(sessionId) },
              enabled = uiState.undoStack.isNotEmpty(),
              modifier = Modifier.sizeIn(minWidth = DesignTokens.minTouchTarget, minHeight = DesignTokens.minTouchTarget)
            ) {
              Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo previous layout change")
            }
          }
          IconButton(
            onClick = { showResetDialog = true },
            modifier = Modifier.sizeIn(minWidth = DesignTokens.minTouchTarget, minHeight = DesignTokens.minTouchTarget)
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset activity progress", tint = MaterialTheme.colorScheme.primary)
          }
        }
      }

      // Game Specific Interactive Board
      when (config.type) {
        ChallengeType.SCENE -> ParkDesignBoard(
          sessionId = sessionId,
          config = config,
          uiState = uiState,
          viewModel = viewModel,
          onSelectPlacedItem = { gridX, gridY ->
            selectedPlacedGridPos = Pair(gridX, gridY)
            showItemBottomSheet = true
          }
        )

        ChallengeType.BUDGET, ChallengeType.CONFIGURABLE -> BudgetOrDispatchBoard(
          sessionId = sessionId,
          config = config,
          uiState = uiState,
          viewModel = viewModel
        )
      }

      // Inline AI Insight Card
      AiInsightCard(
        latestInsight = uiState.latestInsight,
        allInsights = uiState.allInsights,
        isLoading = uiState.isInsightLoading,
        modifier = Modifier.fillMaxWidth()
      )
    }

    // Pinned Bottom Primary Button
    val ctaText = when {
      uiState.status == ChallengeStatus.NOT_STARTED -> "Start challenge"
      uiState.isCompleted -> {
        when (config.type) {
          ChallengeType.SCENE -> "Proceed to Budget Challenge"
          ChallengeType.BUDGET -> "Proceed to Dispatch Challenge"
          ChallengeType.CONFIGURABLE -> "Proceed to Reflection Questionnaire"
        }
      }
      config.type == ChallengeType.SCENE -> "Finish layout"
      config.type == ChallengeType.BUDGET -> "Submit plan"
      else -> "Send units"
    }

    val isCtaEnabled = uiState.status == ChallengeStatus.NOT_STARTED || uiState.isCompleted || uiState.status == ChallengeStatus.RUNNING

    Button(
      onClick = {
        when {
          uiState.isCompleted -> {
            when (config.type) {
              ChallengeType.SCENE -> onNextChallenge("challenge_budget.json")
              ChallengeType.BUDGET -> onNextChallenge("challenge_generic.json")
              ChallengeType.CONFIGURABLE -> onOpenQuestionnaire(config.id, uiState.challengeRunId)
            }
          }
          uiState.status == ChallengeStatus.NOT_STARTED -> viewModel.startChallenge(sessionId)
          else -> viewModel.submitChallenge(sessionId)
        }
      },
      enabled = isCtaEnabled,
      shape = DesignTokens.cornerButton,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = DesignTokens.minTouchTarget)
    ) {
      Text(ctaText, style = DesignTokens.typeBodyBold)
    }
  }

  // Bottom Sheet for Editing Placed Items in Scene Builder
  if (showItemBottomSheet && selectedPlacedGridPos != null) {
    val pos = selectedPlacedGridPos!!
    val target = uiState.placedElements.find { it.gridX == pos.first && it.gridY == pos.second }

    if (target != null) {
      ModalBottomSheet(
        onDismissRequest = { showItemBottomSheet = false },
        shape = DesignTokens.cornerSheet,
        containerColor = MaterialTheme.colorScheme.surface
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Text("Customize Item at (${target.gridX}, ${target.gridY})", style = DesignTokens.typeSubtitle)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            OutlinedButton(
              onClick = {
                viewModel.rotatePlacedElement(target.gridX, target.gridY, sessionId)
                showItemBottomSheet = false
              },
              shape = DesignTokens.cornerButton
            ) {
              Text("Rotate 90°", style = DesignTokens.typeBodyBold)
            }

            OutlinedButton(
              onClick = {
                val nextSize = when (target.size) {
                  "Small" -> "Medium"
                  "Medium" -> "Large"
                  else -> "Small"
                }
                viewModel.resizePlacedElement(target.gridX, target.gridY, nextSize, sessionId)
                showItemBottomSheet = false
              },
              shape = DesignTokens.cornerButton
            ) {
              Text("Resize (${target.size})", style = DesignTokens.typeBodyBold)
            }

            Button(
              onClick = {
                viewModel.removePlacedElement(target.gridX, target.gridY, sessionId)
                showItemBottomSheet = false
              },
              shape = DesignTokens.cornerButton,
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
              Text("Remove", style = DesignTokens.typeBodyBold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ParkDesignBoard(
  sessionId: String,
  config: ChallengeConfig,
  uiState: ChallengeUiState,
  viewModel: ChallengeViewModel,
  onSelectPlacedItem: (Int, Int) -> Unit
) {
  var activeDragElementId by remember { mutableStateOf<String?>(null) }
  var gridRootPosition by remember { mutableStateOf(Offset.Zero) }
  var gridWidth by remember { mutableStateOf(0f) }
  var gridHeight by remember { mutableStateOf(0f) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("Chips (Drag or tap to place element):", style = DesignTokens.typeCaptionBold)

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(vertical = 4.dp)
    ) {
      items(config.elements) { element ->
        val isSelected = uiState.selectedElementId == element.id
        FilterChip(
          selected = isSelected,
          onClick = {
            viewModel.selectSceneElement(if (isSelected) null else element.id, sessionId)
          },
          label = { Text("${element.icon} ${element.name}", style = DesignTokens.typeBody) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
          ),
          modifier = Modifier
            .heightIn(min = DesignTokens.minTouchTarget)
            .pointerInput(element.id) {
              detectDragGestures(
                onDragStart = {
                  activeDragElementId = element.id
                  viewModel.selectSceneElement(element.id, sessionId)
                },
                onDragEnd = {
                  activeDragElementId = null
                },
                onDragCancel = {
                  activeDragElementId = null
                },
                onDrag = { change, dragAmount ->
                  change.consume()
                }
              )
            }
        )
      }
    }

    Text("4x4 Grid (Drag chip or tap cell to place):", style = DesignTokens.typeCaptionBold)

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .border(1.dp, MaterialTheme.colorScheme.outline, DesignTokens.cornerCard)
        .padding(4.dp)
        .onGloballyPositioned { coordinates ->
          gridRootPosition = coordinates.positionInRoot()
          gridWidth = coordinates.size.width.toFloat()
          gridHeight = coordinates.size.height.toFloat()
        },
      verticalArrangement = Arrangement.SpaceEvenly
    ) {
      for (y in 0 until 4) {
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          for (x in 0 until 4) {
            val placed = uiState.placedElements.find { it.gridX == x && it.gridY == y }
            val elementConfig = config.elements.find { it.id == placed?.elementId }

            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(2.dp)
                .clip(DesignTokens.cornerGridCell)
                .background(
                  if (placed != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
                .border(1.dp, MaterialTheme.colorScheme.outline, DesignTokens.cornerGridCell)
                .semantics {
                  contentDescription = if (elementConfig != null) "Grid cell $x,$y containing ${elementConfig.name}" else "Empty grid cell $x,$y"
                }
                .clickable(enabled = true) {
                  if (uiState.selectedElementId != null) {
                    viewModel.placeSceneElement(x, y, sessionId)
                  } else if (placed != null) {
                    onSelectPlacedItem(x, y)
                  }
                },
              contentAlignment = Alignment.Center
            ) {
              if (elementConfig != null && placed != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = elementConfig.icon,
                    fontSize = when (placed.size) {
                      "Small" -> 18.sp
                      "Large" -> 28.sp
                      else -> 22.sp
                    }
                  )
                  Text(
                    text = "${placed.size.take(1)} | ${placed.rotation}°",
                    style = DesignTokens.typeCaption,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
              } else {
                Text("$x,$y", style = DesignTokens.typeCaption, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BudgetOrDispatchBoard(
  sessionId: String,
  config: ChallengeConfig,
  uiState: ChallengeUiState,
  viewModel: ChallengeViewModel
) {
  val totalBudget = config.totalBudget

  val totalSpent = config.categories.sumOf { cat ->
    val units = uiState.budgetAllocations[cat.id] ?: 0
    val mult = uiState.costMultipliers[cat.id] ?: 1.0
    (units * cat.initialCostPerUnit * mult).toInt()
  }

  val remaining = totalBudget - totalSpent
  val isBudget = config.type == ChallengeType.BUDGET

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    InfoCard {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = if (isBudget) "AED $remaining left of $totalBudget" else "$remaining units left of $totalBudget",
          style = DesignTokens.typeSubtitle,
          color = if (remaining < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
      }
      Spacer(Modifier.height(4.dp))
      LinearProgressIndicator(
        progress = { (totalSpent.toFloat() / totalBudget.toFloat()).coerceIn(0f, 1f) },
        modifier = Modifier.fillMaxWidth().height(4.dp).clip(DesignTokens.cornerProgressBar),
        color = if (remaining < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      config.categories.forEach { category ->
        val units = uiState.budgetAllocations[category.id] ?: 0
        val mult = uiState.costMultipliers[category.id] ?: 1.0
        val costPerUnit = (category.initialCostPerUnit * mult).toInt()
        val totalCatCost = units * costPerUnit
        val minRequired = uiState.minAllocations[category.id] ?: category.minAllocation
        val isBelowMin = units < minRequired

        InfoCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(Modifier.weight(1f)) {
              Text(category.name, style = DesignTokens.typeBodyBold)
              Text(
                text = if (isBudget) "Allocated: $units units (AED $totalCatCost)" else "Allocated: $units units",
                style = DesignTokens.typeBody
              )
              if (isBelowMin) {
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "Recommended min: $minRequired units",
                  style = DesignTokens.typeCaptionBold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }

            Stepper(
              value = units,
              onValueChange = { newUnits ->
                val delta = newUnits - units
                viewModel.updateBudgetCategoryAllocation(category.id, delta, sessionId)
              },
              minValue = 0,
              categoryName = category.name,
              enabled = true
            )
          }
        }
      }
    }
  }
}
