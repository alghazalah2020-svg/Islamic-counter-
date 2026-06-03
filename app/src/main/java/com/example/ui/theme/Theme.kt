package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = ElegantDarkPrimary,
    secondary = ElegantDarkSecondary,
    tertiary = ElegantDarkTertiary,
    background = ElegantDarkBackground,
    surface = ElegantDarkSurface,
    primaryContainer = ElegantDarkPrimaryContainer,
    onPrimaryContainer = ElegantDarkOnPrimaryContainer,
    onPrimary = Color(0xFF0B0D0C),        // High-contrast deep black on seafoam
    onSecondary = Color(0xFF0B0D0C),
    onTertiary = Color(0xFF0B0D0C),
    onBackground = ElegantDarkOnBackground,
    onSurface = ElegantDarkOnSurface,
    surfaceVariant = Color(0xFF242725),   // slightly lighter dark charcoal
    onSurfaceVariant = Color(0xFFBFC2BF)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    secondary = EmeraldSecondary,
    tertiary = GoldAccent,
    background = SoftIvory,
    surface = SoftSageCard,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFF131D1A),
    onSurface = Color(0xFF131D1A),
    surfaceVariant = Color(0xFFDFECE6),
    onSurfaceVariant = Color(0xFF3F4E47)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // default to Elegant Dark
  // Disable dynamic color to enforce our curated brand template
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
