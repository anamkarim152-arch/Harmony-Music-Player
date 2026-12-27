package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("AMOLED Black"),
}

enum class AppDesignStyle(
    val label: String,
    val subtitle: String,
) {
    LIQUID(
        label = "Liquid Theme",
        subtitle = "Translucent plum glass, coral-peach accents & fluid M3 Expressive shapes",
    ),
    MATERIAL_3(
        label = "Google Material 3",
        subtitle = "Rounded tonal surfaces, expressive shapes & clean hierarchy",
    ),
    MINIMAL(
        label = "Premium Minimal",
        subtitle = "Quiet flat layouts, balanced whitespace & refined typography",
    ),
    MODERN(
        label = "Modern Music",
        subtitle = "Artwork-forward ambient gradients & expressive cards",
    ),
    AMOLED_PREMIUM(
        label = "AMOLED Premium",
        subtitle = "Deep black surfaces, high contrast & minimal visual effects",
    ),
}

@Immutable
data class DesignSpec(
    val style: AppDesignStyle = AppDesignStyle.LIQUID,
    val decorativeAnimations: Boolean = true,
    val cardCornerRadius: Dp = 26.dp,
    val rowCornerRadius: Dp = 18.dp,
    val artworkCornerRadius: Dp = 14.dp,
    val showCardBorders: Boolean = true,
    val useAmbientGradients: Boolean = true,
    val useHairlineDividers: Boolean = false,
    val useSpecularRim: Boolean = true,
    val isLight: Boolean = false,
) {
    val isLiquid: Boolean get() = style == AppDesignStyle.LIQUID
}

val LocalDesignSpec = staticCompositionLocalOf { DesignSpec() }

fun designSpecFor(
    style: AppDesignStyle,
    decorativeAnimations: Boolean,
    isLight: Boolean,
): DesignSpec = when (style) {
    AppDesignStyle.LIQUID -> DesignSpec(
        style = style,
        decorativeAnimations = decorativeAnimations,
        cardCornerRadius = 26.dp,
        rowCornerRadius = 18.dp,
        artworkCornerRadius = 14.dp,
        showCardBorders = true,
        useAmbientGradients = true,
        useHairlineDividers = false,
        useSpecularRim = true,
        isLight = isLight,
    )
    AppDesignStyle.MATERIAL_3 -> DesignSpec(
        style = style,
        decorativeAnimations = decorativeAnimations,
        cardCornerRadius = 24.dp,
        rowCornerRadius = 16.dp,
        artworkCornerRadius = 12.dp,
        showCardBorders = false,
        useAmbientGradients = false,
        useHairlineDividers = false,
        useSpecularRim = false,
        isLight = isLight,
    )
    AppDesignStyle.MINIMAL -> DesignSpec(
        style = style,
        decorativeAnimations = decorativeAnimations,
        cardCornerRadius = 14.dp,
        rowCornerRadius = 10.dp,
        artworkCornerRadius = 8.dp,
        showCardBorders = true,
        useAmbientGradients = false,
        useHairlineDividers = true,
        useSpecularRim = false,
        isLight = isLight,
    )
    AppDesignStyle.MODERN -> DesignSpec(
        style = style,
        decorativeAnimations = decorativeAnimations,
        cardCornerRadius = 28.dp,
        rowCornerRadius = 18.dp,
        artworkCornerRadius = 14.dp,
        showCardBorders = true,
        useAmbientGradients = true,
        useHairlineDividers = false,
        useSpecularRim = false,
        isLight = isLight,
    )
    AppDesignStyle.AMOLED_PREMIUM -> DesignSpec(
        style = style,
        decorativeAnimations = decorativeAnimations,
        cardCornerRadius = 18.dp,
        rowCornerRadius = 12.dp,
        artworkCornerRadius = 10.dp,
        showCardBorders = true,
        useAmbientGradients = false,
        useHairlineDividers = true,
        useSpecularRim = false,
        isLight = isLight,
    )
}

private val HarmonyLightColorScheme = lightColorScheme(
    primary = HarmonyVioletDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7E0FF),
    onPrimaryContainer = Color(0xFF190C5E),
    secondary = HarmonyCoralDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD5),
    onSecondaryContainer = Color(0xFF410A0A),
    tertiary = HarmonyCyanDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBEEBFF),
    onTertiaryContainer = Color(0xFF001F27),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorLight,
    onError = OnErrorLight,
)

private val HarmonyDarkColorScheme = darkColorScheme(
    primary = HarmonyViolet,
    onPrimary = Color(0xFF211268),
    primaryContainer = HarmonyVioletContainer,
    onPrimaryContainer = HarmonyOnVioletContainer,
    secondary = HarmonyCoral,
    onSecondary = Color(0xFF561D1C),
    secondaryContainer = HarmonyCoralContainer,
    onSecondaryContainer = HarmonyOnCoralContainer,
    tertiary = HarmonyCyan,
    onTertiary = Color(0xFF003642),
    tertiaryContainer = HarmonyCyanContainer,
    onTertiaryContainer = HarmonyOnCyanContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorDark,
    onError = OnErrorDark,
)

private val HarmonyAmoledColorScheme = HarmonyDarkColorScheme.copy(
    background = AmoledBackground,
    surface = AmoledSurface,
    surfaceVariant = AmoledSurfaceContainer,
    surfaceContainerLowest = AmoledSurfaceContainerLowest,
    surfaceContainerLow = AmoledSurfaceContainerLow,
    surfaceContainer = AmoledSurfaceContainer,
    surfaceContainerHigh = AmoledSurfaceContainerHigh,
    surfaceContainerHighest = AmoledSurfaceContainerHighest,
    outlineVariant = AmoledOutlineVariant,
)

