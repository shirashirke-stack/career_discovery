package com.educorp.career.challenges

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeHubScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  onOpenQuestionnaire: (challengeId: String, challengeRunId: String) -> Unit,
  viewModel: ChallengeViewModel = koinViewModel()
) {
  var selectedAssetFile by remember { mutableStateOf<String?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(if (selectedAssetFile == null) "Interactive Assessment Challenges" else "Challenge Runtime") },
        navigationIcon = {
          IconButton(onClick = {
            if (selectedAssetFile != null) {
              selectedAssetFile = null
            } else {
              onNavigateBack()
            }
          }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { padding ->
    Box(Modifier.padding(padding).fillMaxSize()) {
      if (selectedAssetFile == null) {
        ChallengeSelectionList { assetFile ->
          selectedAssetFile = assetFile
          viewModel.loadChallenge(assetFile, sessionId)
        }
      } else {
        ChallengeRunnerView(
          sessionId = sessionId,
          viewModel = viewModel,
          onOpenQuestionnaire = onOpenQuestionnaire
        )
      }
    }
  }
}

@Composable
private fun ChallengeSelectionList(onSelectChallenge: (String) -> Unit) {
  Column(
    Modifier.fillMaxSize().padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text("Choose an interactive activity (Approx. 3 minutes each):", style = MaterialTheme.typography.titleMedium)

    Card(
      modifier = Modifier.fillMaxWidth().clickable { onSelectChallenge("challenge_scene.json") },
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(Modifier.padding(16.dp)) {
        Text("Challenge 1: Scene Arrangement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Arrange creative elements in a studio layout. Evaluates spatial placement, editing, and decision order.", style = MaterialTheme.typography.bodyMedium)
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth().clickable { onSelectChallenge("challenge_budget.json") },
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(Modifier.padding(16.dp)) {
        Text("Challenge 2: Budget Manager", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Distribute AED 10,000 across departments while adapting to inflation spikes and constraints.", style = MaterialTheme.typography.bodyMedium)
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth().clickable { onSelectChallenge("challenge_generic.json") },
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(Modifier.padding(16.dp)) {
        Text("Challenge 3: Emergency Dispatch (Configurable)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Distribute emergency units across regions and adapt to mid-task heatwave warnings.", style = MaterialTheme.typography.bodyMedium)
      }
    }
  }
}

@Composable
private fun ChallengeRunnerView(
  sessionId: String,
  viewModel: ChallengeViewModel,
  onOpenQuestionnaire: (challengeId: String, challengeRunId: String) -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val config = uiState.config ?: return

  if (uiState.activeMidTaskEvent != null) {
    val event = uiState.activeMidTaskEvent!!
    AlertDialog(
      onDismissRequest = {},
      title = { Text(event.title) },
      text = { Text(event.message) },
      confirmButton = {
        Button(onClick = { viewModel.acknowledgeMidTaskEvent(sessionId) }) {
          Text("Acknowledge & Adapt")
        }
      }
    )
  }

  Column(Modifier.fillMaxSize()) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      shape = RoundedCornerShape(12.dp)
    ) {
      Row(
        modifier = Modifier.padding(16.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(config.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text("Status: ${uiState.status.name}", style = MaterialTheme.typography.bodySmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Spacer(Modifier.width(4.dp))
          val mins = uiState.remainingSeconds / 60
          val secs = uiState.remainingSeconds % 60
          Text(
            String.format("%02d:%02d", mins, secs),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (uiState.remainingSeconds < 30) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      when (uiState.status) {
        ChallengeStatus.NOT_STARTED -> {
          Button(
            onClick = { viewModel.startChallenge(sessionId) },
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Start Activity")
          }
        }
        ChallengeStatus.RUNNING -> {
          OutlinedButton(
            onClick = { viewModel.pauseChallenge(sessionId) },
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Pause, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Pause")
          }
          Button(
            onClick = { viewModel.submitChallenge(sessionId) },
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Check, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Submit")
          }
        }
        ChallengeStatus.PAUSED -> {
          Button(
            onClick = { viewModel.resumeChallenge(sessionId) },
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Resume")
          }
        }
        ChallengeStatus.COMPLETED, ChallengeStatus.TIMEOUT -> {
          Column(Modifier.fillMaxWidth()) {
            Text(
              "Activity Completed!",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(bottom = 8.dp)
            )
            Button(
              onClick = { onOpenQuestionnaire(config.id, uiState.challengeRunId) },
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Complete Reflection Questionnaire")
            }
          }
        }
      }
    }

    Spacer(Modifier.height(8.dp))

    Box(Modifier.weight(1f).fillMaxWidth()) {
      when (config.type) {
        ChallengeType.SCENE -> SceneChallengeContent(sessionId, config, uiState, viewModel)
        ChallengeType.BUDGET, ChallengeType.CONFIGURABLE -> BudgetChallengeContent(sessionId, config, uiState, viewModel)
      }
    }
  }
}

@Composable
private fun SceneChallengeContent(
  sessionId: String,
  config: ChallengeConfig,
  uiState: ChallengeUiState,
  viewModel: ChallengeViewModel
) {
  Column(Modifier.fillMaxSize().padding(12.dp)) {
    Text("Select an element, then tap a grid space to place it:", style = MaterialTheme.typography.bodyMedium)

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(vertical = 8.dp)
    ) {
      items(config.elements) { element ->
        val isSelected = uiState.selectedElementId == element.id
        FilterChip(
          selected = isSelected,
          onClick = {
            if (uiState.status == ChallengeStatus.RUNNING) {
              viewModel.selectSceneElement(if (isSelected) null else element.id, sessionId)
            }
          },
          label = { Text("${element.icon} ${element.name}") }
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text("Studio Grid Layout (4x4):", style = MaterialTheme.typography.titleSmall)
      IconButton(
        onClick = { viewModel.undoSceneAction(sessionId) },
        enabled = uiState.undoStack.isNotEmpty() && uiState.status == ChallengeStatus.RUNNING
      ) {
        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).padding(4.dp),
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
                .clip(RoundedCornerShape(4.dp))
                .background(if (placed != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                .clickable(enabled = uiState.status == ChallengeStatus.RUNNING) {
                  viewModel.placeSceneElement(x, y, sessionId)
                },
              contentAlignment = Alignment.Center
            ) {
              if (elementConfig != null) {
                Text(elementConfig.icon, fontSize = 28.sp)
              } else {
                Text("${x},${y}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BudgetChallengeContent(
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

  val remainingBudget = totalBudget - totalSpent

  Column(Modifier.fillMaxSize().padding(12.dp)) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    ) {
      Column(Modifier.padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Total Budget: AED $totalBudget", style = MaterialTheme.typography.titleSmall)
          Text(
            "Remaining: AED $remainingBudget",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = if (remainingBudget < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSecondaryContainer
          )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
          progress = { (totalSpent.toFloat() / totalBudget.toFloat()).coerceIn(0f, 1f) },
          modifier = Modifier.fillMaxWidth().height(8.dp),
          color = if (remainingBudget < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
      }
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      items(config.categories) { category ->
        val units = uiState.budgetAllocations[category.id] ?: 0
        val mult = uiState.costMultipliers[category.id] ?: 1.0
        val costPerUnit = (category.initialCostPerUnit * mult).toInt()
        val totalCatCost = units * costPerUnit
        val minRequired = uiState.minAllocations[category.id] ?: category.minAllocation

        Card(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(Modifier.weight(1f)) {
              Text(category.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("Cost/unit: AED $costPerUnit | Min required: $minRequired units", style = MaterialTheme.typography.bodySmall)
              Text("Allocated: $units units (AED $totalCatCost)", style = MaterialTheme.typography.bodyMedium)
              if (units < minRequired) {
                Text("Constraint violation: Below min required", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { viewModel.updateBudgetCategoryAllocation(category.id, -1, sessionId) },
                enabled = uiState.status == ChallengeStatus.RUNNING && units > 0
              ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease")
              }
              IconButton(
                onClick = { viewModel.updateBudgetCategoryAllocation(category.id, 1, sessionId) },
                enabled = uiState.status == ChallengeStatus.RUNNING
              ) {
                Icon(Icons.Default.Add, contentDescription = "Increase")
              }
            }
          }
        }
      }
    }
  }
}
