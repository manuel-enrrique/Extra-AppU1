package com.example.minequest.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MineQuestColors(
    val cellHidden: Color,
    val cellHiddenContent: Color,
    val cellRevealed: Color,
    val cellBorder: Color,
    val cellFlagContainer: Color,
    val cellFlagContent: Color,
    val cellMineContainer: Color,
    val cellMineContent: Color,
    val cellDetonatedContainer: Color,
    val cellDetonatedContent: Color,
    val numberColors: List<Color>,
    val riskLowContainer: Color,
    val riskLowContent: Color,
    val riskModerateContainer: Color,
    val riskModerateContent: Color,
    val riskHighContainer: Color,
    val riskHighContent: Color,
    val boardFrame: Color
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

private val LightMineQuestColors = MineQuestColors(
    cellHidden = LightCellHidden,
    cellHiddenContent = LightCellHiddenContent,
    cellRevealed = LightCellRevealed,
    cellBorder = LightCellBorder,
    cellFlagContainer = LightFlagContainer,
    cellFlagContent = LightFlagContent,
    cellMineContainer = LightMineContainer,
    cellMineContent = LightMineContent,
    cellDetonatedContainer = LightDetonatedContainer,
    cellDetonatedContent = LightDetonatedContent,
    numberColors = LightNumberColors,
    riskLowContainer = LightRiskLowContainer,
    riskLowContent = LightRiskLowContent,
    riskModerateContainer = LightRiskModerateContainer,
    riskModerateContent = LightRiskModerateContent,
    riskHighContainer = LightRiskHighContainer,
    riskHighContent = LightRiskHighContent,
    boardFrame = LightBoardFrame
)

private val DarkMineQuestColors = MineQuestColors(
    cellHidden = DarkCellHidden,
    cellHiddenContent = DarkCellHiddenContent,
    cellRevealed = DarkCellRevealed,
    cellBorder = DarkCellBorder,
    cellFlagContainer = DarkFlagContainer,
    cellFlagContent = DarkFlagContent,
    cellMineContainer = DarkMineContainer,
    cellMineContent = DarkMineContent,
    cellDetonatedContainer = DarkDetonatedContainer,
    cellDetonatedContent = DarkDetonatedContent,
    numberColors = DarkNumberColors,
    riskLowContainer = DarkRiskLowContainer,
    riskLowContent = DarkRiskLowContent,
    riskModerateContainer = DarkRiskModerateContainer,
    riskModerateContent = DarkRiskModerateContent,
    riskHighContainer = DarkRiskHighContainer,
    riskHighContent = DarkRiskHighContent,
    boardFrame = DarkBoardFrame
)

private val LocalMineQuestColors = staticCompositionLocalOf { LightMineQuestColors }

@Composable
fun MineQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val mineQuestColors = if (darkTheme) DarkMineQuestColors else LightMineQuestColors

    CompositionLocalProvider(LocalMineQuestColors provides mineQuestColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object MineQuestTheme {
    val colors: MineQuestColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMineQuestColors.current
}
