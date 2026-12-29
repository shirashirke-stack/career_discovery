package com.educorp.career.ai

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.json.Json

@Composable
fun AiInsightPanel(
  latestInsight: AiActionInsightEntity?,
  allInsights: List<AiActionInsightEntity>,
  isLoading: Boolean,
  modifier: Modifier = Modifier
) {
  var isExpanded by remember { mutableStateOf(true) }
  var activeTab by remember { mutableIntStateOf(0) } // 0 = Latest Insight, 1 = Insight Timeline

  if (latestInsight == null && !isLoading && allInsights.isEmpty()) return

  AnimatedVisibility(
    visible = true,
    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    modifier = modifier
  ) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
      Column(Modifier.fillMaxWidth().padding(16.dp)) {
        // Header Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Text("🤖", fontSize = 20.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column {
              Text(
                "NVIDIA AI Real-Time Insight",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
              if (latestInsight?.isOfflineFallback == true) {
                Text(
                  "AI insight unavailable — showing offline observation.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
              )
              Spacer(Modifier.width(8.dp))
              Text("Analyzing move...", style = MaterialTheme.typography.labelSmall)
              Spacer(Modifier.width(8.dp))
            }

            IconButton(onClick = { isExpanded = !isExpanded }, modifier = Modifier.size(32.dp)) {
              Icon(
                if (isExpanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = if (isExpanded) "Collapse" else "Expand"
              )
            }
          }
        }

        if (isExpanded) {
          Spacer(Modifier.height(8.dp))

          // Tab Row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surface),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            FilterChip(
              selected = activeTab == 0,
              onClick = { activeTab = 0 },
              label = { Text("Latest Action Insight", style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.weight(1f).padding(4.dp)
            )
            FilterChip(
              selected = activeTab == 1,
              onClick = { activeTab = 1 },
              label = { Text("Timeline (${allInsights.size})", style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.weight(1f).padding(4.dp)
            )
          }

          Spacer(Modifier.height(8.dp))

          if (activeTab == 0) {
            if (latestInsight != null) {
              SingleInsightCard(insight = latestInsight)
            } else if (isLoading) {
              Text(
                "Processing your move... Your game continues uninterrupted!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.heightIn(max = 200.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              itemsIndexed(allInsights.reversed()) { index, item ->
                Card(
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                ) {
                  Column(Modifier.padding(8.dp)) {
                    Text(
                      "Move #${allInsights.size - index}: ${item.actionType}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary
                    )
                    Text(item.observation, style = MaterialTheme.typography.bodySmall)
                    Text(item.insight, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SingleInsightCard(insight: AiActionInsightEntity) {
  val jsonFormatter = remember { Json { ignoreUnknownKeys = true } }
  val skills = remember(insight.skillsJson) {
    try {
      jsonFormatter.decodeFromString<List<ActionSkillEvidence>>(insight.skillsJson)
    } catch (_: Exception) {
      emptyList()
    }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(8.dp))
      .background(MaterialTheme.colorScheme.surface)
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text("👀 What I Observed:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
      Spacer(Modifier.width(8.dp))
      Text(insight.observation, style = MaterialTheme.typography.bodyMedium)
    }

    Text(
      insight.insight,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurface
    )

    if (skills.isNotEmpty()) {
      Spacer(Modifier.height(4.dp))
      Text("Demonstrated Skills:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        skills.forEach { s ->
          SuggestionChip(
            onClick = {},
            label = { Text("${s.name} • ${s.evidenceStrength}", style = MaterialTheme.typography.labelSmall) }
          )
        }
      }
    }

    if (insight.positiveFeedback.isNotBlank()) {
      Text("✨ ${insight.positiveFeedback}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
    }

    if (insight.growthSuggestion.isNotBlank()) {
      Text("🌱 ${insight.growthSuggestion}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
    }

    if (insight.nextPrompt.isNotBlank()) {
      Text("❓ ${insight.nextPrompt}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
    }
  }
}
