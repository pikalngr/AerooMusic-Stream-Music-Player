package com.aeroomusic.core.designsystem.theme

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil3.SingletonImageLoader
import coil3.asDrawable
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Extracts a [CoverPalette] from an artwork URL/model via Palette. Falls back
 * to [fallback] while loading, when the model is null, or on any failure.
 */
@Composable
fun rememberCoverPalette(
    model: Any?,
    fallback: CoverPalette = CoverPalette.Sage,
): State<CoverPalette> {
    val context = LocalContext.current
    return produceState(initialValue = fallback, key1 = model, key2 = fallback) {
        value = fallback
        if (model == null) return@produceState
        val outcome = runCatching {
            val loader = SingletonImageLoader.get(context)
            val request = ImageRequest.Builder(context)
                .data(model)
                .allowHardware(false)
                .build()
            val result = loader.execute(request) as? SuccessResult ?: return@produceState
            val bitmap = withContext(Dispatchers.IO) {
                val drawable = result.image.asDrawable(context.resources)
                (drawable as? BitmapDrawable)?.bitmap?.let { bmp ->
                    if (bmp.config == Bitmap.Config.ARGB_8888) bmp else bmp.copy(Bitmap.Config.ARGB_8888, false)
                }
            } ?: return@produceState
            withContext(Dispatchers.Default) {
                val palette = Palette.from(bitmap).clearFilters().generate()
                val swatch = palette.vibrantSwatch
                    ?: palette.lightVibrantSwatch
                    ?: palette.mutedSwatch
                    ?: palette.dominantSwatch
                    ?: palette.darkVibrantSwatch
                    ?: palette.darkMutedSwatch
                swatch?.rgb
            }
        }
        outcome.getOrNull()?.let { rgb ->
            value = paletteFromRgb(rgb, fallback.accent)
        }
    }
}
