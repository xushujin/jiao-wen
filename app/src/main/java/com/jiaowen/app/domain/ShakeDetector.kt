package com.jiaowen.app.domain

import kotlin.math.sqrt
import kotlin.math.max

/**
 * 融合陀螺仪与加速度计的摇动检测器（纯 Kotlin，无 Android 依赖，便于单元测试）。
 *
 * 判定逻辑：
 * 1. 加速度计通过一阶低通估计重力，减去重力后得到线性加速度幅值；
 * 2. 陀螺仪取三轴角速度幅值；
 * 3. 在 [ShakeConfig.coincidenceWindowNanos] 时间窗内，陀螺仪峰值与线性加速度峰值
 *    同时达到各自阈值才判定为一次有效摇动，避免走路、轻放等单传感器误触；
 * 4. 触发后进入冷却时间，防止一次甩动被重复计数。
 *
 * 时间戳使用传感器事件的 `timestamp`（`SystemClock.elapsedRealtimeNanos()` 时基），单位为纳秒。
 */
class ShakeDetector(
    private val config: ShakeConfig = ShakeConfig(),
) {
    data class ShakeConfig(
        val gyroThresholdRadPerSec: Float = 2.5f,
        val linearAccelThreshold: Float = 4.0f,
        val coincidenceWindowNanos: Long = 300_000_000L,
        val cooldownNanos: Long = 1_500_000_000L,
        val gravityAlpha: Float = 0.80f,
        val warmupAccelSamples: Int = 3,
        val levelDecayPerEvent: Float = 0.86f,
    )

    private val gravity = FloatArray(3)
    private var hasGravity = false
    private var accelSamples = 0

    private var lastGyroPeakTime = NONE
    private var lastAccelPeakTime = NONE
    private var lastTriggerTime = NONE

    private var gyroLevel = 0f
    private var accelLevel = 0f

    /** 0..1 的实时动作强度，供界面上的动态光圈使用。 */
    var motionLevel: Float = 0f
        private set

    init {
        require(config.gyroThresholdRadPerSec > 0f) { "gyroThresholdRadPerSec 必须大于 0" }
        require(config.linearAccelThreshold > 0f) { "linearAccelThreshold 必须大于 0" }
        require(config.coincidenceWindowNanos > 0L) { "coincidenceWindowNanos 必须大于 0" }
        require(config.cooldownNanos >= 0L) { "cooldownNanos 不能为负" }
        require(config.gravityAlpha in 0f..1f) { "gravityAlpha 必须在 0..1 之间" }
        require(config.warmupAccelSamples >= 0) { "warmupAccelSamples 不能为负" }
    }

    /** 清空重力估计、峰值与冷却状态；重新注册传感器监听时调用。 */
    fun reset() {
        gravity.fill(0f)
        hasGravity = false
        accelSamples = 0
        lastGyroPeakTime = NONE
        lastAccelPeakTime = NONE
        lastTriggerTime = NONE
        gyroLevel = 0f
        accelLevel = 0f
        motionLevel = 0f
    }

    /**
     * 输入一帧加速度计数据（m/s²）。
     * @return 本帧是否与陀螺仪峰值共同构成一次有效摇动
     */
    fun onAccelerometer(timestampNanos: Long, x: Float, y: Float, z: Float): Boolean {
        if (!hasGravity) {
            gravity[0] = x
            gravity[1] = y
            gravity[2] = z
            hasGravity = true
            accelSamples = 1
            accelLevel = 0f
            updateMotionLevel()
            return false
        }

        val alpha = config.gravityAlpha
        gravity[0] = alpha * gravity[0] + (1f - alpha) * x
        gravity[1] = alpha * gravity[1] + (1f - alpha) * y
        gravity[2] = alpha * gravity[2] + (1f - alpha) * z

        val lx = x - gravity[0]
        val ly = y - gravity[1]
        val lz = z - gravity[2]
        val linearMagnitude = sqrt(lx * lx + ly * ly + lz * lz)
        accelSamples++

        accelLevel = (linearMagnitude / config.linearAccelThreshold).coerceIn(0f, 1f)
        updateMotionLevel()

        if (accelSamples <= config.warmupAccelSamples) {
            return false
        }
        if (linearMagnitude >= config.linearAccelThreshold) {
            lastAccelPeakTime = timestampNanos
        }
        return evaluate(timestampNanos)
    }

    /**
     * 输入一帧陀螺仪数据（rad/s）。
     * @return 本帧是否与加速度计峰值共同构成一次有效摇动
     */
    fun onGyroscope(timestampNanos: Long, x: Float, y: Float, z: Float): Boolean {
        val magnitude = sqrt(x * x + y * y + z * z)
        gyroLevel = (magnitude / config.gyroThresholdRadPerSec).coerceIn(0f, 1f)
        updateMotionLevel()

        if (magnitude >= config.gyroThresholdRadPerSec) {
            lastGyroPeakTime = timestampNanos
        }
        return evaluate(timestampNanos)
    }

    private fun updateMotionLevel() {
        motionLevel = max(max(gyroLevel, accelLevel), motionLevel * config.levelDecayPerEvent)
    }

    private fun evaluate(nowNanos: Long): Boolean {
        val gyroValid = lastGyroPeakTime != NONE &&
            nowNanos >= lastGyroPeakTime &&
            nowNanos - lastGyroPeakTime <= config.coincidenceWindowNanos
        val accelValid = lastAccelPeakTime != NONE &&
            nowNanos >= lastAccelPeakTime &&
            nowNanos - lastAccelPeakTime <= config.coincidenceWindowNanos
        if (!gyroValid || !accelValid) {
            return false
        }
        val coolingDown = lastTriggerTime != NONE && nowNanos - lastTriggerTime < config.cooldownNanos
        if (coolingDown) {
            return false
        }

        lastTriggerTime = nowNanos
        // 消费本次峰值，下一次有效摇动需要新的陀螺仪与加速度计峰值。
        lastGyroPeakTime = NONE
        lastAccelPeakTime = NONE
        return true
    }

    private companion object {
        const val NONE = Long.MIN_VALUE
    }
}
