package com.educorp.career.assessment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.educorp.career.ui.components.*
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  onOpenRoadmap: () -> Unit = {},
  viewModel: AssessmentViewModel = koinViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var selectedWhyHypothesis by remember { mutableStateOf<CareerHypothesis?>(null) }

  LaunchedEffect(sessionId) {
    viewModel.loadAssessment(sessionId)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Assessment") },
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
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text("Putting your insights together...", style = DesignTokens.typeBody)
          }
        }
        is AssessmentUiState.Error -> {
          Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text("Couldn't create your report. Your answers are saved.", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(16.dp))
            Button(
              onClick = { viewModel.loadAssessment(sessionId) },
              shape = DesignTokens.cornerButton,
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
              Text("Try again", style = DesignTokens.typeBodyBold)
            }
          }
        }
        is AssessmentUiState.Success -> {
          AssessmentContentView(
            state = s,
            onWhyThisClick = { hypothesis -> selectedWhyHypothesis = hypothesis },
            onOpenRoadmap = onOpenRoadmap
          )
        }
      }
    }
  }

  if (selectedWhyHypothesis != null) {
    val h = selectedWhyHypothesis!!
    ModalBottomSheet(
      onDismissRequest = { selectedWhyHypothesis = null },
      shape = DesignTokens.cornerSheet,
      containerColor = MaterialTheme.colorScheme.surface
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Why ${h.title}?", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.onSurface)
          IconButton(onClick = { selectedWhyHypothesis = null }) {
            Icon(Icons.Default.Close, contentDescription = "Close")
          }
        }

        Text("Supporting Actions Taken:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.primary)
        Text(h.rationale, style = DesignTokens.typeBody)

        Text("What is still uncertain:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Requires testing further project leadership and team coordination scenarios across additional challenges.", style = DesignTokens.typeBody)

        Text("Qualification Pathway:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.primary)
        Text(h.qualificationPathway, style = DesignTokens.typeBodyBold)
      }
    }
  }
}

@Composable
private fun AssessmentContentView(
  state: AssessmentUiState.Success,
  onWhyThisClick: (CareerHypothesis) -> Unit,
  onOpenRoadmap: () -> Unit
) {
  val result = state.result
  val hypotheses = result.careerHypotheses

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
        title = "Your early signals"
      )

      Text(
        text = "Note: areas to explore, not a verdict.",
        style = DesignTokens.typeCaptionBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      if (hypotheses.isEmpty()) {
        InfoCard {
          Text("Play another challenge to see clearer signals", style = DesignTokens.typeBodyBold)
          Text("Complete all three interactive activities to generate detailed career hypotheses.", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      } else {
        hypotheses.take(3).forEach { hypothesis ->
          InfoCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = hypothesis.title,
                style = DesignTokens.typeSubtitle,
                color = MaterialTheme.colorScheme.onSurface
              )
              EvidenceLabel(
                gamesCount = if (state.gameAssessments.size > 1) state.gameAssessments.size else 1
              )
            }

            Text(
              text = "Action: ${hypothesis.rationale}",
              style = DesignTokens.typeBody,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedButton(
              onClick = { onWhyThisClick(hypothesis) },
              shape = DesignTokens.cornerButton,
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
              ),
              modifier = Modifier
                .align(Alignment.Start)
                .heightIn(min = DesignTokens.minTouchTarget)
            ) {
              Text("Why this?", style = DesignTokens.typeCaptionBold)
            }
          }
        }
      }
    }

    // Primary CTA Button Pinned at Bottom
    Button(
      onClick = onOpenRoadmap,
      shape = DesignTokens.cornerButton,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = DesignTokens.minTouchTarget)
    ) {
      Text("Build my roadmap", style = DesignTokens.typeBodyBold)
    }
  }
}
