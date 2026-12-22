package com.jiaowen.app.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubReleaseParserTest {

    @Test
    fun `parses real GitHub API response for termux release`() {
        val json = readFixture("github_release_termux_latest.json")
        val info = GitHubReleaseParser.parse(json)

        assertEquals("v0.118.3", info.tagName)
        assertEquals("0.118.3", info.version)
        assertEquals("v0.118.3", info.name)
        assertEquals("https://github.com/termux/termux-app/releases/tag/v0.118.3", info.htmlUrl)
        assertEquals("2025-05-22T22:47:26Z", info.publishedAt)
        assertTrue(info.releaseNotes.contains("v0.118.3 - 2025-05-22"))
        assertFalse(info.isDraft)
        assertFalse(info.isPrerelease)
        // 真实 Release 含 5 个 APK；无 JiaoWen 前缀时取第一个 APK 资源
        assertEquals("termux-app_v0.118.3+github-debug_arm64-v8a.apk", info.apkAsset.name)
        assertEquals(35_106_607L, info.apkAsset.sizeBytes)
        assertTrue(info.apkAsset.downloadUrl.endsWith("/termux-app_v0.118.3%2Bgithub-debug_arm64-v8a.apk"))
        assertNull(info.apkAsset.sha256)
    }

    @Test
    fun `real termux release is compared against current version`() {
        val info = GitHubReleaseParser.parse(readFixture("github_release_termux_latest.json"))
        val upToDate = GitHubReleaseParser.evaluate(info, "1.0.0")
        assertTrue(upToDate is UpdateCheckResult.UpToDate)
        assertEquals("0.118.3", (upToDate as UpdateCheckResult.UpToDate).latestVersion)

        val available = GitHubReleaseParser.evaluate(info, "0.118.2")
        assertTrue(available is UpdateCheckResult.Available)
    }

    @Test
    fun `parses jiaowen release and prefers JiaoWen apk with digest`() {
        val info = GitHubReleaseParser.parse(readFixture("jiaowen_release_v1_2_0.json"))

        assertEquals("v1.2.0", info.tagName)
        assertEquals("1.2.0", info.version)
        assertEquals("JiaoWen 1.2.0 · 清和", info.name)
        assertEquals("https://github.com/hatim/jiao-wen/releases/tag/v1.2.0", info.htmlUrl)
        assertEquals("2026-12-20T08:05:00Z", info.publishedAt)
        assertTrue(info.releaseNotes.contains("应用内检查更新与下载进度"))
        assertEquals("JiaoWen-1.2.0.apk", info.apkAsset.name)
        assertEquals(7_340_032L, info.apkAsset.sizeBytes)
        assertEquals(
            "https://github.com/hatim/jiao-wen/releases/download/v1.2.0/JiaoWen-1.2.0.apk",
            info.apkAsset.downloadUrl,
        )
        assertEquals(
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
            info.apkAsset.sha256,
        )
    }

    @Test
    fun `evaluates available and up to date for jiaowen release`() {
        val info = GitHubReleaseParser.parse(readFixture("jiaowen_release_v1_2_0.json"))

        val available = GitHubReleaseParser.evaluate(info, "1.0.0")
        assertTrue(available is UpdateCheckResult.Available)
        assertEquals(info, (available as UpdateCheckResult.Available).info)

        assertTrue(GitHubReleaseParser.evaluate(info, "1.2.0") is UpdateCheckResult.UpToDate)
        assertTrue(GitHubReleaseParser.evaluate(info, "1.2.0-debug") is UpdateCheckResult.Available)
        assertTrue(GitHubReleaseParser.evaluate(info, "1.3.0") is UpdateCheckResult.UpToDate)
    }

    @Test
    fun `malformed json is rejected with parse error`() {
        val error = runCatching { GitHubReleaseParser.parse("{not-json") }.exceptionOrNull()
        assertTrue(error is ReleaseParseException)
        assertTrue(error!!.message!!.startsWith("更新信息格式异常"))
    }

    @Test
    fun `missing tag is rejected`() {
        val error = runCatching { GitHubReleaseParser.parse("""{"assets":[]}""") }.exceptionOrNull()
        assertTrue(error is ReleaseParseException)
        assertEquals("Release 缺少 tag_name", error!!.message)
    }

    @Test
    fun `release without apk asset is rejected`() {
        val json = """
            {
              "tag_name": "v9.9.9",
              "assets": [
                {"name": "JiaoWen-9.9.9.aab", "browser_download_url": "https://example.com/a.aab", "size": 10},
                {"name": "JiaoWen-9.9.9.apk.sha256", "browser_download_url": "https://example.com/a.sha256", "size": 64}
              ]
            }
        """.trimIndent()
        val error = runCatching { GitHubReleaseParser.parse(json) }.exceptionOrNull()
        assertTrue(error is ReleaseParseException)
        assertEquals("该 Release 未附带 APK 安装包", error!!.message)
    }

    @Test
    fun `null optional fields and invalid digest are handled`() {
        val json = """
            {
              "tag_name": "v2.0.0",
              "name": null,
              "body": null,
              "html_url": null,
              "published_at": null,
              "draft": null,
              "prerelease": null,
              "assets": [
                {
                  "name": "JiaoWen-2.0.0.apk",
                  "browser_download_url": "https://example.com/JiaoWen-2.0.0.apk",
                  "size": 123,
                  "digest": "md5:deadbeef"
                }
              ]
            }
        """.trimIndent()
        val info = GitHubReleaseParser.parse(json)
        assertEquals("v2.0.0", info.name)
        assertEquals("", info.releaseNotes)
        assertEquals("", info.htmlUrl)
        assertEquals("", info.publishedAt)
        assertFalse(info.isDraft)
        assertFalse(info.isPrerelease)
        assertNull(info.apkAsset.sha256)
        assertEquals(123L, info.apkAsset.sizeBytes)
    }

    @Test
    fun `sha256 digest prefix is accepted case-insensitively`() {
        val json = """
            {
              "tag_name": "v2.0.1",
              "assets": [
                {
                  "name": "JiaoWen-2.0.1.apk",
                  "browser_download_url": "https://example.com/JiaoWen-2.0.1.apk",
                  "size": 1,
                  "digest": "SHA256:ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789"
                }
              ]
            }
        """.trimIndent()
        val info = GitHubReleaseParser.parse(json)
        assertEquals(
            "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
            info.apkAsset.sha256,
        )
    }

    @Test
    fun `apk with blank download url is ignored`() {
        val json = """
            {
              "tag_name": "v2.0.2",
              "assets": [
                {"name": "JiaoWen-2.0.2.apk", "browser_download_url": "", "size": 1},
                {"name": "JiaoWen-2.0.2-real.apk", "browser_download_url": "https://example.com/real.apk", "size": 2}
              ]
            }
        """.trimIndent()
        val info = GitHubReleaseParser.parse(json)
        assertEquals("JiaoWen-2.0.2-real.apk", info.apkAsset.name)
        assertEquals(2L, info.apkAsset.sizeBytes)
    }

    private fun readFixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResourceAsStream("fixtures/$name")) {
            "缺少测试资源 fixtures/$name"
        }.bufferedReader(Charsets.UTF_8).use { it.readText() }
}
