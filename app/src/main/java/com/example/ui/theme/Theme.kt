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
    primary = DeepMangoOrangeDark,
    secondary = MustardYellowDark,
    tertiary = LeafGreenDark,
    background = RichDarkBrownBackground,
    surface = SoftClayBrownSurface,
    onPrimary = RichDarkBrownBackground,
    onSecondary = RichDarkBrownBackground,
    onTertiary = RichDarkBrownBackground,
    onBackground = SoftPearlText,
    onSurface = SoftPearlText,
    surfaceVariant = SoftClayBrownSurface,
    outline = Color(0xFF5A3E39)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepMangoOrange,
    secondary = MustardYellow,
    tertiary = LeafGreen,
    background = WarmWhiteBackground,
    surface = EggshellSurface,
    onPrimary = Color.White,
    onSecondary = DarkBrownText,
    onTertiary = Color.White,
    onBackground = DarkBrownText,
    onSurface = DarkBrownText,
    surfaceVariant = EggshellSurface,
    outline = Color(0xFFEADCC9)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disabling dynamic system color by default to preserve rich brand identity (Traditional Indian Pickles)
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
