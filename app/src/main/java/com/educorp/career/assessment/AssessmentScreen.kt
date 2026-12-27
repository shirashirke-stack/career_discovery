package com.educorp.career.assessment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  viewModel: AssessmentViewModel = koinViewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(sessionId) {
    viewModel.loadAssessment(sessionId)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Skill Inference & Career Hypotheses") },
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
            CircularProgressIndicator()
          }
        }
        is AssessmentUiState.Error -> {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(s.message, color = MaterialTheme.colorScheme.error)
          }
        }
        is AssessmentUiState.Success -> {
          AssessmentContentView(s.result)
        }
      }
    }
  }
}

@Composable
private fun AssessmentContentView(result: AssessmentResult) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Validation Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(
        containerColor = if (result.validation.isValid) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
      )
    ) {
      Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = if (result.validation.isValid) Icons.Default.CheckCircle else Icons.Default.Warning,
          contentDescription = null,
          tint = if (result.validation.isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.width(12.dp))
        Column {
          Text(
            if (result.validation.isValid) "Behaviour Telemetry Validated" else "Insufficient Activity Telemetry",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            "Confidence Modifier: ${(result.validation.confidenceModifier * 100).toInt()}%",
            style = MaterialTheme.typography.bodySmall
          )
          if (result.validation.reasonCodes.isNotEmpty()) {
            Text(
              "Codes: ${result.validation.reasonCodes.joinToString(", ")}",
              style = MaterialTheme.typography.labelSmall
            )
          }
        }
      }
    }

    // Inferred Skill Dimensions
    Text("Inferred Skill Taxonomy Scores", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    if (result.skillScores.isEmpty()) {
      Text("Complete interactive challenges to generate skill scores.", style = MaterialTheme.typography.bodyMedium)
    } else {
      result.skillScores.forEach { skill ->
        Card(modifier = Modifier.fillMaxWidth()) {
          Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(skill.skillName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("${skill.score.toInt()} / 100", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
              progress = { (skill.score / 100.0).toFloat().coerceIn(0f, 1f) },
              modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Confidence: ${(skill.confidence * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
              Text("Evidence: ${skill.evidenceCount} events | v${skill.ruleVersion}", style = MaterialTheme.typography.labelSmall)
            }
          }
        }
      }
    }

    Spacer(Modifier.height(8.dp))

    // Career Hypotheses Recommendations
    Text("Generated Career Hypotheses (Up to 3)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

    if (result.careerHypotheses.isEmpty()) {
      Text("No career hypotheses match the current activity evidence.", style = MaterialTheme.typography.bodyMedium)
    } else {
      result.careerHypotheses.forEachIndexed { index, hypothesis ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
          Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("#${index + 1} ${hypothesis.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              SuggestionChip(
                onClick = {},
                label = { Text("${hypothesis.matchPercentage}% Match", fontWeight = FontWeight.Bold) }
              )
            }
            Text("Domain: ${hypothesis.domain}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            Text("Specialization: ${hypothesis.specialization}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Text("Rationale: ${hypothesis.rationale}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Text("Pathway: ${hypothesis.qualificationPathway}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
