package com.jiaowen.app.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.Surface
import com.jiaowen.app.domain.ShakeDetector
import kotlin.math.abs

/** 设备传感器能力。Android 的陀螺仪与加速度计不需要运行时权限，缺失时直接降级。 */
sealed interface SensorAvailability {
    data object Available : SensorAvailability
    data class Unavailable(val reason: String) : SensorAvailability
}

/**
 * 将 Android 的陀螺仪 + 加速度计事件接入 [ShakeDetector]。
 * 仅在界面处于前台时由 Compose 生命周期回调启动/停止。
 */
class ShakeSensorController(
    context: Context,
    private val onShake: () -> Unit,
    private val onMotionLevel: (Float) -> Unit,
) : SensorEventListener {
    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val gyroscope: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val detector = ShakeDetector()
    private val mainHandler = Handler(Looper.getMainLooper())

    private var listening = false
    private var lastReportedLevel = 0f

    val availability: SensorAvailability
        get() = when {
            gyroscope != null && accelerometer != null -> SensorAvailability.Available
            gyroscope == null && accelerometer == null -> SensorAvailability.Unavailable("未检测到陀螺仪与加速度计")
            gyroscope == null -> SensorAvailability.Unavailable("未检测到陀螺仪")
            else -> SensorAvailability.Unavailable("未检测到加速度计")
        }

    fun start() {
        if (listening) return
        val manager = sensorManager ?: return
        val gyro = gyroscope ?: return
        val accel = accelerometer ?: return
        detector.setScreenRotation(currentRotation())
        detector.reset()
        lastReportedLevel = 0f
        onMotionLevel(0f)
        val gyroRegistered = manager.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME, mainHandler)
        val accelRegistered = manager.registerListener(this, accel, SensorManager.SENSOR_DELAY_GAME, mainHandler)
        listening = gyroRegistered && accelRegistered
        if (!listening) {
            manager.unregisterListener(this)
        }
    }

    fun stop() {
        if (!listening) return
        sensorManager?.unregisterListener(this)
        listening = false
        detector.reset()
        if (lastReportedLevel != 0f) {
            lastReportedLevel = 0f
            onMotionLevel(0f)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val values = event.values
        if (values.size < 3) return
        val triggered = when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> detector.onGyroscope(event.timestamp, values[0], values[1], values[2])
            Sensor.TYPE_ACCELEROMETER -> detector.onAccelerometer(event.timestamp, values[0], values[1], values[2])
            else -> false
        }
        val level = detector.motionLevel
        if (abs(level - lastReportedLevel) >= LEVEL_REPORT_STEP || (level == 0f && lastReportedLevel != 0f)) {
            lastReportedLevel = level
            onMotionLevel(level)
        }
        if (triggered) {
            onShake()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    /** 读取当前屏幕旋转方向，使「上下晃动」在竖屏 / 横屏下都对应屏幕竖向。 */
    private fun currentRotation(): Int {
        val displayManager = appContext.getSystemService(DisplayManager::class.java)
        return displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    private companion object {
        const val LEVEL_REPORT_STEP = 0.04f
    }
}
