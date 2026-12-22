package com.jiaowen.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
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
import kotlinx.coroutines.launch

private val CUP_OUTLINE = Path().apply {
    moveTo(8f, 31f)
    cubicTo(14f, 84f, 86f, 84f, 92f, 31f)
    cubicTo(70f, 41f, 30f, 41f, 8f, 31f)
    close()
}

private val CUP_THICKNESS = Path().apply {
    moveTo(8f, 36f)
    cubicTo(14f, 89f, 86f, 89f, 92f, 36f)
    cubicTo(70f, 46f, 30f, 46f, 8f, 36f)
    close()
}

/** 软阴影单独绘制，确保两枚筊杯的阴影不会盖住另一枚杯身。 */
private fun DrawScope.drawCupShadow(
    groundCenter: Offset,
    cupSize: Float,
    alpha: Float,
    strength: Float,
) {
    val topLeft = Offset(groundCenter.x - cupSize * 0.31f, groundCenter.y + cupSize * 0.10f)
    val size = Size(cupSize * 0.62f, cupSize * 0.16f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.34f * alpha * strength),
                Color.Black.copy(alpha = 0.13f * alpha * strength),
                Color.Transparent,
            ),
            center = Offset(groundCenter.x, topLeft.y + size.height * 0.42f),
            radius = cupSize * 0.34f,
        ),
        topLeft = topLeft,
        size = size,
    )
}

/**
 * 绘制一枚漆木筊杯：阴面为朱漆凸背，阳面为浅木刻面。
 * 坐标在 100×100 设计空间内绘制，再按 [cupSize] 缩放；[horizontalScale] 用于模拟翻转时的侧影。
 */
private fun DrawScope.drawJiaobeiCup(
    center: Offset,
    cupSize: Float,
    face: CupFace,
    rotationDegrees: Float,
    palette: JwPalette,
    alpha: Float,
    horizontalScale: Float,
) {
    withTransform({
        translate(left = center.x - cupSize / 2f, top = center.y - cupSize / 2f)
        rotate(degrees = rotationDegrees, pivot = Offset(cupSize / 2f, cupSize / 2f))
        scale(
            scaleX = cupSize / 100f * horizontalScale,
            scaleY = cupSize / 100f,
            pivot = Offset(50f, 50f),
        )
    }) {
        // 杯身厚度（底部暗边）
        drawPath(
            path = CUP_THICKNESS,
            color = if (face == CupFace.YIN) palette.cupYinDeep else palette.cupYangShade,
            alpha = alpha,
        )
        if (face == CupFace.YIN) {
            drawPath(
                path = CUP_OUTLINE,
                brush = Brush.linearGradient(
                    colors = listOf(palette.cupYinLight, palette.cupYin, palette.cupYinDeep, palette.cupYin),
                    start = Offset(18f, 28f),
                    end = Offset(84f, 84f),
                ),
                alpha = alpha,
            )
            val highlight = Path().apply {
                moveTo(18f, 48f)
                cubicTo(28f, 64f, 44f, 74f, 61f, 77f)
            }
            drawPath(
                path = highlight,
                color = Color.White.copy(alpha = 0.30f * alpha),
                style = Stroke(width = 3.4f, cap = StrokeCap.Round),
            )
            val innerRim = Path().apply {
                moveTo(82f, 40f)
                cubicTo(68f, 52f, 32f, 52f, 18f, 40f)
            }
            drawPath(
                path = innerRim,
                color = palette.cupYinDeep.copy(alpha = 0.78f * alpha),
                style = Stroke(width = 2.8f, cap = StrokeCap.Round),
            )
            drawPath(
                path = CUP_OUTLINE,
                color = palette.gold.copy(alpha = 0.68f * alpha),
                style = Stroke(width = 1.8f, join = StrokeJoin.Round),
            )
            val emblem = Path().apply {
                moveTo(38f, 64f)
                cubicTo(45f, 70f, 55f, 70f, 62f, 64f)
            }
            drawPath(
                path = emblem,
                color = palette.gold.copy(alpha = 0.88f * alpha),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round),
            )
            drawCircle(
                color = palette.gold.copy(alpha = 0.92f * alpha),
                radius = 2.6f,
                center = Offset(50f, 58f),
            )
            drawOval(
                color = Color.White.copy(alpha = 0.26f * alpha),
                topLeft = Offset(27f, 48f),
                size = Size(9f, 3.6f),
            )
        } else {
            drawPath(
                path = CUP_OUTLINE,
                brush = Brush.linearGradient(
                    colors = listOf(palette.cupYangLight, palette.cupYang, palette.cupYangShade, palette.cupYang),
                    start = Offset(20f, 26f),
                    end = Offset(82f, 84f),
                ),
                alpha = alpha,
            )
            val carved = Path().apply {
                moveTo(22f, 44f)
                cubicTo(30f, 70f, 70f, 70f, 78f, 44f)
                cubicTo(64f, 52f, 36f, 52f, 22f, 44f)
                close()
            }
            drawPath(path = carved, color = palette.cupYangInner.copy(alpha = 0.95f * alpha))
            drawPath(
                path = carved,
                color = palette.accentDeep.copy(alpha = 0.34f * alpha),
                style = Stroke(width = 1.6f, join = StrokeJoin.Round),
            )
            drawPath(
                path = CUP_OUTLINE,
                color = palette.accentDeep.copy(alpha = 0.72f * alpha),
                style = Stroke(width = 2.6f, join = StrokeJoin.Round),
            )
            val grainA = Path().apply {
                moveTo(29f, 59f)
                cubicTo(38f, 69f, 50f, 73f, 63f, 72f)
            }
            val grainB = Path().apply {
                moveTo(38f, 53f)
                cubicTo(45f, 59f, 55f, 61f, 65f, 60f)
            }
            drawPath(
                path = grainA,
                color = palette.inkSoft.copy(alpha = 0.22f * alpha),
                style = Stroke(width = 1.2f, cap = StrokeCap.Round),
            )
            drawPath(
                path = grainB,
                color = palette.inkSoft.copy(alpha = 0.16f * alpha),
                style = Stroke(width = 1.0f, cap = StrokeCap.Round),
            )
            drawCircle(
                color = palette.accent.copy(alpha = 0.9f * alpha),
                radius = 3.4f,
                center = Offset(50f, 59f),
            )
            drawOval(
                color = Color.White.copy(alpha = 0.30f * alpha),
                topLeft = Offset(28f, 47f),
                size = Size(10f, 3.8f),
            )
        }
    }
}

