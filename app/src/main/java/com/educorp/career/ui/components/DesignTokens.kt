package com.educorp.career.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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

  // Corners: 12dp for buttons & cards, 18dp medium, 26dp large for hero cards, 8dp for grid cells, 4dp for progress bars
  val cornerCard = RoundedCornerShape(18.dp)
  val cornerButton = RoundedCornerShape(14.dp)
  val cornerGridCell = RoundedCornerShape(8.dp)
  val cornerProgressBar = RoundedCornerShape(4.dp)
  val cornerSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

  // Typography: 12, 14, 18, 24sp in Regular & Bold ONLY
  val typeTitle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
  val typeSubtitle = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
  val typeBody = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal)
  val typeBodyBold = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
  val typeCaption = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal)
  val typeCaptionBold = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold)

  // Color Tokens (Career Tariq Accent Colors: #0F766E in Light, #2DD4BF in Dark)
  val LightBackground = Color(0xFFF7F8F5)
  val LightSurface = Color(0xFFFFFEFB)
  val LightSurfaceVariant = Color(0xFFEEF1EC)
  val LightOutline = Color(0xFFCBD5E1)
  val LightText = Color(0xFF1B2421)
  val LightSecondaryText = Color(0xFF4D5B56)
  val LightAccent = Color(0xFF0F766E)
  val LightTextOnAccent = Color(0xFFFFFFFF)

  val DarkBackground = Color(0xFF101A19)
  val DarkSurface = Color(0xFF172321)
  val DarkSurfaceVariant = Color(0xFF253330)
  val DarkOutline = Color(0xFF475569)
  val DarkText = Color(0xFFE6EFEC)
  val DarkSecondaryText = Color(0xFFB7C7C2)
  val DarkAccent = Color(0xFF2DD4BF)
  val DarkTextOnAccent = Color(0xFF0F172A)

  fun colorScheme(isDark: Boolean): ColorScheme {
    return if (isDark) {
      darkColorScheme(
        primary = DarkAccent,
        onPrimary = DarkTextOnAccent,
        primaryContainer = Color(0xFF164D43),
        onPrimaryContainer = Color(0xFFC2F2E5),
        secondary = Color(0xFFE6C47A),
        background = DarkBackground,
        surface = DarkSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurface = DarkText,
        onSurfaceVariant = DarkSecondaryText,
        outline = DarkOutline
      )
    } else {
      lightColorScheme(
        primary = LightAccent,
        onPrimary = LightTextOnAccent,
        primaryContainer = Color(0xFFD8EEE8),
        onPrimaryContainer = Color(0xFF103D35),
        secondary = Color(0xFF9B6B19),
        secondaryContainer = Color(0xFFF5E7C8),
        onSecondaryContainer = Color(0xFF352508),
        background = LightBackground,
        surface = LightSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurface = LightText,
        onSurfaceVariant = LightSecondaryText,
        outline = LightOutline
      )
    }
  }
}
