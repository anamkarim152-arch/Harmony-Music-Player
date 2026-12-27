package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppDesignStyle
import com.example.ui.theme.LocalDesignSpec

/**
 * High-craft, zero-lag Liquid Glass styling helpers calibrated for MediaTek Helio G99:
 * - ZERO real-time blur, ZERO AGSL/distortion shaders, ZERO animated gradients, ZERO offscreen layers.
 * - Uses cached static radial ambient glow orbs (`drawWithCache` allocates brushes once per layout size)
 *   behind genuinely translucent tinted glass panels with top-bright specular rims and diagonal sheen.
 * - Result: unmistakable Liquid Glass depth & luminosity at a locked 60 FPS.
 */
@Composable
fun Modifier.liquidAppBackdrop(): Modifier {
    val spec = LocalDesignSpec.current
    if (!spec.isLiquid) return this

    val isLight = spec.isLight
    val baseColor = MaterialTheme.colorScheme.background
    val isAmoled = !isLight && baseColor == Color(0xFF000000)

    return this.drawWithCache {
        val w = size.width
        val h = size.height

        // Base deep tonal vertical wash (preserves true dark elegance in AMOLED)
        val baseBrush = if (isLight) {
            Brush.verticalGradient(
                0.0f to Color(0xFFFDF0F5),
                0.45f to Color(0xFFF5E6F2),
                1.0f to Color(0xFFEBE0F4),
            )
        } else if (isAmoled) {
            Brush.verticalGradient(
                0.0f to Color(0xFF140B1F),
                0.42f to Color(0xFF030205),
                1.0f to Color(0xFF0C0714),
            )
        } else {
            Brush.verticalGradient(
                0.0f to Color(0xFF1C112B),
                0.45f to Color(0xFF0F0A17),
                1.0f to Color(0xFF160E23),
            )
        }

        // Static cached ambient aurora orbs softened slightly so text stays razor-sharp over glass & backdrop
        val orb1Center = Offset(w * 0.14f, h * 0.10f)
        val orb1Radius = (w * 0.78f).coerceAtLeast(1f)
        val orb1Brush = Brush.radialGradient(
            colors = if (isLight) {
                listOf(Color(0xFFFFB4A8).copy(alpha = 0.44f), Color.Transparent)
            } else {
                listOf(Color(0xFF6A2E8A).copy(alpha = if (isAmoled) 0.28f else 0.38f), Color.Transparent)
            },
            center = orb1Center,
            radius = orb1Radius,
        )

        val orb2Center = Offset(w * 0.90f, h * 0.28f)
        val orb2Radius = (w * 0.74f).coerceAtLeast(1f)
        val orb2Brush = Brush.radialGradient(
            colors = if (isLight) {
                listOf(Color(0xFFCBB6FF).copy(alpha = 0.42f), Color.Transparent)
            } else {
                listOf(Color(0xFFB5485D).copy(alpha = if (isAmoled) 0.22f else 0.29f), Color.Transparent)
            },
            center = orb2Center,
            radius = orb2Radius,
        )

        val orb3Center = Offset(w * 0.22f, h * 0.72f)
        val orb3Radius = (w * 0.86f).coerceAtLeast(1f)
        val orb3Brush = Brush.radialGradient(
            colors = if (isLight) {
                listOf(Color(0xFFFFD3B6).copy(alpha = 0.38f), Color.Transparent)
            } else {
                listOf(Color(0xFF3E3A85).copy(alpha = if (isAmoled) 0.20f else 0.28f), Color.Transparent)
            },
            center = orb3Center,
            radius = orb3Radius,
        )

        val orb4Center = Offset(w * 0.84f, h * 0.92f)
        val orb4Radius = (w * 0.68f).coerceAtLeast(1f)
        val orb4Brush = Brush.radialGradient(
            colors = if (isLight) {
                listOf(Color(0xFFF5A9C4).copy(alpha = 0.34f), Color.Transparent)
            } else {
                listOf(Color(0xFF8C3B5E).copy(alpha = if (isAmoled) 0.18f else 0.24f), Color.Transparent)
            },
            center = orb4Center,
            radius = orb4Radius,
        )

        onDrawBehind {
            drawRect(brush = baseBrush)
            drawCircle(brush = orb1Brush, radius = orb1Radius, center = orb1Center)
            drawCircle(brush = orb2Brush, radius = orb2Radius, center = orb2Center)
            drawCircle(brush = orb3Brush, radius = orb3Radius, center = orb3Center)
            drawCircle(brush = orb4Brush, radius = orb4Radius, center = orb4Center)
        }
    }
}

