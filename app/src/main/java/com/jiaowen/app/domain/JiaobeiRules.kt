package com.jiaowen.app.domain

/** 三枚筊杯落定后的总卦象。 */
enum class Verdict(val title: String, val alias: String) {
    /** 一阴二阳。 */
    SHENG("圣杯", "圣筊"),

    /** 三阳，民间也称笑杯。 */
    YANG("阳杯", "笑杯"),

    /** 二阴一阳或三阴。 */
    YIN("阴杯", "阴筊"),
}

/** 一次三筊的完整解读；所有文案由 [JiaobeiRules] 统一生成，历史记录不重复存储文案。 */
data class Reading(
    val verdict: Verdict,
    val faces: List<CupFace>,
    val poem: String,
    val summary: String,
    val advice: String,
)

/**
 * 三筊规则（本应用采用的简化民俗规则，并非某一庙宇的权威科仪）：
 *
 * - 一阴二阳 → 圣杯（3/8）；
 * - 三阳 → 阳杯，亦称笑杯（1/8）；
 * - 二阴一阳或三阴 → 阴杯（4/8）。
 *
 * 三枚筊杯自左至右对应掩码的第 0、1、2 位，阳面记为 1、阴面记为 0。
 */
object JiaobeiRules {
    const val CUP_COUNT: Int = 3
    const val RULE_SUMMARY: String = "一阴二阳为圣杯 · 三阳为阳杯（笑杯）· 其余为阴杯"

    fun maskOf(faces: List<CupFace>): Int {
        require(faces.size == CUP_COUNT) { "三筊必须恰好包含 $CUP_COUNT 枚筊杯" }
        return faces.foldIndexed(0) { index, mask, face ->
            if (face == CupFace.YANG) mask or (1 shl index) else mask
        }
    }

    fun facesFromMask(mask: Int): List<CupFace> {
        require(mask in 0 until (1 shl CUP_COUNT)) { "非法筊面掩码：$mask" }
        return List(CUP_COUNT) { index ->
            if ((mask shr index) and 1 == 1) CupFace.YANG else CupFace.YIN
        }
    }

    fun verdictFor(faces: List<CupFace>): Verdict {
        require(faces.size == CUP_COUNT) { "三筊必须恰好包含 $CUP_COUNT 枚筊杯" }
        return when (faces.count { it == CupFace.YANG }) {
            2 -> Verdict.SHENG
            3 -> Verdict.YANG
            else -> Verdict.YIN
        }
    }

    fun verdictForMask(mask: Int): Verdict = verdictFor(facesFromMask(mask))

    fun readingFor(faces: List<CupFace>): Reading {
        val verdict = verdictFor(faces)
        val yangCount = faces.count { it == CupFace.YANG }
        return when (verdict) {
            Verdict.SHENG -> Reading(
                verdict = verdict,
                faces = faces.toList(),
                poem = "阴阳相济，其兆为吉。",
                summary = "一阴二阳，气机通畅，所问之事已有可行之机。此时宜顺势而为，把心中的打算落到具体的一步。",
                advice = "宜：主动沟通，着手推进；行稳则致远。",
            )

            Verdict.YANG -> Reading(
                verdict = verdict,
                faces = faces.toList(),
                poem = "三阳并见，笑而不答。",
                summary = "三枚皆阳，如神明含笑未语。多半是所问尚不明确，或时机未到；不必急着定论，先把问题问得更具体。",
                advice = "宜：理清问题，补足条件，稍后再问。",
            )

            Verdict.YIN -> if (yangCount == 1) {
                Reading(
                    verdict = verdict,
                    faces = faces.toList(),
                    poem = "阴多阳少，气机未开。",
                    summary = "二阴一阳，所问之事暂未获允。与其强求，不如放缓脚步，查漏补缺，待条件成熟再行请示。",
                    advice = "宜：暂缓推进，回头检视疏漏。",
                )
            } else {
                Reading(
                    verdict = verdict,
                    faces = faces.toList(),
                    poem = "三阴齐聚，其兆主静。",
                    summary = "三枚皆阴，其兆偏静，所问之事宜守不宜进。先安顿好当下，再观后效，不必急于一时。",
                    advice = "宜：守成静待，暂不作重大决定。",
                )
            }
        }
    }

    fun readingForMask(mask: Int): Reading = readingFor(facesFromMask(mask))

    /** 将筊面格式化为「阴 · 阳 · 阳」形式，顺序为自左至右。 */
    fun formatFaces(faces: List<CupFace>): String = faces.joinToString(" · ") { it.label }

    /** 生成分享文本；时间文本由调用方按本地时区格式化后传入。 */
    fun formatShareText(question: String, mask: Int, timeText: String): String {
        val reading = readingForMask(mask)
        return buildString {
            appendLine("【筊问】三筊问事")
            appendLine("所问：${question.trim()}")
            appendLine("三筊：${formatFaces(reading.faces)}（自左至右）")
            appendLine("卦象：${reading.verdict.title}（${reading.verdict.alias}）")
            appendLine("签语：${reading.poem}")
            appendLine("解读：${reading.summary}")
            appendLine("建议：${reading.advice}")
            append("$timeText · 结果由随机投掷生成，仅供民俗文化体验与娱乐")
        }
    }
}
