package com.jiaowen.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.domain.Reading
import com.jiaowen.app.domain.TossSource
import com.jiaowen.app.domain.Verdict
import com.jiaowen.app.sensor.SensorAvailability
import com.jiaowen.app.ui.AppViewModel
import com.jiaowen.app.ui.AskPhase
import com.jiaowen.app.ui.AskUiState
import com.jiaowen.app.ui.TossRound
import com.jiaowen.app.ui.components.FaceBadge
import com.jiaowen.app.ui.components.InlineLink
import com.jiaowen.app.ui.components.JwChip
import com.jiaowen.app.ui.components.JwDialog
import com.jiaowen.app.ui.components.JwHeader
import com.jiaowen.app.ui.components.JwIcon
import com.jiaowen.app.ui.components.NeuButton
import com.jiaowen.app.ui.components.NeuButtonStyle
import com.jiaowen.app.ui.components.NeuCard
import com.jiaowen.app.ui.components.OrnamentDivider
import com.jiaowen.app.ui.components.ScenarioReadingList
import com.jiaowen.app.ui.components.SectionTag
import com.jiaowen.app.ui.components.TossStage
import com.jiaowen.app.ui.components.VerdictSeal
import com.jiaowen.app.ui.components.neuInset
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.JwPalette
import com.jiaowen.app.ui.theme.LocalJwPalette
import com.jiaowen.app.util.TimeFormat
import com.jiaowen.app.util.sharePlainText
import kotlinx.coroutines.delay

private val EXAMPLE_QUESTIONS = listOf(
    "此事可成否？",
    "此行顺遂否？",
    "当下该如何取舍？",
)

