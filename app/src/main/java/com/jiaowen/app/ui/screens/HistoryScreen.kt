package com.jiaowen.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jiaowen.app.R
import com.jiaowen.app.data.db.HistoryRecord
import com.jiaowen.app.ui.TossRound
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.domain.Verdict
import com.jiaowen.app.ui.components.FaceBadge
import com.jiaowen.app.ui.components.JwChip
import com.jiaowen.app.ui.components.JwConfirmDialog
import com.jiaowen.app.ui.components.JwDialog
import com.jiaowen.app.ui.components.JwHeader
import com.jiaowen.app.ui.components.JwIcon
import com.jiaowen.app.ui.components.NeuButton
import com.jiaowen.app.ui.components.NeuButtonStyle
import com.jiaowen.app.ui.components.NeuCard
import com.jiaowen.app.ui.components.OrnamentDivider
import com.jiaowen.app.ui.components.ResultExportDialog
import com.jiaowen.app.ui.components.SectionTag
import com.jiaowen.app.ui.components.ScenarioReadingList
import com.jiaowen.app.ui.components.SoftIconButton
import com.jiaowen.app.ui.components.VerdictSeal
import com.jiaowen.app.ui.components.drawEmptyAltarCups
import com.jiaowen.app.ui.components.neuInset
import com.jiaowen.app.ui.theme.JwPalette
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette
import com.jiaowen.app.util.TimeFormat
import com.jiaowen.app.util.sharePlainText

enum class HistoryFilter(val label: String) {
    ALL("全部"),
    SHENG("圣杯"),
    YANG("阳杯"),
    YIN("阴杯"),
    FAVORITE("收藏"),
}

