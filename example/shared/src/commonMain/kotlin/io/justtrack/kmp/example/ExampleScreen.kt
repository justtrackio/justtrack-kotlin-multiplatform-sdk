package io.justtrack.kmp.example

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

/** The screen both hosts show: the SDK calls as buttons, and their results below. */
@Composable
fun ExampleScreen() {
    MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding()) {
                Buttons(Modifier.weight(1f))
                HorizontalDivider()
                Output(Modifier.height(200.dp))
            }
        }
    }
}

@Composable
private fun Buttons(modifier: Modifier) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("justtrack KMP Example", style = MaterialTheme.typography.headlineSmall)
        exampleSections.forEach { section ->
            Text(section.title, Modifier.padding(top = 16.dp), style = MaterialTheme.typography.titleMedium)
            section.buttons.forEach { button ->
                Button(onClick = button::tap, Modifier.fillMaxWidth()) { Text(button.title) }
            }
        }
    }
}

@Composable
private fun Output(modifier: Modifier) {
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState.maxValue) { scrollState.scrollTo(scrollState.maxValue) }
    SelectionContainer(modifier.fillMaxWidth().verticalScroll(scrollState).padding(16.dp)) {
        Text(
            ExampleOutput.lines.joinToString("\n").ifEmpty { "Results and errors appear here." },
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
