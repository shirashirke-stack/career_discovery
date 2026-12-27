package com.educorp.career.telemetry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class TelemetryViewerViewModel(
  private val repository: TelemetryRepository
) : ViewModel() {

  private val _events = MutableStateFlow<List<TelemetryEvent>>(emptyList())
  val events: StateFlow<List<TelemetryEvent>> = _events

  private val _responses = MutableStateFlow<List<QuestionnaireResponseEntity>>(emptyList())
  val responses: StateFlow<List<QuestionnaireResponseEntity>> = _responses

  fun loadData(sessionId: String) {
    viewModelScope.launch {
      _events.value = repository.getEventsBySession(sessionId)
      _responses.value = repository.getQuestionnaireResponsesBySession(sessionId)
    }
  }

  fun deleteTelemetry(sessionId: String) {
    viewModelScope.launch {
      repository.deleteTelemetryForSession(sessionId)
      _events.value = emptyList()
      _responses.value = emptyList()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelemetryViewerScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  viewModel: TelemetryViewerViewModel = koinViewModel()
) {
  val events by viewModel.events.collectAsStateWithLifecycle()
  val responses by viewModel.responses.collectAsStateWithLifecycle()
  var showDeleteDialog by remember { mutableStateOf(false) }

  LaunchedEffect(sessionId) {
    viewModel.loadData(sessionId)
  }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Delete Telemetry Data?") },
      text = { Text("All captured activity interactions and post-game responses for this session will be permanently deleted.") },
      confirmButton = {
        TextButton(onClick = {
          viewModel.deleteTelemetry(sessionId)
          showDeleteDialog = false
        }) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
      }
    )
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Behaviour Telemetry Log") },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { showDeleteDialog = true }) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Telemetry", tint = MaterialTheme.colorScheme.error)
          }
        }
      )
    }
  ) { padding ->
    Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
      Text(
        "Session ID: $sessionId",
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold
      )
      Spacer(Modifier.height(8.dp))

      Text(
        "Post-Game Responses (${responses.size}):",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
      )

      responses.forEach { r ->
        Card(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
          Column(Modifier.padding(8.dp)) {
            Text("Challenge: ${r.challengeId} | Rating: ${r.satisfactionRating}★", style = MaterialTheme.typography.labelSmall)
            Text("Strategy: ${r.strategyDescription}", style = MaterialTheme.typography.bodySmall)
            Text("Adaptation: ${r.adaptReasoning}", style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      Spacer(Modifier.height(8.dp))
      Text(
        "Captured Interactivity Events (${events.size}):",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
      )

      if (events.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text("No telemetry events logged yet.")
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(vertical = 8.dp)
        ) {
          items(events, key = { it.eventId }) { event ->
            Card(modifier = Modifier.fillMaxWidth()) {
              Column(Modifier.padding(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("#${event.sequenceNumber} [${event.eventType}]", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                  Text("${event.elapsedMs / 1000}s", style = MaterialTheme.typography.labelSmall)
                }
                Text("Payload: ${event.payload}", style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }
    }
  }
}
