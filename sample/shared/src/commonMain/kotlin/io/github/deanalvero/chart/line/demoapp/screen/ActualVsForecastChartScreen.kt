package io.github.deanalvero.chart.line.demoapp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.deanalvero.chart.line.LineChart
import io.github.deanalvero.chart.line.axis.AxisValue
import io.github.deanalvero.chart.line.axis.XAxis
import io.github.deanalvero.chart.line.axis.YAxis
import io.github.deanalvero.chart.line.data.LineData
import io.github.deanalvero.chart.line.grid.GridLines
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.segment.SegmentStyle

private val actualDailySales = listOf(
    34f, 37f, 35f, 40f, 43f, 41f, 46f, 44f, 48f, 47f, 51f, 49f, 54f, 57f, 55f
)

private val forecastDailySales = listOf(
    58f, 60f, 59f, 63f, 66f, 64f, 68f, 70f, 69f, 73f, 75f, 72f, 77f, 79f, 81f
)

@Composable
fun ActualVsForecastChartScreen() {
    val actualPoints = remember {
        actualDailySales.mapIndexed { index, value ->
            Point(x = (index + 1).toFloat(), y = value)
        }
    }
    val forecastPoints = remember {
        listOf(Point(x = 15f, y = actualDailySales.last())) +
            forecastDailySales.mapIndexed { index, value ->
                Point(x = (index + 16).toFloat(), y = value)
            }
    }

    val actualSeries = remember(actualPoints) {
        LineData(
            points = actualPoints,
            label = "Actual sales",
            segmentStyle = SegmentStyle(
                color = Color(0xFF2196F3),
                strokeWidth = 3.dp
            )
        )
    }
    val forecastSeries = remember(forecastPoints) {
        LineData(
            points = forecastPoints,
            label = "Forecast sales",
            segmentStyle = SegmentStyle(
                color = Color(0xFFFF9800),
                strokeWidth = 3.dp,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
            )
        )
    }

    val forecastAverage = forecastDailySales.average().toInt()
    val finalActual = actualDailySales.last().toInt()
    val finalForecast = forecastDailySales.last().toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Actual vs Forecast",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Compare recorded sales with a 15-day projection. The dashed series begins at the last actual value.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ForecastMetricCard(
                modifier = Modifier.weight(1f),
                label = "Last actual",
                value = "\$${finalActual}k"
            )
            ForecastMetricCard(
                modifier = Modifier.weight(1f),
                label = "Forecast avg.",
                value = "\$${forecastAverage}k"
            )
            ForecastMetricCard(
                modifier = Modifier.weight(1f),
                label = "Day 30",
                value = "\$${finalForecast}k"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            LineChart(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                data = listOf(actualSeries, forecastSeries),
                xAxis = XAxis(
                    labelCount = 7,
                    valueFormatter = { "D${it.toInt()}" }
                ),
                yAxis = YAxis(
                    labelCount = 5,
                    min = AxisValue.Fixed(20f),
                    max = AxisValue.Fixed(100f),
                    valueFormatter = { "\$${it.toInt()}k" }
                ),
                gridLines = GridLines(showVertical = false)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ForecastLegendItem(color = Color(0xFF2196F3), label = "Actual")
            Spacer(modifier = Modifier.width(24.dp))
            ForecastLegendItem(color = Color(0xFFFF9800), label = "Forecast")
        }

        Text(
            text = "Illustrative sales data only. Forecast values are synthetic and are not generated by a prediction model.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun ForecastMetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ForecastLegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color = color, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
