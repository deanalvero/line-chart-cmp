package io.github.deanalvero.chart.line.utils

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.deanalvero.chart.line.axis.AxisValue
import io.github.deanalvero.chart.line.axis.XAxis
import io.github.deanalvero.chart.line.axis.YAxis
import io.github.deanalvero.chart.line.data.LineData
import io.github.deanalvero.chart.line.marker.MarkerData
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.transformer.DataTransformer
import kotlin.math.abs
import kotlin.math.roundToInt

fun calculateBounds(
    data: List<LineData>,
    xAxis: XAxis?,
    yAxis: YAxis?,
    isStacked: Boolean
): Rect {
    val points = data.flatMap { it.points }
    if (points.isEmpty()) return Rect(0f, 0f, 1f, 1f)

    require(points.all { it.x.isFinite() && it.y.isFinite() }) {
        "Chart coordinates must be finite. Check LineData points for NaN or infinity."
    }

    val dataBounds = if (isStacked) {
        val (stackedTop, _) = computeStackedSeries(data.map { it.points })
        val stackedPoints = stackedTop.flatten()
        DataBounds(
            minX = stackedPoints.minOf { it.x },
            maxX = stackedPoints.maxOf { it.x },
            minY = minOf(0f, stackedPoints.minOf { it.y }),
            maxY = maxOf(0f, stackedPoints.maxOf { it.y })
        )
    } else {
        DataBounds(
            minX = points.minOf { it.x },
            maxX = points.maxOf { it.x },
            minY = points.minOf { it.y },
            maxY = points.maxOf { it.y }
        )
    }

    val (minX, maxX) = resolveAxisRange(
        dataMin = dataBounds.minX,
        dataMax = dataBounds.maxX,
        axisMin = xAxis?.min,
        axisMax = xAxis?.max,
        axisName = "X"
    )
    val (minY, maxY) = resolveAxisRange(
        dataMin = dataBounds.minY,
        dataMax = dataBounds.maxY,
        axisMin = yAxis?.min,
        axisMax = yAxis?.max,
        axisName = "Y"
    )

    return Rect(left = minX, top = minY, right = maxX, bottom = maxY)
}

private data class DataBounds(
    val minX: Float,
    val maxX: Float,
    val minY: Float,
    val maxY: Float
)

private fun resolveAxisRange(
    dataMin: Float,
    dataMax: Float,
    axisMin: AxisValue?,
    axisMax: AxisValue?,
    axisName: String
): Pair<Float, Float> {
    val (expandedDataMin, expandedDataMax) =
        if (dataMin == dataMax) expandDegenerateRange(dataMin) else dataMin to dataMax

    val fixedMin = (axisMin as? AxisValue.Fixed)?.value
    val fixedMax = (axisMax as? AxisValue.Fixed)?.value

    require(fixedMin == null || fixedMin.isFinite()) {
        "$axisName-axis minimum must be finite"
    }
    require(fixedMax == null || fixedMax.isFinite()) {
        "$axisName-axis maximum must be finite"
    }

    val min = fixedMin ?: expandedDataMin
    val max = fixedMax ?: expandedDataMax

    require(min < max) {
        "$axisName-axis minimum ($min) must be less than maximum ($max)"
    }
    require((max.toDouble() - min.toDouble()) <= Float.MAX_VALUE.toDouble()) {
        "$axisName-axis range is too large for Float coordinates"
    }

    return min to max
}

private fun expandDegenerateRange(value: Float): Pair<Float, Float> {
    val center = value.toDouble()
    val delta = maxOf(1.0, abs(center) * 0.05)
    val floatLimit = Float.MAX_VALUE.toDouble()

    var min = (center - delta).coerceAtLeast(-floatLimit).toFloat()
    var max = (center + delta).coerceAtMost(floatLimit).toFloat()

    if (min == max) {
        if (value >= 0f) {
            min = value * 0.95f
        } else {
            max = value * 0.95f
        }
    }

    return min to max
}

fun findClosest(
    data: List<LineData>,
    tap: Point,
    transformer: DataTransformer
): List<MarkerData> {
    if (data.isEmpty()) return emptyList()

    val firstLine = data.firstOrNull() ?: return emptyList()
    if (firstLine.points.isEmpty()) return emptyList()

    val first = firstLine.points.minByOrNull { abs(it.x - tap.x) } ?: return emptyList()
    val x = first.x

    return data.mapNotNull { line ->
        if (line.points.isEmpty()) return@mapNotNull null
        val p = line.points.minByOrNull { abs(it.x - x) } ?: return@mapNotNull null
        MarkerData(p, line, transformer.dataToOffset(p))
    }
}

fun calculateMarkerOffset(
    pointOffset: Offset,
    markerSize: IntSize,
    offsetFromPoint: Float,
    containerWidth: Int,
    containerHeight: Int,
    verticalOffset: Int = 0
): IntOffset {
    val markerWidth = markerSize.width.toFloat()
    val markerHeight = markerSize.height.toFloat()

    val preferredX = pointOffset.x + offsetFromPoint
    val preferredY = pointOffset.y - markerHeight / 2 - verticalOffset

    val finalX = when {
        preferredX + markerWidth > containerWidth ->
            pointOffset.x - markerWidth - offsetFromPoint
        preferredX < 0 -> offsetFromPoint
        else -> preferredX
    }

    val finalY = when {
        preferredY < 0 -> offsetFromPoint
        preferredY + markerHeight > containerHeight ->
            containerHeight - markerHeight - offsetFromPoint
        else -> preferredY
    }

    return IntOffset(finalX.roundToInt(), finalY.roundToInt())
}

fun computeStackedSeries(series: List<List<Point>>): Pair<List<List<Point>>, List<List<Point>>> {
    if (series.isEmpty()) return Pair(emptyList(), emptyList())

    require(series.all { it.isNotEmpty() }) {
        "Stacked series cannot be empty"
    }

    val firstSeries = series.first()
    val pointCount = firstSeries.size
    val xValues = firstSeries.map { it.x }

    require(series.all { points -> points.size == pointCount }) {
        "All stacked series must have the same number of points"
    }

    series.forEach { points ->
        require(points.all { it.x.isFinite() && it.y.isFinite() }) {
            "Stacked chart coordinates must be finite"
        }
        require(points.map { it.x } == xValues) {
            "All stacked series must have matching X positions"
        }
    }

    val stacked = Array(series.size) { FloatArray(pointCount) }

    for (pointIndex in 0 until pointCount) {
        var cumulativeValue = 0f
        for (seriesIndex in series.indices) {
            cumulativeValue += series[seriesIndex][pointIndex].y
            require(cumulativeValue.isFinite()) {
                "Stacked values overflow the supported Float range"
            }
            stacked[seriesIndex][pointIndex] = cumulativeValue
        }
    }

    val topPoints = series.indices.map { s ->
        (0 until pointCount).map { i -> Point(xValues[i], stacked[s][i]) }
    }

    val basePoints = series.indices.map { s ->
        (0 until pointCount).map { i ->
            val baseY = if (s == 0) 0f else stacked[s - 1][i]
            Point(xValues[i], baseY)
        }
    }

    return topPoints to basePoints
}
