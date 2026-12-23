package com.jiaowen.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jiaowen.app.BuildConfig
import com.jiaowen.app.R
import com.jiaowen.app.data.update.UpdateInfo
import com.jiaowen.app.domain.AppTheme
import com.jiaowen.app.ui.UpdateStatus
import com.jiaowen.app.ui.UpdateUiState
import com.jiaowen.app.ui.components.InlineLink
import com.jiaowen.app.ui.components.JwChip
import com.jiaowen.app.ui.components.JwHeader
import com.jiaowen.app.ui.components.JwIcon
import com.jiaowen.app.ui.components.JwProgressBar
import com.jiaowen.app.ui.components.NeuButton
import com.jiaowen.app.ui.components.NeuButtonStyle
import com.jiaowen.app.ui.components.NeuCard
import com.jiaowen.app.ui.components.OrnamentDivider
import com.jiaowen.app.ui.components.SealStamp
import com.jiaowen.app.ui.components.SectionTag
import com.jiaowen.app.ui.components.SoftIconButton
import com.jiaowen.app.ui.components.neuInset
import com.jiaowen.app.ui.theme.JwType
import com.jiaowen.app.ui.theme.LocalJwPalette
import com.jiaowen.app.ui.theme.palette
import com.jiaowen.app.util.formatBytes
import com.jiaowen.app.util.formatReleaseDate
import kotlin.math.roundToInt