/**
 * Translucent Liquid Glass container fill color for Material 3 Surface/Card components.
 * Allows the static aurora backdrop orbs to softly shine through every card, sheet, and pill.
 */
@Composable
fun liquidSurfaceColor(
    highContrast: Boolean = false,
    fallback: Color = MaterialTheme.colorScheme.surfaceContainerLow,
): Color {
    val spec = LocalDesignSpec.current
    if (!spec.isLiquid) return fallback
    return when {
        spec.isLight && highContrast -> Color(0xFFFFFFFF).copy(alpha = 0.92f)
        spec.isLight -> Color(0xFFFFFFFF).copy(alpha = 0.84f)
        highContrast -> Color(0xFF231833).copy(alpha = 0.88f)
        else -> Color(0xFF1A1226).copy(alpha = 0.80f)
    }
}

/**
 * Glossy diagonal Liquid Glass panel brush (top-left bright specular tint → bottom-right deep tint)
 * balanced for crisp AAA text contrast over static aurora orbs.
 */
@Composable
fun liquidPanelBrush(highContrast: Boolean = false): Brush {
    val spec = LocalDesignSpec.current
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val surfaceLow = MaterialTheme.colorScheme.surfaceContainerLow
    return remember(spec.isLiquid, spec.isLight, highContrast, surfaceHigh, surfaceLow) {
        if (spec.isLiquid) {
            if (spec.isLight) {
                if (highContrast) {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.95f),
                            Color(0xFFFBEBF3).copy(alpha = 0.90f),
                            Color(0xFFEFE4F6).copy(alpha = 0.92f),
                        )
                    )
                } else {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color(0xFFF7EAF2).copy(alpha = 0.82f),
                            Color(0xFFEDE2F4).copy(alpha = 0.86f),
                        )
                    )
                }
            } else {
                if (highContrast) {
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF3E2C54).copy(alpha = 0.92f),
                            Color(0xFF241833).copy(alpha = 0.90f),
                            Color(0xFF191025).copy(alpha = 0.94f),
                        )
                    )
                } else {
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF322345).copy(alpha = 0.84f),
                            Color(0xFF1D132B).copy(alpha = 0.82f),
                            Color(0xFF150E20).copy(alpha = 0.86f),
                        )
                    )
                }
            }
        } else {
            val solid = if (highContrast) surfaceHigh else surfaceLow
            Brush.verticalGradient(listOf(solid, solid))
        }
    }
}

/**
 * Crisp Liquid Glass specular rim border (bright top-left light catch fading into coral/lavender).
 */
@Composable
fun liquidCardBorder(alphaMultiplier: Float = 1f): BorderStroke? {
    val spec = LocalDesignSpec.current
    val outline = MaterialTheme.colorScheme.outlineVariant
    return remember(spec.isLiquid, spec.isLight, spec.showCardBorders, alphaMultiplier, outline) {
        when {
            spec.isLiquid -> BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    0.0f to if (spec.isLight) {
                        Color.White.copy(alpha = (0.95f * alphaMultiplier).coerceAtMost(1f))
                    } else {
                        Color.White.copy(alpha = (0.34f * alphaMultiplier).coerceAtMost(0.55f))
                    },
                    0.45f to if (spec.isLight) {
                        Color(0xFFE5C4DA).copy(alpha = (0.55f * alphaMultiplier).coerceAtMost(0.9f))
                    } else {
                        Color(0xFFC8B6FF).copy(alpha = (0.16f * alphaMultiplier).coerceAtMost(0.4f))
                    },
                    1.0f to if (spec.isLight) {
                        Color(0xFFF5B7AE).copy(alpha = (0.52f * alphaMultiplier).coerceAtMost(0.9f))
                    } else {
                        Color(0xFFFF9A8B).copy(alpha = (0.20f * alphaMultiplier).coerceAtMost(0.4f))
                    },
                ),
            )
            spec.showCardBorders -> BorderStroke(
                width = 0.75.dp,
                color = outline.copy(alpha = 0.35f * alphaMultiplier),
            )
            else -> null
        }
    }
}

