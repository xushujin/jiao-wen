package com.jiaowen.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TossGeneratorTest {

    @Test
    fun `same seed produces identical sequence`() {
        val first = TossGenerator(Random(20261222))
        val second = TossGenerator(Random(20261222))
        repeat(50) {
            assertEquals(first.toss(), second.toss())
        }
    }

    @Test
    fun `mask always matches faces and contains two cups`() {
        val generator = TossGenerator(Random(7))
        repeat(300) {
            val result = generator.toss()
            assertEquals(2, result.faces.size)
            assertEquals(JiaobeiRules.maskOf(result.faces), result.mask)
            assertEquals(result.faces, JiaobeiRules.facesFromMask(result.mask))
        }
    }

    @Test
    fun `all four combinations appear`() {
        val generator = TossGenerator(Random(42))
        val seen = HashSet<Int>()
        repeat(400) {
            seen += generator.toss().mask
        }
        assertEquals((0 until 4).toSet(), seen)
    }

    @Test
    fun `empirical distribution matches traditional pair probabilities`() {
        val generator = TossGenerator(Random(20261222))
        val trials = 8_000
        val comboCounts = IntArray(4)
        val verdictCounts = mutableMapOf<Verdict, Int>()
        repeat(trials) {
            val result = generator.toss()
            comboCounts[result.mask]++
            val verdict = JiaobeiRules.verdictFor(result.faces)
            verdictCounts[verdict] = (verdictCounts[verdict] ?: 0) + 1
        }
        // 每个筊面组合理论概率 1/4 = 2000 次；固定种子，允许 ±12.5% 的宽松区间
        comboCounts.forEachIndexed { mask, count ->
            assertTrue("mask=$mask count=$count", count in 1_750..2_250)
        }
        // 圣杯 1/2 = 4000，阳杯 1/4 = 2000，阴杯 1/4 = 2000
        assertTrue((verdictCounts[Verdict.SHENG] ?: 0) in 3_800..4_200)
        assertTrue((verdictCounts[Verdict.YANG] ?: 0) in 1_800..2_200)
        assertTrue((verdictCounts[Verdict.YIN] ?: 0) in 1_800..2_200)
        assertEquals(trials, verdictCounts.values.sum())
    }
}
