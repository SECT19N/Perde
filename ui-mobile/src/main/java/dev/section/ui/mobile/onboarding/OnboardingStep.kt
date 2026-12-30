package dev.section.ui.mobile.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A first-launch screen with a title and one button. */
@Composable
internal fun OnboardingStep(
    title: String,
    titleStyle: TextStyle,
    button: String,
    onNext: () -> Unit,
    text: String? = null,
) {
    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            title,
            Modifier
                .padding(horizontal = 4.dp)
                .semantics { heading() },
            color = MaterialTheme.colorScheme.primary,
            style = titleStyle,
        )
        if (text != null) {
            Text(
                text,
                Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
            )
        }
        Spacer(Modifier.weight(1f))
        Button(
            onNext, Modifier
                .fillMaxWidth()
                .height(56.dp), shape = RoundedCornerShape(28.dp)
        ) {
            Text(button, style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        }
    }
}
