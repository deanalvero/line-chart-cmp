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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.deanalvero.chart.line.LineChart
import io.github.deanalvero.chart.line.axis.AxisValue
import io.github.deanalvero.chart.line.axis.XAxis
import io.github.deanalvero.chart.line.axis.YAxis
import io.github.deanalvero.chart.line.data.LineData
import io.github.deanalvero.chart.line.grid.GridLines
import io.github.deanalvero.chart.line.marker.CrosshairStyle
import io.github.deanalvero.chart.line.marker.Marker
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.segment.SegmentStyle
import kotlinx.coroutines.delay
import kotlin.math.sin

private const val MONITORING_WINDOW_SIZE = 30
private const val SAMPLE_INTERVAL_MILLIS = 1_000L

private data class MonitoringSample(
    val elapsedSeconds: Int,
    val cpuPercent: Float,
    val memoryPercent: Float
)

private fun createMonitoringSample(second: Int): MonitoringSample {
    val time = second.toDouble()
    val cpu = (
        51.0 + 23.0 * sin(time * 0.37) + 9.0 * sin(time * 0.11)
    ).coerceIn(5.0, 98.0).toFloat()
    val memory = (
        64.0 + 7.0 * sin(time * 0.10 - 1.0) + 2.0 * sin(time * 0.035)
    ).coerceIn(30.0, 90.0).toFloat()

    return MonitoringSample(
        elapsedSeconds = second,
        cpuPercent = cpu,
        memoryPercent = memory
    )
}

@Composable
fun RealTimeMonitoringChartScreen() {
    var samples by remember {
        mutableStateOf((0 until MONITORING_WINDOW_SIZE).map(::createMonitoringSample))
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(SAMPLE_INTERVAL_MILLIS)
            val nextSecond = samples.last().elapsedSeconds + 1
            samples = (samples.drop(1) + createMonitoringSample(nextSecond))
        }
    }

    val cpuPoints = samples.mapIndexed { index, sample ->
        Point(x = index.toFloat(), y = sample.cpuPercent)
    }
    val memoryPoints = samples.mapIndexed { index, sample ->
        Point(x = index.toFloat(), y = sample.memoryPercent)
    }
    val lineData = listOf(
        LineData(
            points = cpuPoints,
            label = "CPU",
            segmentStyle = SegmentStyle(
                color = Color(0xFF42A5F5),
                strokeWidth = 3.dp
            )
        ),
        LineData(
            points = memoryPoints,
            label = "Memory",
            segmentStyle = SegmentStyle(
                color = Color(0xFFAB47BC),
                strokeWidth = 3.dp
            )
        )
    )
    val latest = samples.last()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Real-Time Monitoring",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Simulated system metrics updating every second, with a rolling 30-second history.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MonitoringMetricCard(
                modifier = Modifier.weight(1f),
                label = "CPU usage",
                value = "${latest.cpuPercent.toInt()}%",
                color = Color(0xFF42A5F5)
            )
            MonitoringMetricCard(
                modifier = Modifier.weight(1f),
                label = "Memory usage",
                value = "${latest.memoryPercent.toInt()}%",
                color = Color(0xFFAB47BC)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            LineChart(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                data = lineData,
                xAxis = XAxis(
                    labelCount = 6,
                    valueFormatter = { value ->
                        val secondsAgo = value.toInt() - (MONITORING_WINDOW_SIZE - 1)
                        if (secondsAgo == 0) "Now" else "${secondsAgo}s"
                    }
                ),
                yAxis = YAxis(
                    labelCount = 6,
                    min = AxisValue.Fixed(0f),
                    max = AxisValue.Fixed(100f),
                    valueFormatter = { "${it.toInt()}%" }
                ),
                gridLines = GridLines(showVertical = false),
                isSelectionEnabled = true,
                marker = Marker(
                    content = { markerData ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = markerData.line.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${markerData.point.y.toInt()}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    verticalLineStyle = CrosshairStyle(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        strokeWidth = 1.dp
                    )
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(label = "CPU", color = Color(0xFF42A5F5))
            Spacer(modifier = Modifier.size(20.dp))
            LegendItem(label = "Memory", color = Color(0xFFAB47BC))
        }

        Text(
            text = "Drag across the chart to inspect both metrics at the same time. Values are simulated, not device measurements.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun MonitoringMetricCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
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
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}
