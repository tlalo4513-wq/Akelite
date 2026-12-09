package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

data class AtelierExtendedColors(
    val hairlineBorder: Color,
    val subtleSurface: Color,
    val mutedText: Color,
    val accentGold: Color,
    val success: Color
)

val LocalAtelierColors = staticCompositionLocalOf {
    AtelierExtendedColors(
        hairlineBorder = HairlineDark,
        subtleSurface = CharcoalElevated,
        mutedText = TitaniumGray,
        accentGold = AtelierChampagne,
        success = SuccessSage
    )
}

private val QuietLuxuryDarkScheme = darkColorScheme(
    primary = IvoryWhite,
    onPrimary = ObsidianBlack,
    primaryContainer = CharcoalElevated,
    onPrimaryContainer = IvoryWhite,
    secondary = TitaniumGray,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalSurface,
    onSecondaryContainer = MutedSilver,
    tertiary = AtelierChampagne,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryWhite,
    surface = CharcoalSurface,
    onSurface = IvoryWhite,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = TitaniumGray,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = ErrorTerracotta,
    onError = ObsidianBlack
)

private val QuietLuxuryBoneScheme = lightColorScheme(
    primary = DeepInk,
    onPrimary = WarmBone,
    primaryContainer = StoneSurface,
    onPrimaryContainer = DeepInk,
    secondary = GraphiteGray,
    onSecondary = AlabasterSurface,
    secondaryContainer = StoneSurface,
    onSecondaryContainer = DeepInk,
    tertiary = ScuderiaCrimson,
    onTertiary = WarmBone,
    background = WarmBone,
    onBackground = DeepInk,
    surface = AlabasterSurface,
    onSurface = DeepInk,
    surfaceVariant = StoneSurface,
    onSurfaceVariant = GraphiteGray,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = ErrorTerracotta,
    onError = AlabasterSurface
)

@Composable
fun AtelierKitTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) QuietLuxuryDarkScheme else QuietLuxuryBoneScheme
    val extendedColors = if (darkTheme) {
        AtelierExtendedColors(
            hairlineBorder = HairlineDark,
            subtleSurface = CharcoalElevated,
            mutedText = TitaniumGray,
            accentGold = AtelierChampagne,
            success = SuccessSage
        )
    } else {
        AtelierExtendedColors(
            hairlineBorder = HairlineLight,
            subtleSurface = StoneSurface,
            mutedText = GraphiteGray,
            accentGold = AtelierChampagne,
            success = SuccessSage
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAtelierColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AtelierTypography,
            content = content
        )
    }
}
