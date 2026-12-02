package io.github.deanalvero.chart.line.demoapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

private val DemoDarkColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),
    secondary = Color(0xFF03DAC6),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceContainer = Color(0xFF1E1E1E)
)

private val DemoLightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    secondary = Color(0xFF018786),
    background = Color(0xFFF8F9FA),
    surface = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF1F3F5)
)

@Composable
@Preview
fun App() {
    var isDarkTheme by rememberSaveable { mutableStateOf(true) }
    App(
        isDarkTheme = isDarkTheme,
        onToggleTheme = { isDarkTheme = !isDarkTheme }
    )
}

@Composable
fun App(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    MaterialTheme(
        colorScheme = if (isDarkTheme) DemoDarkColorScheme else DemoLightColorScheme
    ) {
        LineChartDemoApp(
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme
        )
    }
}
