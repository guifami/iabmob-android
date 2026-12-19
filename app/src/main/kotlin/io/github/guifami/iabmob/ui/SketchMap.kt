package io.github.guifami.iabmob.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.guifami.iabmob.R
import io.github.guifami.iabmob.route.Point
import io.github.guifami.iabmob.trip.Trip
import kotlin.math.cos

private val GROUND = Color(0xFF1F1E1D)
private val STREET = Color(0xFF34312F)
private val AVENUE = Color(0xFF45403C)
private val PARK = Color(0xFF26331F)

/** A drawn map for the demonstration. The streets are only a background, but the path keeps its real shape. */
@Composable
fun SketchMap(
    trip: Trip?,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.map)
    Canvas(modifier.clipToBounds().semantics { contentDescription = description }) {
        drawCity()
        trip?.let { drawTrip(it) }
    }
}

private fun DrawScope.drawCity() {
    drawRect(GROUND)
    rotate(-18f) {
        val block = 34.dp.toPx()
        val reach = size.maxDimension
        drawRect(PARK, Offset(size.width * 0.02f, size.height * 0.62f), Size(block * 3, block * 4))
        drawRect(PARK, Offset(size.width * 0.74f, size.height * 0.16f), Size(block * 2, block * 3))
        var line = 0
        var at = -reach
        while (at < reach * 2) {
            val avenue = line++ % 5 == 0
            val color = if (avenue) AVENUE else STREET
            val width = (if (avenue) 5.dp else 2.dp).toPx()
            drawLine(color, Offset(at, -reach), Offset(at, reach * 2), width)
            drawLine(color, Offset(-reach, at), Offset(reach * 2, at), width)
            at += block
        }
    }
}

private fun DrawScope.drawTrip(trip: Trip) {
    val steps = trip.route?.styled().orEmpty()
    val place = projection(steps.flatMap { it.first.path } + trip.from + trip.to)
    val width = 6.dp.toPx()
    for ((step, style) in steps) {
        val path =
            Path().apply {
                step.path.map(place).forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x, y) else lineTo(x, y) }
            }
        val dots = if (style.dotted) PathEffect.dashPathEffect(floatArrayOf(0.1f, width * 1.8f)) else null
        drawPath(path, GROUND, style = Stroke(width * 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(
            path,
            style.color,
            style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dots),
        )
    }
    drawEnd(place(trip.from), Color.White)
    drawEnd(place(trip.to), Gold)
}

private fun DrawScope.drawEnd(
    center: Offset,
    color: Color,
) {
    drawCircle(color.copy(alpha = 0.25f), 18.dp.toPx(), center)
    drawCircle(color, 10.dp.toPx(), center)
    drawCircle(GROUND, 4.dp.toPx(), center)
}

/** Fits the points in the middle of the drawing with the same scale in both directions. */
private fun DrawScope.projection(points: List<Point>): (Point) -> Offset {
    val stretch = cos(Math.toRadians(points.first().latitude)).toFloat()
    val xs = points.map { it.longitude.toFloat() * stretch }
    val ys = points.map { -it.latitude.toFloat() }
    val margin = 36.dp.toPx()
    val scale =
        minOf(
            (size.width - margin * 2) / (xs.max() - xs.min()).coerceAtLeast(1e-6f),
            (size.height - margin * 2) / (ys.max() - ys.min()).coerceAtLeast(1e-6f),
        )
    val middle = Offset((xs.min() + xs.max()) / 2, (ys.min() + ys.max()) / 2)
    return { Offset(it.longitude.toFloat() * stretch, -it.latitude.toFloat()).minus(middle).times(scale).plus(center) }
}
