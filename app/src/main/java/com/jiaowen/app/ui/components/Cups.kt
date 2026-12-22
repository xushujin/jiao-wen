package com.jiaowen.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jiaowen.app.domain.CupFace
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.ui.AskPhase
import com.jiaowen.app.ui.TossRound
import com.jiaowen.app.ui.theme.JwPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 在指定位置绘制一枚筊杯：凸面（阴）为朱漆弧背，平面（阳）为浅木刻面。
 * 所有内部坐标基于 100×100 设计空间，再缩放到 [cupSize]。
 */
fun DrawScope.drawJiaobeiCup(
    center: Offset,
    cupSize: Float,
    face: CupFace,
    rotationDegrees: Float,
    palette: JwPalette,
    alpha: Float = 1f,
    drawShadow: Boolean = true,
) {
    if (drawShadow) {
        val shadowTopLeft = Offset(center.x - cupSize * 0.32f, center.y + cupSize * 0.20f)
        val shadowSize = Size(cupSize * 0.64f, cupSize * 0.16f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.30f * alpha),
                    Color.Black.copy(alpha = 0.13f * alpha),
                    Color.Transparent,
                ),
                center = Offset(center.x, shadowTopLeft.y + shadowSize.height * 0.42f),
                radius = cupSize * 0.36f,
            ),
            topLeft = shadowTopLeft,
            size = shadowSize,
        )
    }
    val outer = Path().apply {
        moveTo(7f, 27f)
        cubicTo(14f, 88f, 86f, 88f, 93f, 27f)
        cubicTo(78f, 55f, 22f, 55f, 7f, 27f)
        close()
    }
    withTransform({
        translate(left = center.x - cupSize / 2f, top = center.y - cupSize / 2f)
        rotate(degrees = rotationDegrees, pivot = Offset(cupSize / 2f, cupSize / 2f))
        scale(scaleX = cupSize / 100f, scaleY = cupSize / 100f, pivot = Offset(50f, 50f))
    }) {
        when (face) {
            CupFace.YIN -> drawYinFace(outer, palette, alpha)
            CupFace.YANG -> drawYangFace(outer, palette, alpha)
        }
    }
}

private fun DrawScope.drawYinFace(outer: Path, palette: JwPalette, alpha: Float) {
    drawPath(
        path = outer,
        brush = Brush.linearGradient(
            colors = listOf(palette.cupYinLight, palette.cupYin, palette.cupYinDeep),
            start = Offset(18f, 30f),
            end = Offset(80f, 86f),
        ),
        alpha = alpha,
    )
    // 弧背高光
    val highlight = Path().apply {
        moveTo(21f, 55f)
        cubicTo(29f, 68f, 43f, 77f, 58f, 80f)
    }
    drawPath(
        path = highlight,
        color = Color.White.copy(alpha = 0.34f * alpha),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round),
    )
    // 内弧暗部
    val innerRim = Path().apply {
        moveTo(86f, 34f)
        cubicTo(72f, 53f, 28f, 53f, 14f, 34f)
    }
    drawPath(
        path = innerRim,
        color = palette.cupYinDeep.copy(alpha = 0.72f * alpha),
        style = Stroke(width = 2.4f, cap = StrokeCap.Round),
    )
    drawPath(
        path = outer,
        color = palette.gold.copy(alpha = 0.62f * alpha),
        style = Stroke(width = 1.8f, join = StrokeJoin.Round),
    )
    // 描金纹
    val emblem = Path().apply {
        moveTo(37f, 63f)
        cubicTo(44f, 69f, 56f, 69f, 63f, 63f)
    }
    drawPath(
        path = emblem,
        color = palette.gold.copy(alpha = 0.85f * alpha),
        style = Stroke(width = 2.4f, cap = StrokeCap.Round),
    )
    drawCircle(
        color = palette.gold.copy(alpha = 0.9f * alpha),
        radius = 2.7f,
        center = Offset(50f, 58.5f),
    )
}