/** 卦历空状态插画：一对安静叠放的筊杯。 */
fun DrawScope.drawEmptyAltarCups(center: Offset, cupSize: Float, palette: JwPalette) {
    val offsets = listOf(-cupSize * 0.95f, cupSize * 0.95f)
    val rotations = listOf(-9f, 9f)
    offsets.forEachIndexed { index, offsetX ->
        drawCupShadow(
            groundCenter = Offset(center.x + offsetX, center.y + 3.dp.toPx()),
            cupSize = cupSize,
            alpha = 0.5f,
            strength = 0.5f,
        )
    }
    offsets.forEachIndexed { index, offsetX ->
        drawJiaobeiCup(
            center = Offset(center.x + offsetX, center.y + 3.dp.toPx()),
            cupSize = cupSize,
            face = CupFace.YIN,
            rotationDegrees = rotations[index],
            palette = palette,
            alpha = 0.55f,
            horizontalScale = 1f,
        )
    }
}

private data class CupPose(
    val center: Offset,
    val groundCenter: Offset,
    val face: CupFace,
    val rotation: Float,
    val scaleFactor: Float,
    val horizontalScale: Float,
    val shadowStrength: Float,
)

private fun opposite(face: CupFace): CupFace =
    if (face == CupFace.YIN) CupFace.YANG else CupFace.YIN

/**
 * 一对筊杯的仪式舞台：拟态筊盘、随动作强度呼吸的光圈，以及带抛起、翻转、回弹的投掷动画。
 */