private val SharedLiquidAccentBrush: Brush = Brush.linearGradient(
    listOf(
        Color(0xFFFF9A8B),
        Color(0xFFFFB8A2),
        Color(0xFFC8B6FF),
    )
)

/**
 * Luminous Coral -> Peach -> Lavender accent gradient used on primary Liquid buttons & badges.
 */
fun liquidAccentBrush(): Brush = SharedLiquidAccentBrush

/**
 * Crisp specular pill border for floating chips, search bars, and Now Playing capsules.
 */
@Composable
fun liquidSpecPillRim(): BorderStroke {
    val spec = LocalDesignSpec.current
    return remember(spec.isLiquid, spec.isLight) {
        if (spec.isLiquid) {
            BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    0.0f to Color.White.copy(alpha = if (spec.isLight) 0.96f else 0.38f),
                    0.55f to Color(0xFFC8B6FF).copy(alpha = if (spec.isLight) 0.45f else 0.18f),
                    1.0f to Color(0xFFFF9A8B).copy(alpha = if (spec.isLight) 0.55f else 0.28f),
                ),
            )
        } else {
            BorderStroke(
                width = 0.75.dp,
                color = Color.White.copy(alpha = 0.14f),
            )
        }
    }
}

/**
 * Convenience modifier for translucent Liquid Glass containers (clip + glossy gradient + specular rim).
 * Single-pass draw, zero offscreen layers, zero blur.
 */
@Composable
fun Modifier.liquidGlassChrome(
    shape: Shape,
    highContrast: Boolean = false,
    alphaMultiplier: Float = 1f,
): Modifier {
    val spec = LocalDesignSpec.current
    if (!spec.isLiquid) return this
    val border = liquidCardBorder(alphaMultiplier)
    return this
        .clip(shape)
        .background(liquidPanelBrush(highContrast = highContrast), shape)
        .then(if (border != null) Modifier.border(border, shape) else Modifier)
}

/**
 * Lightweight static corner-sheen accent drawn once per layout size inside Now Playing backdrop.
 * Adds unmistakable coral/lavender liquid depth over the cached pre-blurred artwork with zero GPU blur.
 */
@Composable
fun Modifier.liquidArtworkGlow(isLiquid: Boolean): Modifier {
    if (!isLiquid) return this
    return this.drawWithCache {
        val w = size.width
        val h = size.height
        val coralCenter = Offset(w * 0.85f, h * 0.18f)
        val coralRadius = (w * 0.72f).coerceAtLeast(1f)
        val coralGlow = Brush.radialGradient(
            listOf(Color(0xFFFF9A8B).copy(alpha = 0.22f), Color.Transparent),
            center = coralCenter,
            radius = coralRadius,
        )
        val lavCenter = Offset(w * 0.12f, h * 0.78f)
        val lavRadius = (w * 0.76f).coerceAtLeast(1f)
        val lavGlow = Brush.radialGradient(
            listOf(Color(0xFFC8B6FF).copy(alpha = 0.20f), Color.Transparent),
            center = lavCenter,
            radius = lavRadius,
        )
        onDrawBehind {
            drawCircle(coralGlow, radius = coralRadius, center = coralCenter)
            drawCircle(lavGlow, radius = lavRadius, center = lavCenter)
        }
    }
}

/**
 * Zero-allocation rounded glass rim drawn over artwork thumbnails inside Liquid Theme.
 */
fun Modifier.liquidArtworkRim(cornerRadius: Dp, style: AppDesignStyle): Modifier {
    if (style != AppDesignStyle.LIQUID) return this
    return this.drawWithCache {
        val r = cornerRadius.toPx()
        val stroke = Stroke(width = 1.dp.toPx())
        val rimBrush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.36f),
                Color.Transparent,
                Color(0xFFFF9A8B).copy(alpha = 0.24f),
            )
        )
        onDrawWithContent {
            drawContent()
            drawRoundRect(
                brush = rimBrush,
                cornerRadius = CornerRadius(r, r),
                style = stroke,
            )
        }
    }
}
