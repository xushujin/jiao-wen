package com.jiaowen.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.drawWithCache
import com.jiaowen.app.domain.CupFace
import com.jiaowen.app.domain.Verdict
import com.jiaowen.app.ui.theme.JwPalette
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette
import kotlin.random.Random

/** 宣纸质感背景：径向暖光、底部暗角与固定随机种子的细纸纹。 */
fun Modifier.folkBackground(palette: JwPalette): Modifier = drawWithCache {
    val highlight = Brush.radialGradient(
        colors = listOf(palette.surface.copy(alpha = if (palette.isDark) 0.55f else 0.75f), Color.Transparent),
        center = Offset(size.width * 0.12f, size.height * 0.04f),
        radius = size.maxDimension * 0.85f,
    )
    val vignette = Brush.verticalGradient(
        colors = listOf(Color.Transparent, palette.baseDeep.copy(alpha = 0.72f)),
        startY = size.height * 0.48f,
        endY = size.height,
    )
    val grainRandom = Random(20261221)
    val grainLines = List(96) {
        val x = grainRandom.nextFloat() * size.width
        val y = grainRandom.nextFloat() * size.height
        val length = 6f + grainRandom.nextFloat() * 26f
        val drift = (grainRandom.nextFloat() - 0.5f) * 6f
        Triple(Offset(x, y), Offset(x + drift, y + length), grainRandom.nextFloat())
    }
    val grainDots = List(70) {
        Offset(grainRandom.nextFloat() * size.width, grainRandom.nextFloat() * size.height)
    }
    val grainColor = if (palette.isDark) palette.ink else palette.inkSoft
    val ringCenter = Offset(size.width * 1.02f, size.height * 0.9f)

    onDrawBehind {
        drawRect(color = palette.base)
        drawRect(brush = highlight)
        drawRect(brush = vignette)
        grainLines.forEach { (start, end, weight) ->
            drawLine(
                color = grainColor.copy(alpha = 0.022f + weight * 0.018f),
                start = start,
                end = end,
                strokeWidth = 1.1f,
            )
        }
        grainDots.forEach { center ->
            drawCircle(color = grainColor.copy(alpha = 0.035f), radius = 1.1f, center = center)
        }
        drawCircle(
            color = palette.accent.copy(alpha = if (palette.isDark) 0.05f else 0.045f),
            radius = size.width * 0.58f,
            center = ringCenter,
            style = Stroke(width = 1.4.dp.toPx()),
        )
        drawCircle(
            color = palette.accent.copy(alpha = if (palette.isDark) 0.035f else 0.03f),
            radius = size.width * 0.48f,
            center = ringCenter,
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

/** 新拟态凸起效果：左上浅色高光 + 右下深色投影。 */
fun Modifier.neuRaised(
    palette: JwPalette,
    radius: Dp,
    elevation: Dp = 7.dp,
    color: Color = palette.surface,
): Modifier {
    val shape: Shape = RoundedCornerShape(radius)
    val e = elevation
    return this
        .dropShadow(shape) {
            this.radius = e.toPx() * 1.25f
            this.spread = 0.dp.toPx()
            this.color = palette.darkShadow
            this.alpha = palette.darkShadowAlpha
            this.offset = Offset(e.toPx() * 0.55f, e.toPx() * 0.62f)
        }
        .dropShadow(shape) {
            this.radius = e.toPx() * 1.0f
            this.spread = 0.dp.toPx()
            this.color = palette.lightShadow
            this.alpha = palette.lightShadowAlpha
            this.offset = Offset(-e.toPx() * 0.5f, -e.toPx() * 0.5f)
        }
        .background(color = color, shape = shape)
        .border(
            width = 0.8.dp,
            color = palette.lightShadow.copy(alpha = if (palette.isDark) 0.10f else 0.32f),
            shape = shape,
        )
}

/** 新拟态凹陷效果：内侧上暗下亮，用于输入框、进度槽与选中态底板。 */
fun Modifier.neuInset(
    palette: JwPalette,
    radius: Dp,
    depth: Dp = 4.dp,
    color: Color = palette.surfaceAlt,
): Modifier {
    val shape: Shape = RoundedCornerShape(radius)
    val d = depth
    return this
        .background(color = color, shape = shape)
        .innerShadow(shape) {
            this.radius = d.toPx() * 1.5f
            this.spread = 0.dp.toPx()
            this.color = palette.darkShadow
            this.alpha = palette.darkShadowAlpha * 0.80f
            this.offset = Offset(d.toPx() * 0.55f, d.toPx() * 0.6f)
        }
        .innerShadow(shape) {
            this.radius = d.toPx() * 1.2f
            this.spread = 0.dp.toPx()
            this.color = palette.lightShadow
            this.alpha = palette.lightShadowAlpha * 0.85f
            this.offset = Offset(-d.toPx() * 0.5f, -d.toPx() * 0.5f)
        }
        .border(
            width = 0.7.dp,
            color = palette.darkShadow.copy(alpha = 0.10f),
            shape = shape,
        )
}

@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    inset: Boolean = false,
    elevation: Dp = 7.dp,
    color: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalJwPalette.current
    val resolvedColor = color ?: if (inset) palette.surfaceAlt else palette.surface
    val surfaceModifier = if (inset) {
        Modifier.neuInset(palette = palette, radius = radius, depth = elevation.coerceAtMost(5.dp), color = resolvedColor)
    } else {
        Modifier.neuRaised(palette = palette, radius = radius, elevation = elevation, color = resolvedColor)
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.8f),
        label = "neuCardPress",
    )
    val clickModifier = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = onClickLabel,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(surfaceModifier)
            .then(clickModifier)
            .padding(contentPadding),
        content = content,
    )
}

