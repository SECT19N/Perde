package dev.section.ui.mobile.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import dev.section.domain.profile.Appearance
import dev.section.ui.common.colorScheme
import dev.section.ui.common.mainColor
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
