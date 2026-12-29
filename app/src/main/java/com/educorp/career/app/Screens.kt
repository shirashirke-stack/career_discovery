package com.educorp.career.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.educorp.career.ai.AiSettingsScreen
import com.educorp.career.assessment.AssessmentScreen
import com.educorp.career.catalogue.CatalogueScreen
import com.educorp.career.challenges.ChallengeHubScreen
import com.educorp.career.core.*
import com.educorp.career.onboarding.*
import com.educorp.career.telemetry.QuestionnaireScreen
import com.educorp.career.telemetry.TelemetryViewerScreen
import org.koin.androidx.compose.koinViewModel

private val features = listOf("challenges", "telemetry", "assessment", "careers", "catalogue", "roadmap", "report", "voice", "ai_settings")

@Composable fun Page(title: String, content: @Composable ColumnScope.() -> Unit) =
  Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(title, style = MaterialTheme.typography.headlineMedium); content()
  }

@Composable fun Action(label: String, enabled: Boolean = true, onClick: () -> Unit) =
  Button(onClick, Modifier.fillMaxWidth(), enabled) { Text(label) }

@Composable fun AppNav(vm: SessionViewModel = koinViewModel()) {
  val nav = rememberNavController()
  val state by vm.state.collectAsStateWithLifecycle()
  val error by vm.error.collectAsStateWithLifecycle()
  NavHost(nav, "home") {
    composable("home") {
      HomeDashboard(
        state = state,
        error = error,
        onCreateProfile = vm::create,
        onConsent = vm::consent,
        onMove = vm::move,
        onDelete = vm::delete,
        onNavigate = { nav.navigate(it) }
      )
    }
    composable("catalogue") {
      CatalogueScreen(onNavigateBack = { nav.popBackStack() })
    }
    composable("challenges") {
      val sessionId = (state as? UiState.Ready)?.session?.id ?: "guest_session"
      ChallengeHubScreen(
        sessionId = sessionId,
        onNavigateBack = { nav.popBackStack() },
        onOpenQuestionnaire = { challengeId, challengeRunId ->
          nav.navigate("questionnaire/$challengeId/$challengeRunId")
        }
      )
    }
    composable("telemetry") {
      val sessionId = (state as? UiState.Ready)?.session?.id ?: "guest_session"
      TelemetryViewerScreen(sessionId = sessionId, onNavigateBack = { nav.popBackStack() })
    }
    composable("assessment") {
      val sessionId = (state as? UiState.Ready)?.session?.id ?: "guest_session"
      AssessmentScreen(sessionId = sessionId, onNavigateBack = { nav.popBackStack() })
    }
    composable("ai_settings") {
      AiSettingsScreen(onNavigateBack = { nav.popBackStack() })
    }
    composable(
      route = "questionnaire/{challengeId}/{challengeRunId}",
      arguments = listOf(
        navArgument("challengeId") { type = NavType.StringType },
        navArgument("challengeRunId") { type = NavType.StringType }
      )
    ) { backStackEntry ->
      val sessionId = (state as? UiState.Ready)?.session?.id ?: "guest_session"
      val challengeId = backStackEntry.arguments?.getString("challengeId") ?: ""
      val challengeRunId = backStackEntry.arguments?.getString("challengeRunId") ?: ""
      QuestionnaireScreen(
        sessionId = sessionId,
        challengeId = challengeId,
        challengeRunId = challengeRunId,
        onNavigateBack = { nav.popBackStack() }
      )
    }
    features.filter { it != "catalogue" && it != "challenges" && it != "telemetry" && it != "assessment" && it != "ai_settings" }.forEach { f ->
      composable(f) { Page(f.replaceFirstChar { it.uppercase() }) { Text("Nothing here yet. This feature is coming in a later phase.") } }
    }
  }
}

