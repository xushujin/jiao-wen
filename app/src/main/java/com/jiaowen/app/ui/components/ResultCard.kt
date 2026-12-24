package com.jiaowen.app.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.domain.Reading
import com.jiaowen.app.domain.Verdict
import com.jiaowen.app.ui.TossRound
import com.jiaowen.app.ui.theme.JwPalette
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette
import com.jiaowen.app.util.TimeFormat
import com.jiaowen.app.util.saveResultImage
import kotlinx.coroutines.launch

fun verdictColor(mask: Int, palette: JwPalette): Color = when (JiaobeiRules.verdictForMask(mask)) {
    Verdict.SHENG -> palette.verdictSheng
    Verdict.YANG -> palette.verdictYang
    Verdict.YIN -> palette.verdictYin
}

@Composable
fun ResultCard(
    reading: Reading,
    round: TossRound,
    modifier: Modifier = Modifier,
    onShare: () -> Unit = {},
    onAskAnother: () -> Unit = {},
    onSaveImage: () -> Unit = {},
    showActions: Boolean = true,
) {
    val palette = LocalJwPalette.current
    val verdictTint = verdictColor(round.mask, palette)
    NeuCard(
        modifier = modifier.fillMaxWidth(),
        radius = 26.dp,
        elevation = 7.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VerdictSeal(verdict = reading.verdict, size = 70.dp, rotation = -4f)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "卦象 · ${reading.verdict.alias}",
                    style = JwType.label.copy(color = verdictTint),
                )
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = reading.verdict.title,
                    style = JwType.verdict.copy(color = palette.ink),
                )
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = reading.poem,
                    style = JwType.poem.copy(color = palette.inkSoft),
                )
            }
        }
        Spacer(Modifier.height(13.dp))
        OrnamentDivider()
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "筊面",
                style = JwType.label.copy(color = palette.inkFaint),
            )
            Spacer(Modifier.width(8.dp))
            reading.faces.forEachIndexed { index, face ->
                FaceBadge(face = face, showSideLabel = true)
                if (index != reading.faces.lastIndex) Spacer(Modifier.width(6.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        BasicText(
            text = reading.summary,
            style = JwType.body.copy(color = palette.ink),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neuInset(palette = palette, radius = 16.dp, depth = 2.5.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(17.dp)
                    .background(verdictTint, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.width(9.dp))
            BasicText(
                text = reading.advice,
                style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 13.5.sp),
            )
        }
        Spacer(Modifier.height(14.dp))
        OrnamentDivider()
        Spacer(Modifier.height(10.dp))
        ScenarioReadingList(readings = reading.scenarios)
        Spacer(Modifier.height(14.dp))
        if (showActions) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeuButton(
                    text = "保存图片",
                    onClick = onSaveImage,
                    icon = JwIcon.DOWNLOAD,
                    modifier = Modifier.weight(1f),
                    contentDescription = "把结果保存为图片",
                )
                NeuButton(
                    text = "分享此卦",
                    onClick = onShare,
                    icon = JwIcon.SHARE,
                    style = NeuButtonStyle.SECONDARY,
                    modifier = Modifier.weight(1f),
                    contentDescription = "分享本次卦象",
                )
            }
            Spacer(Modifier.height(8.dp))
            NeuButton(
                text = "另问一事",
                onClick = onAskAnother,
                style = NeuButtonStyle.SECONDARY,
                modifier = Modifier.fillMaxWidth(),
                contentDescription = "清空问题并重新开始",
            )
            Spacer(Modifier.height(10.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (round.recordId != null) {
                JwIcon(icon = JwIcon.CHECK, tint = palette.inkFaint, size = 13.dp)
                Spacer(Modifier.width(4.dp))
                BasicText(
                    text = "已记入卦历 · ${TimeFormat.short(round.createdAt)} · ${round.source.label}",
                    style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.sp),
                    maxLines = 1,
                )
            } else {
                BasicText(
                    text = "本次结果未能写入卦历",
                    style = JwType.small.copy(color = palette.danger, fontSize = 11.sp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        BasicText(
            text = JiaobeiRules.RULE_SUMMARY,
            style = JwType.small.copy(color = palette.inkFaint, fontSize = 10.5.sp, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * 结果图导出预览：使用与界面相同的 ResultCard（隐藏操作按钮）实时渲染为图片，
 * 所见即所得，保存后写入相册 Pictures/JiaoWen。
 */
@Composable
fun ResultExportDialog(
    reading: Reading,
    round: TossRound,
    onDismiss: () -> Unit,
) {
    val palette = LocalJwPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val captureLayer = rememberGraphicsLayer()
    var saving by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (!saving) onDismiss() },
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BasicText(
                    text = "结果图片预览",
                    style = JwType.label.copy(color = Color.White.copy(alpha = 0.86f)),
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 610.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    ResultCard(
                        reading = reading,
                        round = round,
                        showActions = false,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .drawWithContent {
                                captureLayer.record { this@drawWithContent.drawContent() }
                                drawLayer(captureLayer)
                            },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NeuButton(
                        text = if (saving) "保存中…" else "保存到相册",
                        onClick = {
                            if (saving) return@NeuButton
                            saving = true
                            scope.launch {
                                try {
                                    val image = captureLayer.toImageBitmap()
                                    val padding = with(density) { 20.dp.roundToPx() }
                                    val path = saveResultImage(
                                        context = context,
                                        image = image,
                                        background = palette.base.toArgb(),
                                        paddingPx = padding,
                                    )
                                    Toast.makeText(context, "已保存到相册：$path", Toast.LENGTH_LONG).show()
                                    onDismiss()
                                } catch (t: Throwable) {
                                    Toast.makeText(
                                        context,
                                        "保存失败：${t.message ?: "未知错误"}",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                } finally {
                                    saving = false
                                }
                            }
                        },
                        icon = JwIcon.DOWNLOAD,
                        enabled = !saving,
                        modifier = Modifier.weight(1f),
                    )
                    NeuButton(
                        text = "取消",
                        onClick = onDismiss,
                        style = NeuButtonStyle.SECONDARY,
                        enabled = !saving,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
