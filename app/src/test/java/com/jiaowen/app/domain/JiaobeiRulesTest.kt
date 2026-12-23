package com.jiaowen.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JiaobeiRulesTest {

    @Test
    fun `four masks map to traditional verdicts`() {
        // bit0 = 左枚，bit1 = 右枚；1 = 阳（平面），0 = 阴（凸面）
        val expected = mapOf(
            0 to Verdict.YIN,   // 阴阴 → 两阴 → 阴杯
            1 to Verdict.SHENG, // 阳阴 → 一阴一阳 → 圣杯
            2 to Verdict.SHENG, // 阴阳 → 一阴一阳 → 圣杯
            3 to Verdict.YANG,  // 阳阳 → 两阳 → 阳杯（笑杯）
        )
        assertEquals(4, expected.size)
        expected.forEach { (mask, verdict) ->
            assertEquals("mask=$mask", verdict, JiaobeiRules.verdictForMask(mask))
            assertEquals("mask=$mask", verdict, JiaobeiRules.verdictFor(JiaobeiRules.facesFromMask(mask)))
        }
    }

    @Test
    fun `verdict distribution matches traditional pair rule`() {
        val counts = (0 until 4).groupingBy { JiaobeiRules.verdictForMask(it) }.eachCount()
        assertEquals(2, counts[Verdict.SHENG])
        assertEquals(1, counts[Verdict.YANG])
        assertEquals(1, counts[Verdict.YIN])
    }

    @Test
    fun `mask and faces round trip for all combinations`() {
        for (mask in 0 until 4) {
            val faces = JiaobeiRules.facesFromMask(mask)
            assertEquals(2, faces.size)
            assertEquals(mask, JiaobeiRules.maskOf(faces))
        }
        assertEquals(
            listOf(CupFace.YANG, CupFace.YIN),
            JiaobeiRules.facesFromMask(1),
        )
        assertEquals("阳 · 阴", JiaobeiRules.formatFaces(JiaobeiRules.facesFromMask(1)))
        assertEquals("阴 · 阳", JiaobeiRules.formatFaces(JiaobeiRules.facesFromMask(2)))
    }

    @Test
    fun `cup face labels follow folk convention`() {
        assertEquals("阴", CupFace.YIN.label)
        assertEquals("凸面", CupFace.YIN.sideLabel)
        assertEquals("阳", CupFace.YANG.label)
        assertEquals("平面", CupFace.YANG.sideLabel)
    }

    @Test
    fun `sheng reading uses one yin one yang and distinguishes left right order`() {
        val yangYin = JiaobeiRules.readingForMask(1) // 左阳右阴
        assertEquals(Verdict.SHENG, yangYin.verdict)
        assertEquals("圣杯", yangYin.verdict.title)
        assertEquals("圣筊", yangYin.verdict.alias)
        assertEquals("阳开阴合，先声后定。", yangYin.poem)
        assertTrue(yangYin.summary.contains("左阳右阴"))
        assertTrue(yangYin.summary.contains("起势较快"))
        assertTrue(yangYin.advice.startsWith("宜："))

        val yinYang = JiaobeiRules.readingForMask(2) // 左阴右阳
        assertEquals(Verdict.SHENG, yinYang.verdict)
        assertEquals("阴敛阳生，先静后成。", yinYang.poem)
        assertTrue(yinYang.summary.contains("左阴右阳"))
        assertTrue(yinYang.summary.contains("先收敛"))
    }

    @Test
    fun `yang reading is the laughing cup for two flat faces`() {
        val reading = JiaobeiRules.readingForMask(3)
        assertEquals(Verdict.YANG, reading.verdict)
        assertEquals("阳杯", reading.verdict.title)
        assertEquals("笑杯", reading.verdict.alias)
        assertEquals("两阳并见，笑而不答。", reading.poem)
        assertTrue(reading.summary.contains("两枚皆阳"))
        assertTrue(reading.summary.contains("问得更具体"))
    }

    @Test
    fun `yin reading is for two convex faces`() {
        val reading = JiaobeiRules.readingForMask(0)
        assertEquals(Verdict.YIN, reading.verdict)
        assertEquals("阴杯", reading.verdict.title)
        assertEquals("阴筊", reading.verdict.alias)
        assertEquals("两阴并见，其兆主静。", reading.poem)
        assertTrue(reading.summary.contains("两枚皆阴"))
        assertTrue(reading.summary.contains("守不宜进"))
    }

    @Test
    fun `both sheng masks keep same verdict but have distinct omen wording`() {
        val left = JiaobeiRules.readingForMask(1)
        val right = JiaobeiRules.readingForMask(2)
        assertEquals(left.verdict, right.verdict)
        assertNotEquals(left.faces, right.faces)
        assertNotEquals(left.poem, right.poem)
        assertNotEquals(left.summary, right.summary)
        assertEquals(left.scenarios, right.scenarios)
    }

    @Test
    fun `share text contains question faces verdict reading and disclaimer`() {
        val text = JiaobeiRules.formatShareText(
            question = "  此行顺遂否？ ",
            mask = 1, // 阳阴 → 圣杯
            timeText = "2026年12月22日 10:30",
        )
        assertTrue(text.contains("【筊问】掷筊问事"))
        assertTrue(text.contains("所问：此行顺遂否？"))
        assertTrue(text.contains("筊面：阳 · 阴（自左至右）"))
        assertTrue(text.contains("卦象：圣杯（圣筊）"))
        assertTrue(text.contains("签语：阳开阴合，先声后定。"))
        assertTrue(text.contains("建议：宜：先迈出第一步，再把细节和后续安排妥当。"))
        assertTrue(text.contains("分场景参考："))
        assertTrue(text.contains("· 事业："))
        assertTrue(text.contains("· 抉择："))
        assertTrue(text.contains("2026年12月22日 10:30"))
        assertTrue(text.contains("仅供民俗文化体验与娱乐"))
        assertTrue(!text.contains("  ")) // 问题已去除首尾空白
    }

    @Test
    fun `rule summary lists all three verdicts`() {
        assertTrue(JiaobeiRules.RULE_SUMMARY.contains("一阴一阳为圣杯（1/2）"))
        assertTrue(JiaobeiRules.RULE_SUMMARY.contains("两阳为阳杯 / 笑杯（1/4）"))
        assertTrue(JiaobeiRules.RULE_SUMMARY.contains("两阴为阴杯 / 怒杯（1/4）"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `single cup is rejected`() {
        JiaobeiRules.verdictFor(listOf(CupFace.YIN))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `mask out of range is rejected`() {
        JiaobeiRules.facesFromMask(4)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative mask is rejected`() {
        JiaobeiRules.facesFromMask(-1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `maskOf rejects wrong cup count`() {
        JiaobeiRules.maskOf(listOf(CupFace.YIN, CupFace.YANG, CupFace.YIN))
    }

    @Test
    fun `every combination covers all eight life scenarios with non empty text`() {
        for (mask in 0 until 4) {
            val reading = JiaobeiRules.readingForMask(mask)
            assertEquals(LifeScenario.entries.size, reading.scenarios.size)
            assertEquals(LifeScenario.entries, reading.scenarios.map { it.scenario })
            reading.scenarios.forEach { item ->
                assertTrue("mask=$mask scenario=${item.scenario}", item.text.isNotBlank())
                assertTrue("mask=$mask scenario=${item.scenario} too short", item.text.length >= 24)
            }
        }
    }

    @Test
    fun `three verdicts have distinct scenario guidance`() {
        val sheng = JiaobeiRules.readingForMask(1).scenarios.map { it.text }
        val yang = JiaobeiRules.readingForMask(3).scenarios.map { it.text }
        val yin = JiaobeiRules.readingForMask(0).scenarios.map { it.text }
        assertNotEquals(sheng, yang)
        assertNotEquals(sheng, yin)
        assertNotEquals(yang, yin)
    }
}