@Composable
private fun HomeDashboard(
  state: UiState,
  error: String?,
  onCreateProfile: (String, Stage, String) -> Unit,
  onConsent: (SessionEntity) -> Unit,
  onMove: (SessionEntity, SessionState) -> Unit,
  onDelete: () -> Unit,
  onNavigate: (String) -> Unit
) {
  Column(
    Modifier.fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .safeDrawingPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp)
      .padding(top = 18.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Box(
        Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
      }
      Column {
        Text("CAREER TARIQ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Find your direction", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF103D35))) {
      Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = Color(0xFF285A50), shape = RoundedCornerShape(50)) {
          Text(
            "YOUR CAREER COMPASS",
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFD8EEE8)
          )
        }
        Text("A future that fits you.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Text(
          "Discover your strengths, explore real career paths, and take your next step with confidence.",
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFD5E5DF)
        )
        Button(
          onClick = { onNavigate("catalogue") },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0CF84), contentColor = Color(0xFF352508))
        ) {
          Text("Explore careers", fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.width(8.dp))
          Icon(Icons.Default.Explore, contentDescription = null)
        }
      }
    }

    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }

    when (val current = state) {
      UiState.Loading -> Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
          CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
          Text("Getting your career space ready…", style = MaterialTheme.typography.bodyMedium)
        }
      }
      is UiState.Error -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Text(current.message, Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onErrorContainer)
      }
      is UiState.Ready -> {
        val session = current.session
        if (session == null) Welcome(onCreateProfile) else Progress(session, onConsent, onMove, onDelete)
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("Explore your path", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Tools to help you move forward", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      features.chunked(2).forEach { rowFeatures ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          rowFeatures.forEach { feature ->
            FeatureCard(feature, Modifier.weight(1f)) { onNavigate(feature) }
          }
          if (rowFeatures.size == 1) Spacer(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun FeatureCard(feature: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
  val (title, subtitle, icon) = when (feature) {
    "challenges" -> Triple("Challenges", "Try hands-on activities", Icons.Default.Psychology)
    "telemetry" -> Triple("Activity insights", "Review your activity", Icons.Default.Insights)
    "assessment" -> Triple("Your assessment", "Skills and career matches", Icons.Default.Assessment)
    "careers" -> Triple("Career paths", "Explore areas of work", Icons.Default.Work)
    "catalogue" -> Triple("Career catalogue", "Browse jobs and courses", Icons.Default.Explore)
    "roadmap" -> Triple("Your roadmap", "Plan your next steps", Icons.Default.Route)
    "report" -> Triple("Career report", "See your recommendations", Icons.Default.AutoAwesome)
    "voice" -> Triple("Voice reflection", "Share your thoughts", Icons.Default.Mic)
    else -> Triple("AI settings", "Personalize your experience", Icons.Default.Settings)
  }
  Card(
    onClick = onClick,
    modifier = modifier.heightIn(min = 142.dp),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Box(
        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      }
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Welcome(onCreateProfile: (String, Stage, String) -> Unit) {
  var name by rememberSaveable { mutableStateOf("") }
  var detail by rememberSaveable { mutableStateOf("") }
  var stage by rememberSaveable { mutableStateOf(Stage.SCHOOL) }
  var gradeMenuExpanded by remember { mutableStateOf(false) }
  val grades = remember { listOf("KG 1", "KG 2") + (1..12).map { "Grade $it" } }
  Card(shape = RoundedCornerShape(22.dp)) {
    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text("Start with you", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      Text("Create a profile to begin a career assessment. Your details stay on this phone.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Your name") }, singleLine = true)
      Text("Where are you in your journey?", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Stage.entries.forEach {
          FilterChip(stage == it, {
            stage = it
            detail = ""
            gradeMenuExpanded = false
          }, { Text(it.label) })
        }
      }
      if (stage == Stage.SCHOOL) {
        ExposedDropdownMenuBox(expanded = gradeMenuExpanded, onExpandedChange = { gradeMenuExpanded = it }) {
          OutlinedTextField(
            value = detail,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            label = { Text(stage.detail) },
            placeholder = { Text("Select class or grade") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradeMenuExpanded) }
          )
          ExposedDropdownMenu(expanded = gradeMenuExpanded, onDismissRequest = { gradeMenuExpanded = false }) {
            grades.forEach { grade ->
              DropdownMenuItem(
                text = { Text(grade) },
                onClick = { detail = grade; gradeMenuExpanded = false }
              )
            }
          }
        }
      } else {
        OutlinedTextField(detail, { detail = it }, Modifier.fillMaxWidth(), label = { Text(stage.detail) }, singleLine = true)
      }
      Button(
        onClick = { onCreateProfile(name, stage, detail) },
        enabled = name.isNotBlank() && detail.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
      ) { Text("Create my profile") }
    }
  }
}

@Composable private fun Progress(
  s: SessionEntity,
  onConsent: (SessionEntity) -> Unit,
  onMove: (SessionEntity, SessionState) -> Unit,
  onDelete: () -> Unit
) {
  var confirm by rememberSaveable { mutableStateOf(false) }
  Card(shape = RoundedCornerShape(22.dp)) {
    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Your career journey", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Text(
            "Status · " + (s.resume ?: s.state).name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Icon(Icons.Default.Route, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      }
      LinearProgressIndicator(
        progress = { Transitions.progress(s.resume ?: s.state) },
        modifier = Modifier.fillMaxWidth().height(8.dp),
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )
      when (s.state) {
        SessionState.CREATED -> {
          Text("Your profile and answers are stored only on this device and help us suggest careers. You can delete them at any time. If you are under 18, ask a parent or guardian to read this with you.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Button(onClick = { onConsent(s) }, modifier = Modifier.fillMaxWidth()) { Text("I agree and continue") }
        }
        SessionState.PAUSED, SessionState.FAILED -> Button(onClick = { onMove(s, s.resume!!) }, modifier = Modifier.fillMaxWidth()) { Text("Resume assessment") }
        SessionState.CANCELLED, SessionState.REPORT_READY, SessionState.DELETED -> {}
        else -> {
          Button(
            onClick = { onMove(s, if (s.state == SessionState.CONSENTED) SessionState.ONBOARDING else Transitions.next(s.state)!!) },
            modifier = Modifier.fillMaxWidth()
          ) { Text(if (s.state == SessionState.CONSENTED) "Start assessment" else "Continue your journey") }
          OutlinedButton(onClick = { onMove(s, SessionState.PAUSED) }, modifier = Modifier.fillMaxWidth()) { Text("Pause for now") }
        }
      }
      if (s.state !in listOf(SessionState.CANCELLED, SessionState.REPORT_READY)) {
        TextButton(onClick = { onMove(s, SessionState.CANCELLED) }) { Text("Cancel assessment") }
      }
      TextButton(onClick = { confirm = true }) { Text("Delete assessment") }
    }
  }
  if (confirm) AlertDialog(
    onDismissRequest = { confirm = false },
    confirmButton = { TextButton({ confirm = false; onDelete() }) { Text("Delete") } },
    dismissButton = { TextButton({ confirm = false }) { Text("Keep") } },
    title = { Text("Delete assessment?") },
    text = { Text("Your profile, consent and progress will be removed.") }
  )
}
