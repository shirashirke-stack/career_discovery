package com.educorp.career.assessment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educorp.career.ai.*
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameReportScreen(
  assessment: GameAssessmentEntity,
  actionInsights: List<AiActionInsightEntity>,
  onNavigateBack: () -> Unit
) {
  val jsonFormatter = remember { Json { ignoreUnknownKeys = true } }

  val skills = remember(assessment.skillsJson) {
    try { jsonFormatter.decodeFromString<List<SkillAssessmentItem>>(assessment.skillsJson) } catch (_: Exception) { emptyList() }
  }
  val strongPoints = remember(assessment.strongPointsJson) {
    try { jsonFormatter.decodeFromString<List<String>>(assessment.strongPointsJson) } catch (_: Exception) { emptyList() }
  }
  val devAreas = remember(assessment.developmentAreasJson) {
    try { jsonFormatter.decodeFromString<List<String>>(assessment.developmentAreasJson) } catch (_: Exception) { emptyList() }
  }
  val recommendations = remember(assessment.recommendationsJson) {
    try { jsonFormatter.decodeFromString<List<String>>(assessment.recommendationsJson) } catch (_: Exception) { emptyList() }
  }
  val careers = remember(assessment.careerExplorationJson) {
    try { jsonFormatter.decodeFromString<List<CareerExplorationItem>>(assessment.careerExplorationJson) } catch (_: Exception) { emptyList() }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Interactive Game Assessment Report") },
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
      // Profile Header Card
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(Modifier.padding(16.dp)) {
          Text("Student Profile", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
          Text("${assessment.studentGrade} (Age ${assessment.studentAge})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
          Spacer(Modifier.height(4.dp))
          Text("Activity: ${assessment.gameId.replace('_', ' ').replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.bodyMedium)
          Text("Completed: Action-based telemetry evaluation", style = MaterialTheme.typography.labelSmall)
        }
      }

      // Summary Card
      Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
          Text("Activity Performance Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          Spacer(Modifier.height(6.dp))
          Text(assessment.overallSummary, style = MaterialTheme.typography.bodyMedium)
        }
      }

      // Demonstrated Skills
      if (skills.isNotEmpty()) {
        Text("Demonstrated Skills & Evidence", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        skills.forEach { skill ->
          Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(skill.skillName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Badge { Text("Confidence: ${skill.confidenceLevel}") }
              }
              Spacer(Modifier.height(4.dp))
              Text("Evidence: ${skill.evidence}", style = MaterialTheme.typography.bodySmall)
              Text(skill.explanation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }

      // Strengths & Growth Areas
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Strengths
        Card(modifier = Modifier.weight(1f)) {
          Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(4.dp))
              Text("Strengths", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            strongPoints.forEach { point ->
              Text("• $point", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
            }
          }
        }

        // Areas to Develop
        Card(modifier = Modifier.weight(1f)) {
          Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
              Spacer(Modifier.width(4.dp))
              Text("Areas to Develop", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            devAreas.forEach { area ->
              Text("• $area", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
            }
          }
        }
      }

      // Practical Learning Recommendations
      if (recommendations.isNotEmpty()) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), modifier = Modifier.fillMaxWidth()) {
          Column(Modifier.padding(16.dp)) {
            Text("Practical Learning Recommendations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            recommendations.forEachIndexed { i, rec ->
              Text("${i + 1}. $rec", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
            }
          }
        }
      }

      // Career Exploration Options
      if (careers.isNotEmpty()) {
        Text("Exploratory Career Areas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        careers.forEach { c ->
          Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
              Text(c.careerArea, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
              Text("Observed Skills: ${c.relevantObservedSkills.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
              Spacer(Modifier.height(4.dp))
              Text(c.rationale, style = MaterialTheme.typography.bodyMedium)
              Text("Validation Activity: ${c.validationActivities.firstOrNull() ?: ""}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // Action Timeline Section
      if (actionInsights.isNotEmpty()) {
        Text("Action Insight Timeline (${actionInsights.size} Moves)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        actionInsights.forEachIndexed { idx, ins ->
          Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
              Text("Move #${idx + 1}: ${ins.actionType}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
              Text("Observation: ${ins.observation}", style = MaterialTheme.typography.bodySmall)
              Text("AI Insight: ${ins.insight}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
          }
        }
      }
    }
  }
}
