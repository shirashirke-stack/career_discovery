package com.educorp.career.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object DesignTokens {
  // Spacing: 4, 8, 16, 24, 32dp ONLY
  val space4 = 4.dp
  val space8 = 8.dp
  val space16 = 16.dp
  val space24 = 24.dp
  val space32 = 32.dp

  // Touch Target: Minimum 48dp
  val minTouchTarget = 48.dp

  // Corners: 12dp for buttons & cards, 8dp for grid cells, 4dp for progress bars
  val cornerCard = RoundedCornerShape(12.dp)
  val cornerButton = RoundedCornerShape(12.dp)
  val cornerGridCell = RoundedCornerShape(8.dp)
  val cornerProgressBar = RoundedCornerShape(4.dp)
  val cornerSheet = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

  // Typography: 12, 14, 18, 24sp in Regular & Bold ONLY
  val typeTitle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
  val typeSubtitle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
  val typeBody = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal)
  val typeBodyBold = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
  val typeCaption = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal)
  val typeCaptionBold = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold)

  // Colors: Strict Light & Dark Theme Tokens
  val LightBackground = Color(0xFFF8FAFC)
  val LightSurface = Color(0xFFF1F5F9)
  val LightOutline = Color(0xFFCBD5E1)
  val LightText = Color(0xFF0F172A)
  val LightSecondaryText = Color(0xFF475569)
  val LightAccent = Color(0xFF0F766E)
  val LightTextOnAccent = Color(0xFFFFFFFF)

  val DarkBackground = Color(0xFF0F172A)
  val DarkSurface = Color(0xFF334155)
  val DarkOutline = Color(0xFF475569)
  val DarkText = Color(0xFFF8FAFC)
  val DarkSecondaryText = Color(0xFFCBD5E1)
  val DarkAccent = Color(0xFF2DD4BF)
  val DarkTextOnAccent = Color(0xFF0F172A)

  fun colorScheme(isDark: Boolean): ColorScheme {
    return if (isDark) {
      darkColorScheme(
        background = DarkBackground,
        surface = DarkSurface,
        surfaceVariant = DarkSurface,
        outline = DarkOutline,
        primary = DarkAccent,
        onPrimary = DarkTextOnAccent,
        primaryContainer = DarkSurface,
        onPrimaryContainer = DarkText,
        secondary = DarkAccent,
        onSecondary = DarkTextOnAccent,
        secondaryContainer = DarkSurface,
        onSecondaryContainer = DarkText,
        onBackground = DarkText,
        onSurface = DarkText,
        onSurfaceVariant = DarkSecondaryText
      )
    } else {
      lightColorScheme(
        background = LightBackground,
        surface = LightSurface,
        surfaceVariant = LightSurface,
        outline = LightOutline,
        primary = LightAccent,
        onPrimary = LightTextOnAccent,
        primaryContainer = LightSurface,
        onPrimaryContainer = LightText,
        secondary = LightAccent,
        onSecondary = LightTextOnAccent,
        secondaryContainer = LightSurface,
        onSecondaryContainer = LightText,
        onBackground = LightText,
        onSurface = LightText,
        onSurfaceVariant = LightSecondaryText
      )
    }
  }
}
