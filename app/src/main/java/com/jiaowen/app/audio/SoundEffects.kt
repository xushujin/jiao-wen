package com.jiaowen.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.jiaowen.app.R

/**
 * 自实现的轻量音效播放器：使用 Android 系统 SoundPool 播放由真实录音剪辑的 WAV 资源，
 * 不引入第三方音频库。只有抛起时的空气挥动声与落地时的木板撞击 / 弹跳声，不再附加任何提示音。
 */
class SoundEffects(context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val swooshId = soundPool.load(context, R.raw.toss_swoosh, 1)
    private val clackId = soundPool.load(context, R.raw.toss_clack, 1)

    fun playThrow() = play(swooshId, 0.72f)

    fun playClack() = play(clackId, 0.90f)

    private fun play(soundId: Int, volume: Float) {
        if (soundId == 0) return
        soundPool.play(soundId, volume, volume, 1, 0, 1f)
    }

    private companion object {
        const val MAX_STREAMS = 4
    }
}
