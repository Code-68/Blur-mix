package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = AuroraCyan80,
    onPrimary = OnAuroraCyanDark,
    primaryContainer = AuroraCyanContainerDark,
    onPrimaryContainer = OnAuroraCyanContainerDark,
    secondary = ElectricIndigo80,
    onSecondary = OnElectricIndigoDark,
    secondaryContainer = ElectricIndigoContainerDark,
    onSecondaryContainer = OnElectricIndigoContainerDark,
    tertiary = CoralAmber80,
    onTertiary = OnCoralAmberDark,
    tertiaryContainer = CoralAmberContainerDark,
    onTertiaryContainer = OnCoralAmberContainerDark,
    background = ObsidianBackground,
    onBackground = SlateTextPrimary,
    surface = ObsidianSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerHigh = ObsidianSurfaceContainerHigh,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = OceanBlue40,
    onPrimary = OnOceanBlueLight,
    primaryContainer = OceanBlueContainerLight,
    onPrimaryContainer = OnOceanBlueContainerLight,
    secondary = Indigo40,
    onSecondary = OnIndigoLight,
    secondaryContainer = IndigoContainerLight,
    onSecondaryContainer = OnIndigoContainerLight,
    tertiary = Coral40,
    onTertiary = OnCoralLight,
    tertiaryContainer = CoralContainerLight,
    onTertiaryContainer = OnCoralContainerLight,
    background = FrostBackground,
    onBackground = InkTextPrimary,
    surface = FrostSurface,
    onSurface = InkTextPrimary,
    surfaceVariant = FrostSurfaceVariant,
    onSurfaceVariant = InkTextSecondary,
    surfaceContainerHigh = FrostSurfaceContainerHigh,
    outline = FrostOutline,
    outlineVariant = FrostOutlineVariant,
  )

val BlurTunerShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun WidgetBlurTunerTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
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

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = BlurTunerShapes,
    content = content,
  )
}
