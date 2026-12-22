package com.jiaowen.app.domain

/** 应用内可选的配色主题；持久化时只保存枚举名。 */
enum class AppTheme(
    val title: String,
    val subtitle: String,
    val isDark: Boolean,
) {
    CINNABAR("朱砂", "宣纸暖红 · 古寺朱印", false),
    JADE("青岚", "天青釉色 · 竹影清风", false),
    INK("墨夜", "玄墨流金 · 静夜观心", true),
    SANDAL("紫檀", "檀烟暮紫 · 灯火微暖", true),
    ;

    companion object {
        val DEFAULT: AppTheme = CINNABAR

        /** 未知或缺失的持久化值一律回落到默认主题，避免损坏的偏好导致启动失败。 */
        fun fromStored(value: String?): AppTheme = entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
