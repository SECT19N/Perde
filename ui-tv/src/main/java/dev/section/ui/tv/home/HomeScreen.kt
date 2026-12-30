package dev.section.ui.tv.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import dev.section.ui.tv.theme.PerdeTvTheme

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
internal fun HomeScreen(title: String, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxSize(), shape = RectangleShape) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text(title, style = MaterialTheme.typography.displayMedium)
        }
    }
}

@Preview(device = "id:tv_1080p")
@Composable
private fun HomeScreenPreview() {
    PerdeTvTheme { HomeScreen("Perde TV") }
}
