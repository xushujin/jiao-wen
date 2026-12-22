package com.jiaowen.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TossGeneratorTest {

    @Test
    fun `same seed produces identical sequence`() {
        val first = TossGenerator(Random(20261221))
        val second = TossGenerator(Random(20261221))
        repeat(50) {
            assertEquals(first.toss(), second.toss())
        }
    }

    @Test
    fun `mask always matches faces and contains three cups`() {
        val generator = TossGenerator(Random(7))
        repeat(300) {
            val result = generator.toss()
            assertEquals(3, result.faces.size)
            assertEquals(JiaobeiRules.maskOf(result.faces), result.mask)
            assertEquals(result.faces, JiaobeiRules.facesFromMask(result.mask))
        }
    }

    @Test
    fun `all eight combinations appear`() {
        val generator = TossGenerator(Random(42))
        val seen = HashSet<Int>()
        repeat(400) {
            seen += generator.toss().mask
        }
        assertEquals((0 until 8).toSet(), seen)
    }

    @Test
    fun `empirical distribution is close to uniform`() {
        val generator = TossGenerator(Random(20261221))
        val trials = 8_000
        val comboCounts = IntArray(8)
        val verdictCounts = mutableMapOf<Verdict, Int>()
        repeat(trials) {
            val result = generator.toss()
            comboCounts[result.mask]++
            val verdict = JiaobeiRules.verdictFor(result.faces)
            verdictCounts[verdict] = (verdictCounts[verdict] ?: 0) + 1
        }
        // 每个筊面组合理论概率 1/8 = 1000 次；允许 ±20% 的宽松区间（固定种子，不抖动）
        comboCounts.forEachIndexed { mask, count ->
            assertTrue("mask=$mask count=$count", count in 800..1_200)
        }
        // 圣杯 3/8 = 3000，阳杯 1/8 = 1000，阴杯 4/8 = 4000
        assertTrue((verdictCounts[Verdict.SHENG] ?: 0) in 2_700..3_300)
        assertTrue((verdictCounts[Verdict.YANG] ?: 0) in 800..1_200)
        assertTrue((verdictCounts[Verdict.YIN] ?: 0) in 3_600..4_400)
        assertEquals(trials, verdictCounts.values.sum())
    }
}
