package io.github.deanalvero.chart.line.demoapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

private const val latencyThresholdMs = 200f

private val hourlyLatencyMs = listOf(
    92f, 88f, 95f, 103f, 110f, 124f, 148f, 176f, 188f, 205f, 194f, 183f, 172f, 168f, 179f, 191f, 218f, 236f, 221f, 198f, 174f, 151f, 126f, 108f
)

@Composable
fun ThresholdTargetChartScreen() {
    val responsePoints = remember {
        hourlyLatencyMs.mapIndexed { hour, latency ->
            Point(x = hour.toFloat(), y = latency)
        }
    }
    val thresholdPoints = remember {
        listOf(
            Point(x = 0f, y = latencyThresholdMs),
            Point(x = 23f, y = latencyThresholdMs)
        )
    }

    val responseSeries = remember(responsePoints) {
        LineData(
            points = responsePoints,
            label = "API response time",
            segmentStyle = SegmentStyle(
                color = Color(0xFF26A69A),
                strokeWidth = 3.dp
            )
        )
    }
    val thresholdSeries = remember(thresholdPoints) {
        LineData(
            points = thresholdPoints,
            label = "SLA threshold",
            segmentStyle = SegmentStyle(
                color = Color(0xFFE45757),
                strokeWidth = 2.dp,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f))
            )
        )
    }

    val peakLatency = hourlyLatencyMs.maxOrNull()?.toInt() ?: 0
    val samplesOverThreshold = hourlyLatencyMs.count { it > latencyThresholdMs }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Threshold & Target",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Monitor API response times against a 200 ms service-level objective (SLO).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LatencyMetricCard(
                modifier = Modifier.weight(1f),
                label = "Target",
                value = "200 ms"
            )
            LatencyMetricCard(
                modifier = Modifier.weight(1f),
                label = "Peak latency",
                value = "$peakLatency ms"
            )
            LatencyMetricCard(
                modifier = Modifier.weight(1f),
                label = "Above target",
                value = "$samplesOverThreshold / 24"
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
                data = listOf(responseSeries, thresholdSeries),
                xAxis = XAxis(
                    labelCount = 7,
                    valueFormatter = { "${it.toInt().coerceIn(0, 23).toString().padStart(2, '0')}:00" }
                ),
                yAxis = YAxis(
                    labelCount = 5,
                    min = AxisValue.Fixed(0f),
                    max = AxisValue.Fixed(300f),
                    valueFormatter = { "${it.toInt()} ms" }
                ),
                gridLines = GridLines(showVertical = false)
            )
        }

        Text(
            text = "The horizontal dashed line represents the configured 200 ms target. Each point is an illustrative hourly sample.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun LatencyMetricCard(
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