enum class NeuButtonStyle { PRIMARY, SECONDARY }

@Composable
fun NeuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: NeuButtonStyle = NeuButtonStyle.PRIMARY,
    icon: JwIcon? = null,
    contentDescription: String? = null,
) {
    val palette = LocalJwPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.972f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.75f),
        label = "neuButtonPress",
    )
    val background = when {
        !enabled -> palette.surfaceAlt
        style == NeuButtonStyle.PRIMARY -> palette.accent
        else -> palette.surface
    }
    val contentColor = when {
        !enabled -> palette.inkFaint
        style == NeuButtonStyle.PRIMARY -> palette.onAccent
        else -> palette.ink
    }
    val shape = RoundedCornerShape(28.dp)
    val baseModifier = if (enabled) {
        Modifier
            .neuRaised(
                palette = palette,
                radius = 28.dp,
                elevation = if (pressed) 3.dp else 6.dp,
                color = background,
            )
            .then(
                if (style == NeuButtonStyle.PRIMARY) {
                    Modifier.border(
                        width = 0.9.dp,
                        color = palette.gold.copy(alpha = 0.55f),
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
    } else {
        Modifier
            .background(color = background, shape = shape)
            .border(0.8.dp, palette.darkShadow.copy(alpha = 0.10f), shape)
    }
    Row(
        modifier = modifier
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(baseModifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            JwIcon(icon = icon, tint = contentColor, size = 19.dp)
            Box(Modifier.width(9.dp))
        }
        BasicText(
            text = text,
            style = JwType.button.copy(color = contentColor),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SoftIconButton(
    icon: JwIcon,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    size: Dp = 42.dp,
    filled: Boolean = false,
    enabled: Boolean = true,
    inset: Boolean = false,
) {
    val palette = LocalJwPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.7f),
        label = "iconButtonPress",
    )
    val surfaceModifier = when {
        !enabled -> Modifier.background(palette.surfaceAlt, CircleShape)
        inset -> Modifier.neuInset(palette = palette, radius = size / 2, depth = 2.5.dp)
        else -> Modifier.neuRaised(palette = palette, radius = size / 2, elevation = 4.dp)
    }
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(surfaceModifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        JwIcon(
            icon = icon,
            tint = tint ?: if (enabled) palette.inkSoft else palette.inkFaint,
            filled = filled,
            size = size * 0.48f,
        )
    }
}

@Composable
fun SealStamp(
    text: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    rotation: Float = -4f,
    fontSize: TextUnit = if (size >= 56.dp) 20.sp else 16.sp,
) {
    val palette = LocalJwPalette.current
    val shape = RoundedCornerShape(size * 0.2f)
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { rotationZ = rotation }
            .dropShadow(shape) {
                radius = 6.dp.toPx()
                spread = 0.dp.toPx()
                color = palette.darkShadow
                alpha = 0.45f
                offset = Offset(2.dp.toPx(), 3.dp.toPx())
            }
            .background(background, shape)
            .border(1.4.dp, palette.gold.copy(alpha = 0.62f), shape)
            .padding(size * 0.065f)
            .border(1.dp, contentColor.copy(alpha = 0.42f), RoundedCornerShape(size * 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = JwType.seal.copy(
                color = contentColor,
                fontSize = fontSize,
                lineHeight = fontSize * 1.15f,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun VerdictSeal(
    verdict: Verdict,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    rotation: Float = -4f,
) {
    val palette = LocalJwPalette.current
    val (background, foreground) = when (verdict) {
        Verdict.SHENG -> palette.verdictSheng to palette.onVerdictSheng
        Verdict.YANG -> palette.verdictYang to palette.onVerdictYang
        Verdict.YIN -> palette.verdictYin to palette.onVerdictYin
    }
    SealStamp(
        text = verdict.title,
        background = background,
        contentColor = foreground,
        modifier = modifier,
        size = size,
        rotation = rotation,
        fontSize = if (size >= 56.dp) 20.sp else 14.sp,
    )
}

@Composable
fun FaceBadge(
    face: CupFace,
    modifier: Modifier = Modifier,
    showSideLabel: Boolean = false,
) {
    val palette = LocalJwPalette.current
    val dotColor = if (face == CupFace.YIN) palette.cupYin else palette.cupYang
    Row(
        modifier = modifier
            .neuInset(palette = palette, radius = 50.dp, depth = 2.dp)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(dotColor, CircleShape)
                .border(0.6.dp, palette.ink.copy(alpha = 0.22f), CircleShape),
        )
        Box(Modifier.width(5.dp))
        BasicText(
            text = if (showSideLabel) "${face.label} · ${face.sideLabel}" else face.label,
            style = JwType.small.copy(
                color = palette.ink,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            ),
            maxLines = 1,
        )
    }
}

/** 顶部小标签：左侧短横线 + 强调色文字。 */
@Composable
fun SectionTag(text: String, modifier: Modifier = Modifier, color: Color? = null) {
    val palette = LocalJwPalette.current
    val tint = color ?: palette.accent
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(2.dp)
                .background(tint, RoundedCornerShape(1.dp)),
        )
        Box(Modifier.width(7.dp))
        BasicText(
            text = text,
            style = JwType.label.copy(color = tint),
            maxLines = 1,
        )
    }
}

@Composable
fun OrnamentDivider(modifier: Modifier = Modifier, color: Color? = null) {
    val palette = LocalJwPalette.current
    val tint = color ?: palette.inkFaint
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(listOf(Color.Transparent, tint.copy(alpha = 0.35f))),
                ),
        )
        Canvas(modifier = Modifier.size(10.dp)) {
            val path = Path().apply {
                moveTo(5f, 0.5f)
                lineTo(9.5f, 5f)
                lineTo(5f, 9.5f)
                lineTo(0.5f, 5f)
                close()
            }
            scale(this.size.width / 10f, this.size.height / 10f, pivot = Offset.Zero) {
                drawPath(path, color = tint.copy(alpha = 0.55f))
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(listOf(tint.copy(alpha = 0.35f), Color.Transparent)),
                ),
        )
    }
}

@Composable
fun JwProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
) {
    val palette = LocalJwPalette.current
    val shape = RoundedCornerShape(50)
    val fraction = progress?.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .neuInset(palette = palette, radius = 50.dp, depth = 2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (fraction != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .padding(2.dp)
                    .background(
                        brush = Brush.horizontalGradient(listOf(palette.accent, palette.gold)),
                        shape = shape,
                    ),
            )
        } else {
            val transition = rememberInfiniteTransition(label = "progress")
            val shift by transition.animateFloat(
                initialValue = -0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1_100, easing = LinearEasing),
                ),
                label = "progressShift",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.38f)
                    .fillMaxHeight()
                    .padding(2.dp)
                    .graphicsLayer { translationX = shift * size.width * 2.4f }
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, palette.accent, Color.Transparent),
                        ),
                        shape = shape,
                    ),
            )
        }
    }
}

