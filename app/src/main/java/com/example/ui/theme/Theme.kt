package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class JawabBaaziPalette(
    val isDark: Boolean,
    val stageBg: Color,
    val cardSurface: Color,
    val elevatedSurface: Color,
    val cardBorder: Color,
    val gold: Color,
    val onGold: Color,
    val goldContainer: Color,
    val stageCyan: Color,
    val onStageCyan: Color,
    val stageCyanContainer: Color,
    val emerald: Color,
    val onEmerald: Color,
    val emeraldContainer: Color,
    val crimson: Color,
    val onCrimson: Color,
    val crimsonContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

private val BroadcastDarkPalette = JawabBaaziPalette(
    isDark = true,
    stageBg = StageNavyBg,
    cardSurface = StageMidnightSurface,
    elevatedSurface = StageElevatedSurface,
    cardBorder = StageBorderBlue,
    gold = ChampionshipGold,
    onGold = StageNavyBg,
    goldContainer = ChampionshipGoldDim,
    stageCyan = StageCyan,
    onStageCyan = StageNavyBg,
    stageCyanContainer = StageCyanContainer,
    emerald = StudioEmerald,
    onEmerald = OffWhiteText,
    emeraldContainer = StudioEmeraldContainer,
    crimson = BroadcastCrimson,
    onCrimson = OffWhiteText,
    crimsonContainer = BroadcastCrimsonContainer,
    textPrimary = OffWhiteText,
    textSecondary = CoolSlateText
)

private val StudioLightPalette = JawabBaaziPalette(
    isDark = false,
    stageBg = StudioLightBg,
    cardSurface = StudioLightSurface,
    elevatedSurface = StudioLightElevated,
    cardBorder = StudioLightBorder,
    gold = StudioLightGold,
    onGold = StudioLightSurface,
    goldContainer = StudioLightGoldContainer,
    stageCyan = StudioLightCyan,
    onStageCyan = StudioLightSurface,
    stageCyanContainer = StudioLightCyanContainer,
    emerald = StudioLightEmerald,
    onEmerald = StudioLightSurface,
    emeraldContainer = StudioLightEmeraldContainer,
    crimson = StudioLightCrimson,
    onCrimson = StudioLightSurface,
    crimsonContainer = StudioLightCrimsonContainer,
    textPrimary = StageNavyBg,
    textSecondary = StudioLightSecondaryText
)

val LocalJawabBaaziPalette = staticCompositionLocalOf { BroadcastDarkPalette }

private val BroadcastDarkColorScheme = darkColorScheme(
    primary = ChampionshipGold,
    onPrimary = StageNavyBg,
    primaryContainer = ChampionshipGoldDim,
    onPrimaryContainer = ChampionshipGold,
    secondary = StageCyan,
    onSecondary = StageNavyBg,
    secondaryContainer = StageCyanContainer,
    onSecondaryContainer = OffWhiteText,
    tertiary = StudioEmerald,
    onTertiary = OffWhiteText,
    tertiaryContainer = StudioEmeraldContainer,
    onTertiaryContainer = OffWhiteText,
    error = BroadcastCrimson,
    onError = OffWhiteText,
    errorContainer = BroadcastCrimsonContainer,
    onErrorContainer = OffWhiteText,
    background = StageNavyBg,
    onBackground = OffWhiteText,
    surface = StageMidnightSurface,
    onSurface = OffWhiteText,
    surfaceVariant = StageElevatedSurface,
    onSurfaceVariant = CoolSlateText,
    outline = StageBorderBlue,
    outlineVariant = StageBorderBlue
)

private val StudioLightColorScheme = lightColorScheme(
    primary = StudioLightGold,
    onPrimary = StudioLightSurface,
    primaryContainer = StudioLightGoldContainer,
    onPrimaryContainer = StageNavyBg,
    secondary = StudioLightCyan,
    onSecondary = StudioLightSurface,
    secondaryContainer = StudioLightCyanContainer,
    onSecondaryContainer = StageNavyBg,
    tertiary = StudioLightEmerald,
    onTertiary = StudioLightSurface,
    tertiaryContainer = StudioLightEmeraldContainer,
    onTertiaryContainer = StageNavyBg,
    error = StudioLightCrimson,
    onError = StudioLightSurface,
    errorContainer = StudioLightCrimsonContainer,
    onErrorContainer = StudioLightCrimson,
    background = StudioLightBg,
    onBackground = StageNavyBg,
    surface = StudioLightSurface,
    onSurface = StageNavyBg,
    surfaceVariant = StudioLightElevated,
    onSurfaceVariant = StudioLightSecondaryText,
    outline = StudioLightBorder,
    outlineVariant = StudioLightBorder
)

val JawabBaaziShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun JawabBaaziTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BroadcastDarkColorScheme else StudioLightColorScheme
    val palette = if (darkTheme) BroadcastDarkPalette else StudioLightPalette

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalJawabBaaziPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = JawabBaaziShapes,
            content = content
        )
    }
}

object JawabBaaziTokens {
    val palette: JawabBaaziPalette
        @Composable get() = LocalJawabBaaziPalette.current
}
