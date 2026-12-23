package com.jiaowen.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jiaowen.app.domain.ScenarioReading
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette

/** 结果卡与卦历详情共用的「分场景参考」列表，覆盖八类常见所问。 */
@Composable
fun ScenarioReadingList(
    readings: List<ScenarioReading>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "分场景参考",
                style = JwType.label.copy(color = palette.inkFaint),
            )
            Spacer(Modifier.weight(1f))
            BasicText(
                text = "${readings.size} 个场景",
                style = JwType.small.copy(color = palette.inkFaint, fontSize = 10.5.sp),
            )
        }
        Spacer(Modifier.height(8.dp))
        readings.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .background(palette.surfaceAlt, RoundedCornerShape(7.dp))
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = item.scenario.title,
                        style = JwType.small.copy(
                            color = palette.ink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                Spacer(Modifier.width(8.dp))
                BasicText(
                    text = item.text,
                    style = JwType.small.copy(
                        color = palette.inkSoft,
                        fontSize = 12.sp,
                        lineHeight = 17.5.sp,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
            if (index != readings.lastIndex) {
                Spacer(Modifier.height(7.dp))
            }
        }
    }
}
