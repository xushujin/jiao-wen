package com.jiaowen.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jiaowen.app.R
import androidx.compose.ui.unit.sp
import com.jiaowen.app.ui.AppTab
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette

@Composable
fun JwHeader(
    title: String,
    subtitle: String,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFF16100E))
                .border(1.dp, palette.gold.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.jiaobei_logo),
                contentDescription = "筊问",
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = title,
                style = JwType.brand.copy(color = palette.ink),
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            BasicText(
                text = subtitle,
                style = JwType.small.copy(color = palette.inkSoft, letterSpacing = 1.sp),
                maxLines = 1,
            )
        }
        SoftIconButton(
            icon = JwIcon.PALETTE,
            onClick = onThemeClick,
            contentDescription = "切换主题",
        )
    }
}

@Composable
fun JwBottomBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp),
        radius = 30.dp,
        elevation = 8.dp,
        contentPadding = PaddingValues(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val contentColor by animateColorAsState(
                    targetValue = if (selected) palette.onAccent else palette.inkSoft,
                    label = "tabContentColor",
                )
                val icon = when (tab) {
                    AppTab.ASK -> JwIcon.ASK
                    AppTab.HISTORY -> JwIcon.HISTORY
                    AppTab.ABOUT -> JwIcon.ABOUT
                }
                val shape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .selectable(
                            selected = selected,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelectTab(tab) },
                        )
                        .semantics { contentDescription = tab.label }
                        .padding(3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.verticalGradient(listOf(palette.accent, palette.accentDeep)),
                                    shape = shape,
                                )
                                .border(0.8.dp, palette.gold.copy(alpha = 0.5f), shape),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        JwIcon(icon = icon, tint = contentColor, size = 21.dp)
                        Spacer(Modifier.height(3.dp))
                        BasicText(
                            text = tab.label,
                            style = JwType.tab.copy(color = contentColor),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InlineLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val palette = LocalJwPalette.current
    val tint = color ?: palette.accent
    BasicText(
        text = text,
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        style = JwType.small.copy(color = tint, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
        maxLines = 1,
    )
}

@Composable
fun Dot(color: Color, size: Int = 7) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(color, CircleShape),
    )
}
