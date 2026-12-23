package com.jiaowen.app.domain

/** 一对筊杯落定后的总卦象。 */
enum class Verdict(val title: String, val alias: String) {
    /** 一阴一阳。 */
    SHENG("圣杯", "圣筊"),

    /** 两阳，民间也称笑杯。 */
    YANG("阳杯", "笑杯"),

    /** 两阴，也称怒杯。 */
    YIN("阴杯", "阴筊"),
}

/** 分场景解读覆盖的八类常见所问，确保每种卦象都有对应参考。 */
enum class LifeScenario(val title: String, val subtitle: String) {
    CAREER("事业", "工作 · 项目"),
    STUDY("学业", "考试 · 进修"),
    WEALTH("财运", "收入 · 投资"),
    LOVE("感情", "姻缘 · 相处"),
    HEALTH("健康", "身心 · 作息"),
    TRAVEL("出行", "远行 · 搬迁"),
    RELATION("人际", "合作 · 沟通"),
    DECISION("抉择", "取舍 · 时机"),
}

/** 某个卦象在某类场景下的简明参考。 */
data class ScenarioReading(
    val scenario: LifeScenario,
    val text: String,
)

/** 一次掷筊的完整解读；所有文案由 [JiaobeiRules] 统一生成，历史记录不重复存储文案。 */
data class Reading(
    val verdict: Verdict,
    val faces: List<CupFace>,
    val poem: String,
    val summary: String,
    val advice: String,
    val scenarios: List<ScenarioReading>,
)

/**
 * 传统掷筊规则：一对两枚筊杯，每枚落地后或阴或阳。
 *
 * - 一阴一阳 → 圣杯（1/2）；
 * - 两阳 → 阳杯，亦称笑杯（1/4）；
 * - 两阴 → 阴杯，亦称怒杯（1/4）。
 *
 * 两枚筊杯自左至右对应掩码的第 0、1 位，阳面记为 1、阴面记为 0。
 * 阳阴与阴阳同属圣杯，但按左右爻象分别给出「先动后收」与「先静后成」的解读；
 * 再配合八类生活场景，覆盖全部 4 种组合与常见所问。
 * 慎重场合常要求连续三次圣杯才算应允，此处「三」指投掷次数，不是筊杯数量。
 */
object JiaobeiRules {
    const val CUP_COUNT: Int = 2
    const val RULE_SUMMARY: String = "一阴一阳为圣杯（1/2）· 两阳为阳杯 / 笑杯（1/4）· 两阴为阴杯 / 怒杯（1/4）"

    fun maskOf(faces: List<CupFace>): Int {
        require(faces.size == CUP_COUNT) { "一对筊杯必须恰好包含 $CUP_COUNT 枚" }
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
        require(faces.size == CUP_COUNT) { "一对筊杯必须恰好包含 $CUP_COUNT 枚" }
        return when (faces.count { it == CupFace.YANG }) {
            1 -> Verdict.SHENG
            2 -> Verdict.YANG
            else -> Verdict.YIN
        }
    }

    fun verdictForMask(mask: Int): Verdict = verdictFor(facesFromMask(mask))

    fun readingFor(faces: List<CupFace>): Reading {
        val mask = maskOf(faces)
        val list = faces.toList()
        return when (mask) {
            0 -> Reading(
                verdict = Verdict.YIN,
                faces = list,
                poem = "两阴并见，其兆主静。",
                summary = "两枚皆阴，其兆偏静，所问之事宜守不宜进。先安顿好当下，再观后效，不必急于一时。",
                advice = "宜：守成静待，暂不作重大决定。",
                scenarios = yinScenarios(),
            )

            1 -> Reading(
                verdict = Verdict.SHENG,
                faces = list,
                poem = "阳开阴合，先声后定。",
                summary = "左阳右阴，阳动在前、阴静在后：事情起势较快，容易先看到机会或回应，真正的关键在收尾与落地。别只顾开局，留出复盘与收束的余地。",
                advice = "宜：先迈出第一步，再把细节和后续安排妥当。",
                scenarios = shengScenarios(),
            )

            2 -> Reading(
                verdict = Verdict.SHENG,
                faces = list,
                poem = "阴敛阳生，先静后成。",
                summary = "左阴右阳，先收敛、后生发：前期看似迟缓，实则在积蓄条件，越往后越顺。不必因一时安静而动摇，把准备做足，机会出现时自然接得住。",
                advice = "宜：先补齐准备，再顺势推进，稳中求进。",
                scenarios = shengScenarios(),
            )

            else -> Reading(
                verdict = Verdict.YANG,
                faces = list,
                poem = "两阳并见，笑而不答。",
                summary = "两枚皆阳，如神明含笑未语。多半是所问尚不明确，或时机未到；不必急着定论，先把问题问得更具体。",
                advice = "宜：理清问题，补足条件，稍后再问。",
                scenarios = yangScenarios(),
            )
        }
    }

    fun readingForMask(mask: Int): Reading = readingFor(facesFromMask(mask))

    /** 将筊面格式化为「阴 · 阳」形式，顺序为自左至右。 */
    fun formatFaces(faces: List<CupFace>): String = faces.joinToString(" · ") { it.label }

