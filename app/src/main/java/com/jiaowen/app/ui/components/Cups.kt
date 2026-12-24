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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jiaowen.app.R
import com.jiaowen.app.domain.CupFace
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.ui.AskPhase
import com.jiaowen.app.ui.TossRound
import com.jiaowen.app.ui.theme.JwPalette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.launch

private fun DrawScope.drawCupShadow(
    groundCenter: Offset,
    cupSize: Float,
    alpha: Float,
    strength: Float,
) {
    val topLeft = Offset(groundCenter.x - cupSize * 0.36f, groundCenter.y + cupSize * 0.20f)
    val size = Size(cupSize * 0.72f, cupSize * 0.16f)
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.36f * alpha * strength),
                Color.Black.copy(alpha = 0.14f * alpha * strength),
                Color.Transparent,
            ),
            center = Offset(groundCenter.x, topLeft.y + size.height * 0.42f),
            radius = cupSize * 0.40f,
        ),
        topLeft = topLeft,
        size = size,
    )
}

/** 用生图接口产出并抠图的写实筊杯照片绘制一枚杯身；horizontalScale 模拟翻转侧影。 */
private fun DrawScope.drawJiaobeiCup(
    center: Offset,
    cupSize: Float,
    face: CupFace,
    bitmap: ImageBitmap,
    rotationDegrees: Float,
    alpha: Float,
    horizontalScale: Float,
) {
    val fit = cupSize / max(bitmap.width, bitmap.height).toFloat()
    val drawWidth = bitmap.width * fit
    val drawHeight = bitmap.height * fit
    withTransform({
        translate(left = center.x - cupSize / 2f, top = center.y - cupSize / 2f)
        rotate(degrees = rotationDegrees, pivot = Offset(cupSize / 2f, cupSize / 2f))
        scale(
            scaleX = fit * horizontalScale,
            scaleY = fit,
            pivot = Offset(cupSize / 2f, cupSize / 2f),
        )
    }) {
        drawImage(
            image = bitmap,
            topLeft = Offset((cupSize - drawWidth) / 2f, (cupSize - drawHeight) / 2f),
            alpha = alpha,
        )
    }
}

