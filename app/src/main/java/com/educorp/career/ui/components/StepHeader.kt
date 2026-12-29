package com.educorp.career.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StepHeader(
  stepNumber: Int, // 1 to 4 (or 0 for intro)
  title: String,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    if (stepNumber in 1..4) {
      Row(
        modifier = Modifier.fillMaxWidth().height(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        for (i in 1..4) {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(DesignTokens.cornerProgressBar)
              .background(
                if (i <= stepNumber) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
              )
          )
        }
      }
      Text(
        text = "Step $stepNumber of 4",
        style = DesignTokens.typeCaptionBold,
        color = MaterialTheme.colorScheme.primary
      )
    }

    Text(
      text = title,
      style = DesignTokens.typeTitle,
      color = MaterialTheme.colorScheme.onBackground
    )
  }
}