@Composable
fun HistoryScreen(
    history: List<HistoryRecord>,
    onToggleFavorite: (HistoryRecord) -> Unit,
    onDelete: (Long) -> Unit,
    onClearAll: () -> Unit,
    onGoAsk: () -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    val context = LocalContext.current
    var filterName by rememberSaveable { mutableStateOf(HistoryFilter.ALL.name) }
    val filter = HistoryFilter.entries.firstOrNull { it.name == filterName } ?: HistoryFilter.ALL
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteTarget by remember { mutableStateOf<HistoryRecord?>(null) }
    var exportRecord by remember { mutableStateOf<HistoryRecord?>(null) }
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }

    val filtered = remember(history, filter) {
        when (filter) {
            HistoryFilter.ALL -> history
            HistoryFilter.SHENG -> history.filter { it.verdict == Verdict.SHENG }
            HistoryFilter.YANG -> history.filter { it.verdict == Verdict.YANG }
            HistoryFilter.YIN -> history.filter { it.verdict == Verdict.YIN }
            HistoryFilter.FAVORITE -> history.filter { it.isFavorite }
        }
    }
    val favoriteCount = remember(history) { history.count { it.isFavorite } }
    val selectedRecord = selectedId?.let { id -> history.firstOrNull { it.id == id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        JwHeader(
            title = "卦历",
            subtitle = "已记 ${history.size} 卦 · 心念有迹",
            onThemeClick = onThemeClick,
        )

        if (history.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HistoryFilter.entries.forEach { item ->
                    val label = when (item) {
                        HistoryFilter.ALL -> "${item.label} ${history.size}"
                        HistoryFilter.FAVORITE -> "${item.label} $favoriteCount"
                        else -> item.label
                    }
                    JwChip(
                        text = label,
                        selected = item == filter,
                        onClick = { filterName = item.name },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = when (filter) {
                        HistoryFilter.ALL -> "全部记录 · ${filtered.size} 卦"
                        HistoryFilter.FAVORITE -> "收藏的卦 · ${filtered.size} 卦"
                        else -> "${filter.label}记录 · ${filtered.size} 卦"
                    },
                    style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.5.sp),
                    modifier = Modifier.weight(1f),
                )
                SoftIconButton(
                    icon = JwIcon.TRASH,
                    onClick = { showClearConfirm = true },
                    contentDescription = "清空全部卦历",
                    size = 34.dp,
                    tint = palette.inkFaint,
                    inset = true,
                )
            }
            Spacer(Modifier.height(6.dp))
        }

        if (history.isEmpty()) {
            EmptyHistory(
                title = "卦历尚空",
                message = "心有所问时，来掷一筊。\n每一次落定的卦象，都会记在这里。",
                actionText = "去问一卦",
                onAction = onGoAsk,
                modifier = Modifier.weight(1f),
            )
        } else if (filtered.isEmpty()) {
            EmptyHistory(
                title = "此处尚无卦象",
                message = when (filter) {
                    HistoryFilter.FAVORITE -> "还没有收藏的卦。点开一卦，再点亮星标即可收藏。"
                    else -> "还没有「${filter.label}」记录，换个分类看看吧。"
                },
                actionText = "查看全部",
                onAction = { filterName = HistoryFilter.ALL.name },
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(items = filtered, key = { it.id }) { record ->
                    HistoryCard(
                        record = record,
                        onClick = { selectedId = record.id },
                        onToggleFavorite = { onToggleFavorite(record) },
                    )
                }
            }
        }
    }

    if (selectedRecord != null) {
        HistoryDetailDialog(
            record = selectedRecord,
            onDismiss = { selectedId = null },
            onToggleFavorite = { onToggleFavorite(selectedRecord) },
            onSaveImageRequest = { exportRecord = it },
            onShare = {
                sharePlainText(
                    context = context,
                    text = JiaobeiRules.formatShareText(
                        question = selectedRecord.question,
                        mask = selectedRecord.facesMask,
                        timeText = TimeFormat.full(selectedRecord.createdAt),
                    ),
                )
            },
            onDeleteRequest = {
                selectedId = null
                deleteTarget = selectedRecord
            },
        )
    }

    exportRecord?.let { record ->
        val round = remember(record.id) {
            TossRound(
                roundId = record.id,
                mask = record.facesMask,
                source = record.source,
                createdAt = record.createdAt,
                recordId = record.id,
            )
        }
        ResultExportDialog(
            reading = record.reading,
            round = round,
            onDismiss = { exportRecord = null },
        )
    }

    deleteTarget?.let { target ->
        JwConfirmDialog(
            title = "删除这一卦？",
            message = "「${target.question.take(22)}${if (target.question.length > 22) "…" else ""}」将从卦历中移除，删除后不可恢复。",
            confirmText = "删除",
            destructive = true,
            onConfirm = {
                onDelete(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }

    if (showClearConfirm) {
        JwConfirmDialog(
            title = "清空全部卦历？",
            message = "共 ${history.size} 卦将从本机移除，删除后不可恢复。",
            confirmText = "全部清空",
            destructive = true,
            onConfirm = {
                onClearAll()
                showClearConfirm = false
                selectedId = null
            },
            onDismiss = { showClearConfirm = false },
        )
    }
}

@Composable
private fun HistoryCard(
    record: HistoryRecord,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val palette = LocalJwPalette.current
    val verdictTint = verdictTint(record.verdict, palette)
    NeuCard(
        modifier = Modifier.fillMaxWidth(),
        radius = 22.dp,
        elevation = 5.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        onClickLabel = "查看卦象详情",
    ) {
        Row(verticalAlignment = Alignment.Top) {
            VerdictSeal(verdict = record.verdict, size = 50.dp, rotation = -3f)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    BasicText(
                        text = record.question,
                        style = JwType.bodyMedium.copy(color = palette.ink, fontWeight = FontWeight.SemiBold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 2.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    SoftIconButton(
                        icon = JwIcon.STAR,
                        onClick = onToggleFavorite,
                        contentDescription = if (record.isFavorite) "取消收藏" else "收藏此卦",
                        tint = if (record.isFavorite) palette.gold else palette.inkFaint,
                        filled = record.isFavorite,
                        size = 32.dp,
                        inset = true,
                    )
                }
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    record.faces.forEachIndexed { index, face ->
                        FaceBadge(face = face)
                        if (index != record.faces.lastIndex) Spacer(Modifier.width(4.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    BasicText(
                        text = TimeFormat.short(record.createdAt),
                        style = JwType.small.copy(color = palette.inkFaint, fontSize = 10.5.sp),
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText(
                        text = "${record.verdict.title} · ${record.verdict.alias}",
                        style = JwType.small.copy(color = verdictTint, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                    )
                    Spacer(Modifier.weight(1f))
                    BasicText(
                        text = record.source.label,
                        style = JwType.small.copy(color = palette.inkFaint, fontSize = 10.5.sp),
                    )
                    Spacer(Modifier.width(2.dp))
                    JwIcon(icon = JwIcon.CHEVRON_RIGHT, tint = palette.inkFaint, size = 13.dp)
                }
            }
        }
    }
}

@Composable
private fun HistoryDetailDialog(
    record: HistoryRecord,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveImageRequest: (HistoryRecord) -> Unit,
    onShare: () -> Unit,
    onDeleteRequest: () -> Unit,
) {
    val palette = LocalJwPalette.current
    val reading = remember(record.facesMask) { record.reading }
    val verdictTint = verdictTint(record.verdict, palette)
    JwDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .verticalScroll(rememberScrollState()),
        ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VerdictSeal(verdict = reading.verdict, size = 58.dp, rotation = -4f)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "卦象 · ${reading.verdict.alias}",
                    style = JwType.label.copy(color = verdictTint),
                )
                Spacer(Modifier.height(1.dp))
                BasicText(
                    text = reading.verdict.title,
                    style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 22.sp),
                )
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = "${TimeFormat.short(record.createdAt)} · ${record.source.label}",
                    style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.sp),
                )
            }
            SoftIconButton(
                icon = JwIcon.CLOSE,
                onClick = onDismiss,
                contentDescription = "关闭卦象详情",
                size = 36.dp,
                inset = true,
            )
        }
        Spacer(Modifier.height(12.dp))
        OrnamentDivider()
        Spacer(Modifier.height(12.dp))
        SectionTag("所问")
        Spacer(Modifier.height(5.dp))
        BasicText(
            text = record.question,
            style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 16.sp),
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "筊面",
                style = JwType.label.copy(color = palette.inkFaint),
            )
            Spacer(Modifier.width(8.dp))
            reading.faces.forEachIndexed { index, face ->
                FaceBadge(face = face, showSideLabel = true)
                if (index != reading.faces.lastIndex) Spacer(Modifier.width(5.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        BasicText(
            text = reading.poem,
            style = JwType.poem.copy(color = verdictTint),
        )
        Spacer(Modifier.height(6.dp))
        BasicText(
            text = reading.summary,
            style = JwType.body.copy(color = palette.ink),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neuInset(palette = palette, radius = 16.dp, depth = 2.5.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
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
                style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 13.sp),
            )
        }
        Spacer(Modifier.height(12.dp))
        OrnamentDivider()
        Spacer(Modifier.height(10.dp))
        ScenarioReadingList(readings = reading.scenarios)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeuButton(
                text = "分享",
                onClick = onShare,
                icon = JwIcon.SHARE,
                modifier = Modifier.weight(1f),
                contentDescription = "分享此卦",
            )
            NeuButton(
                text = if (record.isFavorite) "已收藏" else "收藏",
                onClick = onToggleFavorite,
                icon = JwIcon.STAR,
                style = NeuButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f),
                contentDescription = if (record.isFavorite) "取消收藏" else "收藏此卦",
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SoftIconButton(
                icon = JwIcon.DOWNLOAD,
                onClick = { onSaveImageRequest(record) },
                contentDescription = "保存为图片",
                size = 36.dp,
                inset = true,
            )
            Spacer(Modifier.width(14.dp))
            SoftIconButton(
                icon = JwIcon.TRASH,
                onClick = onDeleteRequest,
                contentDescription = "删除这一卦",
                size = 36.dp,
                tint = palette.danger,
                inset = true,
            )
        }
        }
    }
}

