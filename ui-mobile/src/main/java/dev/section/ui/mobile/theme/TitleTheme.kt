package dev.section.ui.mobile.theme

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.score.Score
import dev.section.domain.profile.Appearance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Uses the colours of [poster], unless [appearance] turns that off. */
@Composable
internal fun TitleTheme(poster: String?, appearance: Appearance, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val app = MaterialTheme.colorScheme
    val own by produceState<ColorScheme?>(null, poster, appearance) {
        value = if (poster == null || !appearance.titleColours) {
            null
        } else {
            withContext(Dispatchers.Default) {
                mainColor(context, poster)?.let {
                    colorScheme(
                        appearance,
                        it
                    )
                }
            }
        }
    }
    MaterialTheme(own ?: app, typography = MaterialTheme.typography, content = content)
}

private suspend fun mainColor(context: Context, image: String): Color? {
    val request = ImageRequest.Builder(context).data(image).size(112).allowHardware(false).build()
    val bitmap = SingletonImageLoader.get(context).execute(request).image?.toBitmap() ?: return null
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
    return Color(Score.score(QuantizerCelebi.quantize(pixels, 128)).first())
}