@Composable
fun AskScreen(
    ask: AskUiState,
    sensorAvailability: SensorAvailability,
    motionLevel: () -> Float,
    onQuestionChange: (String) -> Unit,
    onClearQuestion: () -> Unit,
    onToss: (TossSource) -> Unit,
    onResetRound: (Boolean) -> Unit,
    onThemeClick: () -> Unit,
    onClack: () -> Unit,
    onVerdict: (Verdict, Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    var showRuleDialog by rememberSaveable { mutableStateOf(false) }
    var columnTopInRoot by remember { mutableIntStateOf(0) }
    var resultTopInRoot by remember { mutableIntStateOf(0) }

    LaunchedEffect(ask.phase, ask.round?.roundId) {
        if (ask.phase == AskPhase.REVEALED) {
            delay(650)
            val contentTop = resultTopInRoot - columnTopInRoot + scrollState.value
            val marginPx = with(density) { 56.dp.roundToPx() }
            val target = (contentTop - marginPx).coerceIn(0, scrollState.maxValue)
            scrollState.animateScrollTo(target)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .onGloballyPositioned { columnTopInRoot = it.positionInRoot().y.toInt() }
            .verticalScroll(scrollState)
            .padding(bottom = 112.dp),
    ) {
        JwHeader(
            title = "筊问",
            subtitle = "心有所问 · 一筊定音",
            onThemeClick = onThemeClick,
        )

        QuestionCard(
            ask = ask,
            onQuestionChange = onQuestionChange,
            onClearQuestion = onClearQuestion,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )

        Spacer(Modifier.height(10.dp))

        TossStage(
            phase = ask.phase,
            round = ask.round,
            palette = palette,
            motionLevel = motionLevel,
            onClack = onClack,
            modifier = Modifier.padding(horizontal = 10.dp),
        )

        ModePill(
            ask = ask,
            sensorAvailability = sensorAvailability,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
        )

        AnimatedVisibility(
            visible = ask.phase == AskPhase.REVEALED && ask.round != null,
            enter = fadeIn(tween(360)) + slideInVertically(tween(420)) { fullHeight -> fullHeight / 7 } +
                scaleIn(initialScale = 0.96f, animationSpec = tween(360)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(200)),
        ) {
            val round = ask.round
            if (round != null) {
                val reading = remember(round.mask) { JiaobeiRules.readingForMask(round.mask) }
                LaunchedEffect(round.roundId, reading.verdict) {
                    onVerdict(reading.verdict, round.roundId)
                }
                ResultCard(
                    reading = reading,
                    round = round,
                    onShare = {
                        sharePlainText(
                            context = context,
                            text = JiaobeiRules.formatShareText(
                                question = ask.question.trim(),
                                mask = round.mask,
                                timeText = TimeFormat.full(round.createdAt),
                            ),
                        )
                    },
                    onAskAnother = { onResetRound(true) },
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 14.dp)
                        .onGloballyPositioned { resultTopInRoot = it.positionInRoot().y.toInt() },
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        NeuButton(
            text = when (ask.phase) {
                AskPhase.THROWING -> "筊杯落定中…"
                AskPhase.REVEALED -> "再掷一筊"
                AskPhase.IDLE -> "投掷筊杯"
            },
            onClick = {
                focusManager.clearFocus()
                onToss(TossSource.MANUAL)
            },
            enabled = ask.canToss,
            icon = if (ask.phase == AskPhase.THROWING) null else JwIcon.ASK,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            contentDescription = "手动投掷筊杯",
        )

        Spacer(Modifier.height(10.dp))

        BasicText(
            text = when {
                ask.phase == AskPhase.THROWING -> "静候片刻，筊杯即将落定"
                ask.question.isBlank() -> "先写下所问之事，再上下摇动手机或点按投掷"
                sensorAvailability is SensorAvailability.Available && ask.phase == AskPhase.REVEALED ->
                    "再上下摇一次可重新投掷，或点按上方按钮"

                sensorAvailability is SensorAvailability.Available ->
                    "握稳手机上下轻甩一下即可投掷；左右晃动不会触发，也可以点按上方按钮"

                else -> "${unavailableReason(sensorAvailability)}，已降级为手动投掷"
            },
            style = JwType.small.copy(color = palette.inkFaint, textAlign = TextAlign.Center),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            JwChip(
                text = "掷筊怎么解？",
                selected = false,
                onClick = { showRuleDialog = true },
            )
        }
        Spacer(Modifier.height(4.dp))
    }

    if (showRuleDialog) {
        RuleDialog(onDismiss = { showRuleDialog = false })
    }
}

@Composable
private fun QuestionCard(
    ask: AskUiState,
    onQuestionChange: (String) -> Unit,
    onClearQuestion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    val focusManager = LocalFocusManager.current
    val fieldState = rememberTextFieldState(initialText = ask.question)
    val currentOnQuestionChange by rememberUpdatedState(onQuestionChange)

    LaunchedEffect(ask.question) {
        if (fieldState.text.toString() != ask.question) {
            fieldState.setTextAndPlaceCursorAtEnd(ask.question)
        }
    }
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { text ->
            currentOnQuestionChange(text)
        }
    }

    NeuCard(
        modifier = modifier.fillMaxWidth(),
        radius = 24.dp,
        inset = true,
        elevation = 5.dp,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTag("所问何事")
            Spacer(Modifier.weight(1f))
            BasicText(
                text = "${ask.question.length}/${AppViewModel.MAX_QUESTION_LENGTH}",
                style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.sp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 62.dp),
        ) {
            if (ask.question.isEmpty()) {
                BasicText(
                    text = "写下此刻心中的疑问……",
                    style = JwType.input.copy(color = palette.inkFaint.copy(alpha = 0.85f)),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            BasicTextField(
                state = fieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "所问何事输入框" },
                enabled = ask.phase != AskPhase.THROWING,
                inputTransformation = InputTransformation.maxLengthTrim(AppViewModel.MAX_QUESTION_LENGTH),
                textStyle = JwType.input.copy(color = palette.ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = KeyboardActionHandler { _ -> focusManager.clearFocus() },
                lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 4),
                cursorBrush = SolidColor(palette.accent),
            )
        }
        Spacer(Modifier.height(6.dp))
        if (ask.question.isBlank()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EXAMPLE_QUESTIONS.forEach { example ->
                    JwChip(
                        text = example,
                        selected = false,
                        onClick = {
                            focusManager.clearFocus()
                            onQuestionChange(example)
                        },
                    )
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    text = if (ask.phase == AskPhase.THROWING) {
                        "投掷进行中，暂不可修改问题"
                    } else {
                        "修改问题会重新开始本次问卦"
                    },
                    style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.sp),
                    modifier = Modifier.weight(1f),
                )
                if (ask.phase != AskPhase.THROWING) {
                    InlineLink(
                        text = "清空",
                        onClick = onClearQuestion,
                        color = palette.accent,
                        modifier = Modifier.semantics { contentDescription = "清空问题" },
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    ask: AskUiState,
    sensorAvailability: SensorAvailability,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    val transition = rememberInfiniteTransition(label = "modeDot")
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "modeDotPulse",
    )
    val round = ask.round
    val dotColor = when (ask.phase) {
        AskPhase.THROWING -> palette.gold
        AskPhase.REVEALED -> if (round != null) verdictColor(round.mask, palette) else palette.inkFaint
        AskPhase.IDLE -> if (sensorAvailability is SensorAvailability.Available) palette.accent else palette.inkFaint
    }
    val text = when {
        ask.phase == AskPhase.THROWING -> "筊杯腾空 · 静候落定"
        ask.phase == AskPhase.REVEALED && round != null ->
            "筊杯已定 · ${JiaobeiRules.formatFaces(JiaobeiRules.facesFromMask(round.mask))}"

        sensorAvailability is SensorAvailability.Available -> "上下轻摇手机投掷 · 仅识别竖向晃动"
        else -> "手动模式 · ${unavailableReason(sensorAvailability)}"
    }
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        Row(
            modifier = Modifier
                .neuInset(palette = palette, radius = 50.dp, depth = 2.5.dp)
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(if (ask.phase == AskPhase.IDLE) pulse else 1f)
                    .background(dotColor, CircleShape),
            )
            Spacer(Modifier.width(7.dp))
            BasicText(
                text = text,
                style = JwType.small.copy(color = palette.inkSoft, fontSize = 11.5.sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ResultCard(
    reading: Reading,
    round: TossRound,
    onShare: () -> Unit,
    onAskAnother: () -> Unit,
    modifier: Modifier = Modifier,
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeuButton(
                text = "分享此卦",
                onClick = onShare,
                icon = JwIcon.SHARE,
                modifier = Modifier.weight(1f),
                contentDescription = "分享本次卦象",
            )
            NeuButton(
                text = "另问一事",
                onClick = onAskAnother,
                style = NeuButtonStyle.SECONDARY,
                modifier = Modifier.weight(1f),
                contentDescription = "清空问题并重新开始",
            )
        }
        Spacer(Modifier.height(10.dp))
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

@Composable
private fun RuleDialog(onDismiss: () -> Unit) {
    val palette = LocalJwPalette.current
    JwDialog(onDismissRequest = onDismiss) {
        BasicText(
            text = "掷筊小识",
            style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 21.sp),
        )
        Spacer(Modifier.height(6.dp))
        BasicText(
            text = "一对两枚筊杯，每枚落地后非阴即阳：凸面朝上为阴，平面朝上为阳。四种组合等概率出现。",
            style = JwType.body.copy(color = palette.inkSoft),
        )
        Spacer(Modifier.height(12.dp))
        RuleLine("圣杯", "一阴一阳 · 1/2", "阴阳相济，所问可行。", palette.verdictSheng)
        Spacer(Modifier.height(8.dp))
        RuleLine("阳杯（笑杯）", "两阳 · 1/4", "笑而不答，宜把问题问得更具体。", palette.verdictYang)
        Spacer(Modifier.height(8.dp))
        RuleLine("阴杯（怒杯）", "两阴 · 1/4", "暂未获允，宜缓不宜急。", palette.verdictYin)
        Spacer(Modifier.height(12.dp))
        OrnamentDivider()
        Spacer(Modifier.height(10.dp))
        BasicText(
            text = "阳阴与阴阳同属圣杯：左阳右阴主「先动后收」，左阴右阳主「先静后成」。每种卦象均附事业、学业、财运、感情、健康、出行、人际、抉择八类场景参考。慎重场合常连续掷三次圣杯，这里的“三”是次数，不是筊杯数量。结果由本机随机数生成，仅供民俗文化体验与娱乐。",
            style = JwType.small.copy(color = palette.inkFaint),
        )
        Spacer(Modifier.height(16.dp))
        NeuButton(
            text = "知道了",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RuleLine(title: String, faces: String, description: String, tint: Color) {
    val palette = LocalJwPalette.current
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .background(tint, CircleShape),
        )
        Spacer(Modifier.width(9.dp))
        Column {
            BasicText(
                text = "$title · $faces",
                style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 14.sp),
            )
            BasicText(
                text = description,
                style = JwType.small.copy(color = palette.inkSoft),
            )
        }
    }
}

private fun unavailableReason(availability: SensorAvailability): String =
    (availability as? SensorAvailability.Unavailable)?.reason ?: "传感器不可用"

private fun verdictColor(mask: Int, palette: JwPalette): Color = when (JiaobeiRules.verdictForMask(mask)) {
    Verdict.SHENG -> palette.verdictSheng
    Verdict.YANG -> palette.verdictYang
    Verdict.YIN -> palette.verdictYin
}