/** 卦历空状态插画：一对安静叠放的筊杯。 */
fun DrawScope.drawEmptyAltarCups(
    center: Offset,
    cupSize: Float,
    yinBitmap: ImageBitmap,
    yangBitmap: ImageBitmap,
) {
    val offsets = listOf(-cupSize * 0.56f, cupSize * 0.56f)
    val rotations = listOf(-7f, 7f)
    val bitmaps = listOf(yinBitmap, yangBitmap)
    offsets.forEachIndexed { index, offsetX ->
        drawCupShadow(
            groundCenter = Offset(center.x + offsetX, center.y + cupSize * 0.28f),
            cupSize = cupSize,
            alpha = 0.45f,
            strength = 0.5f,
        )
    }
    offsets.forEachIndexed { index, offsetX ->
        drawJiaobeiCup(
            center = Offset(center.x + offsetX, center.y + 3.dp.toPx()),
            cupSize = cupSize,
            face = if (index == 0) CupFace.YIN else CupFace.YANG,
            bitmap = bitmaps[index],
            rotationDegrees = rotations[index],
            alpha = 0.85f,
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
    val trail: Boolean,
)

private fun opposite(face: CupFace): CupFace =
    if (face == CupFace.YIN) CupFace.YANG else CupFace.YIN

private fun smoothstep(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun easeOut(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return 1f - (1f - t) * (1f - t)
}

private fun lerp(from: Offset, to: Offset, progress: Float): Offset = Offset(
    from.x + (to.x - from.x) * progress,
    from.y + (to.y - from.y) * progress,
)

/**
 * 一对筊杯的仪式舞台：拟态筊盘、写实筊杯照片，以及模拟真人「后引 → 前甩 → 脱手 → 翻滚 → 落地回弹」的投掷动画。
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
    val yinBitmap = ImageBitmap.imageResource(id = R.drawable.jiaobei_yin)
    val yangBitmap = ImageBitmap.imageResource(id = R.drawable.jiaobei_yang)
    val bitmapFor = { face: CupFace -> if (face == CupFace.YIN) yinBitmap else yangBitmap }

    val progress = remember { Animatable(1f) }
    val currentOnClack by rememberUpdatedState(onClack)

    LaunchedEffect(round?.roundId, phase) {
        if (phase == AskPhase.THROWING) {
            progress.snapTo(0f)
            var clacked = false
            val clackCollector = launch {
                snapshotFlow { progress.value }.collect { value ->
                    if (!clacked && value >= IMPACT_PROGRESS) {
                        clacked = true
                        currentOnClack()
                    }
                }
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = THROW_DURATION_MS
                    0.0f at 0 using FastOutSlowInEasing
                    0.18f at 190 using FastOutSlowInEasing
                    0.40f at 420 using FastOutLinearInEasing
                    0.82f at 860 using LinearEasing
                    0.91f at 940 using FastOutSlowInEasing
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
        AskPhase.THROWING -> "筊杯被抛起、翻转并落定"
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
        val cupSize = discRadius * 0.86f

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
        val baseX = floatArrayOf(-cupSize * 0.62f, cupSize * 0.62f)
        val baseY = floatArrayOf(cupSize * 0.04f, -cupSize * 0.02f)
        val baseRotation = floatArrayOf(-5f, 4f)
        val spins = intArrayOf(2, -2)
        val p = progress.value

        if (phase == AskPhase.THROWING && p >= IMPACT_PROGRESS) {
            val t = ((p - IMPACT_PROGRESS) / (1f - IMPACT_PROGRESS)).coerceIn(0f, 1f)
            drawCircle(
                color = palette.gold.copy(alpha = 0.34f * (1f - t)),
                radius = discRadius * (0.24f + 0.56f * t),
                center = center,
                style = Stroke(width = 2.dp.toPx() * (1f - t) + 0.4.dp.toPx()),
            )
        }

        val poses = (0 until JiaobeiRules.CUP_COUNT).map { index ->
            val landing = Offset(center.x + baseX[index], center.y + baseY[index])
            val face: CupFace
            var position: Offset
            var rotation: Float
            var scaleFactor: Float
            var horizontalScale = 1f
            var shadowStrength = 1f
            var trail = false
            var groundX = landing.x
            var lift = 0f

            when (phase) {
                AskPhase.IDLE -> {
                    face = CupFace.YIN
                    position = Offset(landing.x, landing.y - cupSize * 0.05f)
                    rotation = baseRotation[index]
                    scaleFactor = 1f
                }

                AskPhase.REVEALED -> {
                    face = finalFaces[index]
                    position = landing
                    rotation = baseRotation[index]
                    scaleFactor = 1f
                }

                AskPhase.THROWING -> {
                    val grip = Offset(
                        center.x + (index - 0.5f) * cupSize * 0.30f,
                        center.y + cupSize * 0.52f,
                    )
                    val windUp = Offset(
                        center.x - cupSize * (0.62f + 0.10f * index),
                        center.y + cupSize * 0.26f,
                    )
                    val release = Offset(
                        center.x + cupSize * (0.30f + 0.18f * index),
                        center.y - cupSize * 0.80f,
                    )
                    when {
                        p < WIND_END -> {
                            position = lerp(grip, windUp, smoothstep(p / WIND_END))
                            rotation = baseRotation[index] - 26f * (p / WIND_END)
                            scaleFactor = 0.86f - 0.06f * (p / WIND_END)
                            face = finalFaces[index]
                        }

                        p < RELEASE_END -> {
                            val t = easeOut((p - WIND_END) / (RELEASE_END - WIND_END))
                            position = lerp(windUp, release, t)
                            rotation = baseRotation[index] - 26f + 18f * t
                            scaleFactor = 0.80f + 0.34f * t
                            face = finalFaces[index]
                        }

                        p < IMPACT_PROGRESS -> {
                            val t = ((p - RELEASE_END) / (IMPACT_PROGRESS - RELEASE_END)).coerceIn(0f, 1f)
                            position = lerp(release, landing, t)
                            lift = cupSize * 0.55f * sin(t * PI.toFloat())
                            position = Offset(position.x, position.y - lift)
                            rotation = baseRotation[index] - 8f + spins[index] * 720f * t
                            scaleFactor = 1.14f - 0.14f * t
                            val flip = cos(t * 4f * PI.toFloat() + index * 0.9f)
                            horizontalScale = maxOf(0.20f, abs(flip))
                            face = if (flip >= 0f) finalFaces[index] else opposite(finalFaces[index])
                            trail = true
                        }

                        else -> {
                            val t = ((p - IMPACT_PROGRESS) / (1f - IMPACT_PROGRESS)).coerceIn(0f, 1f)
                            lift = cupSize * 0.13f * sin(t * PI.toFloat()) * (1f - t)
                            position = Offset(landing.x, landing.y - lift)
                            rotation = baseRotation[index] + 7f * sin(t * 3f * PI.toFloat()) * (1f - t)
                            scaleFactor = 1f
                            face = finalFaces[index]
                        }
                    }
                    groundX = position.x
                    shadowStrength = (1f - lift / (cupSize * 0.75f)).coerceIn(0.20f, 1f)
                }
            }

            val groundY = if (phase == AskPhase.THROWING && p < RELEASE_END) {
                position.y + cupSize * 0.34f
            } else {
                landing.y
            }
            CupPose(
                center = position,
                groundCenter = Offset(groundX, groundY),
                face = face,
                rotation = rotation,
                scaleFactor = scaleFactor,
                horizontalScale = horizontalScale,
                shadowStrength = shadowStrength,
                trail = trail,
            )
        }

        poses.filter { it.trail }.forEach { pose ->
            drawArc(
                color = palette.gold.copy(alpha = 0.26f * (1f - p)),
                startAngle = 200f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(pose.center.x - cupSize * 0.95f, pose.center.y - cupSize * 0.95f),
                size = Size(cupSize * 1.9f, cupSize * 1.9f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )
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
                    bitmap = bitmapFor(pose.face),
                    rotationDegrees = pose.rotation,
                    alpha = 1f,
                    horizontalScale = pose.horizontalScale,
                )
            }
        }
    }
}

private const val THROW_DURATION_MS = 1_080
private const val WIND_END = 0.18f
private const val RELEASE_END = 0.40f
private const val IMPACT_PROGRESS = 0.82f
