package com.educorp.career.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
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
      when (val s = state) {
        UiState.Loading -> Page("Loading") { CircularProgressIndicator() }
        is UiState.Error -> Page("Something went wrong") { Text(s.message) }
        is UiState.Ready -> Page("Career Roadmap") {
          error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
          val session = s.session
          if (session == null) Welcome(vm) else Progress(session, vm)
          features.forEach { f ->
            val label = if (f == "ai_settings") "AI Settings" else f.replaceFirstChar { it.uppercase() }
            TextButton({ nav.navigate(f) }) { Text(label) }
          }
        }
      }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Welcome(vm: SessionViewModel) {
  var name by rememberSaveable { mutableStateOf("") }
  var detail by rememberSaveable { mutableStateOf("") }
  var stage by rememberSaveable { mutableStateOf(Stage.SCHOOL) }
  var gradeMenuExpanded by remember { mutableStateOf(false) }
  val grades = remember { listOf("KG 1", "KG 2") + (1..12).map { "Grade $it" } }
  Text("Create a profile to start your assessment. It stays on this phone.")
  OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Name") })
  Stage.entries.forEach {
    FilterChip(stage == it, {
      stage = it
      detail = ""
      gradeMenuExpanded = false
    }, { Text(it.label) })
  }
  if (stage == Stage.SCHOOL) {
    ExposedDropdownMenuBox(
      expanded = gradeMenuExpanded,
      onExpandedChange = { gradeMenuExpanded = it }
    ) {
      OutlinedTextField(
        value = detail,
        onValueChange = {},
        readOnly = true,
        modifier = Modifier.menuAnchor().fillMaxWidth(),
        label = { Text(stage.detail) },
        placeholder = { Text("Select class or grade") },
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradeMenuExpanded) }
      )
      ExposedDropdownMenu(
        expanded = gradeMenuExpanded,
        onDismissRequest = { gradeMenuExpanded = false }
      ) {
        grades.forEach { grade ->
          DropdownMenuItem(
            text = { Text(grade) },
            onClick = {
              detail = grade
              gradeMenuExpanded = false
            }
          )
        }
      }
    }
  } else {
    OutlinedTextField(detail, { detail = it }, Modifier.fillMaxWidth(), label = { Text(stage.detail) })
  }
  Action("Create profile", name.isNotBlank() && detail.isNotBlank()) { vm.create(name, stage, detail) }
}

@Composable private fun Progress(s: SessionEntity, vm: SessionViewModel) {
  var confirm by rememberSaveable { mutableStateOf(false) }
  Text("Status: " + s.state.name.lowercase().replace('_', ' '))
  LinearProgressIndicator({ Transitions.progress(s.resume ?: s.state) }, Modifier.fillMaxWidth())
  when (s.state) {
    SessionState.CREATED -> {
      Text("Your name, education details and answers are stored only on this device, to suggest careers. You can delete them at any time. If you are under 18, ask a parent or guardian to read this with you.")
      Action("I agree") { vm.consent(s) }
    }
    SessionState.PAUSED, SessionState.FAILED -> Action("Resume assessment") { vm.move(s, s.resume!!) }
    SessionState.CANCELLED, SessionState.REPORT_READY, SessionState.DELETED -> {}
    else -> {
      Action(if (s.state == SessionState.CONSENTED) "Start assessment" else "Complete this step (demo)") { vm.move(s, Transitions.next(s.state)!!) }
      OutlinedButton({ vm.move(s, SessionState.PAUSED) }) { Text("Pause") }
    }
  }
  if (s.state !in listOf(SessionState.CANCELLED, SessionState.REPORT_READY)) TextButton({ vm.move(s, SessionState.CANCELLED) }) { Text("Cancel assessment") }
  TextButton({ confirm = true }) { Text("Delete assessment") }
  if (confirm) AlertDialog({ confirm = false },
    confirmButton = { TextButton({ confirm = false; vm.delete() }) { Text("Delete") } },
    dismissButton = { TextButton({ confirm = false }) { Text("Keep") } },
    title = { Text("Delete assessment?") }, text = { Text("Your profile, consent and progress will be removed.") })
}
