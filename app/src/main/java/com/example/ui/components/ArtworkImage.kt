package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.LocalDesignSpec

@Composable
fun ArtworkImage(
    artworkUri: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    crossfadeMillis: Int = 160,
    sizePx: Int = 0,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val spec = LocalDesignSpec.current
    val effectiveCrossfade = if (spec.decorativeAnimations) crossfadeMillis else 0
    val fallbackRes = R.drawable.img_album_fallback_1798226311518
    val previewPainter = if (isPreview) painterResource(fallbackRes) else null

    val model: Any = remember(context, artworkUri, effectiveCrossfade, sizePx, isPreview) {
        val builder = ImageRequest.Builder(context)
            .data(if (!artworkUri.isNullOrBlank() && !isPreview) artworkUri else fallbackRes)
            .crossfade(effectiveCrossfade)
            .error(fallbackRes)
            .fallback(fallbackRes)
        if (sizePx > 0) {
            builder.size(sizePx)
        }
        builder.build()
    }

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

/**
 * Pure Canvas equalizer indicator — animates purely in the GPU draw phase
 * with ZERO measure/layout passes during LazyColumn scrolling.
 */
@Composable
fun PlayingEqualizerBars(
    isPlaying: Boolean,
    color: Color = MaterialTheme.colorScheme.primary,
    barWidth: Dp = 3.dp,
    maxHeight: Dp = 16.dp,
    modifier: Modifier = Modifier,
) {
    val spec = LocalDesignSpec.current
    val animate = isPlaying && spec.decorativeAnimations
    val gapDp = 2.5.dp
    val totalWidth = barWidth * 3 + gapDp * 2

    val f1State = if (animate) {
        rememberInfiniteTransition(label = "eq_bars").let { inf ->
            val b1 = inf.animateFloat(
                initialValue = 0.25f,
                targetValue = 0.95f,
                animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
                label = "eq1",
            )
            val b2 = inf.animateFloat(
                initialValue = 0.92f,
                targetValue = 0.24f,
                animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
                label = "eq2",
            )
            val b3 = inf.animateFloat(
                initialValue = 0.35f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(tween(580, easing = LinearEasing), RepeatMode.Reverse),
                label = "eq3",
            )
            Triple(b1, b2, b3)
        }
    } else null

    val static1 = if (isPlaying) 0.55f else 0.30f
    val static2 = if (isPlaying) 0.92f else 0.52f
    val static3 = if (isPlaying) 0.42f else 0.26f

    Canvas(
        modifier = modifier
            .width(totalWidth)
            .height(maxHeight),
    ) {
        val bw = barWidth.toPx()
        val gap = gapDp.toPx()
        val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val h1 = size.height * (f1State?.first?.value ?: static1)
        val h2 = size.height * (f1State?.second?.value ?: static2)
        val h3 = size.height * (f1State?.third?.value ?: static3)

        drawRoundRect(color, topLeft = Offset(0f, size.height - h1), size = Size(bw, h1), cornerRadius = corner)
        drawRoundRect(color, topLeft = Offset(bw + gap, size.height - h2), size = Size(bw, h2), cornerRadius = corner)
        drawRoundRect(color, topLeft = Offset((bw + gap) * 2f, size.height - h3), size = Size(bw, h3), cornerRadius = corner)
    }
}

@Composable
fun StaticArtworkBanner(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter = if (isPreview) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize(),
    )
}
