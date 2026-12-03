package io.github.deanalvero.chart.line.demoapp.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import io.github.deanalvero.chart.line.marker.CrosshairStyle
import io.github.deanalvero.chart.line.marker.Marker
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.segment.SegmentStyle
import io.github.deanalvero.chart.line.selection.SelectionInfo

private val apiLatencySeries = listOf(
    "Auth API" to listOf(118f, 125f, 121f, 138f, 132f, 145f, 139f, 153f, 148f, 142f, 136f, 129f, 124f),
    "Catalog API" to listOf(164f, 158f, 172f, 181f, 176f, 188f, 194f, 183f, 179f, 171f, 166f, 159f, 154f),
    "Payments API" to listOf(205f, 198f, 212f, 221f, 216f, 229f, 238f, 225f, 218f, 211f, 207f, 199f, 193f)
)

private val apiSeriesColors = listOf(
    Color(0xFF42A5F5),
    Color(0xFF66BB6A),
    Color(0xFFFFA726)
)

@Composable
fun InteractiveMultiSeriesChartScreen() {
    val lineData = remember {
        apiLatencySeries.mapIndexed { index, (name, values) ->
            LineData(
                points = values.mapIndexed { hour, latency ->
                    Point(x = hour.toFloat(), y = latency)
                },
                label = name,
                segmentStyle = SegmentStyle(
                    color = apiSeriesColors[index],
                    strokeWidth = 3.dp
                )
            )
        }
    }
    var selectionInfo by remember { mutableStateOf<SelectionInfo?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Interactive Multi-Series Comparison",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Drag across the chart to compare API latency at the same time across three services.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(390.dp),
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
                    labelCount = 7,
                    valueFormatter = { "${it.toInt().coerceIn(0, 12).toString().padStart(2, '0')}:00" }
                ),
                yAxis = YAxis(
                    labelCount = 5,
                    min = AxisValue.Fixed(0f),
                    max = AxisValue.Fixed(300f),
                    valueFormatter = { "${it.toInt()} ms" }
                ),
                gridLines = GridLines(showVertical = false),
                isSelectionEnabled = true,
                marker = Marker(
                    content = { markerData ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = markerData.line.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${markerData.point.y.toInt()} ms",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = markerData.line.segmentStyle.color,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    verticalLineStyle = CrosshairStyle(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                        strokeWidth = 1.5.dp
                    ),
                    horizontalLineStyle = CrosshairStyle(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        strokeWidth = 1.dp,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                    )
                ),
                onSelectionChange = { info ->
                    if (info.isSelected) selectionInfo = info
                }
            )
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Selected time",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                val selectedData = selectionInfo?.selectedData.orEmpty()
                if (selectedData.isEmpty()) {
                    Text(
                        text = "Drag on the chart to inspect all three services at the same time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val selectedHour = selectedData.first().point.x.toInt()
                    Text(
                        text = "${selectedHour.toString().padStart(2, '0')}:00",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    selectedData.forEach { markerData ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = markerData.line.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = markerData.line.segmentStyle.color
                            )
                            Text(
                                text = "${markerData.point.y.toInt()} ms",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "All three series share the same hourly X coordinates so selection compares corresponding samples.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}
