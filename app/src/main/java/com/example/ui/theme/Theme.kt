package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

@Immutable
data class WtmpExtendedColors(
  val surfaceElevated: Color,
  val success: Color,
  val onSuccess: Color,
  val successContainer: Color,
  val warning: Color,
  val onWarning: Color,
  val warningContainer: Color,
)

private val DarkExtendedColors = WtmpExtendedColors(
  surfaceElevated = DarkSurfaceElevated,
  success = DarkSuccess,
  onSuccess = DarkOnSuccess,
  successContainer = DarkSuccessContainer,
  warning = DarkWarning,
  onWarning = DarkOnWarning,
  warningContainer = DarkWarningContainer,
)

private val LightExtendedColors = WtmpExtendedColors(
  surfaceElevated = LightSurfaceElevated,
  success = LightSuccess,
  onSuccess = LightOnSuccess,
  successContainer = LightSuccessContainer,
  warning = LightWarning,
  onWarning = LightOnWarning,
  warningContainer = LightWarningContainer,
)

val LocalWtmpExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

private val WtmpDarkColorScheme = darkColorScheme(
  primary = DarkPrimary,
  onPrimary = DarkOnPrimary,
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = DarkOnPrimaryContainer,
  secondary = DarkSecondary,
  onSecondary = DarkOnSecondary,
  secondaryContainer = DarkSecondaryContainer,
  onSecondaryContainer = DarkOnSecondaryContainer,
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextSecondary,
  surfaceContainerLowest = DarkBackground,
  surfaceContainerLow = DarkSurface,
  surfaceContainer = DarkSurface,
  surfaceContainerHigh = DarkSurfaceElevated,
  surfaceContainerHighest = DarkSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = DarkError,
  onError = DarkOnError,
  errorContainer = DarkErrorContainer,
  onErrorContainer = DarkTextPrimary,
)

private val WtmpLightColorScheme = lightColorScheme(
  primary = LightPrimary,
  onPrimary = LightOnPrimary,
  primaryContainer = LightPrimaryContainer,
  onPrimaryContainer = LightOnPrimaryContainer,
  secondary = LightSecondary,
  onSecondary = LightOnSecondary,
  secondaryContainer = LightSecondaryContainer,
  onSecondaryContainer = LightOnSecondaryContainer,
  background = LightBackground,
  onBackground = LightTextPrimary,
  surface = LightSurface,
  onSurface = LightTextPrimary,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightTextSecondary,
  surfaceContainerLowest = LightSurface,
  surfaceContainerLow = LightSurface,
  surfaceContainer = LightBackground,
  surfaceContainerHigh = LightSurfaceVariant,
  surfaceContainerHighest = LightSurfaceVariant,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  error = LightError,
  onError = LightOnError,
  errorContainer = LightErrorContainer,
  onErrorContainer = LightTextPrimary,
)

@Composable
fun WtmpTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val darkTheme = when (themeMode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
  }
  val colorScheme = if (darkTheme) WtmpDarkColorScheme else WtmpLightColorScheme
  val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = !darkTheme
      controller.isAppearanceLightNavigationBars = !darkTheme
    }
  }

  CompositionLocalProvider(LocalWtmpExtendedColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = WtmpTypography,
      shapes = WtmpShapes,
      content = content,
    )
  }
}

object WtmpTheme {
  val extendedColors: WtmpExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalWtmpExtendedColors.current
}
