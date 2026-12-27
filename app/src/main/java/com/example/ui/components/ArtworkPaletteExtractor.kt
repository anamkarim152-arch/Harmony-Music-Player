package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.palette.graphics.Palette
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@Immutable
data class ArtworkColors(
    val dominant: Color = Color(0xFF1A162B),
    val vibrant: Color = Color(0xFF9C8CFF),
    val darkMuted: Color = Color(0xFF07070C),
    val secondary: Color = Color(0xFF33223A),
    val onArtwork: Color = Color.White,
)

@Immutable
data class ProcessedArtwork(
    val colors: ArtworkColors = ArtworkColors(),
    val blurredBackground: ImageBitmap? = null,
)

/**
 * Single-decode artwork processor calibrated for MediaTek Helio G99:
 * - Decodes a compact bitmap ONCE per artwork URI
 * - Extracts Palette colors for ambient accents
 * - Generates a strongly Gaussian-approximated blurred ImageBitmap off the UI thread
 * - Caches both in a bounded LruCache to eliminate continuous real-time GPU blur passes
 */
object ArtworkPaletteExtractor {
    private val cache = LruCache<String, ProcessedArtwork>(14)

    suspend fun process(context: Context, artworkUri: String?): ProcessedArtwork =
        withContext(Dispatchers.IO) {
            val key = artworkUri ?: "__fallback__"
            cache.get(key)?.let { return@withContext it }

            val raw = decodeSmallBitmap(context, artworkUri)
                ?: return@withContext ProcessedArtwork()

            val result = try {
                val colors = extractPalette(raw)
                val scaled = Bitmap.createScaledBitmap(raw, 88, 88, true)
                val blurred = fastStackBlur(scaled, radius = 16)
                if (scaled !== raw && scaled !== blurred) {
                    scaled.recycle()
                }
                ProcessedArtwork(
                    colors = colors,
                    blurredBackground = blurred.asImageBitmap(),
                )
            } catch (_: Exception) {
                ProcessedArtwork()
            } finally {
                if (!raw.isRecycled) raw.recycle()
            }

            cache.put(key, result)
            result
        }

    private fun extractPalette(bitmap: Bitmap): ArtworkColors {
        return try {
            val palette = Palette.from(bitmap).maximumColorCount(12).generate()
            val dominantInt = palette.getDominantColor(0xFF1A162B.toInt())
            val vibrantInt = palette.getVibrantColor(
                palette.getLightVibrantColor(
                    palette.getMutedColor(0xFF9C8CFF.toInt())
                )
            )
            val darkMutedInt = palette.getDarkMutedColor(
                palette.getDarkVibrantColor(0xFF07070C.toInt())
            )
            val secondaryInt = palette.getMutedColor(
                palette.getDarkVibrantColor(0xFF33223A.toInt())
            )
            ArtworkColors(
                dominant = Color(dominantInt).darken(0.50f),
                vibrant = Color(vibrantInt).ensureVivid(),
                darkMuted = Color(darkMutedInt).darken(0.72f),
                secondary = Color(secondaryInt).darken(0.55f),
                onArtwork = Color.White,
            )
        } catch (_: Exception) {
            ArtworkColors()
        }
    }

