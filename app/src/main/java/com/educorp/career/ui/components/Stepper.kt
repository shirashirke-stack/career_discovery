package com.educorp.career.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun Stepper(
  value: Int,
  onValueChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  minValue: Int = 0,
  maxValue: Int = Int.MAX_VALUE,
  categoryName: String = "Units",
  enabled: Boolean = true
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = modifier
  ) {
    IconButton(
      onClick = { if (value > minValue) onValueChange(value - 1) },
      enabled = enabled && value > minValue,
      modifier = Modifier
        .sizeIn(minWidth = DesignTokens.minTouchTarget, minHeight = DesignTokens.minTouchTarget)
        .semantics { contentDescription = "Decrease $categoryName" }
    ) {
      Icon(Icons.Default.Remove, contentDescription = null)
    }

    Text(
      text = "$value",
      style = DesignTokens.typeBodyBold,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 8.dp)
    )

    IconButton(
      onClick = { if (value < maxValue) onValueChange(value + 1) },
      enabled = enabled && value < maxValue,
      modifier = Modifier
        .sizeIn(minWidth = DesignTokens.minTouchTarget, minHeight = DesignTokens.minTouchTarget)
        .semantics { contentDescription = "Increase $categoryName" }
    ) {
      Icon(Icons.Default.Add, contentDescription = null)
    }
  }
}