    /** 生成分享文本；时间文本由调用方按本地时区格式化后传入。 */
    fun formatShareText(question: String, mask: Int, timeText: String): String {
        val reading = readingForMask(mask)
        return buildString {
            appendLine("【筊问】掷筊问事")
            appendLine("所问：${question.trim()}")
            appendLine("筊面：${formatFaces(reading.faces)}（自左至右）")
            appendLine("卦象：${reading.verdict.title}（${reading.verdict.alias}）")
            appendLine("签语：${reading.poem}")
            appendLine("解读：${reading.summary}")
            appendLine("建议：${reading.advice}")
            appendLine("分场景参考：")
            reading.scenarios.forEach { scenario ->
                appendLine("· ${scenario.scenario.title}：${scenario.text}")
            }
            append("$timeText · 结果由随机投掷生成，仅供民俗文化体验与娱乐")
        }
    }

    private fun shengScenarios(): List<ScenarioReading> = listOf(
        ScenarioReading(LifeScenario.CAREER, "可主动争取机会，适合推进新项目、汇报或谈合作；先把目标拆成可执行的小步，别在细节上拖延。"),
        ScenarioReading(LifeScenario.STUDY, "状态与悟性在线，适合攻克难点、报名考试或请教老师；保持节奏，临场发挥通常不差。"),
        ScenarioReading(LifeScenario.WEALTH, "正财与稳健收益较顺，适合做预算、谈价或落实回款；仍忌盲目加杠杆与跟风投机。"),
        ScenarioReading(LifeScenario.LOVE, "关系有升温之机，适合坦诚表达、约见或化解旧误会；单身者可多参加熟人局，别急于定性。"),
        ScenarioReading(LifeScenario.HEALTH, "身心整体平稳，适合恢复作息、复诊或开始温和运动；小症状别硬扛，按医嘱处理。"),
        ScenarioReading(LifeScenario.TRAVEL, "行程大体顺遂，适合出发、搬迁或办理异地事务；提前核对证件与时间，留出缓冲。"),
        ScenarioReading(LifeScenario.RELATION, "沟通容易达成共识，适合道歉、和解或谈分工；把话说在前面，比事后解释省力。"),
        ScenarioReading(LifeScenario.DECISION, "此时宜取不宜舍，可选更积极、能落地的那条路；先小步试行，再逐步加码。"),
    )

    private fun yangScenarios(): List<ScenarioReading> = listOf(
        ScenarioReading(LifeScenario.CAREER, "问题或目标还没问清，别急着拍板；先补齐信息、明确优先级，再重新请示或重问自己。"),
        ScenarioReading(LifeScenario.STUDY, "方向可能偏了，或准备不足；先查漏补缺、确认考试范围，再决定冲刺还是调整计划。"),
        ScenarioReading(LifeScenario.WEALTH, "信息不透明或条件未定，暂不宜大额投入；先把账算清、把风险问明，再谈收益。"),
        ScenarioReading(LifeScenario.LOVE, "对方态度或自己的心意尚未明朗，别靠猜测推进；先观察、再沟通，把期待说具体。"),
        ScenarioReading(LifeScenario.HEALTH, "症状或原因还不清楚，别自行下结论；先记录变化、咨询专业医生，再做安排。"),
        ScenarioReading(LifeScenario.TRAVEL, "计划可能变动，或细节没定；先确认交通住宿与天气，再决定是否成行。"),
        ScenarioReading(LifeScenario.RELATION, "彼此想法没对齐，容易各说各话；先复述对方意思、确认分歧，再谈合作。"),
        ScenarioReading(LifeScenario.DECISION, "选项还没看清，或时机未到；先列出取舍标准，给自己一点缓冲，别在情绪里决定。"),
    )

    private fun yinScenarios(): List<ScenarioReading> = listOf(
        ScenarioReading(LifeScenario.CAREER, "眼下不宜强推，阻力或条件不足；先稳住基本盘、补漏洞，等时机或换方案再试。"),
        ScenarioReading(LifeScenario.STUDY, "状态或方法不对路，硬撑效果有限；先停下来找问题，调整计划或寻求帮助。"),
        ScenarioReading(LifeScenario.WEALTH, "不宜冒险或扩张，尤其避免借贷、冲动投资；先守住现金流，减少非必要支出。"),
        ScenarioReading(LifeScenario.LOVE, "此刻不宜逼问或强求，关系需要空间；先照顾好自己，等情绪平稳再谈。"),
        ScenarioReading(LifeScenario.HEALTH, "身体在提醒你放慢，别再透支；尽快休息、调整作息，有不适及时就医。"),
        ScenarioReading(LifeScenario.TRAVEL, "行程宜缓或宜改期，谨防延误与疏漏；非必要不远行，必须出发就把预案做足。"),
        ScenarioReading(LifeScenario.RELATION, "沟通容易起冲突，先别争对错；退一步、降情绪，必要时请第三方协调。"),
        ScenarioReading(LifeScenario.DECISION, "此时宜守不宜进，暂缓重大决定；先观察变化、保留退路，等条件更明朗再定。"),
    )
}
