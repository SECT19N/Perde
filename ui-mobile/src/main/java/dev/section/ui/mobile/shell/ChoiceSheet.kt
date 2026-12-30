package dev.section.ui.mobile.shell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.section.designsystem.R as DesignR

internal class Choice<out T>(
    val value: T,
    val label: String,
    val detail: String = "",
    val font: FontFamily? = null,
)

/** A settings row that shows the [selected] choice and opens a [ChoiceSheet] to change it. */
@Composable
internal fun <T> choiceSetting(
    @DrawableRes icon: Int,
    title: String,
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
): Setting {
    var choosing by remember { mutableStateOf(false) }
    if (choosing) {
        ChoiceSheet(
            title,
            choices,
            selected,
            onSelect = {
                choosing = false
                onSelect(it)
            },
            onDismiss = { choosing = false },
        )
    }
    val value = choices.find { it.value == selected }?.label.orEmpty()
    return Setting(icon, title, value, onClick = { choosing = true })
}

/** A bottom sheet for picking one of [choices]. */
@Composable
internal fun <T> ChoiceSheet(
    title: String,
    choices: List<Choice<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    PerdeSheet(title, onDismiss) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            choices.forEach { choice ->
                ChoiceRow(choice, choice.value == selected) { onSelect(choice.value) }
            }
        }
    }
}

@Composable
private fun ChoiceRow(choice: Choice<*>, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onPrimary else colors.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (selected) 28.dp else 10.dp))
            .background(if (selected) colors.primary else colors.surfaceContainerHighest)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            choice.label,
            Modifier.weight(1f),
            color = content,
            fontFamily = choice.font,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
        )
        if (choice.detail.isNotEmpty()) {
            Text(
                choice.detail,
                color = content.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (selected) Icon(
            painterResource(DesignR.drawable.ic_check),
            contentDescription = null,
            tint = content
        )
    }
}
