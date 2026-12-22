package com.jiaowen.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jiaowen.app.BuildConfig
import com.jiaowen.app.ui.components.JwBottomBar
import com.jiaowen.app.ui.components.ThemeSheet
import com.jiaowen.app.ui.components.folkBackground
import com.jiaowen.app.ui.screens.AboutScreen
import com.jiaowen.app.ui.screens.AskScreen
import com.jiaowen.app.ui.screens.HistoryScreen
import com.jiaowen.app.ui.theme.JwTheme
import com.jiaowen.app.ui.theme.LocalJwPalette

@Composable
fun JiaoWenApp(viewModel: AppViewModel) {
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val ask by viewModel.ask.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val update by viewModel.update.collectAsStateWithLifecycle()
    val tab by viewModel.tab.collectAsStateWithLifecycle()

    var showThemeSheet by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    SideEffect {
        val window = activity?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !theme.isDark
        controller.isAppearanceLightNavigationBars = !theme.isDark
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    // 仅当「问卦」页处于前台时监听陀螺仪与加速度计。
    LifecycleResumeEffect(tab) {
        if (tab == AppTab.ASK) {
            viewModel.startSensors()
        }
        onPauseOrDispose { viewModel.stopSensors() }
    }

    // 从「安装未知应用」授权页返回时，若已授权则自动继续安装。
    LifecycleResumeEffect(viewModel) {
        viewModel.onHostResumed()
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel) {
        viewModel.shakeAccepted.collect {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    BackHandler(enabled = tab != AppTab.ASK) {
        viewModel.selectTab(AppTab.ASK)
    }

    JwTheme(theme) {
        val palette = LocalJwPalette.current
        val imeVisible = WindowInsets.isImeVisible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .folkBackground(palette),
        ) {
            when (tab) {
                AppTab.ASK -> AskScreen(
                    ask = ask,
                    sensorAvailability = viewModel.sensorAvailability,
                    motionLevel = { viewModel.motionLevel },
                    onQuestionChange = viewModel::updateQuestion,
                    onClearQuestion = viewModel::clearQuestion,
                    onToss = { source -> viewModel.toss(source) },
                    onResetRound = viewModel::resetRound,
                    onThemeClick = { showThemeSheet = true },
                    onClack = viewModel::playClackSound,
                    onVerdict = { verdict, roundId -> viewModel.playVerdictSound(verdict, roundId) },
                )

                AppTab.HISTORY -> HistoryScreen(
                    history = history,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onDelete = viewModel::deleteRecord,
                    onClearAll = viewModel::clearHistory,
                    onGoAsk = { viewModel.selectTab(AppTab.ASK) },
                    onThemeClick = { showThemeSheet = true },
                )

                AppTab.ABOUT -> AboutScreen(
                    currentTheme = theme,
                    updateState = update,
                    repoLabel = "${BuildConfig.UPDATE_REPO_OWNER}/${BuildConfig.UPDATE_REPO_NAME}",
                    onThemeClick = { showThemeSheet = true },
                    onCheckUpdate = viewModel::checkForUpdate,
                    onDownloadUpdate = viewModel::downloadUpdate,
                    onCancelDownload = viewModel::cancelDownload,
                    onInstallUpdate = viewModel::installUpdate,
                )
            }

            if (!imeVisible) {
                JwBottomBar(
                    selectedTab = tab,
                    onSelectTab = viewModel::selectTab,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }

        ThemeSheet(
            visible = showThemeSheet,
            currentTheme = theme,
            onSelectTheme = viewModel::setTheme,
            onDismiss = { showThemeSheet = false },
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
