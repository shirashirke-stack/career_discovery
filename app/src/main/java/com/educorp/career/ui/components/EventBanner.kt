package com.educorp.career.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun EventBanner(
  title: String,
  message: String,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = DesignTokens.cornerCard,
    color = MaterialTheme.colorScheme.primaryContainer,
    modifier = modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.primary, DesignTokens.cornerCard)
      .semantics { liveRegion = LiveRegionMode.Polite }
  ) {
    Row(
      modifier = Modifier.padding(16.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Warning,
        contentDescription = "Alert",
        tint = MaterialTheme.colorScheme.primary
      )
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = DesignTokens.typeBodyBold, color = MaterialTheme.colorScheme.primary)
        Text(message, style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onPrimaryContainer)
      }
    }
  }
}