@Composable
fun JwDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalJwPalette.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isDark) 0.62f else 0.42f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            NeuCard(
                modifier = modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    },
                radius = 26.dp,
                elevation = 9.dp,
                contentPadding = PaddingValues(22.dp),
                content = content,
            )
        }
    }
}

/** 统一样式的提示/确认弹窗。 */
@Composable
fun JwConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String = "取消",
    destructive: Boolean = false,
) {
    val palette = LocalJwPalette.current
    JwDialog(onDismissRequest = onDismiss) {
        BasicText(text = title, style = JwType.sectionTitle.copy(color = palette.ink))
        Box(Modifier.height(10.dp))
        BasicText(text = message, style = JwType.body.copy(color = palette.inkSoft))
        Box(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeuButton(
                text = dismissText,
                onClick = onDismiss,
                style = NeuButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f),
            )
            NeuButton(
                text = confirmText,
                onClick = onConfirm,
                style = NeuButtonStyle.PRIMARY,
                modifier = Modifier.weight(1f),
                contentDescription = if (destructive) "确认$confirmText" else null,
            )
        }
    }
}

@Composable
fun JwChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalJwPalette.current
    val interaction = remember { MutableInteractionSource() }
    val background = if (selected) palette.accent else palette.surface
    val foreground = when {
        !enabled -> palette.inkFaint
        selected -> palette.onAccent
        else -> palette.inkSoft
    }
    Row(
        modifier = modifier
            .height(34.dp)
            .neuRaised(
                palette = palette,
                radius = 50.dp,
                elevation = if (selected) 4.dp else 2.5.dp,
                color = background,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        BasicText(
            text = text,
            style = JwType.small.copy(
                color = foreground,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
            ),
            maxLines = 1,
        )
    }
}

@Composable
fun EmptyHint(text: String, modifier: Modifier = Modifier) {
    val palette = LocalJwPalette.current
    BasicText(
        text = text,
        modifier = modifier,
        style = JwType.small.copy(color = palette.inkFaint, textAlign = TextAlign.Center),
    )
}
