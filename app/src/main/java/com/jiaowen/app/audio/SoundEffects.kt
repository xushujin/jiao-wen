package com.jiaowen.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.jiaowen.app.R
import com.jiaowen.app.domain.Verdict

/**
 * 自实现的轻量音效播放器：使用 Android 系统 SoundPool 播放项目自带的真实 WAV 资源，
 * 不引入第三方音频库。音效分别对应抛起、筊杯落地与圣杯轻鸣。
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
    private val chimeId = soundPool.load(context, R.raw.verdict_chime, 1)

    fun playThrow() = play(swooshId, 0.65f)

    fun playClack() = play(clackId, 0.75f)

    fun playVerdict(verdict: Verdict) {
        if (verdict == Verdict.SHENG) {
            play(chimeId, 0.50f)
        }
    }

    private fun play(soundId: Int, volume: Float) {
        if (soundId == 0) return
        soundPool.play(soundId, volume, volume, 1, 0, 1f)
    }

    private companion object {
        const val MAX_STREAMS = 4
    }
}
