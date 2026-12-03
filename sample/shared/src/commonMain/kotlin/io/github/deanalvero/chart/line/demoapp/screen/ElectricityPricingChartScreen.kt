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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.deanalvero.chart.line.LineChart
import io.github.deanalvero.chart.line.axis.AxisValue
import io.github.deanalvero.chart.line.axis.XAxis
import io.github.deanalvero.chart.line.axis.YAxis
import io.github.deanalvero.chart.line.data.LineData
import io.github.deanalvero.chart.line.data.LineInterpolation
import io.github.deanalvero.chart.line.grid.GridLines
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.segment.SegmentStyle

private val sampleHourlyPrices = listOf(
    8f, 7f, 6f, 6f, 7f, 9f, 14f, 21f, 27f, 24f, 20f, 18f, 17f, 16f, 18f, 22f, 29f, 35f, 33f, 28f, 23f, 19f, 15f, 11f, 11f
)

@Composable
fun ElectricityPricingChartScreen() {
    val points = remember {
        sampleHourlyPrices.mapIndexed { hour, price ->
            Point(x = hour.toFloat(), y = price)
        }
    }
    val lineData = remember(points) {
        LineData(
            points = points,
            label = "Electricity price",
            interpolation = LineInterpolation.Step,
            segmentStyle = SegmentStyle(
                color = Color(0xFFFFA726),
                strokeWidth = 3.dp
            )
        )
    }

    val hourlyValues = sampleHourlyPrices.take(24)
    val currentPrice = hourlyValues.last()
    val averagePrice = hourlyValues.average().toInt()
    val peakPrice = hourlyValues.maxOrNull() ?: currentPrice

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Electricity Pricing",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Illustrative hourly rates across a full day. Step interpolation keeps each rate constant until the next interval.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PriceMetricCard(
                modifier = Modifier.weight(1f),
                label = "23:00 rate",
                value = "$currentPrice¢/kWh"
            )
            PriceMetricCard(
                modifier = Modifier.weight(1f),
                label = "Daily average",
                value = "$averagePrice¢/kWh"
            )
            PriceMetricCard(
                modifier = Modifier.weight(1f),
                label = "Peak rate",
                value = "$peakPrice¢/kWh"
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
                data = listOf(lineData),
                xAxis = XAxis(
                    labelCount = 7,
                    valueFormatter = { value ->
                        val hour = value.toInt().coerceIn(0, 24)
                        "${hour.toString().padStart(2, '0')}:00"
                    }
                ),
                yAxis = YAxis(
                    labelCount = 5,
                    min = AxisValue.Fixed(0f),
                    max = AxisValue.Fixed(40f),
                    valueFormatter = { "${it.toInt()}¢" }
                ),
                gridLines = GridLines(showVertical = false)
            )
        }

        Text(
            text = "Sample data only; values are not connected to a utility provider or live market feed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun PriceMetricCard(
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
