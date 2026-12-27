package com.educorp.career.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.androidx.compose.koinViewModel

data class AiSettingsUiState(
  val isAiEnabled: Boolean = false,
  val hasApiKey: Boolean = false,
  val statusMessage: String = ""
)

class AiSettingsViewModel(
  private val keystoreManager: KeystoreManager
) : ViewModel() {

  private val _uiState = MutableStateFlow(AiSettingsUiState())
  val uiState: StateFlow<AiSettingsUiState> = _uiState

  init {
    loadSettings()
  }

  fun loadSettings() {
    val enabled = keystoreManager.isAiEnabled()
    val apiKey = keystoreManager.getApiKey()
    _uiState.value = AiSettingsUiState(
      isAiEnabled = enabled,
      hasApiKey = !apiKey.isNullOrBlank(),
      statusMessage = if (enabled && !apiKey.isNullOrBlank()) "NVIDIA Nemotron AI active" else "AI disabled (using deterministic local templates)"
    )
  }

  fun toggleAi(enabled: Boolean) {
    keystoreManager.setAiEnabled(enabled)
    loadSettings()
  }

  fun saveApiKey(apiKey: String) {
    keystoreManager.saveApiKey(apiKey.trim())
    loadSettings()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSettingsScreen(
  onNavigateBack: () -> Unit,
  viewModel: AiSettingsViewModel = koinViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var apiKeyInput by remember { mutableStateOf("") }
  var showKeySavedMessage by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("NVIDIA Nemotron AI Settings") },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .padding(padding)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Privacy & Safety Notice", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          }
          Spacer(Modifier.height(8.dp))
          Text(
            "Remote AI (NVIDIA Nemotron) is optional and disabled by default. " +
                "When enabled, only non-sensitive challenge summaries are sent over encrypted HTTPS. " +
                "Personal data and scoring calculations always remain on this device. " +
                "If AI is offline or disabled, local fallback templates are used automatically.",
            style = MaterialTheme.typography.bodySmall
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("Enable Remote NVIDIA AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Text(uiState.statusMessage, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
          checked = uiState.isAiEnabled,
          onCheckedChange = { viewModel.toggleAi(it) }
        )
      }

      HorizontalDivider()

      Text("Development Credentials", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(
        "Enter your user-configured NVIDIA API Key. Keys are encrypted using hardware-backed Android Keystore (AES-GCM-256) and never embedded in the app build.",
        style = MaterialTheme.typography.bodySmall
      )

      OutlinedTextField(
        value = apiKeyInput,
        onValueChange = { apiKeyInput = it },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("NVIDIA API Key (nvapi-...)") },
        visualTransformation = PasswordVisualTransformation(),
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        singleLine = true
      )

      Button(
        onClick = {
          viewModel.saveApiKey(apiKeyInput)
          apiKeyInput = ""
          showKeySavedMessage = true
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = apiKeyInput.isNotBlank()
      ) {
        Text("Save API Key to Android Keystore")
      }

      if (showKeySavedMessage) {
        Text("API Key saved securely in Android Keystore!", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
      }

      if (uiState.hasApiKey) {
        Text("Status: Key is stored in Android Keystore.", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
      }
    }
  }
}
