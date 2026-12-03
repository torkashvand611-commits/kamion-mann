package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MyTruckLightColorScheme = lightColorScheme(
    primary = BrandRed,
    onPrimary = MonochromeWhite,
    primaryContainer = BrandRedTintLight,
    onPrimaryContainer = BrandRedDark,
    secondary = MonochromeBlack,
    onSecondary = MonochromeWhite,
    secondaryContainer = LightSubCardSurface,
    onSecondaryContainer = LightTextPrimary,
    tertiary = MonochromeBlackSoft,
    onTertiary = MonochromeWhite,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSubCardSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorderSubtle,
    outlineVariant = LightBorderSubtle.copy(alpha = 0.7f),
    error = StatusOverdueRed,
    onError = MonochromeWhite
)

private val MyTruckDarkColorScheme = darkColorScheme(
    primary = BrandRed,
    onPrimary = MonochromeWhite,
    primaryContainer = BrandRedTintDark,
    onPrimaryContainer = MonochromeWhite,
    secondary = MonochromeWhite,
    onSecondary = BackgroundMatteBlack,
    secondaryContainer = CardDarkSurface,
    onSecondaryContainer = TextPrimaryWhite,
    tertiary = TextSecondaryGray,
    onTertiary = BackgroundMatteBlack,
    background = BackgroundMatteBlack,
    onBackground = TextPrimaryWhite,
    surface = CardCharcoal,
    onSurface = TextPrimaryWhite,
    surfaceVariant = CardDarkSurface,
    onSurfaceVariant = TextSecondaryGray,
    outline = CardBorderSubtle,
    outlineVariant = CardBorderSubtle.copy(alpha = 0.7f),
    error = StatusOverdueRed,
    onError = MonochromeWhite
)

val MyTruckShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MyTruckTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MyTruckDarkColorScheme else MyTruckLightColorScheme,
        typography = MyTruckTypography,
        shapes = MyTruckShapes,
        content = content
    )
}
