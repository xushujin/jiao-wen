package com.jiaowen.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JiaobeiRulesTest {

    @Test
    fun `eight masks map to expected verdicts`() {
        // bit0/bit1/bit2 自左至右，1 = 阳，0 = 阴
        val expected = mapOf(
            0 to Verdict.YIN,   // 阴阴阴（三阴）
            1 to Verdict.YIN,   // 阳阴阴（二阴一阳）
            2 to Verdict.YIN,   // 阴阳阴（二阴一阳）
            3 to Verdict.SHENG, // 阳阳阴（一阴二阳）
            4 to Verdict.YIN,   // 阴阴阳（二阴一阳）
            5 to Verdict.SHENG, // 阳阴阳（一阴二阳）
            6 to Verdict.SHENG, // 阴阳阳（一阴二阳）
            7 to Verdict.YANG,  // 阳阳阳（三阳）
        )
        assertEquals(8, expected.size)
        expected.forEach { (mask, verdict) ->
            assertEquals("mask=$mask", verdict, JiaobeiRules.verdictForMask(mask))
            assertEquals("mask=$mask", verdict, JiaobeiRules.verdictFor(JiaobeiRules.facesFromMask(mask)))
        }
    }

    @Test
    fun `verdict distribution matches simplified rule probabilities`() {
        val counts = (0 until 8).groupingBy { JiaobeiRules.verdictForMask(it) }.eachCount()
        assertEquals(3, counts[Verdict.SHENG])
        assertEquals(1, counts[Verdict.YANG])
        assertEquals(4, counts[Verdict.YIN])
    }

    @Test
    fun `mask and faces round trip for all combinations`() {
        for (mask in 0 until 8) {
            val faces = JiaobeiRules.facesFromMask(mask)
            assertEquals(3, faces.size)
            assertEquals(mask, JiaobeiRules.maskOf(faces))
        }
        assertEquals(
            listOf(CupFace.YANG, CupFace.YIN, CupFace.YANG),
            JiaobeiRules.facesFromMask(5),
        )
        assertEquals("阳 · 阴 · 阳", JiaobeiRules.formatFaces(JiaobeiRules.facesFromMask(5)))
    }

    @Test
    fun `cup face labels follow folk convention`() {
        assertEquals("阴", CupFace.YIN.label)
        assertEquals("凸面", CupFace.YIN.sideLabel)
        assertEquals("阳", CupFace.YANG.label)
        assertEquals("平面", CupFace.YANG.sideLabel)
    }

    @Test
    fun `sheng reading is complete and positive`() {
        val reading = JiaobeiRules.readingForMask(3) // 阳阳阴 = 一阴二阳
        assertEquals(Verdict.SHENG, reading.verdict)
        assertEquals("圣杯", reading.verdict.title)
        assertEquals("圣筊", reading.verdict.alias)
        assertEquals("阴阳相济，其兆为吉。", reading.poem)
        assertTrue(reading.summary.contains("可行"))
        assertTrue(reading.advice.startsWith("宜："))
    }

    @Test
    fun `yang reading is the laughing cup for three yang`() {
        val reading = JiaobeiRules.readingForMask(7)
        assertEquals(Verdict.YANG, reading.verdict)
        assertEquals("阳杯", reading.verdict.title)
        assertEquals("笑杯", reading.verdict.alias)
        assertEquals("三阳并见，笑而不答。", reading.poem)
        assertTrue(reading.summary.contains("问得更具体"))
    }

    @Test
    fun `yin reading distinguishes two yin one yang from three yin`() {
        val oneYang = JiaobeiRules.readingForMask(1)
        val threeYin = JiaobeiRules.readingForMask(0)
        assertEquals(Verdict.YIN, oneYang.verdict)
        assertEquals(Verdict.YIN, threeYin.verdict)
        assertNotEquals(oneYang.poem, threeYin.poem)
        assertNotEquals(oneYang.summary, threeYin.summary)
        assertTrue(oneYang.summary.contains("暂未获允"))
        assertTrue(threeYin.summary.contains("宜守不宜进"))
        // 三个二阴一阳的组合共享同一段解读文案（faces 字段随筊面排列而不同）
        listOf(2, 4).forEach { mask ->
            val other = JiaobeiRules.readingForMask(mask)
            assertEquals(oneYang.verdict, other.verdict)
            assertEquals(oneYang.poem, other.poem)
            assertEquals(oneYang.summary, other.summary)
            assertEquals(oneYang.advice, other.advice)
        }
    }

    @Test
    fun `share text contains question faces verdict reading and disclaimer`() {
        val text = JiaobeiRules.formatShareText(
            question = "  此行顺遂否？ ",
            mask = 6, // 阴阳阳 → 圣杯
            timeText = "2026年12月21日 17:30",
        )
        assertTrue(text.contains("所问：此行顺遂否？"))
        assertTrue(text.contains("三筊：阴 · 阳 · 阳（自左至右）"))
        assertTrue(text.contains("卦象：圣杯（圣筊）"))
        assertTrue(text.contains("签语：阴阳相济，其兆为吉。"))
        assertTrue(text.contains("建议：宜：主动沟通，着手推进；行稳则致远。"))
        assertTrue(text.contains("2026年12月21日 17:30"))
        assertTrue(text.contains("仅供民俗文化体验与娱乐"))
        assertTrue(!text.contains("  ")) // 问题已去除首尾空白
    }

    @Test
    fun `rule summary lists all three verdicts`() {
        assertTrue(JiaobeiRules.RULE_SUMMARY.contains("一阴二阳为圣杯"))
        assertTrue(JiaobeiRules.RULE_SUMMARY.contains("三阳为阳杯"))
        assertTrue(JiaobeiRules.RULE_SUMMARY.contains("其余为阴杯"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `two cups are rejected`() {
        JiaobeiRules.verdictFor(listOf(CupFace.YIN, CupFace.YANG))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `mask out of range is rejected`() {
        JiaobeiRules.facesFromMask(8)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative mask is rejected`() {
        JiaobeiRules.facesFromMask(-1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `maskOf rejects wrong cup count`() {
        JiaobeiRules.maskOf(listOf(CupFace.YIN))
    }
}
