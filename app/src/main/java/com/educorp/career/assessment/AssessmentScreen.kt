package com.educorp.career.assessment

import androidx.compose.foundation.BorderStroke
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
        title = { Text("Your early signals", style = DesignTokens.typeSubtitle) },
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
        Text(formatEvidenceText(h.rationale), style = DesignTokens.typeBody)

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
      .padding(top = 16.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Scrollable Cards List
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      StepHeader(
        stepNumber = 3,
        title = "Your early signals"
      )

      Text(
        text = "These are areas to explore, not a verdict.",
        style = DesignTokens.typeCaptionBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      if (hypotheses.isEmpty()) {
        InfoCard {
          Text("Play another challenge to see clearer signals", style = DesignTokens.typeBodyBold)
          Text("Evidence is still limited — complete all 3 interactive activities to generate detailed gameplay evidence.", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      } else {
        hypotheses.take(3).forEach { hypothesis ->
          Card(
            shape = DesignTokens.cornerCard,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              // 1. Career Title
              Text(
                text = hypothesis.title,
                style = DesignTokens.typeSubtitle,
                color = MaterialTheme.colorScheme.onSurface
              )

              // 2. Evidence Badge (Below title, sized to content on single line)
              EvidenceLabel(
                gamesCount = if (state.gameAssessments.size > 1) state.gameAssessments.size else 1
              )

              // 3. Evidence Sentence (Clean concrete action, mapped enums)
              Text(
                text = formatEvidenceText(hypothesis.rationale),
                style = DesignTokens.typeBody,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              // 4. "Why this?" Button (Accent outline, min 48dp touch target)
              OutlinedButton(
                onClick = { onWhyThisClick(hypothesis) },
                shape = DesignTokens.cornerButton,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                  .align(Alignment.Start)
                  .heightIn(min = DesignTokens.minTouchTarget)
              ) {
                Text("Why this?", style = DesignTokens.typeBodyBold)
              }
            }
          }
        }
      }
    }

    // Pinned Bottom Primary Button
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

private fun formatEvidenceText(text: String): String {
  if (text.isBlank() || text.contains("Strong alignment with required skills", ignoreCase = true)) {
    return "Evidence is still limited — complete all 3 interactive activities to generate detailed gameplay evidence."
  }

  var formatted = text
    .replace("ATTENTION_TO_CONSTRAINTS", "staying within limits")
    .replace("RESOURCE_ALLOCATION", "budget management")
    .replace("SPATIAL_REASONING", "spatial planning")
    .replace("PRIORITIZATION", "prioritizing tasks")
    .replace("CRISIS_RESPONSE", "handling emergencies")
    .replace("TIME_MANAGEMENT", "managing time")
    .replace("OPTIMIZATION", "optimizing layout")
    .replace("DECISION_MAKING", "making decisions")
    .replace("ADAPTABILITY", "adapting to changes")
    .replace("PLANNING", "planning")

  if (formatted.startsWith("Action:", ignoreCase = true)) {
    formatted = formatted.substring(7).trim()
  }

  return formatted
}
