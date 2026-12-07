package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode
import com.example.data.model.TimerMode

private val FocusPulseDarkScheme = darkColorScheme(
  primary = FocusCoralDark,
  onPrimary = Color(0xFF1A0703),
  primaryContainer = FocusCoralContainerDark,
  onPrimaryContainer = Color(0xFFFFD9D0),
  secondary = BreakTealDark,
  onSecondary = Color(0xFF042622),
  secondaryContainer = BreakTealContainerDark,
  onSecondaryContainer = Color(0xFFCCFBF1),
  tertiary = LongBreakIndigoDark,
  onTertiary = Color(0xFF0F1336),
  tertiaryContainer = LongBreakIndigoContainerDark,
  onTertiaryContainer = Color(0xFFE0E7FF),
  background = DarkBackground,
  onBackground = DarkOnBackground,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainerLow = DarkSurface,
  surfaceContainer = DarkSurfaceVariant,
  surfaceContainerHigh = Color(0xFF23304F),
  outline = DarkOutline,
  outlineVariant = Color(0xFF1F2A44),
  error = ErrorRedDark,
  onError = Color(0xFF2B0707)
)

private val FocusPulseLightScheme = lightColorScheme(
  primary = FocusCoralLight,
  onPrimary = Color.White,
  primaryContainer = FocusCoralContainerLight,
  onPrimaryContainer = Color(0xFF561306),
  secondary = BreakTealLight,
  onSecondary = Color.White,
  secondaryContainer = BreakTealContainerLight,
  onSecondaryContainer = Color(0xFF063834),
  tertiary = LongBreakIndigoLight,
  onTertiary = Color.White,
  tertiaryContainer = LongBreakIndigoContainerLight,
  onTertiaryContainer = Color(0xFF19135B),
  background = LightBackground,
  onBackground = LightOnBackground,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLow = LightSurface,
  surfaceContainer = LightSurfaceVariant,
  surfaceContainerHigh = Color(0xFFE8E2D7),
  outline = LightOutline,
  outlineVariant = Color(0xFFEBE6DD),
  error = ErrorRedLight,
  onError = Color.White
)

private val FocusPulseShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp)
)

@Immutable
data class FocusExtendedColors(
  val isDark: Boolean,
  val streakGold: Color,
  val focusAccent: Color,
  val focusContainer: Color,
  val shortBreakAccent: Color,
  val shortBreakContainer: Color,
  val longBreakAccent: Color,
  val longBreakContainer: Color
) {
  fun accentFor(mode: TimerMode): Color = when (mode) {
    TimerMode.FOCUS -> focusAccent
    TimerMode.SHORT_BREAK -> shortBreakAccent
    TimerMode.LONG_BREAK -> longBreakAccent
  }

  fun containerFor(mode: TimerMode): Color = when (mode) {
    TimerMode.FOCUS -> focusContainer
    TimerMode.SHORT_BREAK -> shortBreakContainer
    TimerMode.LONG_BREAK -> longBreakContainer
  }
}

val LocalFocusExtendedColors = staticCompositionLocalOf {
  FocusExtendedColors(
    isDark = false,
    streakGold = AmberStreak,
    focusAccent = FocusCoralLight,
    focusContainer = FocusCoralContainerLight,
    shortBreakAccent = BreakTealLight,
    shortBreakContainer = BreakTealContainerLight,
    longBreakAccent = LongBreakIndigoLight,
    longBreakContainer = LongBreakIndigoContainerLight
  )
}

@Composable
fun FocusPulseTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit
) {
  val useDarkTheme = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
  }

  val colorScheme = if (useDarkTheme) FocusPulseDarkScheme else FocusPulseLightScheme
  val extendedColors = if (useDarkTheme) {
    FocusExtendedColors(
      isDark = true,
      streakGold = AmberStreak,
      focusAccent = FocusCoralDark,
      focusContainer = FocusCoralContainerDark,
      shortBreakAccent = BreakTealDark,
      shortBreakContainer = BreakTealContainerDark,
      longBreakAccent = LongBreakIndigoDark,
      longBreakContainer = LongBreakIndigoContainerDark
    )
  } else {
    FocusExtendedColors(
      isDark = false,
      streakGold = AmberStreak,
      focusAccent = FocusCoralLight,
      focusContainer = FocusCoralContainerLight,
      shortBreakAccent = BreakTealLight,
      shortBreakContainer = BreakTealContainerLight,
      longBreakAccent = LongBreakIndigoLight,
      longBreakContainer = LongBreakIndigoContainerLight
    )
  }

  androidx.compose.runtime.CompositionLocalProvider(
    LocalFocusExtendedColors provides extendedColors
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = FocusPulseTypography,
      shapes = FocusPulseShapes,
      content = content
    )
  }
}
