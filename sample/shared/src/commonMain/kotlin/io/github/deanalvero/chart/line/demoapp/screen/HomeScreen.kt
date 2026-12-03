package io.github.deanalvero.chart.line.demoapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    selectedScreen: Screen? = null,
    onNavigate: (Screen) -> Unit
) {
    val examples = listOf(
        Screen.BasicChart to "Simple line chart with default styling",
        Screen.MultiLine to "Multiple data series on one chart",
        Screen.StyledChart to "Custom colors, points, and line styles",
        Screen.InteractiveChart to "Interactive markers with detailed info",
        Screen.FinancialChart to "Stock chart with custom formatting",
        Screen.StockListChart to "Stock list with each having a chart",
        Screen.ElectricityPricing to "24-hour electricity rates using step interpolation",
        Screen.RealTimeMonitoring to "Live CPU and memory metrics with a rolling time window",
        Screen.ActualVsForecast to "Compare historical sales with a dashed forecast series",
        Screen.ThresholdTarget to "Compare API latency with a horizontal SLA threshold",
        Screen.InteractiveMultiSeries to "Inspect synchronized latency across multiple services"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Examples",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(examples) { (screen, description) ->
            val isSelected = screen == selectedScreen
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onNavigate(screen) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        screen.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        description,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}