private fun DrawScope.drawYangFace(outer: Path, palette: JwPalette, alpha: Float) {
    drawPath(
        path = outer,
        brush = Brush.linearGradient(
            colors = listOf(palette.cupYangLight, palette.cupYang, palette.cupYangShade),
            start = Offset(20f, 26f),
            end = Offset(80f, 86f),
        ),
        alpha = alpha,
    )
    // 平面内凹的浅刻面
    val carved = Path().apply {
        moveTo(24f, 44f)
        cubicTo(32f, 73f, 68f, 73f, 76f, 44f)
        cubicTo(63f, 57f, 37f, 57f, 24f, 44f)
        close()
    }
    drawPath(path = carved, color = palette.cupYangInner.copy(alpha = 0.92f * alpha))
    drawPath(
        path = carved,
        color = palette.accentDeep.copy(alpha = 0.28f * alpha),
        style = Stroke(width = 1.5f, join = StrokeJoin.Round),
    )
    drawPath(
        path = outer,
        color = palette.accentDeep.copy(alpha = 0.62f * alpha),
        style = Stroke(width = 2.3f, join = StrokeJoin.Round),
    )
    // 木纹
    val grain = Path().apply {
        moveTo(30f, 59f)
        cubicTo(38f, 68f, 49f, 72f, 61f, 72f)
    }
    drawPath(
        path = grain,
        color = palette.inkSoft.copy(alpha = 0.20f * alpha),
        style = Stroke(width = 1.2f, cap = StrokeCap.Round),
    )
    val grainTwo = Path().apply {
        moveTo(38f, 54f)
        cubicTo(44f, 59f, 54f, 61f, 64f, 60f)
    }
    drawPath(
        path = grainTwo,
        color = palette.inkSoft.copy(alpha = 0.15f * alpha),
        style = Stroke(width = 1.0f, cap = StrokeCap.Round),
    )
    // 朱砂点
    drawCircle(
        color = palette.accent.copy(alpha = 0.88f * alpha),
        radius = 3.3f,
        center = Offset(50f, 59f),
    )
}

/**
 * 三筊落定的仪式舞台：拟态筊盘、随动作强度呼吸的光圈，以及三枚筊杯的投掷/翻转动画。
 * 动画进度由本组件在 THROWING 阶段独立驱动，结果揭晓时机由 ViewModel 统一控制。
 */