@Composable
fun AboutScreen(
    currentTheme: AppTheme,
    updateState: UpdateUiState,
    repoLabel: String,
    onThemeClick: () -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalJwPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        JwHeader(
            title = "关于",
            subtitle = "一筊一问 · 心诚则灵",
            onThemeClick = onThemeClick,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 118.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HeroCard()

            SectionCard(title = "外观主题") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ThemeStrip(theme = currentTheme)
                    Spacer(Modifier.width(13.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        BasicText(
                            text = currentTheme.title,
                            style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 17.sp),
                        )
                        Spacer(Modifier.height(2.dp))
                        BasicText(
                            text = currentTheme.subtitle,
                            style = JwType.small.copy(color = palette.inkSoft),
                        )
                    }
                    JwChip(
                        text = "更换主题",
                        selected = false,
                        onClick = onThemeClick,
                    )
                }
                Spacer(Modifier.height(10.dp))
                BasicText(
                    text = "顶栏配色按钮与本处打开的是同一个主题面板；主题即时全局生效，且只保存一份设置。",
                    style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.5.sp),
                )
            }

            UpdateSection(
                state = updateState,
                repoLabel = repoLabel,
                onCheckUpdate = onCheckUpdate,
                onDownloadUpdate = onDownloadUpdate,
                onCancelDownload = onCancelDownload,
                onInstallUpdate = onInstallUpdate,
            )

            SectionCard(title = "技术栈与支持范围") {
                InfoRow("应用名称", "筊问（JiaoWen）")
                InfoRow("版本号", "${BuildConfig.VERSION_NAME}（${BuildConfig.VERSION_CODE}）")
                InfoRow("技术栈", BuildConfig.TECH_STACK)
                InfoRow("支持范围", BuildConfig.SUPPORT_RANGE)
                InfoRow("数据存储", "Room 数据库（卦历 v2，含显式 1→2 迁移）· DataStore（主题）")
                InfoRow("更新来源", "GitHub Releases · $repoLabel")
                InfoRow("界面风格", "新拟态民俗风 · 4 套主题（朱砂 / 青岚 / 墨夜 / 紫檀）")
            }

            SectionCard(title = "权限说明") {
                PermissionRow(
                    icon = JwIcon.SENSOR,
                    title = "传感器（陀螺仪 / 加速度计）",
                    description = "无需系统权限。仅识别上下摇动，左右晃动不会触发；未检测到任一传感器时，自动降级为手动投掷。",
                )
                Spacer(Modifier.height(12.dp))
                PermissionRow(
                    icon = JwIcon.GLOBE,
                    title = "网络（INTERNET）",
                    description = "仅用于访问 GitHub Releases 检查更新与下载安装包；不上传你的问题与卦历。",
                )
                Spacer(Modifier.height(12.dp))
                PermissionRow(
                    icon = JwIcon.SHIELD,
                    title = "安装未知应用（REQUEST_INSTALL_PACKAGES）",
                    description = "仅在你点击安装更新后，调起系统安装器安装已校验的 APK，不会静默安装。",
                )
                Spacer(Modifier.height(12.dp))
                PermissionRow(
                    icon = JwIcon.INFO,
                    title = "未申请的权限",
                    description = "位置、相机、麦克风、通讯录、存储、电话等权限均未申请；卦历与主题只保存在本机。",
                )
            }

            SectionCard(title = "掷筊规则与免责声明") {
                RuleSummaryLine("圣杯 · 一阴一阳（1/2）", "阳阴先动后收；阴阳先静后成。")
                Spacer(Modifier.height(7.dp))
                RuleSummaryLine("阳杯（笑杯）· 两阳（1/4）", "笑而不答，宜把问题问得更具体。")
                Spacer(Modifier.height(7.dp))
                RuleSummaryLine("阴杯（怒杯）· 两阴（1/4）", "暂未获允，宜缓不宜急。")
                Spacer(Modifier.height(10.dp))
                BasicText(
                    text = "全场景覆盖：每种卦象均提供事业、学业、财运、感情、健康、出行、人际、抉择八类简明参考，四种筊面组合各有对应解读。",
                    style = JwType.small.copy(color = palette.inkFaint, lineHeight = 19.sp),
                )
                Spacer(Modifier.height(12.dp))
                OrnamentDivider()
                Spacer(Modifier.height(10.dp))
                BasicText(
                    text = "本应用采用传统掷筊规则：一对两枚筊杯，一阴一阳为圣杯（阳阴先动后收，阴阳先静后成），两阳为笑杯，两阴为阴杯；慎重场合常连续掷三次圣杯。卦象由本机随机数与摇动触发产生，仅供民俗文化体验与娱乐，不构成医疗、投资、法律等任何专业建议。请理性看待，切勿沉迷。",
                    style = JwType.small.copy(color = palette.inkSoft, lineHeight = 20.sp),
                )
            }

            Spacer(Modifier.height(4.dp))
            OrnamentDivider()
            Spacer(Modifier.height(12.dp))
            BasicText(
                text = "心诚则灵 · 行稳致远",
                style = JwType.poem.copy(color = palette.inkSoft, textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            BasicText(
                text = "JiaoWen · Kotlin + Jetpack Compose 写成的民俗小器",
                style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.sp, textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HeroCard() {
    val palette = LocalJwPalette.current
    NeuCard(
        modifier = Modifier.fillMaxWidth(),
        radius = 28.dp,
        elevation = 8.dp,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(94.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF16100E))
                    .border(1.5.dp, palette.gold.copy(alpha = 0.60f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.jiaobei_logo),
                    contentDescription = "筊问应用图标",
                    modifier = Modifier.size(74.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            BasicText(
                text = "筊问",
                style = JwType.brand.copy(color = palette.ink, fontSize = 32.sp, lineHeight = 38.sp),
            )
            Spacer(Modifier.height(3.dp))
            BasicText(
                text = "JIAOWEN · 掷筊问事",
                style = JwType.label.copy(color = palette.inkFaint, letterSpacing = 2.sp),
            )
            Spacer(Modifier.height(10.dp))
            BasicText(
                text = "以一对筊杯，问一件心事。",
                style = JwType.poem.copy(color = palette.inkSoft, textAlign = TextAlign.Center),
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .neuInset(palette = palette, radius = 50.dp, depth = 2.5.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(palette.accent, CircleShape),
                )
                Spacer(Modifier.width(7.dp))
                BasicText(
                    text = "版本 ${BuildConfig.VERSION_NAME} · Build ${BuildConfig.VERSION_CODE}",
                    style = JwType.small.copy(color = palette.inkSoft, fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
private fun ThemeStrip(theme: AppTheme) {
    val preview = theme.palette
    Box(
        modifier = Modifier
            .size(54.dp)
            .background(preview.base, RoundedCornerShape(15.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(22.dp)
                    .background(preview.cupYin, RoundedCornerShape(5.dp)),
            )
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(22.dp)
                    .background(preview.cupYang, RoundedCornerShape(5.dp)),
            )
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(22.dp)
                    .background(preview.accent, RoundedCornerShape(5.dp)),
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    NeuCard(
        modifier = modifier.fillMaxWidth(),
        radius = 24.dp,
        elevation = 6.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        SectionTag(title)
        Spacer(Modifier.height(11.dp))
        content()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalJwPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
    ) {
        BasicText(
            text = label,
            style = JwType.small.copy(color = palette.inkFaint, fontSize = 12.sp),
            modifier = Modifier.width(68.dp),
        )
        BasicText(
            text = value,
            style = JwType.body.copy(color = palette.ink, fontSize = 13.5.sp, lineHeight = 21.sp),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PermissionRow(
    icon: JwIcon,
    title: String,
    description: String,
) {
    val palette = LocalJwPalette.current
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .neuInset(palette = palette, radius = 18.dp, depth = 2.5.dp),
            contentAlignment = Alignment.Center,
        ) {
            JwIcon(icon = icon, tint = palette.accent, size = 18.dp)
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            BasicText(
                text = title,
                style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            )
            Spacer(Modifier.height(2.dp))
            BasicText(
                text = description,
                style = JwType.small.copy(color = palette.inkSoft, lineHeight = 19.sp),
            )
        }
    }
}

@Composable
private fun RuleSummaryLine(title: String, description: String) {
    val palette = LocalJwPalette.current
    Column {
        BasicText(
            text = title,
            style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
        )
        BasicText(
            text = description,
            style = JwType.small.copy(color = palette.inkSoft),
        )
    }
}

@Composable
private fun UpdateSection(
    state: UpdateUiState,
    repoLabel: String,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val palette = LocalJwPalette.current
    val info = state.info
    SectionCard(title = "应用更新") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                BasicText(
                    text = "当前版本 v${BuildConfig.VERSION_NAME}（${BuildConfig.VERSION_CODE}）",
                    style = JwType.bodyMedium.copy(color = palette.ink, fontWeight = FontWeight.SemiBold),
                )
                Spacer(Modifier.height(2.dp))
                BasicText(
                    text = "更新源 GitHub Releases · $repoLabel",
                    style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.5.sp),
                )
            }
            SoftIconButton(
                icon = JwIcon.REFRESH,
                onClick = onCheckUpdate,
                contentDescription = "检查更新",
                size = 38.dp,
                enabled = !state.isBusy,
                inset = true,
            )
        }
        Spacer(Modifier.height(12.dp))

        when (state.status) {
            UpdateStatus.IDLE -> {
                BasicText(
                    text = "检查 GitHub 上最新发布的 Release，发现新版本后可在此查看说明、下载并安装。",
                    style = JwType.body.copy(color = palette.inkSoft, fontSize = 13.5.sp),
                )
                Spacer(Modifier.height(14.dp))
                NeuButton(
                    text = "检查更新",
                    onClick = onCheckUpdate,
                    icon = JwIcon.REFRESH,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            UpdateStatus.CHECKING -> {
                JwProgressBar(progress = null)
                Spacer(Modifier.height(9.dp))
                BasicText(
                    text = "正在向 GitHub 查询最新版本…",
                    style = JwType.small.copy(color = palette.inkSoft),
                )
            }

            UpdateStatus.UP_TO_DATE -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    JwIcon(icon = JwIcon.CHECK, tint = palette.accent, size = 17.dp)
                    Spacer(Modifier.width(7.dp))
                    BasicText(
                        text = state.message ?: "当前已是最新版本",
                        style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 14.sp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                NeuButton(
                    text = "重新检查",
                    onClick = onCheckUpdate,
                    style = NeuButtonStyle.SECONDARY,
                    icon = JwIcon.REFRESH,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            UpdateStatus.AVAILABLE -> {
                if (info != null) {
                    AvailableUpdate(info = info, message = state.message)
                    Spacer(Modifier.height(13.dp))
                    NeuButton(
                        text = "下载更新 · ${formatBytes(info.apkAsset.sizeBytes)}",
                        onClick = onDownloadUpdate,
                        icon = JwIcon.DOWNLOAD,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            UpdateStatus.DOWNLOADING -> {
                if (info != null) {
                    val percent = ((state.progress ?: 0f) * 100f).roundToInt().coerceIn(0, 100)
                    BasicText(
                        text = "正在下载 v${info.version} · $percent%",
                        style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    )
                    Spacer(Modifier.height(9.dp))
                    JwProgressBar(progress = state.progress)
                    Spacer(Modifier.height(9.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BasicText(
                            text = "${formatBytes(state.bytesRead)} / ${
                                if (state.totalBytes > 0L) formatBytes(state.totalBytes) else "未知大小"
                            }",
                            style = JwType.small.copy(color = palette.inkSoft),
                            modifier = Modifier.weight(1f),
                        )
                        InlineLink(
                            text = "取消下载",
                            onClick = onCancelDownload,
                            color = palette.danger,
                        )
                    }
                }
            }

            UpdateStatus.VERIFYING -> {
                BasicText(
                    text = "下载完成，正在校验安装包…",
                    style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 14.sp),
                )
                Spacer(Modifier.height(9.dp))
                JwProgressBar(progress = null)
                Spacer(Modifier.height(9.dp))
                BasicText(
                    text = "校验 SHA-256（若 Release 提供）、包名、版本号与签名证书。",
                    style = JwType.small.copy(color = palette.inkSoft),
                )
            }

            UpdateStatus.READY -> {
                if (info != null) {
                    UpdateInfoHeader(info = info)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JwIcon(icon = JwIcon.SHIELD, tint = palette.accent, size = 17.dp)
                        Spacer(Modifier.width(7.dp))
                        BasicText(
                            text = state.message ?: "安装包已通过校验，可以安装",
                            style = JwType.bodyMedium.copy(color = palette.ink, fontSize = 13.5.sp),
                        )
                    }
                    Spacer(Modifier.height(13.dp))
                    NeuButton(
                        text = "安装更新",
                        onClick = onInstallUpdate,
                        icon = JwIcon.DOWNLOAD,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    BasicText(
                        text = "将调起系统安装器；如系统提示，请允许「筊问」安装未知来源应用。",
                        style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.5.sp),
                    )
                }
            }

            UpdateStatus.NEEDS_PERMISSION -> {
                if (info != null) {
                    UpdateInfoHeader(info = info)
                    Spacer(Modifier.height(10.dp))
                }
                BasicText(
                    text = state.message ?: "请允许本应用安装未知来源应用，返回后将自动继续",
                    style = JwType.body.copy(color = palette.inkSoft, fontSize = 13.5.sp),
                )
                Spacer(Modifier.height(12.dp))
                NeuButton(
                    text = "继续安装",
                    onClick = onInstallUpdate,
                    icon = JwIcon.SHIELD,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            UpdateStatus.FAILED -> {
                if (info != null) {
                    UpdateInfoHeader(info = info)
                    Spacer(Modifier.height(10.dp))
                }
                BasicText(
                    text = state.message ?: "操作失败，请稍后重试",
                    style = JwType.body.copy(color = palette.danger, fontSize = 13.5.sp),
                )
                Spacer(Modifier.height(12.dp))
                if (info != null) {
                    NeuButton(
                        text = "重试下载",
                        onClick = onDownloadUpdate,
                        icon = JwIcon.REFRESH,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    NeuButton(
                        text = "重新检查",
                        onClick = onCheckUpdate,
                        icon = JwIcon.REFRESH,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BasicText(
            text = "更新包仅从 GitHub Releases 获取；未配置签名或未附带 APK 的 Release 不会被安装。",
            style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.sp, lineHeight = 17.sp),
        )
    }
}

@Composable
private fun AvailableUpdate(info: UpdateInfo, message: String?) {
    val palette = LocalJwPalette.current
    UpdateInfoHeader(info = info)
    Spacer(Modifier.height(10.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neuInset(palette = palette, radius = 16.dp, depth = 2.5.dp)
            .padding(horizontal = 13.dp, vertical = 11.dp),
    ) {
        BasicText(
            text = info.releaseNotes.trim().ifBlank { "本次发布未附带更新说明。" },
            style = JwType.small.copy(color = palette.inkSoft, lineHeight = 20.sp),
            maxLines = 8,
        )
    }
    if (!message.isNullOrBlank()) {
        Spacer(Modifier.height(8.dp))
        BasicText(
            text = message,
            style = JwType.small.copy(color = palette.accent, fontSize = 11.5.sp),
        )
    }
}

@Composable
private fun UpdateInfoHeader(info: UpdateInfo) {
    val palette = LocalJwPalette.current
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "新版本 v${info.version}",
                style = JwType.sectionTitle.copy(color = palette.ink, fontSize = 18.sp),
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .background(
                        brush = Brush.horizontalGradient(listOf(palette.accent, palette.gold)),
                        shape = RoundedCornerShape(50),
                    )
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                BasicText(
                    text = "NEW",
                    style = JwType.label.copy(color = palette.onAccent, fontSize = 10.sp, letterSpacing = 1.sp),
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        BasicText(
            text = buildString {
                val date = formatReleaseDate(info.publishedAt)
                if (date.isNotBlank()) append("发布于 $date · ")
                append("安装包 ${formatBytes(info.apkAsset.sizeBytes)}")
                append(" · ${info.apkAsset.name}")
            },
            style = JwType.small.copy(color = palette.inkFaint, fontSize = 11.5.sp),
        )
    }
}
