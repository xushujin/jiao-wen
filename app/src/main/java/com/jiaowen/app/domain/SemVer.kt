package com.jiaowen.app.domain

/** 语义化版本号（SemVer 2.0.0 的数值与预发布比较子集）。 */
data class SemVer(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val preRelease: String? = null,
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        compareValues(major, other.major).let { if (it != 0) return it }
        compareValues(minor, other.minor).let { if (it != 0) return it }
        compareValues(patch, other.patch).let { if (it != 0) return it }
        return comparePreRelease(preRelease, other.preRelease)
    }

    private fun comparePreRelease(a: String?, b: String?): Int {
        if (a == null && b == null) return 0
        if (a == null) return 1 // 正式版高于预发布版
        if (b == null) return -1
        val left = a.split('.')
        val right = b.split('.')
        for (index in 0 until maxOf(left.size, right.size)) {
            val l = left.getOrNull(index) ?: return -1
            val r = right.getOrNull(index) ?: return 1
            val lNum = l.toIntOrNull()
            val rNum = r.toIntOrNull()
            val result = when {
                lNum != null && rNum != null -> lNum.compareTo(rNum)
                lNum != null -> -1 // 数字标识符低于字母标识符
                rNum != null -> 1
                else -> l.compareTo(r)
            }
            if (result != 0) return result
        }
        return 0
    }
}

object VersionComparator {
    private val PATTERN = Regex(
        "^[vV]?(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?(?:-([0-9A-Za-z.-]+))?(?:\\+[0-9A-Za-z.-]+)?$",
    )

    /** 解析失败返回 null；允许省略 minor/patch，允许 v 前缀与构建元数据。 */
    fun parse(version: String): SemVer? {
        val trimmed = version.trim()
        val match = PATTERN.matchEntire(trimmed) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minorRaw = match.groupValues[2]
        val patchRaw = match.groupValues[3]
        val minor = if (minorRaw.isEmpty()) 0 else minorRaw.toIntOrNull() ?: return null
        val patch = if (patchRaw.isEmpty()) 0 else patchRaw.toIntOrNull() ?: return null
        val preRelease = match.groupValues[4].takeIf { it.isNotEmpty() }
        return SemVer(major, minor, patch, preRelease)
    }

    /** 当 [latest] 严格高于 [current] 时返回 true；任意一方无法解析时返回 false。 */
    fun isNewer(latest: String, current: String): Boolean {
        val latestVersion = parse(latest) ?: return false
        val currentVersion = parse(current) ?: return false
        return latestVersion > currentVersion
    }
}
