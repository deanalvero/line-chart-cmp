package io.github.deanalvero.chart.line

import androidx.compose.ui.geometry.Rect
import io.github.deanalvero.chart.line.axis.AxisValue
import io.github.deanalvero.chart.line.axis.XAxis
import io.github.deanalvero.chart.line.axis.YAxis
import io.github.deanalvero.chart.line.data.LineData
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.utils.calculateBounds
import io.github.deanalvero.chart.line.utils.computeStackedSeries
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DataUtilsTest {

    @Test
    fun calculatesBoundsForNegativeCoordinates() {
        val bounds = calculateBounds(
            data = listOf(
                lineOf(Point(-10f, -50f), Point(-5f, -20f), Point(-1f, -10f))
            ),
            xAxis = null,
            yAxis = null,
            isStacked = false
        )

        assertEquals(-10f, bounds.left)
        assertEquals(-1f, bounds.right)
        assertEquals(-50f, bounds.top)
        assertEquals(-10f, bounds.bottom)
    }

    @Test
    fun returnsFallbackBoundsForEmptyInput() {
        assertEquals(
            Rect(0f, 0f, 1f, 1f),
            calculateBounds(emptyList(), null, null, isStacked = false)
        )
    }

    @Test
    fun expandsConstantDataRange() {
        val bounds = calculateBounds(
            data = listOf(lineOf(Point(4f, 12f))),
            xAxis = null,
            yAxis = null,
            isStacked = false
        )

        assertTrue(bounds.width > 0f)
        assertTrue(bounds.height > 0f)
        assertTrue(4f in bounds.left..bounds.right)
        assertTrue(12f in bounds.top..bounds.bottom)
    }

    @Test
    fun honorsFixedAxisBounds() {
        val bounds = calculateBounds(
            data = listOf(lineOf(Point(0f, 10f), Point(5f, 15f))),
            xAxis = XAxis(
                min = AxisValue.Fixed(-2f),
                max = AxisValue.Fixed(8f)
            ),
            yAxis = YAxis(
                min = AxisValue.Fixed(-5f),
                max = AxisValue.Fixed(20f)
            ),
            isStacked = false
        )

        assertEquals(Rect(-2f, -5f, 8f, 20f), bounds)
    }

    @Test
    fun rejectsNonFiniteCoordinates() {
        assertFailsWith<IllegalArgumentException> {
            calculateBounds(
                data = listOf(lineOf(Point(0f, Float.NaN))),
                xAxis = null,
                yAxis = null,
                isStacked = false
            )
        }
    }

    @Test
    fun rejectsInvalidFixedAxisRange() {
        assertFailsWith<IllegalArgumentException> {
            calculateBounds(
                data = listOf(lineOf(Point(0f, 0f), Point(1f, 1f))),
                xAxis = XAxis(
                    min = AxisValue.Fixed(10f),
                    max = AxisValue.Fixed(2f)
                ),
                yAxis = null,
                isStacked = false
            )
        }
    }

    @Test
    fun stackedBoundsIncludeZeroAndCumulativeValues() {
        val bounds = calculateBounds(
            data = listOf(
                lineOf(Point(0f, 2f), Point(1f, 3f)),
                lineOf(Point(0f, 4f), Point(1f, 5f))
            ),
            xAxis = null,
            yAxis = null,
            isStacked = true
        )

        assertEquals(0f, bounds.top)
        assertEquals(8f, bounds.bottom)
    }

    @Test
    fun rejectsMismatchedStackedXCoordinates() {
        assertFailsWith<IllegalArgumentException> {
            computeStackedSeries(
                listOf(
                    listOf(Point(0f, 1f), Point(1f, 2f)),
                    listOf(Point(0f, 3f), Point(2f, 4f))
                )
            )
        }
    }

    @Test
    fun rejectsEmptySeriesWhenStacking() {
        assertFailsWith<IllegalArgumentException> {
            computeStackedSeries(
                listOf(
                    listOf(Point(0f, 1f)),
                    emptyList()
                )
            )
        }
    }

    private fun lineOf(vararg points: Point) = LineData(
        points = points.toList(),
        label = "Test"
    )
}
