package com.jiaowen.app.data.update

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

class UpdateNetworkException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * 访问 GitHub Releases API 的最小客户端（HttpURLConnection，无第三方网络库）。
 * 调用方需在 IO 线程执行。
 */
class GitHubReleaseClient(
    private val apiBase: String,
    private val owner: String,
    private val repo: String,
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 15_000,
    private val userAgent: String = "JiaoWen-Android",
) {
    fun fetchLatestRelease(): UpdateInfo {
        val endpoint = "${apiBase.trimEnd('/')}/repos/$owner/$repo/releases/latest"
        val connection = try {
            URI(endpoint).toURL().openConnection() as HttpURLConnection
        } catch (error: IOException) {
            throw UpdateNetworkException("无法连接 GitHub，请检查网络后重试", error)
        } catch (error: IllegalArgumentException) {
            throw UpdateNetworkException("更新地址配置无效", error)
        }

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = connectTimeoutMs
            connection.readTimeout = readTimeoutMs
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            connection.setRequestProperty("User-Agent", userAgent)

            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                val remaining = connection.getHeaderField("X-RateLimit-Remaining")
                val message = when {
                    code == HttpURLConnection.HTTP_NOT_FOUND ->
                        "尚未找到已发布的 Release（$owner/$repo）"

                    code == HttpURLConnection.HTTP_FORBIDDEN && remaining == "0" ->
                        "GitHub API 访问频率受限，请稍后再试"

                    else -> "检查更新失败（HTTP $code）"
                }
                throw UpdateNetworkException(message)
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return GitHubReleaseParser.parse(body)
        } catch (error: ReleaseParseException) {
            throw error
        } catch (error: UpdateNetworkException) {
            throw error
        } catch (error: IOException) {
            throw UpdateNetworkException("网络连接失败，请检查网络后重试", error)
        } finally {
            connection.disconnect()
        }
    }
}

/** 仅供测试与内部构造使用的 URL 解析辅助。 */
internal fun resolveUrl(base: URL, location: String): URL = base.toURI().resolve(location).toURL()
