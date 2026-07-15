package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
  primary = TurquoisePrimary,
  secondary = TurquoiseSecondary,
  tertiary = TurquoiseTertiary,
  background = Slate900,
  surface = Slate800,
  onPrimary = Slate900,
  onSecondary = Slate900,
  onTertiary = Slate900,
  onBackground = Slate100,
  onSurface = Slate50,
  surfaceVariant = Slate700,
  onSurfaceVariant = Slate100
)

private val LightColorScheme = darkColorScheme( // Force dark theme layout as requested
  primary = TurquoisePrimary,
  secondary = TurquoiseSecondary,
  tertiary = TurquoiseTertiary,
  background = Slate900,
  surface = Slate800,
  onPrimary = Slate900,
  onSecondary = Slate900,
  onTertiary = Slate900,
  onBackground = Slate100,
  onSurface = Slate50,
  surfaceVariant = Slate700,
  onSurfaceVariant = Slate100
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to true as the user requested a dark theme
  dynamicColor: Boolean = false, // Set to false to ensure the turquoise brand accents are always active
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
