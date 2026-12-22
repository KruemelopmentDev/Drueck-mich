package de.kruemelopment.org.drckmichspiel.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalContext
import de.kruemelopment.org.drckmichspiel.model.ThemeMode

@Immutable
data class NotebookColors(
    val paperBackground: Color,
    val gridLine: Color,
    val marginLine: Color,
    val boyAccent: Color,
    val boyContainer: Color,
    val onBoyContainer: Color,
    val girlAccent: Color,
    val girlContainer: Color,
    val onGirlContainer: Color,
    val actionColors: List<Pair<Color, Color>>, // Pair(container, onContainer)
    val isDark: Boolean
)

val LocalNotebookColors = staticCompositionLocalOf {
    buildNotebookColors(LightBlueFallbackColorScheme, isDark = false)
}

private val LightBlueFallbackColorScheme = lightColorScheme(
    primary = InkBlueLight,
    onPrimary = Color.White,
    primaryContainer = InkBlueContainerLight,
    onPrimaryContainer = OnInkBlueContainerLight,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = MintGreenLight,
    onTertiary = Color.White,
    tertiaryContainer = MintGreenContainerLight,
    onTertiaryContainer = OnMintGreenContainerLight,
    background = PaperBackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceCardLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight
)

private val DarkBlueFallbackColorScheme = darkColorScheme(
    primary = InkBlueDark,
    onPrimary = Color(0xFF0B192C),
    primaryContainer = InkBlueContainerDark,
    onPrimaryContainer = OnInkBlueContainerDark,
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = MintGreenDark,
    onTertiary = Color(0xFF062925),
    tertiaryContainer = MintGreenContainerDark,
    onTertiaryContainer = OnMintGreenContainerDark,
    background = PaperBackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceCardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark
)

private fun buildNotebookColors(
    scheme: ColorScheme,
    isDark: Boolean
): NotebookColors {
    val paperBg = if (isDark) {
        scheme.surface
    } else {
        scheme.primary.copy(alpha = 0.025f).compositeOver(Color(0xFFFAF9F5))
    }
    val grid = if (isDark) {
        scheme.outlineVariant.copy(alpha = 0.45f)
    } else {
        scheme.primary.copy(alpha = 0.14f).compositeOver(paperBg)
    }
    val margin = if (isDark) {
        scheme.tertiary.copy(alpha = 0.35f)
    } else {
        Color(0xFFEC4899).copy(alpha = 0.32f)
    }

    return if (isDark) {
        NotebookColors(
            paperBackground = paperBg,
            gridLine = grid,
            marginLine = margin,
            boyAccent = InkBlueDark,
            boyContainer = InkBlueContainerDark,
            onBoyContainer = OnInkBlueContainerDark,
            girlAccent = CoralPinkDark,
            girlContainer = CoralPinkContainerDark,
            onGirlContainer = OnCoralPinkContainerDark,
            actionColors = listOf(
                scheme.primaryContainer to scheme.onPrimaryContainer,
                scheme.secondaryContainer to scheme.onSecondaryContainer,
                scheme.tertiaryContainer to scheme.onTertiaryContainer,
                AmberWarmContainerDark to OnAmberWarmContainerDark
            ),
            isDark = true
        )
    } else {
        NotebookColors(
            paperBackground = paperBg,
            gridLine = grid,
            marginLine = margin,
            boyAccent = InkBlueLight,
            boyContainer = InkBlueContainerLight,
            onBoyContainer = OnInkBlueContainerLight,
            girlAccent = CoralPinkLight,
            girlContainer = CoralPinkContainerLight,
            onGirlContainer = OnCoralPinkContainerLight,
            actionColors = listOf(
                scheme.primaryContainer to scheme.onPrimaryContainer,
                scheme.secondaryContainer to scheme.onSecondaryContainer,
                scheme.tertiaryContainer to scheme.onTertiaryContainer,
                AmberWarmContainerLight to OnAmberWarmContainerLight
            ),
            isDark = false
        )
    }
}

@Composable
fun DrueckMichTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> DarkBlueFallbackColorScheme
        else -> LightBlueFallbackColorScheme
    }

    val notebookColors = buildNotebookColors(colorScheme, isDark)

    CompositionLocalProvider(LocalNotebookColors provides notebookColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DrueckMichTypography,
            content = content
        )
    }
}
