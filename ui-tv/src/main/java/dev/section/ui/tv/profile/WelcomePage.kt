package dev.section.ui.tv.profile

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.domain.catalog.Title
import dev.section.domain.profile.Profile
import dev.section.ui.common.R
import dev.section.ui.tv.shell.FocusSurface
import dev.section.ui.tv.shell.Languages
import dev.section.ui.tv.shell.TitleImage
import dev.section.ui.tv.shell.focusedAtStart
import dev.section.ui.tv.theme.colors

/** Asks for a language, and then for the first profile. */
@Composable
internal fun WelcomePage(appName: String, titles: List<Title>, onCreate: (Profile) -> Unit) {
    var creating by rememberSaveable { mutableStateOf(false) }
    if (creating) NewProfileEditor(count = 0, onCreate, onDismiss = { creating = false })
    val current = Locale.current.language
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 48.dp, vertical = 27.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            Modifier
                .width(380.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        ) {
            Text(appName, color = colors.primary, style = MaterialTheme.typography.displayLarge)
            Text(
                stringResource(R.string.welcome_tagline),
                Modifier.padding(bottom = 14.dp),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 20.sp,
                    lineHeight = 30.sp
                ),
            )
            Languages.forEach { language ->
                val isCurrent = language.value == current
                FocusSurface(
                    onClick = {
                        creating = true
                        AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(
                                language.value
                            )
                        )
                    },
                    (if (isCurrent) Modifier.focusedAtStart() else Modifier)
                        .fillMaxWidth()
                        .height(60.dp),
                    focusedRadius = 30.dp,
                    color = colors.surfaceContainerHigh,
                    focusedColor = colors.primary,
                    focusedContentColor = colors.onPrimary,
                ) {
                    Text(
                        language.label,
                        Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 26.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 20.sp,
                            fontFamily = language.font
                        ),
                    )
                }
            }
        }
        Box(
            Modifier
                .width(400.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(56.dp)),
        ) { Posters(titles) }
    }
}

@Composable
private fun Posters(titles: List<Title>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(2) { row ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { column ->
                    TitleImage(
                        titles.getOrNull(row * 3 + column)?.poster,
                        Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}
