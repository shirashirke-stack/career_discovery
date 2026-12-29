package com.educorp.career.roadmap

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.educorp.career.assessment.AssessmentResult
import com.educorp.career.assessment.AssessmentUiState
import com.educorp.career.assessment.AssessmentViewModel
import com.educorp.career.ui.components.*
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  onOpenCatalogue: () -> Unit,
  viewModel: AssessmentViewModel = koinViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var isSaved by remember { mutableStateOf(false) }

  LaunchedEffect(sessionId) {
    viewModel.loadAssessment(sessionId)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Roadmap") },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { padding ->
    Box(Modifier.padding(padding).fillMaxSize()) {
      when (val s = uiState) {
        AssessmentUiState.Loading -> {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        }
        is AssessmentUiState.Error -> {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(s.message, color = MaterialTheme.colorScheme.error)
          }
        }
        is AssessmentUiState.Success -> {
          RoadmapContentView(
            result = s.result,
            isSaved = isSaved,
            onSaveRoadmap = { isSaved = true },
            onOpenCatalogue = onOpenCatalogue
          )
        }
      }
    }
  }
}

@Composable
private fun RoadmapContentView(
  result: AssessmentResult,
  isSaved: Boolean,
  onSaveRoadmap: () -> Unit,
  onOpenCatalogue: () -> Unit
) {
  val careerTitle = result.careerHypotheses.firstOrNull()?.title ?: "Engineering & Design"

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
        stepNumber = 4,
        title = careerTitle
      )

      InfoCard {
        Text("This month", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
        Text("Try a mini project: Design a 3D park layout or model workspace using free CAD tools.", style = DesignTokens.typeBody)
      }

      InfoCard {
        Text("This year", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
        Text("Build key subjects: Advanced Mathematics, Computer Science, & Design Principles.", style = DesignTokens.typeBody)
      }

      InfoCard {
        Text("Later", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
        Text("Explore degrees: ${result.careerHypotheses.firstOrNull()?.qualificationPathway ?: "Pursue a Bachelor's Degree in Engineering or Design."}", style = DesignTokens.typeBody)
      }

      InfoCard {
        Text("Check in", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
        Text("Talk to a counsellor to review your gameplay evidence and explore university programs.", style = DesignTokens.typeBody)
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = onSaveRoadmap,
        shape = DesignTokens.cornerButton,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = DesignTokens.minTouchTarget)
      ) {
        Text(if (isSaved) "Roadmap saved ✓" else "Save roadmap", style = DesignTokens.typeBodyBold)
      }

      OutlinedButton(
        onClick = onOpenCatalogue,
        shape = DesignTokens.cornerButton,
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = DesignTokens.minTouchTarget)
      ) {
        Text("Explore another area", style = DesignTokens.typeBodyBold)
      }
    }
  }
}
