package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme =
  lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = SoftIceBlue,
    onPrimaryContainer = DeepNavy,
    secondary = DeepNavy,
    onSecondary = PureWhite,
    secondaryContainer = SoftSkyContainer,
    onSecondaryContainer = DeepNavy,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = DeepNavy,
    background = LightGreyBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = SubtleSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = DividerGrey,
    error = DiscountCoral,
    onError = PureWhite,
    errorContainer = DiscountCoralSoft,
    onErrorContainer = DiscountCoral,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = ElectricBlueDark,
    onPrimary = DeepNavy,
    primaryContainer = NavySurface,
    onPrimaryContainer = SoftSkyContainer,
    secondary = SoftSkyContainer,
    onSecondary = DeepNavy,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkSurfaceVariant,
    error = DiscountCoral,
    onError = PureWhite,
  )

@Composable
fun ShopSphereTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = ShopSphereTypography,
    shapes = ShopSphereShapes,
    content = content,
  )
}
