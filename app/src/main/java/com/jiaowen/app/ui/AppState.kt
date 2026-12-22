package com.jiaowen.app.ui

import com.jiaowen.app.data.update.UpdateInfo
import com.jiaowen.app.domain.TossSource

enum class AppTab(val label: String) {
    ASK("问卦"),
    HISTORY("卦历"),
    ABOUT("关于"),
}

enum class AskPhase {
    IDLE,
    THROWING,
    REVEALED,
}

data class TossRound(
    val roundId: Long,
    val mask: Int,
    val source: TossSource,
    val createdAt: Long,
    val recordId: Long? = null,
)

data class AskUiState(
    val question: String = "",
    val phase: AskPhase = AskPhase.IDLE,
    val round: TossRound? = null,
) {
    val canToss: Boolean get() = question.isNotBlank() && phase != AskPhase.THROWING
}

enum class UpdateStatus {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    AVAILABLE,
    DOWNLOADING,
    VERIFYING,
    READY,
    NEEDS_PERMISSION,
    FAILED,
}

data class UpdateUiState(
    val status: UpdateStatus = UpdateStatus.IDLE,
    val info: UpdateInfo? = null,
    val bytesRead: Long = 0L,
    val totalBytes: Long = 0L,
    val message: String? = null,
    val apkPath: String? = null,
) {
    /** 0..1 的下载进度；总长度未知时为 null（界面显示不确定进度）。 */
    val progress: Float?
        get() = if (totalBytes > 0L) (bytesRead.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else null

    val isBusy: Boolean
        get() = status == UpdateStatus.CHECKING ||
            status == UpdateStatus.DOWNLOADING ||
            status == UpdateStatus.VERIFYING
}
