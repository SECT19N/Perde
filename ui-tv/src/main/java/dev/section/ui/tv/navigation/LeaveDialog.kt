package dev.section.ui.tv.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.section.ui.common.R
import dev.section.ui.tv.shell.Overlay
import dev.section.ui.tv.shell.TvButton
import dev.section.ui.tv.shell.focusedAtStart
import dev.section.ui.tv.theme.colors

/** Asks before closing the app. */
@Composable
internal fun LeaveDialog(onLeave: () -> Unit, onStay: () -> Unit) {
    Overlay(onStay) {
        Column(
            Modifier
                .align(Alignment.Center)
                .width(350.dp)
                .background(colors.surfaceContainer, RoundedCornerShape(52.dp))
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                stringResource(R.string.leave_question),
                Modifier.padding(start = 8.dp, top = 4.dp, bottom = 10.dp),
                style = MaterialTheme.typography.headlineMedium,
            )
            TvButton(
                stringResource(R.string.stay),
                onStay,
                Modifier
                    .fillMaxWidth()
                    .focusedAtStart(),
            )
            TvButton(
                stringResource(R.string.leave),
                onLeave,
                Modifier.fillMaxWidth(),
                color = colors.surfaceContainerHighest,
                contentColor = colors.onSurface,
            )
        }
    }
}
