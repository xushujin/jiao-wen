package com.jiaowen.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.jiaowen.app.BuildConfig
import com.jiaowen.app.JiaoWenApplication
import com.jiaowen.app.data.db.HistoryRecord
import com.jiaowen.app.data.update.ApkDownloadException
import com.jiaowen.app.data.update.ApkVerification
import com.jiaowen.app.data.update.UpdateCheckResult
import com.jiaowen.app.di.AppContainer
import com.jiaowen.app.domain.AppTheme
import com.jiaowen.app.domain.Verdict
import com.jiaowen.app.domain.TossGenerator
import com.jiaowen.app.domain.TossSource
import com.jiaowen.app.domain.TossTiming
import com.jiaowen.app.sensor.SensorAvailability
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.random.Random

/**
 * 应用唯一 ViewModel：统一持有主题、卦历、问卦流程、传感器与更新状态。
 * 主题只有 SettingsRepository 一份持久化实现，界面不保存任何主题副本。
 */
class AppViewModel(
    application: Application,
    private val container: AppContainer,
    random: Random = Random.Default,
    private val clock: () -> Long = System::currentTimeMillis,
) : AndroidViewModel(application) {
    private val tossGenerator = TossGenerator(random)
    private val historyRepository = container.historyRepository
    private val settingsRepository = container.settingsRepository
    private val appUpdater = container.appUpdater
    private val soundEffects = container.soundEffects

    val theme: StateFlow<AppTheme> = settingsRepository.theme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppTheme.DEFAULT,
    )

    val history: StateFlow<List<HistoryRecord>> = historyRepository.observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList(),
    )

    private val _tab = MutableStateFlow(AppTab.ASK)
    val tab: StateFlow<AppTab> = _tab.asStateFlow()

    private val _ask = MutableStateFlow(AskUiState())
    val ask: StateFlow<AskUiState> = _ask.asStateFlow()

    private val _update = MutableStateFlow(UpdateUiState())
    val update: StateFlow<UpdateUiState> = _update.asStateFlow()

    private val sensorController = container.createSensorController(
        onShake = ::onShakeDetected,
        onMotionLevel = { level -> motionLevel = level },
    )
    val sensorAvailability: SensorAvailability = sensorController.availability

    private val _shakeAccepted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val shakeAccepted = _shakeAccepted.asSharedFlow()

    /** 传感器实时动作强度（0..1），由 Canvas 在绘制阶段读取，避免整页重组。 */
    var motionLevel: Float by mutableFloatStateOf(0f)
        private set

    private var roundCounter = 0L
    private var downloadJob: Job? = null
    private val chimePlayedRounds = mutableSetOf<Long>()

    fun selectTab(tab: AppTab) {
        _tab.value = tab
    }

    // ---------------------------------------------------------------- 主题

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { settingsRepository.setTheme(theme) }
    }

    // ---------------------------------------------------------------- 问卦

    fun updateQuestion(value: String) {
        val current = _ask.value
        if (current.phase == AskPhase.THROWING) return
        val clipped = value.take(MAX_QUESTION_LENGTH)
        if (clipped == current.question) return
        _ask.value = AskUiState(question = clipped, phase = AskPhase.IDLE, round = null)
    }

    fun clearQuestion() {
        updateQuestion("")
    }

    /**
     * 投掷一对筊杯；问题为空或正在投掷时返回 false。
     * 结果在 [TossTiming.REVEAL_DELAY_MS] 后写入卦历并揭晓，旋转屏幕不会丢失本次投掷。
     */
    fun toss(source: TossSource): Boolean {
        val state = _ask.value
        if (state.phase == AskPhase.THROWING) return false
        val question = state.question.trim()
        if (question.isEmpty()) return false

        val result = tossGenerator.toss()
        roundCounter += 1L
        val round = TossRound(
            roundId = roundCounter,
            mask = result.mask,
            source = source,
            createdAt = clock(),
        )
        _ask.value = state.copy(phase = AskPhase.THROWING, round = round)
        soundEffects.playThrow()

        viewModelScope.launch {
            delay(TossTiming.REVEAL_DELAY_MS)
            val recordId = runCatching {
                historyRepository.add(
                    question = question,
                    facesMask = result.mask,
                    source = source,
                    createdAt = round.createdAt,
                ).id
            }.getOrNull()
            val latest = _ask.value
            if (latest.phase == AskPhase.THROWING && latest.round?.roundId == round.roundId) {
                _ask.value = latest.copy(
                    phase = AskPhase.REVEALED,
                    round = round.copy(recordId = recordId),
                )
            }
        }
        return true
    }

    fun resetRound(clearQuestion: Boolean = false) {
        val current = _ask.value
        if (current.phase == AskPhase.THROWING) return
        _ask.value = AskUiState(
            question = if (clearQuestion) "" else current.question,
            phase = AskPhase.IDLE,
            round = null,
        )
    }

    /** 由筊盘动画在落地帧回调，播放筊杯撞击声。 */
    fun playClackSound() = soundEffects.playClack()

    /** 圣杯揭晓时播放轻鸣；同一轮只播放一次，避免旋转屏幕后重复。 */
    fun playVerdictSound(verdict: Verdict, roundId: Long) {
        if (chimePlayedRounds.add(roundId)) {
            soundEffects.playVerdict(verdict)
        }
    }

    fun startSensors() = sensorController.start()

    fun stopSensors() = sensorController.stop()

    private fun onShakeDetected() {
        if (toss(TossSource.SENSOR)) {
            _shakeAccepted.tryEmit(Unit)
        }
    }

    // ---------------------------------------------------------------- 卦历

    fun toggleFavorite(record: HistoryRecord) {
        viewModelScope.launch { historyRepository.setFavorite(record.id, !record.isFavorite) }
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch { historyRepository.delete(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { historyRepository.clear() }
    }

    // ---------------------------------------------------------------- 应用内更新

    fun checkForUpdate() {
        val current = _update.value
        if (current.isBusy) return
        downloadJob?.cancel()
        downloadJob = null
        _update.value = UpdateUiState(status = UpdateStatus.CHECKING)

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                appUpdater.checkForUpdate(BuildConfig.VERSION_NAME)
            }
            _update.value = when (result) {
                is UpdateCheckResult.Available -> UpdateUiState(
                    status = UpdateStatus.AVAILABLE,
                    info = result.info,
                    totalBytes = result.info.apkAsset.sizeBytes,
                )

                is UpdateCheckResult.UpToDate -> UpdateUiState(
                    status = UpdateStatus.UP_TO_DATE,
                    message = "当前已是最新版本（v${result.latestVersion}）",
                )

                is UpdateCheckResult.Failure -> UpdateUiState(
                    status = UpdateStatus.FAILED,
                    message = result.message,
                )
            }
        }
    }

    fun downloadUpdate() {
        val current = _update.value
        val info = current.info ?: return
        if (current.isBusy) return
        if (current.status != UpdateStatus.AVAILABLE && current.status != UpdateStatus.FAILED && current.status != UpdateStatus.READY) {
            return
        }
        downloadJob?.cancel()
        val initialTotal = info.apkAsset.sizeBytes
        _update.value = UpdateUiState(
            status = UpdateStatus.DOWNLOADING,
            info = info,
            bytesRead = 0L,
            totalBytes = initialTotal,
        )

        downloadJob = viewModelScope.launch {
            try {
                var lastEmitNanos = 0L
                val file = withContext(Dispatchers.IO) {
                    appUpdater.downloadUpdate(info) { bytesRead, totalBytes ->
                        if (!isActive) throw CancellationException("下载已取消")
                        val effectiveTotal = if (totalBytes > 0L) totalBytes else initialTotal
                        val now = System.nanoTime()
                        if (now - lastEmitNanos >= PROGRESS_EMIT_INTERVAL_NANOS || bytesRead >= effectiveTotal) {
                            lastEmitNanos = now
                            _update.value = UpdateUiState(
                                status = UpdateStatus.DOWNLOADING,
                                info = info,
                                bytesRead = bytesRead,
                                totalBytes = effectiveTotal,
                            )
                        }
                    }
                }
                _update.value = UpdateUiState(
                    status = UpdateStatus.VERIFYING,
                    info = info,
                    bytesRead = info.apkAsset.sizeBytes,
                    totalBytes = info.apkAsset.sizeBytes,
                )
                val verification = withContext(Dispatchers.IO) { appUpdater.verifyDownloadedApk(file) }
                _update.value = when (verification) {
                    is ApkVerification.Valid -> UpdateUiState(
                        status = UpdateStatus.READY,
                        info = info,
                        bytesRead = file.length(),
                        totalBytes = file.length(),
                        apkPath = file.absolutePath,
                        message = "安装包已通过校验，可以安装",
                    )

                    is ApkVerification.Invalid -> UpdateUiState(
                        status = UpdateStatus.FAILED,
                        info = info,
                        message = verification.reason,
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApkDownloadException) {
                _update.value = UpdateUiState(
                    status = UpdateStatus.FAILED,
                    info = info,
                    message = error.message ?: "下载失败，请稍后重试",
                )
            } catch (error: Exception) {
                _update.value = UpdateUiState(
                    status = UpdateStatus.FAILED,
                    info = info,
                    message = "下载失败：${error.message ?: "未知错误"}",
                )
            }
        }
    }

    fun cancelDownload() {
        val current = _update.value
        val info = current.info ?: return
        if (current.status != UpdateStatus.DOWNLOADING && current.status != UpdateStatus.VERIFYING) return
        downloadJob?.cancel()
        downloadJob = null
        _update.value = UpdateUiState(
            status = UpdateStatus.AVAILABLE,
            info = info,
            totalBytes = info.apkAsset.sizeBytes,
            message = "已取消下载",
        )
    }

    fun installUpdate() {
        val current = _update.value
        val info = current.info ?: return
        if (current.status != UpdateStatus.READY && current.status != UpdateStatus.NEEDS_PERMISSION) return
        val apkFile = current.apkPath?.let(::File)
        if (apkFile == null || !apkFile.isFile) {
            _update.value = UpdateUiState(
                status = UpdateStatus.FAILED,
                info = info,
                message = "安装包已被清理，请重新下载",
            )
            return
        }

        if (!appUpdater.canInstallPackages()) {
            _update.value = current.copy(
                status = UpdateStatus.NEEDS_PERMISSION,
                message = "请允许本应用安装未知来源应用，返回后将自动继续",
            )
            try {
                appUpdater.openInstallPermissionSettings()
            } catch (error: Exception) {
                _update.value = UpdateUiState(
                    status = UpdateStatus.FAILED,
                    info = info,
                    message = "无法打开安装权限设置：${error.message ?: "未知错误"}",
                )
            }
            return
        }

        try {
            appUpdater.install(apkFile)
        } catch (error: Exception) {
            _update.value = UpdateUiState(
                status = UpdateStatus.FAILED,
                info = info,
                message = "无法调起系统安装器：${error.message ?: "未知错误"}",
            )
        }
    }

    /** 界面回到前台时调用：若正在等待安装授权且用户已授权，则自动继续安装。 */
    fun onHostResumed() {
        val current = _update.value
        if (current.status == UpdateStatus.NEEDS_PERMISSION && appUpdater.canInstallPackages()) {
            _update.value = current.copy(status = UpdateStatus.READY, message = null)
            installUpdate()
        }
    }

    override fun onCleared() {
        sensorController.stop()
        downloadJob?.cancel()
    }

    companion object {
        const val MAX_QUESTION_LENGTH: Int = 120
        private const val PROGRESS_EMIT_INTERVAL_NANOS = 60_000_000L

        fun factory(application: JiaoWenApplication) = viewModelFactory {
            initializer {
                AppViewModel(application, application.container)
            }
        }
    }
}