    private fun decodeSmallBitmap(context: Context, uriString: String?): Bitmap? {
        return try {
            val targetMaxDim = 160
            if (uriString.isNullOrBlank()) {
                decodeSampledResource(context, R.drawable.img_album_fallback_1798226311518, targetMaxDim)
            } else {
                val uri = Uri.parse(uriString)
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, boundsOpts)
                }
                val sampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, targetMaxDim)
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: decodeSampledResource(context, R.drawable.img_album_fallback_1798226311518, targetMaxDim)
            }
        } catch (_: Exception) {
            try {
                decodeSampledResource(context, R.drawable.img_album_fallback_1798226311518, 160)
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun decodeSampledResource(context: Context, resId: Int, maxDim: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
        val sampleSize = computeInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxDim)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeResource(context.resources, resId, opts)
    }

    private fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width > maxDim || height > maxDim) {
            val halfW = width / 2
            val halfH = height / 2
            while (halfW / inSampleSize >= maxDim && halfH / inSampleSize >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    /**
     * Fast two-pass StackBlur producing a smooth Gaussian-like blur on small
     * bitmaps (runs in <2ms on Helio G99 background threads).
     */
    private fun fastStackBlur(source: Bitmap, radius: Int): Bitmap {
        val bitmap = source.copy(Bitmap.Config.ARGB_8888, true)
        if (radius < 1) return bitmap

        val w = bitmap.width
        val h = bitmap.height
        val pix = IntArray(w * h)
        bitmap.getPixels(pix, 0, w, 0, 0, w, h)

        val wm = w - 1
        val hm = h - 1
        val wh = w * h
        val div = radius + radius + 1

        val r = IntArray(wh)
        val g = IntArray(wh)
        val b = IntArray(wh)
        var rsum: Int
        var gsum: Int
        var bsum: Int
        var x: Int
        var y: Int
        var i: Int
        var p: Int
        var yp: Int
        var yi = 0
        var yw = 0

        val vmin = IntArray(max(w, h))
        var divsum = (div + 1) shr 1
        divsum *= divsum
        val dv = IntArray(256 * divsum)
        i = 0
        while (i < 256 * divsum) {
            dv[i] = i / divsum
            i++
        }

        val stack = Array(div) { IntArray(3) }
        var stackpointer: Int
        var stackstart: Int
        var sir: IntArray
        var rbs: Int
        val r1 = radius + 1
        var routsum: Int
        var goutsum: Int
        var boutsum: Int
        var rinsum: Int
        var ginsum: Int
        var binsum: Int

        y = 0
        while (y < h) {
            bsum = 0
            gsum = 0
            rsum = 0
            boutsum = 0
            goutsum = 0
            routsum = 0
            binsum = 0
            ginsum = 0
            rinsum = 0
            i = -radius
            while (i <= radius) {
                p = pix[yi + min(wm, max(i, 0))]
                sir = stack[i + radius]
                sir[0] = (p and 0xff0000) shr 16
                sir[1] = (p and 0x00ff00) shr 8
                sir[2] = p and 0x0000ff
                rbs = r1 - abs(i)
                rsum += sir[0] * rbs
                gsum += sir[1] * rbs
                bsum += sir[2] * rbs
                if (i > 0) {
                    rinsum += sir[0]
                    ginsum += sir[1]
                    binsum += sir[2]
                } else {
                    routsum += sir[0]
                    goutsum += sir[1]
                    boutsum += sir[2]
                }
                i++
            }
            stackpointer = radius
            x = 0
            while (x < w) {
                r[yi] = dv[rsum]
                g[yi] = dv[gsum]
                b[yi] = dv[bsum]
                rsum -= routsum
                gsum -= goutsum
                bsum -= boutsum
                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]
                routsum -= sir[0]
                goutsum -= sir[1]
                boutsum -= sir[2]
                if (y == 0) vmin[x] = min(x + radius + 1, wm)
                p = pix[yw + vmin[x]]
                sir[0] = (p and 0xff0000) shr 16
                sir[1] = (p and 0x00ff00) shr 8
                sir[2] = p and 0x0000ff
                rinsum += sir[0]
                ginsum += sir[1]
                binsum += sir[2]
                rsum += rinsum
                gsum += ginsum
                bsum += binsum
                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer % div]
                routsum += sir[0]
                goutsum += sir[1]
                boutsum += sir[2]
                rinsum -= sir[0]
                ginsum -= sir[1]
                binsum -= sir[2]
                yi++
                x++
            }
            yw += w
            y++
        }

        x = 0
        while (x < w) {
            bsum = 0
            gsum = 0
            rsum = 0
            boutsum = 0
            goutsum = 0
            routsum = 0
            binsum = 0
            ginsum = 0
            rinsum = 0
            yp = -radius * w
            i = -radius
            while (i <= radius) {
                yi = max(0, yp) + x
                sir = stack[i + radius]
                sir[0] = r[yi]
                sir[1] = g[yi]
                sir[2] = b[yi]
                rbs = r1 - abs(i)
                rsum += r[yi] * rbs
                gsum += g[yi] * rbs
                bsum += b[yi] * rbs
                if (i > 0) {
                    rinsum += sir[0]
                    ginsum += sir[1]
                    binsum += sir[2]
                } else {
                    routsum += sir[0]
                    goutsum += sir[1]
                    boutsum += sir[2]
                }
                if (i < hm) yp += w
                i++
            }
            yi = x
            stackpointer = radius
            y = 0
            while (y < h) {
                pix[yi] = (0xff000000.toInt()) or (dv[rsum] shl 16) or (dv[gsum] shl 8) or dv[bsum]
                rsum -= routsum
                gsum -= goutsum
                bsum -= boutsum
                stackstart = stackpointer - radius + div
                sir = stack[stackstart % div]
                routsum -= sir[0]
                goutsum -= sir[1]
                boutsum -= sir[2]
                if (x == 0) vmin[y] = min(y + r1, hm) * w
                p = x + vmin[y]
                sir[0] = r[p]
                sir[1] = g[p]
                sir[2] = b[p]
                rinsum += sir[0]
                ginsum += sir[1]
                binsum += sir[2]
                rsum += rinsum
                gsum += ginsum
                bsum += binsum
                stackpointer = (stackpointer + 1) % div
                sir = stack[stackpointer]
                routsum += sir[0]
                goutsum += sir[1]
                boutsum += sir[2]
                rinsum -= sir[0]
                ginsum -= sir[1]
                binsum -= sir[2]
                yi += w
                y++
            }
            x++
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h)
        return bitmap
    }

    private fun Color.darken(factor: Float): Color {
        val f = (1f - factor).coerceIn(0f, 1f)
        return Color(red * f, green * f, blue * f, 1f)
    }

    private fun Color.ensureVivid(): Color {
        val maxVal = maxOf(red, green, blue)
        val boost = if (maxVal in 0.01f..0.65f) 0.78f / maxVal else 1f
        return Color(
            red = (red * boost).coerceIn(0f, 1f),
            green = (green * boost).coerceIn(0f, 1f),
            blue = (blue * boost).coerceIn(0f, 1f),
            alpha = 1f,
        )
    }
}
