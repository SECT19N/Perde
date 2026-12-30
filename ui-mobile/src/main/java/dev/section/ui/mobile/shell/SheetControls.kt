package dev.section.ui.mobile.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val MaxNameLength = 24

@Composable
internal fun NameField(label: String, name: String, onChange: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.labelLarge.copy(
        color = colors.onSurface,
        fontSize = 19.sp,
        lineHeight = 28.sp,
    )
    BasicTextField(
        value = name,
        onValueChange = { onChange(it.take(MaxNameLength)) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        textStyle = style,
        singleLine = true,
        cursorBrush = SolidColor(colors.primary),
        decorationBox = { field ->
            Box(
                Modifier
                    .height(64.dp)
                    .background(colors.surfaceContainerHighest, RoundedCornerShape(22.dp))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (name.isEmpty()) Text(label, color = colors.onSurfaceVariant, style = style)
                field()
            }
        },
    )
}

@Composable
internal fun RowScope.SheetButton(
    label: String,
    background: Color,
    content: Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Button(
        onClick,
        Modifier
            .weight(1f)
            .height(56.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = background, contentColor = content),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
            maxLines = 1
        )
    }
}
