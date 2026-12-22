package com.jiaowen.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jiaowen.app.domain.AppTheme
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette
import com.jiaowen.app.ui.theme.palette

/**
 * 全应用唯一的主题选择面板（顶栏与关于页的「更换主题」共用此组件）。
 * 选中态完全由外部传入的 [currentTheme] 决定，不在面板内部保存副本。
 */
@Composable
fun ThemeSheet(
    visible: Boolean,
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    val palette = LocalJwPalette.current
    val sheetShape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)

    Dialog(
        onDismissRequest = onDismiss,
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
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    }
                    .clip(sheetShape)
                    .background(palette.surface, sheetShape)
                    .border(0.9.dp, palette.lightShadow.copy(alpha = 0.35f), sheetShape)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 20.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .background(palette.inkFaint.copy(alpha = 0.45f), CircleShape),
                )
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = "择一配色",
                            style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 21.sp),
                        )
                        Spacer(Modifier.height(3.dp))
                        BasicText(
                            text = "主题即时生效，全局同步 · 仅保存一份设置",
                            style = JwType.small.copy(color = palette.inkSoft),
                        )
                    }
                    SoftIconButton(
                        icon = JwIcon.CLOSE,
                        onClick = onDismiss,
                        contentDescription = "关闭主题面板",
                        size = 38.dp,
                        inset = true,
                    )
                }
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    AppTheme.entries.forEach { theme ->
                        ThemeOptionRow(
                            theme = theme,
                            selected = theme == currentTheme,
                            onClick = { onSelectTheme(theme) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                BasicText(
                    text = "「朱砂」「青岚」为浅色宣纸系，「墨夜」「紫檀」为深色夜读系。",
                    style = JwType.small.copy(color = palette.inkFaint),
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionRow(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalJwPalette.current
    val preview = theme.palette
    val shape = RoundedCornerShape(20.dp)
    val surfaceModifier = if (selected) {
        Modifier.neuInset(palette = palette, radius = 20.dp, depth = 3.dp)
    } else {
        Modifier.neuRaised(palette = palette, radius = 20.dp, elevation = 4.dp)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(surfaceModifier)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 主题缩略预览：以该主题的底色、朱漆与浅木色组成三枚小色条
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(preview.base, RoundedCornerShape(15.dp))
                .border(1.dp, preview.accent.copy(alpha = 0.45f), RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ThemeSwatch(color = preview.cupYin, width = 11)
                ThemeSwatch(color = preview.cupYang, width = 11)
                ThemeSwatch(color = preview.accent, width = 11)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 7.dp)
                    .width(26.dp)
                    .height(2.dp)
                    .background(preview.gold.copy(alpha = 0.8f), CircleShape),
            )
        }
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = theme.title,
                style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 17.sp),
            )
            Spacer(Modifier.height(2.dp))
            BasicText(
                text = theme.subtitle,
                style = JwType.small.copy(color = palette.inkSoft),
                maxLines = 1,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(palette.accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                JwIcon(icon = JwIcon.CHECK, tint = palette.onAccent, size = 15.dp)
            }
        } else {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(1.5.dp, palette.inkFaint.copy(alpha = 0.55f), CircleShape),
            )
        }
    }
}

@Composable
private fun ThemeSwatch(color: Color, width: Int) {
    Box(
        modifier = Modifier
            .width(width.dp)
            .height(23.dp)
            .background(
                brush = Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.75f)),
                ),
                shape = RoundedCornerShape(6.dp),
            ),
    )
}