// Liquid Theme Color Schemes (Deep Plum + Warm Coral/Peach + Soft Lavender)
private val LiquidLightColorScheme = lightColorScheme(
    primary = LiquidCoralDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD4),
    onPrimaryContainer = Color(0xFF3E0A09),
    secondary = LiquidLavenderDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEADDFF),
    onSecondaryContainer = Color(0xFF230F5B),
    tertiary = LiquidPeachDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE0CD),
    onTertiaryContainer = Color(0xFF351407),
    background = LiquidLightBackground,
    onBackground = LiquidLightOnSurface,
    surface = LiquidLightBackground,
    onSurface = LiquidLightOnSurface,
    surfaceVariant = LiquidLightSurfaceContainer,
    onSurfaceVariant = LiquidLightOnSurfaceVariant,
    surfaceContainerLowest = LiquidLightSurfaceContainerLowest,
    surfaceContainerLow = LiquidLightSurfaceContainerLow,
    surfaceContainer = LiquidLightSurfaceContainer,
    surfaceContainerHigh = LiquidLightSurfaceContainerHigh,
    surfaceContainerHighest = LiquidLightSurfaceContainerHighest,
    outline = Color(0xFF8C778F),
    outlineVariant = LiquidLightOutlineVariant,
    error = ErrorLight,
    onError = OnErrorLight,
)

private val LiquidDarkColorScheme = darkColorScheme(
    primary = LiquidCoral,
    onPrimary = Color(0xFF3B0E11),
    primaryContainer = LiquidCoralContainerDark,
    onPrimaryContainer = LiquidOnCoralContainerDark,
    secondary = LiquidLavender,
    onSecondary = Color(0xFF2B1A52),
    secondaryContainer = LiquidLavenderContainerDark,
    onSecondaryContainer = LiquidOnLavenderContainerDark,
    tertiary = LiquidPeach,
    onTertiary = Color(0xFF421F13),
    tertiaryContainer = LiquidPeachContainerDark,
    onTertiaryContainer = LiquidOnPeachContainerDark,
    background = LiquidDarkBackground,
    onBackground = LiquidDarkOnSurface,
    surface = LiquidDarkBackground,
    onSurface = LiquidDarkOnSurface,
    surfaceVariant = LiquidDarkSurfaceContainer,
    onSurfaceVariant = LiquidDarkOnSurfaceVariant,
    surfaceContainerLowest = LiquidDarkSurfaceContainerLowest,
    surfaceContainerLow = LiquidDarkSurfaceContainerLow,
    surfaceContainer = LiquidDarkSurfaceContainer,
    surfaceContainerHigh = LiquidDarkSurfaceContainerHigh,
    surfaceContainerHighest = LiquidDarkSurfaceContainerHighest,
    outline = Color(0xFF8D7B99),
    outlineVariant = LiquidDarkOutlineVariant,
    error = ErrorDark,
    onError = OnErrorDark,
)

private val LiquidAmoledColorScheme = LiquidDarkColorScheme.copy(
    background = LiquidAmoledBackground,
    surface = LiquidAmoledBackground,
    surfaceVariant = LiquidAmoledSurfaceContainer,
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = LiquidAmoledSurfaceContainerLow,
    surfaceContainer = LiquidAmoledSurfaceContainer,
    surfaceContainerHigh = LiquidAmoledSurfaceContainerHigh,
    surfaceContainerHighest = LiquidAmoledSurfaceContainerHighest,
    outlineVariant = LiquidAmoledOutlineVariant,
)

val HarmonyShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun HarmonyMusicTheme(
    themeMode: AppThemeMode = AppThemeMode.AMOLED,
    designStyle: AppDesignStyle = AppDesignStyle.MATERIAL_3,
    decorativeAnimations: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val effectiveThemeMode = if (designStyle == AppDesignStyle.AMOLED_PREMIUM) {
        AppThemeMode.AMOLED
    } else {
        themeMode
    }
    val useLight = effectiveThemeMode == AppThemeMode.LIGHT
    val colorScheme: ColorScheme = when {
        designStyle == AppDesignStyle.LIQUID -> {
            when (effectiveThemeMode) {
                AppThemeMode.LIGHT -> LiquidLightColorScheme
                AppThemeMode.DARK -> LiquidDarkColorScheme
                AppThemeMode.AMOLED -> LiquidAmoledColorScheme
            }
        }
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            when (effectiveThemeMode) {
                AppThemeMode.LIGHT -> dynamicLightColorScheme(context)
                AppThemeMode.DARK -> dynamicDarkColorScheme(context)
                AppThemeMode.AMOLED -> dynamicDarkColorScheme(context).copy(
                    background = AmoledBackground,
                    surface = AmoledSurface,
                    surfaceContainerLowest = AmoledSurfaceContainerLowest,
                    surfaceContainerLow = AmoledSurfaceContainerLow,
                    surfaceContainer = AmoledSurfaceContainer,
                    surfaceContainerHigh = AmoledSurfaceContainerHigh,
                    surfaceContainerHighest = AmoledSurfaceContainerHighest,
                    outlineVariant = AmoledOutlineVariant,
                )
            }
        }
        effectiveThemeMode == AppThemeMode.LIGHT -> HarmonyLightColorScheme
        effectiveThemeMode == AppThemeMode.DARK -> HarmonyDarkColorScheme
        else -> HarmonyAmoledColorScheme
    }

    val spec = designSpecFor(designStyle, decorativeAnimations, useLight)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = useLight
                controller.isAppearanceLightNavigationBars = useLight
            }
        }
    }

    CompositionLocalProvider(LocalDesignSpec provides spec) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HarmonyTypography,
            shapes = HarmonyShapes,
            content = content,
        )
    }
}