@Composable
fun TossStage(
    phase: AskPhase,
    round: TossRound?,
    palette: JwPalette,
    motionLevel: () -> Float,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(round?.roundId, phase) {
        if (phase == AskPhase.THROWING) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_000, easing = FastOutSlowInEasing),
            )
        } else {
            progress.snapTo(1f)
        }
    }

    val description = when (phase) {
        AskPhase.IDLE -> "三枚筊杯静置于筊盘中央"
        AskPhase.THROWING -> "三枚筊杯正在落下"
        AskPhase.REVEALED -> {
            val faces = round?.mask?.let(JiaobeiRules::facesFromMask).orEmpty()
            "三枚筊杯已落定：${JiaobeiRules.formatFaces(faces)}"
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(286.dp)
            .semantics { contentDescription = description },
    ) {
        val level = motionLevel().coerceIn(0f, 1f)
        val center = Offset(size.width / 2f, size.height / 2f + 2.dp.toPx())
        val discRadius = min(size.width * 0.37f, size.height * 0.45f)
        val cupSize = discRadius * 0.58f

        // 随摇动强度呼吸的光圈
        drawCircle(
            color = palette.accent.copy(alpha = 0.06f + 0.16f * level),
            radius = discRadius + 10.dp.toPx() + 8.dp.toPx() * level,
            center = center,
            style = Stroke(width = 1.6.dp.toPx()),
        )
        drawCircle(
            color = palette.gold.copy(alpha = 0.04f + 0.10f * level),
            radius = discRadius + 20.dp.toPx() + 14.dp.toPx() * level,
            center = center,
            style = Stroke(width = 1.2.dp.toPx()),
        )

        // 筊盘外圈（凸起边缘）
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    palette.lightShadow.copy(alpha = 0.95f),
                    palette.surface,
                    palette.darkShadow.copy(alpha = 0.55f),
                ),
                start = Offset(center.x - discRadius, center.y - discRadius),
                end = Offset(center.x + discRadius, center.y + discRadius),
            ),
            radius = discRadius + 7.dp.toPx(),
            center = center,
        )
        // 筊盘主体
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.surface, palette.surfaceAlt),
                center = Offset(center.x - discRadius * 0.25f, center.y - discRadius * 0.3f),
                radius = discRadius * 1.5f,
            ),
            radius = discRadius,
            center = center,
        )
        // 内凹落筊区
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.darkShadow.copy(alpha = 0.20f),
                    palette.surfaceAlt,
                    palette.surface.copy(alpha = 0.65f),
                ),
                center = Offset(center.x - discRadius * 0.2f, center.y - discRadius * 0.25f),
                radius = discRadius * 1.35f,
            ),
            radius = discRadius - 24.dp.toPx(),
            center = center,
        )
        drawCircle(
            color = palette.accent.copy(alpha = 0.30f),
            radius = discRadius - 15.dp.toPx(),
            center = center,
            style = Stroke(width = 1.3.dp.toPx()),
        )
        drawCircle(
            color = palette.gold.copy(alpha = 0.42f),
            radius = discRadius - 19.dp.toPx(),
            center = center,
            style = Stroke(width = 0.9.dp.toPx()),
        )
        // 二十四刻度，每三格加长，取「周天」之意
        for (index in 0 until 24) {
            val angle = index * 15.0 * PI / 180.0
            val outerRadius = discRadius - 15.dp.toPx()
            val isMajor = index % 3 == 0
            val innerRadius = outerRadius - (if (isMajor) 8.dp.toPx() else 5.dp.toPx())
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(
                color = palette.gold.copy(alpha = if (isMajor) 0.55f else 0.28f),
                start = center + direction * innerRadius,
                end = center + direction * outerRadius,
                strokeWidth = if (isMajor) 1.6.dp.toPx() else 1.1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        // 中央阴阳鱼式的小圆点装饰
        drawCircle(
            color = palette.accent.copy(alpha = 0.16f),
            radius = discRadius * 0.64f,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        val finalFaces = round?.mask?.let(JiaobeiRules::facesFromMask)
            ?: List(JiaobeiRules.CUP_COUNT) { CupFace.YIN }
        val baseX = floatArrayOf(-cupSize * 1.12f, 0f, cupSize * 1.12f)
        val baseY = floatArrayOf(cupSize * 0.10f, -cupSize * 0.07f, cupSize * 0.11f)
        val baseRotation = floatArrayOf(-8f, 2f, 9f)
        val spins = floatArrayOf(2f, -1f, 1f)

        val p = progress.value
        val drawOrder = intArrayOf(1, 0, 2)
        for (index in drawOrder) {
            val face: CupFace
            val offsetX: Float
            val offsetY: Float
            val rotation: Float
            val scaleFactor: Float
            when (phase) {
                AskPhase.IDLE -> {
                    face = CupFace.YIN
                    offsetX = baseX[index] * 1.04f
                    offsetY = baseY[index]
                    rotation = baseRotation[index]
                    scaleFactor = 1f
                }

                AskPhase.REVEALED -> {
                    face = finalFaces[index]
                    offsetX = baseX[index]
                    offsetY = baseY[index]
                    rotation = baseRotation[index]
                    scaleFactor = 1f
                }

                AskPhase.THROWING -> {
                    val settle = 1f - p
                    val scatter = sin(p * 2f * PI.toFloat() + index * 1.9f) * cupSize * 0.46f * settle
                    val lift = abs(sin(p * 2f * PI.toFloat() + index * 0.85f + 0.4f)) * cupSize * 0.95f * settle
                    offsetX = baseX[index] + scatter
                    offsetY = baseY[index] - lift
                    rotation = baseRotation[index] + spins[index] * 360f * p
                    scaleFactor = 1f + 0.10f * sin(p * PI.toFloat())
                    face = if (p >= 0.86f) {
                        finalFaces[index]
                    } else {
                        val flip = sin(p * 2f * PI.toFloat() * (abs(spins[index]) + 1f) + index * 0.7f)
                        if (flip >= 0f) CupFace.YIN else CupFace.YANG
                    }
                }
            }
            val cupCenter = Offset(center.x + offsetX, center.y + offsetY)
            scale(scale = scaleFactor, pivot = cupCenter) {
                drawJiaobeiCup(
                    center = cupCenter,
                    cupSize = cupSize,
                    face = face,
                    rotationDegrees = rotation,
                    palette = palette,
                )
            }
        }
    }
}
