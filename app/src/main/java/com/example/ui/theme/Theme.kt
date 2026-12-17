package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TftDarkColorScheme =
  darkColorScheme(
    primary = HextechCyan,
    onPrimary = ArenaObsidian,
    primaryContainer = HextechCyanDeep,
    onPrimaryContainer = TextPrimary,
    secondary = SovereignGold,
    onSecondary = ArenaObsidian,
    secondaryContainer = SovereignGoldDeep,
    onSecondaryContainer = SovereignGoldLight,
    tertiary = EnemyZoneBorder,
    onTertiary = ArenaObsidian,
    background = ArenaObsidian,
    onBackground = TextPrimary,
    surface = ArenaSlate,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = ArenaOutline,
    outlineVariant = ArenaOutlineSubtle,
  )

@Composable
fun TftBoardTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = TftDarkColorScheme,
    typography = Typography,
    content = content,
  )
}
