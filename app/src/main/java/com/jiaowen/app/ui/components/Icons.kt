package com.jiaowen.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class JwIcon {
    PALETTE,
    ASK,
    HISTORY,
    ABOUT,
    SHARE,
    TRASH,
    STAR,
    CLOSE,
    CHECK,
    REFRESH,
    DOWNLOAD,
    CHEVRON_RIGHT,
    SENSOR,
    INFO,
    SHIELD,
    GLOBE,
}

/** 自绘线性图标，避免引入第三方图标库；所有路径在 24×24 设计坐标系中绘制。 */
@Composable
fun JwIcon(
    icon: JwIcon,
    tint: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    size: Dp = 22.dp,
) {
    Canvas(modifier = modifier.then(Modifier.size(size))) {
        val factor = this.size.minDimension / 24f
        withTransform({ scale(factor, factor, pivot = Offset.Zero) }) {
            drawGlyph(icon = icon, tint = tint, filled = filled)
        }
    }
}

private fun DrawScope.drawGlyph(
    icon: JwIcon,
    tint: Color,
    filled: Boolean,
) {
    val stroke = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (icon) {
        JwIcon.PALETTE -> {
            drawCircle(color = tint, radius = 8.6f, center = Offset(12f, 12f), style = stroke)
            val dots = listOf(
                Offset(8.4f, 9.8f),
                Offset(13.6f, 8.2f),
                Offset(15.6f, 13.2f),
                Offset(10.2f, 15.8f),
            )
            dots.forEachIndexed { index, center ->
                drawCircle(
                    color = tint,
                    radius = if (index == 0) 1.9f else 1.5f,
                    center = center,
                    style = if (index == 0) Fill else stroke,
                )
            }
        }

        JwIcon.ASK -> {
            val crescent = Path().apply {
                moveTo(15.8f, 4.2f)
                cubicTo(9.6f, 5.4f, 6.4f, 10.2f, 7.4f, 14.8f)
                cubicTo(8.4f, 19.2f, 13.2f, 21f, 18.2f, 18.6f)
                cubicTo(14.2f, 17.4f, 11.9f, 14.4f, 12.4f, 10.8f)
                cubicTo(12.8f, 8.2f, 14f, 6f, 15.8f, 4.2f)
                close()
            }
            drawPath(crescent, color = tint, style = stroke)
            drawCircle(color = tint, radius = 1.35f, center = Offset(17.2f, 7.2f))
        }

        JwIcon.HISTORY -> {
            val scroll = Path().apply {
                moveTo(7f, 4.5f)
                lineTo(17f, 4.5f)
                quadraticTo(19f, 4.5f, 19f, 6.5f)
                lineTo(19f, 17.5f)
                quadraticTo(19f, 19.5f, 17f, 19.5f)
                lineTo(7f, 19.5f)
                quadraticTo(5f, 19.5f, 5f, 17.5f)
                lineTo(5f, 6.5f)
                quadraticTo(5f, 4.5f, 7f, 4.5f)
                close()
            }
            drawPath(scroll, color = tint, style = stroke)
            drawLine(tint, Offset(8.4f, 9f), Offset(15.6f, 9f), strokeWidth = 1.8f, cap = StrokeCap.Round)
            drawLine(tint, Offset(8.4f, 12.6f), Offset(15.6f, 12.6f), strokeWidth = 1.8f, cap = StrokeCap.Round)
            drawLine(tint, Offset(8.4f, 16.2f), Offset(13f, 16.2f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        }

        JwIcon.ABOUT -> {
            drawCircle(color = tint, radius = 8.6f, center = Offset(12f, 12f), style = stroke)
            drawCircle(color = tint, radius = 1.25f, center = Offset(12f, 7.8f))
            drawLine(tint, Offset(12f, 11.2f), Offset(12f, 16.6f), strokeWidth = 1.9f, cap = StrokeCap.Round)
        }

        JwIcon.SHARE -> {
            drawCircle(tint, 2.2f, Offset(6f, 12f))
            drawCircle(tint, 2.2f, Offset(17.2f, 5.8f))
            drawCircle(tint, 2.2f, Offset(17.2f, 18.2f))
            drawLine(tint, Offset(7.9f, 11f), Offset(15.3f, 6.9f), strokeWidth = 1.8f, cap = StrokeCap.Round)
            drawLine(tint, Offset(7.9f, 13f), Offset(15.3f, 17.1f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        }

        JwIcon.TRASH -> {
            drawLine(tint, Offset(4.6f, 7f), Offset(19.4f, 7f), strokeWidth = 1.8f, cap = StrokeCap.Round)
            val handle = Path().apply {
                moveTo(9.4f, 7f)
                lineTo(9.4f, 5.4f)
                quadraticTo(9.4f, 4.3f, 10.5f, 4.3f)
                lineTo(13.5f, 4.3f)
                quadraticTo(14.6f, 4.3f, 14.6f, 5.4f)
                lineTo(14.6f, 7f)
            }
            drawPath(handle, color = tint, style = stroke)
            val body = Path().apply {
                moveTo(6.5f, 7f)
                lineTo(7.35f, 18.8f)
                quadraticTo(7.45f, 20f, 8.65f, 20f)
                lineTo(15.35f, 20f)
                quadraticTo(16.55f, 20f, 16.65f, 18.8f)
                lineTo(17.5f, 7f)
            }
            drawPath(body, color = tint, style = stroke)
            drawLine(tint, Offset(10.4f, 10.6f), Offset(10.8f, 16.6f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            drawLine(tint, Offset(13.6f, 10.6f), Offset(13.2f, 16.6f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        }

        JwIcon.STAR -> {
            val star = starPath(center = Offset(12f, 12.6f), outer = 8.4f, inner = 3.7f)
            if (filled) {
                drawPath(star, color = tint)
            } else {
                drawPath(star, color = tint, style = stroke)
            }
        }

        JwIcon.CLOSE -> {
            drawLine(tint, Offset(6.2f, 6.2f), Offset(17.8f, 17.8f), strokeWidth = 1.9f, cap = StrokeCap.Round)
            drawLine(tint, Offset(17.8f, 6.2f), Offset(6.2f, 17.8f), strokeWidth = 1.9f, cap = StrokeCap.Round)
        }

        JwIcon.CHECK -> {
            val check = Path().apply {
                moveTo(5f, 12.6f)
                lineTo(9.8f, 17.4f)
                lineTo(19.2f, 7f)
            }
            drawPath(check, color = tint, style = stroke)
        }

        JwIcon.REFRESH -> {
            drawArc(
                color = tint,
                startAngle = -52f,
                sweepAngle = 292f,
                useCenter = false,
                topLeft = Offset(4.2f, 4.2f),
                size = Size(15.6f, 15.6f),
                style = stroke,
            )
            val arrow = Path().apply {
                moveTo(15.6f, 4.1f)
                lineTo(19.3f, 4.4f)
                lineTo(19f, 8.1f)
            }
            drawPath(arrow, color = tint, style = stroke)
        }

        JwIcon.DOWNLOAD -> {
            drawLine(tint, Offset(12f, 4f), Offset(12f, 15.2f), strokeWidth = 1.9f, cap = StrokeCap.Round)
            val arrow = Path().apply {
                moveTo(7.6f, 11f)
                lineTo(12f, 15.4f)
                lineTo(16.4f, 11f)
            }
            drawPath(arrow, color = tint, style = stroke)
            val tray = Path().apply {
                moveTo(5f, 17.2f)
                lineTo(5f, 18.8f)
                quadraticTo(5f, 20f, 6.2f, 20f)
                lineTo(17.8f, 20f)
                quadraticTo(19f, 20f, 19f, 18.8f)
                lineTo(19f, 17.2f)
            }
            drawPath(tray, color = tint, style = stroke)
        }

        JwIcon.CHEVRON_RIGHT -> {
            val chevron = Path().apply {
                moveTo(9.5f, 5.5f)
                lineTo(16f, 12f)
                lineTo(9.5f, 18.5f)
            }
            drawPath(chevron, color = tint, style = stroke)
        }

        JwIcon.SENSOR -> {
            drawCircle(color = tint, radius = 1.9f, center = Offset(12f, 12f))
            drawArc(
                color = tint,
                startAngle = -48f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = Offset(3.5f, 4f),
                size = Size(17f, 16f),
                style = stroke,
            )
            drawArc(
                color = tint,
                startAngle = 132f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = Offset(3.5f, 4f),
                size = Size(17f, 16f),
                style = stroke,
            )
        }

        JwIcon.INFO -> {
            drawCircle(color = tint, radius = 8.6f, center = Offset(12f, 12f), style = stroke)
            drawCircle(color = tint, radius = 1.15f, center = Offset(12f, 8.2f))
            drawLine(tint, Offset(12f, 11.3f), Offset(12f, 16.2f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        }

        JwIcon.SHIELD -> {
            val shield = Path().apply {
                moveTo(12f, 3.4f)
                lineTo(19f, 6f)
                lineTo(19f, 11.4f)
                cubicTo(19f, 15.8f, 16.2f, 19.2f, 12f, 20.8f)
                cubicTo(7.8f, 19.2f, 5f, 15.8f, 5f, 11.4f)
                lineTo(5f, 6f)
                close()
            }
            drawPath(shield, color = tint, style = stroke)
            val check = Path().apply {
                moveTo(8.8f, 11.8f)
                lineTo(11.1f, 14.1f)
                lineTo(15.4f, 9.5f)
            }
            drawPath(check, color = tint, style = stroke)
        }

        JwIcon.GLOBE -> {
            drawCircle(color = tint, radius = 8.6f, center = Offset(12f, 12f), style = stroke)
            drawLine(tint, Offset(3.6f, 12f), Offset(20.4f, 12f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            val meridian = Path().apply {
                moveTo(12f, 3.4f)
                cubicTo(8.6f, 6.8f, 8.6f, 17.2f, 12f, 20.6f)
                cubicTo(15.4f, 17.2f, 15.4f, 6.8f, 12f, 3.4f)
                close()
            }
            drawPath(meridian, color = tint, style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

private fun starPath(center: Offset, outer: Float, inner: Float): Path {
    val path = Path()
    val points = 5
    for (index in 0 until points * 2) {
        val radius = if (index % 2 == 0) outer else inner
        val angle = (-PI / 2.0) + index * PI / points
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
