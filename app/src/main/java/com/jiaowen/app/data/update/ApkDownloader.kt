package com.jiaowen.app.data.update

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest

class ApkDownloadException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * 自实现的 APK 下载器：支持重定向、进度回调、流式 SHA-256 校验与临时文件原子替换。
 * 不依赖 DownloadManager / OkHttp 等现成下载组件，调用方需在 IO 线程执行。
 */
object ApkDownloader {
    private const val MAX_REDIRECTS = 5
    private const val BUFFER_SIZE = 16 * 1024
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000

    /**
     * 下载 [url] 到 [destFile]。
     * @param expectedSha256 可选的 64 位十六进制 SHA-256（可带 `sha256:` 前缀）；提供时会边下边校验
     * @param onProgress 进度回调 (已读取字节数, 总字节数)；总长度未知时为 -1
     * @throws ApkDownloadException 网络异常、HTTP 非 200、重定向过多或校验失败
     */
    fun download(
        url: String,
        destFile: File,
        expectedSha256: String? = null,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): File {
        val normalizedDigest = expectedSha256
            ?.removePrefix("sha256:")
            ?.removePrefix("SHA256:")
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.isNotEmpty() }
        val digest = MessageDigest.getInstance("SHA-256")
        var currentUrl = try {
            URI(url).toURL()
        } catch (error: Exception) {
            throw ApkDownloadException("下载地址无效", error)
        }

        var redirects = 0
        var tempFile: File? = null
        try {
            while (true) {
                val connection = openConnection(currentUrl)
                try {
                    val code = connection.responseCode
                    if (code in 300..399 && code != HttpURLConnection.HTTP_NOT_MODIFIED) {
                        val location = connection.getHeaderField("Location")
                            ?: throw ApkDownloadException("下载重定向缺少目标地址（HTTP $code）")
                        redirects++
                        if (redirects > MAX_REDIRECTS) {
                            throw ApkDownloadException("下载重定向次数过多")
                        }
                        currentUrl = try {
                            resolveUrl(currentUrl, location)
                        } catch (error: Exception) {
                            throw ApkDownloadException("下载重定向地址无效", error)
                        }
                        continue
                    }
                    if (code != HttpURLConnection.HTTP_OK) {
                        throw ApkDownloadException("下载安装包失败（HTTP $code）")
                    }

                    val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: -1L
                    destFile.parentFile?.mkdirs()
                    val part = File(destFile.parentFile, "${destFile.name}.part")
                    tempFile = part
                    part.delete()

                    var bytesRead = 0L
                    var lastReportedBytes = -1L
                    connection.inputStream.use { input ->
                        FileOutputStream(part).use { output ->
                            val buffer = ByteArray(BUFFER_SIZE)
                            while (true) {
                                val count = input.read(buffer)
                                if (count == -1) break
                                output.write(buffer, 0, count)
                                digest.update(buffer, 0, count)
                                bytesRead += count
                                if (bytesRead - lastReportedBytes >= 64 * 1024 || bytesRead == totalBytes) {
                                    lastReportedBytes = bytesRead
                                    onProgress(bytesRead, totalBytes)
                                }
                            }
                            output.flush()
                        }
                    }
                    onProgress(bytesRead, if (totalBytes > 0L) totalBytes else bytesRead)

                    if (normalizedDigest != null) {
                        val actual = digest.digest().toHex()
                        if (!actual.equals(normalizedDigest, ignoreCase = true)) {
                            throw ApkDownloadException("安装包校验失败：SHA-256 不匹配")
                        }
                    }

                    if (destFile.exists() && !destFile.delete()) {
                        throw ApkDownloadException("无法覆盖旧安装包")
                    }
                    if (!part.renameTo(destFile)) {
                        part.copyTo(destFile, overwrite = true)
                        part.delete()
                    }
                    tempFile = null
                    return destFile
                } finally {
                    connection.disconnect()
                }
            }
        } catch (error: ApkDownloadException) {
            throw error
        } catch (error: IOException) {
            throw ApkDownloadException("下载中断：${error.message ?: "网络异常"}", error)
        } finally {
            tempFile?.delete()
        }
    }

    fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().toHex()
    }

    private fun openConnection(url: java.net.URL): HttpURLConnection {
        val protocol = url.protocol.lowercase()
        if (protocol != "http" && protocol != "https") {
            throw ApkDownloadException("不支持的下载协议：$protocol")
        }
        val connection = url.openConnection() as? HttpURLConnection
            ?: throw ApkDownloadException("无法建立下载连接")
        return connection.apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = false
            setRequestProperty("Accept", "application/octet-stream")
            setRequestProperty("User-Agent", "JiaoWen-Android")
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }
}
