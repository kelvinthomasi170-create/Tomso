package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TomsoLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = TomsoWhite,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = FreshGreen,
    onSecondary = TomsoWhite,
    secondaryContainer = FreshGreenContainer,
    onSecondaryContainer = OnFreshGreenContainer,
    tertiary = GoldenYellow,
    onTertiary = OnGoldenYellowContainer,
    tertiaryContainer = GoldenYellowContainer,
    onTertiaryContainer = OnGoldenYellowContainer,
    background = LightBackground,
    onBackground = TextPrimary,
    surface = TomsoWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = TomsoWhite,
    surfaceContainerLow = Color(0xFFF9FBF9),
    surfaceContainer = Color(0xFFF0F5F1),
    surfaceContainerHigh = Color(0xFFE8EFE9),
    surfaceContainerHighest = Color(0xFFDFEAE1),
    outline = OutlineSubtle,
    outlineVariant = OutlineVariantLight,
    error = StatusDanger,
    onError = TomsoWhite,
    errorContainer = StatusDangerBg,
    onErrorContainer = Color(0xFF690005),
)

private val TomsoDarkColorScheme = darkColorScheme(
    primary = Color(0xFF6AD08E),
    onPrimary = Color(0xFF00391D),
    primaryContainer = ForestGreen,
    onPrimaryContainer = Color(0xFFD6EADF),
    secondary = FreshGreen,
    onSecondary = TomsoWhite,
    secondaryContainer = Color(0xFF1D4F31),
    onSecondaryContainer = Color(0xFFD8F3E1),
    tertiary = GoldenYellow,
    onTertiary = Color(0xFF3E2D00),
    tertiaryContainer = Color(0xFF5D4600),
    onTertiaryContainer = GoldenYellowContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = Color(0xFF0B130E),
    surfaceContainerLow = Color(0xFF121D17),
    surfaceContainer = Color(0xFF17261E),
    surfaceContainerHigh = Color(0xFF1D2E25),
    surfaceContainerHighest = Color(0xFF25392E),
    outline = DarkOutline,
    outlineVariant = Color(0xFF2A3E33),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun TomsoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TomsoDarkColorScheme else TomsoLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = TomsoTypography,
        shapes = TomsoShapes,
        content = content
    )
}
