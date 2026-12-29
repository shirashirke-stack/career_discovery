package com.educorp.career.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.educorp.career.ai.ActionSkillEvidence
import com.educorp.career.ai.AiActionInsightEntity
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiInsightCard(
  latestInsight: AiActionInsightEntity?,
  allInsights: List<AiActionInsightEntity>,
  isLoading: Boolean,
  modifier: Modifier = Modifier
) {
  var showBottomSheet by remember { mutableStateOf(false) }

  if (latestInsight == null && !isLoading && allInsights.isEmpty()) return

  InfoCard(
    onClick = { showBottomSheet = true },
    modifier = modifier
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary
        )
        EvidenceLabel(gamesCount = allInsights.size.coerceAtLeast(1))
        if (latestInsight?.isOfflineFallback == true) {
          Text("Offline insight", style = DesignTokens.typeCaption, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          strokeWidth = 2.dp,
          color = MaterialTheme.colorScheme.primary
        )
      }
    }

    if (latestInsight != null) {
      Text(
        text = latestInsight.nextPrompt.ifBlank { latestInsight.insight },
        style = DesignTokens.typeBodyBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "Tap to view full insight & timeline (${allInsights.size} moves) >",
        style = DesignTokens.typeCaption,
        color = MaterialTheme.colorScheme.primary
      )
    } else if (isLoading) {
      Text(
        text = "Analyzing your move...",
        style = DesignTokens.typeBody,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }

  if (showBottomSheet) {
    ModalBottomSheet(
      onDismissRequest = { showBottomSheet = false },
      shape = DesignTokens.cornerSheet,
      containerColor = MaterialTheme.colorScheme.surface
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("AI Insight Detail & Timeline", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.onSurface)
          IconButton(onClick = { showBottomSheet = false }) {
            Icon(Icons.Default.Close, contentDescription = "Close")
          }
        }

        if (latestInsight != null) {
          InfoCard {
            Text("Observed:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.primary)
            Text(latestInsight.observation, style = DesignTokens.typeBody)
            Spacer(Modifier.height(4.dp))
            Text("Insight:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.primary)
            Text(latestInsight.insight, style = DesignTokens.typeBodyBold)
            if (latestInsight.positiveFeedback.isNotBlank()) {
              Text("✨ ${latestInsight.positiveFeedback}", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.primary)
            }
            if (latestInsight.growthSuggestion.isNotBlank()) {
              Text("🌱 ${latestInsight.growthSuggestion}", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }

        Text("Action History Timeline (${allInsights.size})", style = DesignTokens.typeSubtitle)

        LazyColumn(
          modifier = Modifier.heightIn(max = 280.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          itemsIndexed(allInsights.reversed()) { idx, item ->
            InfoCard {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Move #${allInsights.size - idx}: ${item.actionType}", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.primary)
                EvidenceLabel(gamesCount = 1, evidenceText = "Early sign")
              }
              Text(item.observation, style = DesignTokens.typeBody)
              Text(item.insight, style = DesignTokens.typeBodyBold)
            }
          }
        }
      }
    }
  }
}
