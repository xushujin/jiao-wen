package com.jiaowen.app.data.update

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.InetSocketAddress

class GitHubReleaseClientTest {
    private lateinit var server: HttpServer
    private var port: Int = 0

    @Before
    fun setUp() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        port = server.address.port
    }

    @After
    fun tearDown() {
        try {
            server.stop(0)
        } catch (_: Exception) {
            // 测试中已手动停止服务器时忽略重复停止
        }
    }

    private fun client(): GitHubReleaseClient = GitHubReleaseClient(
        apiBase = "http://127.0.0.1:$port",
        owner = "hatim",
        repo = "jiao-wen",
        connectTimeoutMs = 3_000,
        readTimeoutMs = 3_000,
    )

    private fun route(path: String, handler: (HttpExchange) -> Unit) {
        server.createContext(path) { exchange ->
            try {
                handler(exchange)
            } finally {
                exchange.close()
            }
        }
    }

    private fun respond(exchange: HttpExchange, code: Int, body: String, headers: Map<String, String> = emptyMap()) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        exchange.responseHeaders.add("Content-Type", "application/json; charset=utf-8")
        headers.forEach { (key, value) -> exchange.responseHeaders.add(key, value) }
        exchange.sendResponseHeaders(code, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }

    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResourceAsStream("fixtures/$name"))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }

    @Test
    fun `fetches and parses latest release over real http`() {
        var requestedPath = ""
        var acceptHeader = ""
        var apiVersionHeader = ""
        var userAgent = ""
        route("/repos/hatim/jiao-wen/releases/latest") { exchange ->
            requestedPath = exchange.requestURI.path
            acceptHeader = exchange.requestHeaders.getFirst("Accept") ?: ""
            apiVersionHeader = exchange.requestHeaders.getFirst("X-GitHub-Api-Version") ?: ""
            userAgent = exchange.requestHeaders.getFirst("User-Agent") ?: ""
            respond(exchange, 200, fixture("jiaowen_release_v1_2_0.json"))
        }
        server.start()

        val info = client().fetchLatestRelease()

        assertEquals("/repos/hatim/jiao-wen/releases/latest", requestedPath)
        assertEquals("application/vnd.github+json", acceptHeader)
        assertEquals("2022-11-28", apiVersionHeader)
        assertEquals("JiaoWen-Android", userAgent)
        assertEquals("1.2.0", info.version)
        assertEquals("JiaoWen-1.2.0.apk", info.apkAsset.name)
    }

    @Test
    fun `404 produces friendly message`() {
        route("/repos/hatim/jiao-wen/releases/latest") { exchange ->
            respond(exchange, 404, """{"message":"Not Found"}""")
        }
        server.start()
        val error = runCatching { client().fetchLatestRelease() }.exceptionOrNull()
        assertTrue(error is UpdateNetworkException)
        assertEquals("尚未找到已发布的 Release（hatim/jiao-wen）", error!!.message)
    }

    @Test
    fun `rate limited 403 produces friendly message`() {
        route("/repos/hatim/jiao-wen/releases/latest") { exchange ->
            respond(
                exchange,
                403,
                """{"message":"API rate limit exceeded"}""",
                headers = mapOf("X-RateLimit-Remaining" to "0"),
            )
        }
        server.start()
        val error = runCatching { client().fetchLatestRelease() }.exceptionOrNull()
        assertTrue(error is UpdateNetworkException)
        assertEquals("GitHub API 访问频率受限，请稍后再试", error!!.message)
    }

    @Test
    fun `unexpected status includes http code`() {
        route("/repos/hatim/jiao-wen/releases/latest") { exchange ->
            respond(exchange, 500, "oops")
        }
        server.start()
        val error = runCatching { client().fetchLatestRelease() }.exceptionOrNull()
        assertTrue(error is UpdateNetworkException)
        assertEquals("检查更新失败（HTTP 500）", error!!.message)
    }

    @Test
    fun `invalid json body surfaces parse exception`() {
        route("/repos/hatim/jiao-wen/releases/latest") { exchange ->
            respond(exchange, 200, "not-json")
        }
        server.start()
        val error = runCatching { client().fetchLatestRelease() }.exceptionOrNull()
        assertTrue(error is ReleaseParseException)
    }

    @Test
    fun `connection refused becomes friendly network error`() {
        server.start()
        val deadPort = port
        server.stop(0)
        val deadClient = GitHubReleaseClient(
            apiBase = "http://127.0.0.1:$deadPort",
            owner = "hatim",
            repo = "jiao-wen",
            connectTimeoutMs = 1_000,
            readTimeoutMs = 1_000,
        )
        val error = runCatching { deadClient.fetchLatestRelease() }.exceptionOrNull()
        assertTrue(error is UpdateNetworkException)
        assertTrue(error!!.message!!.contains("无法连接 GitHub") || error.message!!.contains("网络连接失败"))
        // 重新创建 server 以便 tearDown 正常停止
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    }
}
