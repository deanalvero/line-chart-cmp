package io.github.deanalvero.chart.line

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.github.deanalvero.chart.line.point.Point
import io.github.deanalvero.chart.line.transformer.DataTransformer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DataTransformerTest {

    @Test
    fun mapsDataToPixelsAndBack() {
        val transformer = DataTransformer(
            bounds = Rect(0f, 10f, 10f, 20f),
            viewport = Rect(0f, 0f, 100f, 200f)
        )
        val point = Point(5f, 15f)

        assertEquals(Offset(50f, 100f), transformer.dataToOffset(point))
        assertEquals(point.x, transformer.offsetToData(Offset(50f, 100f)).x)
        assertEquals(point.y, transformer.offsetToData(Offset(50f, 100f)).y)
    }

    @Test
    fun rejectsZeroWidthDataBounds() {
        assertFailsWith<IllegalArgumentException> {
            DataTransformer(
                bounds = Rect(1f, 0f, 1f, 10f),
                viewport = Rect(0f, 0f, 100f, 100f)
            )
        }
    }

    @Test
    fun rejectsZeroHeightViewport() {
        assertFailsWith<IllegalArgumentException> {
            DataTransformer(
                bounds = Rect(0f, 0f, 10f, 10f),
                viewport = Rect(0f, 0f, 100f, 0f)
            )
        }
    }
}