@Composable
private fun EmptyHistory(
    title: String,
    message: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    val yinBitmap = ImageBitmap.imageResource(id = R.drawable.jiaobei_yin)
    val yangBitmap = ImageBitmap.imageResource(id = R.drawable.jiaobei_yang)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .neuInset(palette = palette, radius = 75.dp, depth = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().semantics { contentDescription = "空卦历插画" }) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val disc = size.minDimension * 0.38f
                drawCircle(
                    color = palette.accent.copy(alpha = 0.22f),
                    radius = disc,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()),
                )
                val cup = disc * 0.72f
                drawEmptyAltarCups(
                    center = center,
                    cupSize = cup,
                    yinBitmap = yinBitmap,
                    yangBitmap = yangBitmap,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        BasicText(
            text = title,
            style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 21.sp),
        )
        Spacer(Modifier.height(7.dp))
        BasicText(
            text = message,
            style = JwType.body.copy(color = palette.inkSoft, textAlign = TextAlign.Center),
        )
        Spacer(Modifier.height(18.dp))
        NeuButton(
            text = actionText,
            onClick = onAction,
            icon = JwIcon.ASK,
            modifier = Modifier.width(190.dp),
        )
    }
}

private fun verdictTint(verdict: Verdict, palette: JwPalette): Color = when (verdict) {
    Verdict.SHENG -> palette.verdictSheng
    Verdict.YANG -> palette.verdictYang
    Verdict.YIN -> palette.verdictYin
}
