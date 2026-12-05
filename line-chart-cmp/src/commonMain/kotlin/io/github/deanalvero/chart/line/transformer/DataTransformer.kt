package io.github.deanalvero.chart.line.transformer

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.github.deanalvero.chart.line.point.Point

class DataTransformer(
    private val bounds: Rect,
    val viewport: Rect
) {
    private val xRange = bounds.width
    private val yRange = bounds.height

    init {
        require(
            bounds.left.isFinite() && bounds.top.isFinite() &&
                bounds.right.isFinite() && bounds.bottom.isFinite()
        ) { "Chart bounds must be finite" }
        require(xRange.isFinite() && yRange.isFinite() && xRange > 0f && yRange > 0f) {
            "Chart bounds must have finite, positive width and height"
        }
        require(
            viewport.left.isFinite() && viewport.top.isFinite() &&
                viewport.right.isFinite() && viewport.bottom.isFinite()
        ) { "Chart viewport must be finite" }
        require(
            viewport.width.isFinite() && viewport.height.isFinite() &&
                viewport.width > 0f && viewport.height > 0f
        ) {
            "Chart viewport must have finite, positive width and height"
        }
    }

    fun dataToOffset(point: Point): Offset {
        require(point.x.isFinite() && point.y.isFinite()) {
            "Chart points must have finite coordinates"
        }
        val nx = (point.x - bounds.left) / xRange
        val ny = (point.y - bounds.top) / yRange
        return Offset(
            viewport.left + nx * viewport.width,
            viewport.bottom - ny * viewport.height
        )
    }

    fun offsetToData(offset: Offset): Point {
        require(offset.x.isFinite() && offset.y.isFinite()) {
            "Pointer offsets must be finite"
        }
        val nx = (offset.x - viewport.left) / viewport.width
        val ny = 1f - (offset.y - viewport.top) / viewport.height
        return Point(
            bounds.left + nx * xRange,
            bounds.top + ny * yRange
        )
    }
}
