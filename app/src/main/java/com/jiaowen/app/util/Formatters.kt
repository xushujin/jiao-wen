package com.jiaowen.app.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormat {
    private val shortFormatter = DateTimeFormatter.ofPattern("M月d日 HH:mm", Locale.SIMPLIFIED_CHINESE)
    private val fullFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm", Locale.SIMPLIFIED_CHINESE)
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.SIMPLIFIED_CHINESE)

    fun short(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        shortFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zone))

    fun full(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        fullFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zone))

    fun date(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        dateFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(zone))

    fun isoDate(isoText: String, zone: ZoneId = ZoneId.systemDefault()): String {
        if (isoText.isBlank()) return ""
        return runCatching {
            dateFormatter.format(Instant.parse(isoText).atZone(zone))
        }.getOrDefault(isoText)
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes < 0L) return "未知大小"
    val mib = 1024.0 * 1024.0
    val kib = 1024.0
    return when {
        bytes >= mib -> String.format(Locale.US, "%.1f MB", bytes / mib)
        bytes >= kib -> String.format(Locale.US, "%.0f KB", bytes / kib)
        else -> "$bytes B"
    }
}

/** 将 GitHub Release 的 ISO-8601 时间转为本地日期；解析失败时原样返回。 */
fun formatReleaseDate(isoText: String, zone: ZoneId = ZoneId.systemDefault()): String =
    TimeFormat.isoDate(isoText, zone)
