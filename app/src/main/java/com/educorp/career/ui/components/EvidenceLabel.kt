package com.educorp.career.ui.components

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun EvidenceLabel(
  modifier: Modifier = Modifier,
  gamesCount: Int = 1,
  evidenceText: String? = null
) {
  val labelText = evidenceText ?: if (gamesCount > 1) "Seen in $gamesCount games" else "Early sign"

  SuggestionChip(
    onClick = {},
    label = {
      Text(
        text = labelText,
        style = DesignTokens.typeCaptionBold,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        softWrap = false
      )
    },
    shape = DesignTokens.cornerCard,
    colors = SuggestionChipDefaults.suggestionChipColors(
      containerColor = MaterialTheme.colorScheme.primaryContainer
    ),
    border = SuggestionChipDefaults.suggestionChipBorder(
      enabled = true,
      borderColor = MaterialTheme.colorScheme.primary
    ),
    modifier = modifier.wrapContentWidth()
  )
}
