package com.jiaowen.app.domain

/**
 * 单枚筊杯落地后朝上的一面。
 *
 * 传统筊杯以「凸面为阴、平面为阳」区分：
 * - [YIN]：凸面朝上（朱漆弧背）；
 * - [YANG]：平面朝上（浅木平面）。
 */
enum class CupFace(val label: String, val sideLabel: String) {
    YIN("阴", "凸面"),
    YANG("阳", "平面"),
}