@Composable
fun TossStage(
    phase: AskPhase,
    round: TossRound?,
    palette: JwPalette,
    motionLevel: () -> Float,
    onClack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(1f) }
    val currentOnClack by rememberUpdatedState(onClack)

    LaunchedEffect(round?.roundId, phase) {
        if (phase == AskPhase.THROWING) {
            progress.snapTo(0f)
            var clacked = false
            val clackCollector = launch {
                snapshotFlow { progress.value }.collect { value ->
                    if (!clacked && value >= CLACK_PROGRESS) {
                        clacked = true
                        currentOnClack()
                    }
                }
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = THROW_DURATION_MS
                    0.0f at 0 using FastOutLinearInEasing
                    0.38f at 300 using FastOutSlowInEasing
                    0.62f at 520 using LinearEasing
                    0.82f at 760 using FastOutLinearInEasing
                    0.91f at 850 using FastOutSlowInEasing
                    1.0f at THROW_DURATION_MS using FastOutSlowInEasing
                },
            )
            clackCollector.cancel()
        } else {
            progress.snapTo(1f)
        }
    }

    val description = when (phase) {
        AskPhase.IDLE -> "一对筊杯静置于筊盘中央"
        AskPhase.THROWING -> "筊杯腾空翻转，即将落定"
        AskPhase.REVEALED -> {
            val faces = round?.mask?.let(JiaobeiRules::facesFromMask).orEmpty()
            "筊杯已落定：${JiaobeiRules.formatFaces(faces)}"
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
        val discRadius = min(size.width * 0.36f, size.height * 0.45f)
        val cupSize = discRadius * 0.72f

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
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.surface, palette.surfaceAlt),
                center = Offset(center.x - discRadius * 0.25f, center.y - discRadius * 0.3f),
                radius = discRadius * 1.5f,
            ),
            radius = discRadius,
            center = center,
        )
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
        drawCircle(
            color = palette.accent.copy(alpha = 0.16f),
            radius = discRadius * 0.64f,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )

        val finalFaces = round?.mask?.let(JiaobeiRules::facesFromMask)
            ?: List(JiaobeiRules.CUP_COUNT) { CupFace.YIN }
        val baseX = floatArrayOf(-cupSize * 0.78f, cupSize * 0.78f)
        val baseY = floatArrayOf(cupSize * 0.04f, -cupSize * 0.03f)
        val baseRotation = floatArrayOf(-7f, 8f)
        val spins = intArrayOf(2, -2)
        val p = progress.value

        if (phase == AskPhase.THROWING && p >= CLACK_PROGRESS) {
            val t = ((p - CLACK_PROGRESS) / (1f - CLACK_PROGRESS)).coerceIn(0f, 1f)
            drawCircle(
                color = palette.gold.copy(alpha = 0.38f * (1f - t)),
                radius = discRadius * (0.22f + 0.58f * t),
                center = center,
                style = Stroke(width = 2.dp.toPx() * (1f - t) + 0.4.dp.toPx()),
            )
        }

        val settle = ((p - CLACK_PROGRESS) / (1f - CLACK_PROGRESS)).coerceIn(0f, 1f)
        val launchP = (p / CLACK_PROGRESS).coerceIn(0f, 1f)
        val arc = sin(launchP * PI.toFloat()) * cupSize * 1.50f
        val bounce = if (p > CLACK_PROGRESS) {
            sin(settle * PI.toFloat()) * cupSize * 0.18f
        } else {
            0f
        }
        val lift = arc + bounce

        val poses = (0 until JiaobeiRules.CUP_COUNT).map { index ->
            val face: CupFace
            val offsetX: Float
            val offsetY: Float
            val rotation: Float
            val scaleFactor: Float
            val horizontalScale: Float
            when (phase) {
                AskPhase.IDLE -> {
                    face = CupFace.YIN
                    offsetX = baseX[index] * 1.04f
                    offsetY = baseY[index]
                    rotation = baseRotation[index]
                    scaleFactor = 1f
                    horizontalScale = 1f
                }

                AskPhase.REVEALED -> {
                    face = finalFaces[index]
                    offsetX = baseX[index]
                    offsetY = baseY[index]
                    rotation = baseRotation[index]
                    scaleFactor = 1f
                    horizontalScale = 1f
                }

                AskPhase.THROWING -> {
                    val scatter = sin(p * 2f * PI.toFloat() + index * PI.toFloat()) *
                        cupSize * 0.55f * (1f - settle)
                    offsetX = baseX[index] + scatter
                    offsetY = baseY[index] - lift
                    rotation = baseRotation[index] + spins[index] * 360f * p
                    scaleFactor = 1f + 0.12f * sin(p * PI.toFloat())
                    val flip = cos(p * 4f * PI.toFloat() + index * 0.8f)
                    horizontalScale = if (p >= 0.86f) 1f else maxOf(0.22f, abs(flip))
                    face = if (p >= CLACK_PROGRESS) {
                        finalFaces[index]
                    } else if (flip >= 0f) {
                        finalFaces[index]
                    } else {
                        opposite(finalFaces[index])
                    }
                }
            }
            val shadowStrength = (1f - lift / (cupSize * 1.3f)).coerceIn(0.18f, 1f)
            CupPose(
                center = Offset(center.x + offsetX, center.y + offsetY),
                groundCenter = Offset(center.x + offsetX * 0.85f, center.y + baseY[index]),
                face = face,
                rotation = rotation,
                scaleFactor = scaleFactor,
                horizontalScale = horizontalScale,
                shadowStrength = shadowStrength,
            )
        }

        if (phase == AskPhase.THROWING && p < 0.86f) {
            val trailAlpha = 0.30f * (1f - p)
            poses.forEach { pose ->
                drawArc(
                    color = palette.gold.copy(alpha = trailAlpha),
                    startAngle = 200f,
                    sweepAngle = 78f,
                    useCenter = false,
                    topLeft = Offset(pose.center.x - cupSize * 0.92f, pose.center.y - cupSize * 0.92f),
                    size = Size(cupSize * 1.84f, cupSize * 1.84f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        poses.forEach { pose ->
            drawCupShadow(
                groundCenter = pose.groundCenter,
                cupSize = cupSize,
                alpha = 1f,
                strength = pose.shadowStrength,
            )
        }
        poses.forEach { pose ->
            scale(scale = pose.scaleFactor, pivot = pose.center) {
                drawJiaobeiCup(
                    center = pose.center,
                    cupSize = cupSize,
                    face = pose.face,
                    rotationDegrees = pose.rotation,
                    palette = palette,
                    alpha = 1f,
                    horizontalScale = pose.horizontalScale,
                )
            }
        }
    }
}

private const val THROW_DURATION_MS = 1_050
private const val CLACK_PROGRESS = 0.80f
