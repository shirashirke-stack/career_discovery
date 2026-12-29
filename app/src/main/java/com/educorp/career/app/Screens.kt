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
import com.educorp.career.roadmap.RoadmapScreen
import com.educorp.career.telemetry.QuestionnaireScreen
import com.educorp.career.telemetry.TelemetryViewerScreen
import com.educorp.career.ui.components.*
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
        UiState.Loading -> Page("Loading") { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
        is UiState.Error -> Page("Something went wrong") { Text(s.message, color = MaterialTheme.colorScheme.error) }
        is UiState.Ready -> HomeScreen(
          session = s.session,
          vm = vm,
          onStartFirstChallenge = { nav.navigate("challenges") },
          onNavigateTo = { route -> nav.navigate(route) }
        )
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
      AssessmentScreen(
        sessionId = sessionId,
        onNavigateBack = { nav.popBackStack() },
        onOpenRoadmap = { nav.navigate("roadmap") }
      )
    }
    composable("roadmap") {
      val sessionId = (state as? UiState.Ready)?.session?.id ?: "guest_session"
      RoadmapScreen(
        sessionId = sessionId,
        onNavigateBack = { nav.popBackStack() },
        onOpenCatalogue = { nav.navigate("catalogue") }
      )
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
        onNavigateBack = { nav.navigate("assessment") }
      )
    }
    features.filter { it != "catalogue" && it != "challenges" && it != "telemetry" && it != "assessment" && it != "roadmap" && it != "ai_settings" }.forEach { f ->
      composable(f) { Page(f.replaceFirstChar { it.uppercase() }) { Text("Nothing here yet. This feature is coming in a later phase.") } }
    }
  }
}
