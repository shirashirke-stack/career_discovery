package com.educorp.career.assessment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.educorp.career.ai.CumulativeAssessmentReport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CumulativeReportScreen(
  report: CumulativeAssessmentReport,
  onNavigateBack: () -> Unit
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Cumulative Multi-Game Assessment") },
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
      // Header Summary Card
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(Modifier.padding(16.dp)) {
          Text("Cumulative Assessment Profile", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
          Text("${report.studentGrade} (Age ${report.studentAge})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Spacer(Modifier.height(4.dp))
          Text(report.overallSummary, style = MaterialTheme.typography.bodyMedium)
        }
      }

      // Skill Evidence Matrix
      Text("Cross-Game Skill Evidence Matrix", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      report.skillMatrix.forEach { item ->
        Card(modifier = Modifier.fillMaxWidth()) {
          Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(item.skillName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Badge { Text(item.overallRating) }
            }
            Spacer(Modifier.height(6.dp))
            Text("• Scene Builder: ${item.sceneBuilderEvidence}", style = MaterialTheme.typography.bodySmall)
            Text("• Budget Manager: ${item.budgetManagerEvidence}", style = MaterialTheme.typography.bodySmall)
            Text("• Emergency Dispatch: ${item.thirdGameEvidence}", style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      // Strengths & Growth Areas
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.weight(1f)) {
          Column(Modifier.padding(12.dp)) {
            Text("Top Demonstrated Strengths", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            report.topStrengths.forEach { s ->
              Text("• $s", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
            }
          }
        }
        Card(modifier = Modifier.weight(1f)) {
          Column(Modifier.padding(12.dp)) {
            Text("Development Opportunities", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(6.dp))
            report.developmentAreas.forEach { d ->
              Text("• $d", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
            }
          }
        }
      }

      // Recommended Career Options
      if (report.recommendedCareers.isNotEmpty()) {
        Text("Consolidated Career Exploration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        report.recommendedCareers.forEach { career ->
          Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
              Text(career.careerArea, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
              Text("Observed Skills: ${career.relevantObservedSkills.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
              Spacer(Modifier.height(4.dp))
              Text(career.rationale, style = MaterialTheme.typography.bodyMedium)
              if (career.validationActivities.isNotEmpty()) {
                Text("Validation Task: ${career.validationActivities.first()}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}
