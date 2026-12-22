package com.jiaowen.app.domain

import kotlin.random.Random

/** 一次投掷的原始结果。 */
data class TossResult(
    val faces: List<CupFace>,
    val mask: Int,
)

/**
 * 一对两枚筊杯的随机投掷器。每一枚独立地以相等概率落为阴面或阳面，
 * 因此 4 种筊面组合等概率出现，圣杯/阳杯/阴杯的理论概率为 1/2、1/4、1/4。
 */
class TossGenerator(private val random: Random = Random.Default) {
    fun toss(): TossResult {
        val faces = List(JiaobeiRules.CUP_COUNT) {
            if (random.nextInt(2) == 1) CupFace.YANG else CupFace.YIN
        }
        return TossResult(faces = faces, mask = JiaobeiRules.maskOf(faces))
    }
}

/** 投掷的触发来源。 */
enum class TossSource(val label: String) {
    SENSOR("摇动投掷"),
    MANUAL("手动投掷"),
}

object TossTiming {
    /** 动画与落定总时长；ViewModel 等待该时长后将结果写入卦历并揭晓。 */
    const val REVEAL_DELAY_MS: Long = 1_150L
}
