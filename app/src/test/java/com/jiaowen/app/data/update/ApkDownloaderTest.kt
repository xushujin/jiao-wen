package com.jiaowen.app.data.update

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.CancellationException
import javax.imageio.ImageIO

class ApkDownloaderTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var server: HttpServer
    private var port: Int = 0
    private lateinit var pngBytes: ByteArray

    private companion object {
        const val PNG_SHA256 = "14ca4c12c56305280e86e9cc23028cbf95604a38e49ab37fbe818c52515611ef"
    }

    @Before
    fun setUp() {
        pngBytes = requireNotNull(javaClass.classLoader?.getResourceAsStream("fixtures/sample_real.png"))
            .use { it.readBytes() }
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

    private fun url(path: String): String = "http://127.0.0.1:$port$path"

    private fun serve(path: String, handler: (HttpExchange) -> Unit) {
        server.createContext(path) { exchange ->
            try {
                handler(exchange)
            } finally {
                exchange.close()
            }
        }
    }

    private fun servePng(path: String = "/sample.png") {
        serve(path) { exchange ->
            exchange.responseHeaders.add("Content-Type", "image/png")
            exchange.sendResponseHeaders(200, pngBytes.size.toLong())
            exchange.responseBody.use { it.write(pngBytes) }
        }
    }

    private fun assertNoPartFiles(directory: File) {
        val leftovers = directory.listFiles()?.filter { it.name.endsWith(".part") }.orEmpty()
        assertTrue("不应残留 .part 临时文件：$leftovers", leftovers.isEmpty())
    }

    @Test
    fun `downloads real png with progress and sha256 verification`() {
        servePng()
        server.start()
        val directory = tempFolder.newFolder("updates")
        val destination = File(directory, "JiaoWen-test.apk")
        val progress = mutableListOf<Pair<Long, Long>>()

        val result = ApkDownloader.download(
            url = url("/sample.png"),
            destFile = destination,
            expectedSha256 = "sha256:$PNG_SHA256",
            onProgress = { read, total -> progress += read to total },
        )

        assertEquals(destination, result)
        assertArrayEquals(pngBytes, destination.readBytes())
        assertEquals(PNG_SHA256, ApkDownloader.sha256Hex(destination))
        // 下载后的文件仍是合法 PNG：验证二进制内容未被破坏
        val image = ImageIO.read(destination)
        assertNotNull("下载后的真实 PNG 应可被 ImageIO 解码", image)
        assertEquals(48, image.width)
        assertEquals(48, image.height)
        // 进度单调递增，且最终报告完整大小
        assertTrue(progress.isNotEmpty())
        assertEquals(pngBytes.size.toLong() to pngBytes.size.toLong(), progress.last())
        progress.zipWithNext().forEach { (previous, next) ->
            assertTrue(next.first >= previous.first)
            assertEquals(pngBytes.size.toLong(), next.second)
        }
        assertNoPartFiles(directory)
    }

    @Test
    fun `follows redirect to download asset`() {
        servePng()
        serve("/redirect") { exchange ->
            exchange.responseHeaders.add("Location", "/sample.png")
            exchange.sendResponseHeaders(302, -1)
        }
        server.start()
        val destination = File(tempFolder.newFolder("redirect"), "asset.bin")

        ApkDownloader.download(url("/redirect"), destination, expectedSha256 = PNG_SHA256)

        assertArrayEquals(pngBytes, destination.readBytes())
    }

    @Test
    fun `too many redirects fail cleanly`() {
        serve("/loop") { exchange ->
            exchange.responseHeaders.add("Location", "/loop")
            exchange.sendResponseHeaders(302, -1)
        }
        server.start()
        val directory = tempFolder.newFolder("loop")
        val destination = File(directory, "asset.bin")

        val error = runCatching { ApkDownloader.download(url("/loop"), destination) }.exceptionOrNull()

        assertTrue(error is ApkDownloadException)
        assertEquals("下载重定向次数过多", error!!.message)
        assertFalse(destination.exists())
        assertNoPartFiles(directory)
    }

    @Test
    fun `http error surfaces status code`() {
        serve("/missing") { exchange ->
            exchange.sendResponseHeaders(404, -1)
        }
        server.start()
        val directory = tempFolder.newFolder("missing")
        val destination = File(directory, "asset.bin")

        val error = runCatching { ApkDownloader.download(url("/missing"), destination) }.exceptionOrNull()

        assertTrue(error is ApkDownloadException)
        assertEquals("下载安装包失败（HTTP 404）", error!!.message)
        assertFalse(destination.exists())
    }

    @Test
    fun `sha256 mismatch deletes temporary file and reports verification failure`() {
        servePng()
        server.start()
        val directory = tempFolder.newFolder("mismatch")
        val destination = File(directory, "asset.bin")
        val wrongDigest = "0".repeat(64)

        val error = runCatching {
            ApkDownloader.download(url("/sample.png"), destination, expectedSha256 = wrongDigest)
        }.exceptionOrNull()

        assertTrue(error is ApkDownloadException)
        assertEquals("安装包校验失败：SHA-256 不匹配", error!!.message)
        assertFalse(destination.exists())
        assertNoPartFiles(directory)
    }

    @Test
    fun `cancellation from progress callback removes partial file`() {
        val largePayload = ByteArray(300_000) { index -> (index % 251).toByte() }
        serve("/large.bin") { exchange ->
            exchange.sendResponseHeaders(200, largePayload.size.toLong())
            exchange.responseBody.use { it.write(largePayload) }
        }
        server.start()
        val directory = tempFolder.newFolder("cancel")
        val destination = File(directory, "asset.bin")

        val error = runCatching {
            ApkDownloader.download(url("/large.bin"), destination) { read, _ ->
                if (read >= 64 * 1024) throw CancellationException("用户取消")
            }
        }.exceptionOrNull()

        assertTrue("取消异常不应被包装成下载异常：$error", error is CancellationException)
        assertFalse(destination.exists())
        assertNoPartFiles(directory)
    }

    @Test
    fun `existing destination is replaced atomically on success`() {
        servePng()
        server.start()
        val directory = tempFolder.newFolder("replace")
        val destination = File(directory, "asset.bin").apply { writeText("old-content") }

        ApkDownloader.download(url("/sample.png"), destination)

        assertArrayEquals(pngBytes, destination.readBytes())
        assertNoPartFiles(directory)
    }

    @Test
    fun `unsupported protocol is rejected before network access`() {
        val destination = File(tempFolder.newFolder("proto"), "asset.bin")
        val error = runCatching { ApkDownloader.download("ftp://example.com/a.apk", destination) }.exceptionOrNull()
        assertTrue(error is ApkDownloadException)
        assertEquals("不支持的下载协议：ftp", error!!.message)
    }
}
