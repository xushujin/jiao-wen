package com.jiaowen.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShakeDetectorTest {

    private class Rig {
        val detector = ShakeDetector()
        var timeNanos = 0L
        var lastTriggerTime = -1L

        fun step() {
            timeNanos += STEP_NANOS
        }

        fun accel(az: Float = GRAVITY, ax: Float = 0f, ay: Float = 0f): Boolean {
            val triggered = detector.onAccelerometer(timeNanos, ax, ay, az)
            if (triggered) lastTriggerTime = timeNanos
            return triggered
        }

        fun gyro(gx: Float = 0.05f, gy: Float = 0.05f, gz: Float = 0.05f): Boolean {
            val triggered = detector.onGyroscope(timeNanos, gx, gy, gz)
            if (triggered) lastTriggerTime = timeNanos
            return triggered
        }

        fun warmUp(steps: Int = 12) {
            repeat(steps) {
                accel()
                gyro()
                step()
            }
        }

        /** 连续若干帧「竖向加速度脉冲 + 竖向角速度脉冲」，返回期间是否触发过。 */
        fun pulse(steps: Int = 5, gyroFirst: Boolean = true): Boolean {
            var triggered = false
            repeat(steps) {
                if (gyroFirst) {
                    if (gyro(gx = 4.0f)) triggered = true
                    if (accel(ay = 8.0f)) triggered = true
                } else {
                    if (accel(ay = 8.0f)) triggered = true
                    if (gyro(gx = 4.0f)) triggered = true
                }
                step()
            }
            return triggered
        }

        /** 左右晃动：X 轴线性加速度 + 绕 Y 轴角速度。 */
        fun horizontalPulse(steps: Int = 6): Boolean {
            var triggered = false
            repeat(steps) {
                if (gyro(gx = 0.05f, gy = 4.0f, gz = 0.05f)) triggered = true
                if (accel(ax = 8.0f, ay = 0.2f, az = GRAVITY)) triggered = true
                step()
            }
            return triggered
        }

        fun steady(steps: Int) {
            repeat(steps) {
                accel()
                gyro()
                step()
            }
        }
    }

    @Test
    fun `steady device never triggers`() {
        val rig = Rig()
        var triggered = false
        repeat(120) { index ->
            // 模拟手持轻微晃动：线性加速度与角速度都低于阈值
            val phase = index * 0.25f
            val ay = 1.2f * kotlin.math.sin(phase)
            val gx = 0.5f * kotlin.math.cos(phase)
            if (rig.accel(ay = ay)) triggered = true
            if (rig.gyro(gx = gx)) triggered = true
            rig.step()
        }
        assertFalse(triggered)
    }

    @Test
    fun `gyroscope spike alone does not trigger`() {
        val rig = Rig()
        rig.warmUp()
        var triggered = false
        repeat(6) {
            if (rig.gyro(gx = 4.0f)) triggered = true
            if (rig.accel()) triggered = true
            rig.step()
        }
        assertFalse(triggered)
    }

    @Test
    fun `linear acceleration spike alone does not trigger`() {
        val rig = Rig()
        rig.warmUp()
        var triggered = false
        repeat(6) {
            if (rig.gyro()) triggered = true
            if (rig.accel(ay = 8.0f)) triggered = true
            rig.step()
        }
        assertFalse(triggered)
    }

    @Test
    fun `gyroscope first then accelerometer within window triggers once`() {
        val rig = Rig()
        rig.warmUp()
        assertTrue(rig.pulse(gyroFirst = true))
        // 同一段脉冲内后续帧仍处于冷却期，不会重复触发
        assertFalse(rig.pulse(gyroFirst = true))
    }

    @Test
    fun `accelerometer first then gyroscope within window triggers once`() {
        val rig = Rig()
        rig.warmUp()
        var triggerCount = 0
        repeat(5) {
            if (rig.accel(ay = 8.0f)) triggerCount++
            if (rig.gyro(gx = 4.0f)) triggerCount++
            rig.step()
        }
        assertEquals(1, triggerCount)
    }

    @Test
    fun `peaks separated beyond coincidence window do not trigger`() {
        val rig = Rig()
        rig.warmUp()
        // 仅陀螺仪峰值，时间前进 320ms 后才出现加速度峰值
        assertFalse(rig.gyro(gx = 4.0f))
        rig.timeNanos += 320_000_000L
        assertFalse(rig.accel(ay = 8.0f))
    }

    @Test
    fun `peaks exactly at coincidence window boundary still trigger`() {
        val rig = Rig()
        rig.warmUp()
        assertFalse(rig.gyro(gx = 4.0f))
        rig.timeNanos += 300_000_000L
        assertTrue(rig.accel(ay = 8.0f))
    }

    @Test
    fun `cooldown suppresses retrigger until elapsed`() {
        val rig = Rig()
        rig.warmUp()
        assertTrue(rig.pulse())
        val firstTrigger = rig.lastTriggerTime
        assertTrue(firstTrigger >= 0L)

        // 约 600ms 后再次甩动：仍在 1500ms 冷却期内
        rig.steady(25)
        assertFalse(rig.pulse())

        // 再过 900ms（累计约 1600ms）：冷却结束，可再次触发
        rig.steady(45)
        val beforeSecond = rig.timeNanos
        assertTrue(rig.pulse())
        assertTrue(rig.lastTriggerTime - firstTrigger >= 1_500_000_000L)
        assertTrue(rig.lastTriggerTime >= beforeSecond)
    }

    @Test
    fun `trigger consumes peaks and requires both sensors again`() {
        val rig = Rig()
        rig.warmUp()
        assertTrue(rig.pulse())
        // 等待冷却结束并让重力估计恢复
        rig.steady(80)

        // 只有加速度计脉冲，没有新的陀螺仪峰值 → 不触发
        var accelOnlyTriggered = false
        repeat(5) {
            if (rig.accel(ay = 8.0f)) accelOnlyTriggered = true
            if (rig.gyro()) accelOnlyTriggered = accelOnlyTriggered
            rig.step()
        }
        assertFalse(accelOnlyTriggered)

        // 在时间窗内补上陀螺仪峰值 → 触发
        rig.timeNanos += 80_000_000L
        assertTrue(rig.gyro(gx = 4.0f))
    }

    @Test
    fun `motion level rises during shake and decays afterwards`() {
        val rig = Rig()
        rig.warmUp()
        assertTrue(rig.detector.motionLevel < 0.1f)
        assertTrue(rig.pulse())
        val peak = rig.detector.motionLevel
        assertTrue(peak > 0.5f)
        rig.steady(40)
        assertTrue(rig.detector.motionLevel < 0.1f)
        assertTrue(rig.detector.motionLevel < peak * 0.2f)
    }

    @Test
    fun `reset clears gravity warmup and cooldown state`() {
        val rig = Rig()
        rig.warmUp()
        assertTrue(rig.pulse())
        rig.detector.reset()
        assertEquals(0f, rig.detector.motionLevel, 0.0001f)
        // reset 后前几帧加速度只用于建立重力估计，不参与触发
        rig.accel(ay = 8.0f)
        rig.gyro(gx = 4.0f)
        rig.step()
        rig.detector.reset()
        rig.warmUp()
        assertTrue(rig.pulse())
    }

    @Test
    fun `first accelerometer sample only initialises gravity`() {
        val detector = ShakeDetector()
        // 第一帧即使加速度很大，也只作为重力初值，不产生线性加速度峰值
        assertFalse(detector.onAccelerometer(1_000L, 0f, 0f, 20f))
        assertFalse(detector.onGyroscope(1_000_000L, 5f, 0f, 0f))
    }

    @Test
    fun `horizontal left right shake never triggers`() {
        val rig = Rig()
        rig.warmUp()
        assertFalse(rig.horizontalPulse(steps = 8))
        assertTrue(rig.detector.motionLevel < 0.2f)
    }

    @Test
    fun `forward backward shake along z never triggers`() {
        val rig = Rig()
        rig.warmUp()
        var triggered = false
        repeat(6) {
            if (rig.gyro(gx = 0.05f, gy = 4.0f, gz = 0.05f)) triggered = true
            if (rig.accel(az = GRAVITY + 8.0f, ay = 0.2f)) triggered = true
            rig.step()
        }
        assertFalse(triggered)
    }

    @Test
    fun `diagonal shake with horizontal dominance is rejected`() {
        val rig = Rig()
        rig.warmUp()
        var triggered = false
        repeat(6) {
            if (rig.gyro(gx = 4.0f, gy = 6.0f)) triggered = true
            if (rig.accel(ax = 8.0f, ay = 5.0f)) triggered = true
            rig.step()
        }
        assertFalse(triggered)
    }

    @Test
    fun `vertical dominant diagonal shake still triggers`() {
        val rig = Rig()
        rig.warmUp()
        var triggered = false
        repeat(6) {
            if (rig.gyro(gx = 4.0f, gy = 1.5f)) triggered = true
            if (rig.accel(ax = 2.0f, ay = 8.0f)) triggered = true
            rig.step()
        }
        assertTrue(triggered)
    }

    @Test
    fun `landscape rotation maps vertical shake to x axis`() {
        val rig = Rig()
        rig.detector.setScreenRotation(1)
        rig.warmUp()
        // 竖屏时的左右晃动（X 轴 + 绕 Y 轴），在横屏下正是上下晃动
        var triggered = false
        repeat(6) {
            if (rig.gyro(gx = 0.05f, gy = 4.0f, gz = 0.05f)) triggered = true
            if (rig.accel(ax = 8.0f, ay = 0.2f, az = GRAVITY)) triggered = true
            rig.step()
        }
        assertTrue(triggered)
    }

    @Test
    fun `landscape rotation rejects portrait vertical shake`() {
        val rig = Rig()
        rig.detector.setScreenRotation(3)
        rig.warmUp()
        assertFalse(rig.pulse())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero dominance ratio is rejected`() {
        ShakeDetector(ShakeDetector.ShakeConfig(verticalDominanceRatio = 0f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero gyro threshold is rejected`() {
        ShakeDetector(ShakeDetector.ShakeConfig(gyroThresholdRadPerSec = 0f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero acceleration threshold is rejected`() {
        ShakeDetector(ShakeDetector.ShakeConfig(linearAccelThreshold = 0f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative cooldown is rejected`() {
        ShakeDetector(ShakeDetector.ShakeConfig(cooldownNanos = -1L))
    }

    private companion object {
        const val GRAVITY = 9.81f
        const val STEP_NANOS = 20_000_000L
    }
}
