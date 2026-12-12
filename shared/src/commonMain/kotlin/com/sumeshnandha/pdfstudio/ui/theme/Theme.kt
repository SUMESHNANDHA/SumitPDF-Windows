package com.sumeshnandha.pdfstudio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sumeshnandha.pdfstudio.domain.model.AppThemeMode

data class ToolFamilyPair(
    val accent: Color,
    val container: Color
)

data class ToolFamilyPalette(
    val scanCreate: ToolFamilyPair,
    val combineArrange: ToolFamilyPair,
    val signCoral: ToolFamilyPair,
    val textViolet: ToolFamilyPair,
    val shrinkProtect: ToolFamilyPair,
    val slateNeutral: ToolFamilyPair
)

private val LightToolPalette = ToolFamilyPalette(
    scanCreate = ToolFamilyPair(AmberAccentLight, AmberContainerLight),
    combineArrange = ToolFamilyPair(IndigoAccentLight, IndigoContainerLight),
    signCoral = ToolFamilyPair(CoralAccentLight, CoralContainerLight),
    textViolet = ToolFamilyPair(VioletAccentLight, VioletContainerLight),
    shrinkProtect = ToolFamilyPair(TealPrimaryLight, TealContainerLight),
    slateNeutral = ToolFamilyPair(LightTextSecondary, LightSurfaceVariant)
)

private val DarkToolPalette = ToolFamilyPalette(
    scanCreate = ToolFamilyPair(AmberAccentDark, AmberContainerDark),
    combineArrange = ToolFamilyPair(IndigoAccentDark, IndigoContainerDark),
    signCoral = ToolFamilyPair(CoralAccentDark, CoralContainerDark),
    textViolet = ToolFamilyPair(VioletAccentDark, VioletContainerDark),
    shrinkProtect = ToolFamilyPair(TealPrimaryDark, TealContainerDark),
    slateNeutral = ToolFamilyPair(DarkTextSecondary, DarkSurfaceVariant)
)

val LocalBorderColor = staticCompositionLocalOf { LightBorder }
val LocalToolPalette = staticCompositionLocalOf { LightToolPalette }

private val LightColorScheme = lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = Color(0xFF042F2E),
    secondary = IndigoAccentLight,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainerLight,
    onSecondaryContainer = Color(0xFF1E1B4B),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = LightCard,
    surfaceContainerLow = LightCard,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightBorder,
    outlineVariant = LightBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = IndigoAccentDark,
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = Color(0xFFE0E7FF),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

private val AmoledColorScheme = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = IndigoAccentDark,
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = IndigoContainerDark,
    onSecondaryContainer = Color(0xFFE0E7FF),
    background = AmoledBackground,
    onBackground = DarkTextPrimary,
    surface = AmoledCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = AmoledBackground,
    surfaceContainerLow = AmoledCard,
    surfaceContainer = AmoledCard,
    surfaceContainerHigh = AmoledSurfaceVariant,
    surfaceContainerHighest = AmoledSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

private val FluentShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(12.dp)
)

@Composable
fun PdfStudioTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()

    val resolvedMode = when (themeMode) {
        AppThemeMode.SYSTEM -> if (systemDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        else -> themeMode
    }

    val isDark = resolvedMode != AppThemeMode.LIGHT

    val colorScheme = when (resolvedMode) {
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.AMOLED_BLACK -> AmoledColorScheme
        AppThemeMode.SYSTEM -> LightColorScheme
    }

    val borderColor = if (isDark) DarkBorder else LightBorder
    val toolPalette = if (isDark) DarkToolPalette else LightToolPalette

    CompositionLocalProvider(
        LocalBorderColor provides borderColor,
        LocalToolPalette provides toolPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PdfStudioTypography,
            shapes = FluentShapes,
            content = content
        )
    }
}
