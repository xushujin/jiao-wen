package com.jiaowen.app.data.update

import android.content.Context
import com.jiaowen.app.BuildConfig
import java.io.File

/**
 * 应用内更新的领域入口：检查 GitHub Release、下载到应用私有目录、校验并交给系统安装器。
 * 所有阻塞方法都应在 IO 线程调用。
 */
class AppUpdater(
    private val context: Context,
    private val client: GitHubReleaseClient,
    private val verifier: ApkVerifier,
    private val installer: ApkInstaller,
) {
    val repositoryLabel: String
        get() = "${BuildConfig.UPDATE_REPO_OWNER}/${BuildConfig.UPDATE_REPO_NAME}"

    fun checkForUpdate(currentVersionName: String): UpdateCheckResult {
        return try {
            val info = client.fetchLatestRelease()
            GitHubReleaseParser.evaluate(info, currentVersionName)
        } catch (error: UpdateNetworkException) {
            UpdateCheckResult.Failure(error.message ?: "检查更新失败，请稍后重试")
        } catch (error: ReleaseParseException) {
            UpdateCheckResult.Failure(error.message ?: "更新信息解析失败")
        } catch (_: Exception) {
            UpdateCheckResult.Failure("检查更新失败，请稍后重试")
        }
    }

    fun downloadUpdate(
        info: UpdateInfo,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit,
    ): File {
        val directory = File(context.filesDir, UPDATE_DIRECTORY).apply { mkdirs() }
        directory.listFiles()?.forEach { file -> if (file.isFile) file.delete() }
        val safeVersion = info.version
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "latest" }
        val destination = File(directory, "JiaoWen-$safeVersion.apk")
        return ApkDownloader.download(
            url = info.apkAsset.downloadUrl,
            destFile = destination,
            expectedSha256 = info.apkAsset.sha256,
            onProgress = onProgress,
        )
    }

    fun verifyDownloadedApk(apkFile: File): ApkVerification = verifier.verify(apkFile)

    fun canInstallPackages(): Boolean = installer.canInstallPackages()

    fun openInstallPermissionSettings() = installer.openInstallPermissionSettings()

    fun install(apkFile: File) = installer.install(apkFile)

    private companion object {
        const val UPDATE_DIRECTORY = "updates"
    }
}
