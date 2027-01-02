package dev.section.ui.common

import android.content.Context
import androidx.compose.ui.graphics.Color
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.score.Score

/** Returns the main colour of [image], or null when it can't be loaded. */
suspend fun mainColor(context: Context, image: String): Color? {
    val request = ImageRequest.Builder(context).data(image).size(112).allowHardware(false).build()
    val bitmap = SingletonImageLoader.get(context).execute(request).image?.toBitmap() ?: return null
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    return Color(Score.score(QuantizerCelebi.quantize(pixels, 128)).first())
}
