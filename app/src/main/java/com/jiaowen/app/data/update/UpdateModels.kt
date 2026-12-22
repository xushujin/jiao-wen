package com.jiaowen.app.data.update

import com.jiaowen.app.domain.VersionComparator
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** GitHub Release 中的一个安装包资源。 */
data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long,
    val sha256: String?,
)

/** 从 GitHub `/repos/{owner}/{repo}/releases/latest` 解析出的更新信息。 */
data class UpdateInfo(
    val tagName: String,
    val version: String,
    val name: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val publishedAt: String,
    val apkAsset: ReleaseAsset,
    val isDraft: Boolean,
    val isPrerelease: Boolean,
)

class ReleaseParseException(message: String) : Exception(message)

sealed interface UpdateCheckResult {
    data class Available(val info: UpdateInfo) : UpdateCheckResult
    data class UpToDate(val currentVersion: String, val latestVersion: String) : UpdateCheckResult
    data class Failure(val message: String) : UpdateCheckResult
}

/**
 * 解析 GitHub Releases API 返回的 JSON（org.json，无第三方 JSON 库）。
 * 只接受带 `.apk` 资源的 Release；多个 APK 时优先选择 `JiaoWen` 前缀的安装包。
 */
object GitHubReleaseParser {
    private val SHA256_REGEX = Regex("^[0-9a-f]{64}$")

    fun parse(json: String): UpdateInfo {
        val root = try {
            JSONObject(json)
        } catch (error: JSONException) {
            throw ReleaseParseException("更新信息格式异常：${error.message ?: "无法解析 JSON"}")
        }

        val tagName = root.text("tag_name").trim()
        if (tagName.isEmpty()) {
            throw ReleaseParseException("Release 缺少 tag_name")
        }

        val assets = root.optJSONArray("assets") ?: JSONArray()
        val apkCandidates = buildList {
            for (index in 0 until assets.length()) {
                val asset = assets.optJSONObject(index) ?: continue
                val assetName = asset.text("name")
                val downloadUrl = asset.text("browser_download_url")
                if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                    add(asset to assetName)
                }
            }
        }
        if (apkCandidates.isEmpty()) {
            throw ReleaseParseException("该 Release 未附带 APK 安装包")
        }
        val (assetJson, assetName) = apkCandidates.firstOrNull { (_, name) ->
            name.startsWith("JiaoWen", ignoreCase = true)
        } ?: apkCandidates.first()
        val downloadUrl = assetJson.text("browser_download_url")

        val digest = assetJson.text("digest")
        val sha256 = digest.takeIf { it.startsWith("sha256:", ignoreCase = true) }
            ?.substringAfter(':')
            ?.lowercase()
            ?.takeIf { SHA256_REGEX.matches(it) }

        return UpdateInfo(
            tagName = tagName,
            version = tagName.removePrefix("v").removePrefix("V").ifBlank { tagName },
            name = root.text("name").ifBlank { tagName },
            releaseNotes = root.text("body"),
            htmlUrl = root.text("html_url"),
            publishedAt = root.text("published_at"),
            apkAsset = ReleaseAsset(
                name = assetName,
                downloadUrl = downloadUrl,
                sizeBytes = assetJson.optLong("size", 0L).coerceAtLeast(0L),
                sha256 = sha256,
            ),
            isDraft = root.optBoolean("draft", false),
            isPrerelease = root.optBoolean("prerelease", false),
        )
    }

    /** 结合当前版本判断是否需要更新；非语义化 tag 视为无法比较，不提示更新。 */
    fun evaluate(info: UpdateInfo, currentVersionName: String): UpdateCheckResult =
        if (VersionComparator.isNewer(info.tagName, currentVersionName)) {
            UpdateCheckResult.Available(info)
        } else {
            UpdateCheckResult.UpToDate(
                currentVersion = currentVersionName,
                latestVersion = info.version,
            )
        }

    private fun JSONObject.text(key: String): String =
        if (isNull(key)) "" else optString(key, "")
}
