package com.jiaowen.app.data.update

import android.content.Context
import android.content.pm.PackageManager
import com.jiaowen.app.BuildConfig
import java.io.File
import java.security.MessageDigest

sealed interface ApkVerification {
    data class Valid(val versionCode: Long) : ApkVerification
    data class Invalid(val reason: String) : ApkVerification
}

/**
 * 安装前校验下载的 APK：
 * 1. 包名必须与当前应用一致；
 * 2. versionCode 必须高于当前安装版本；
 * 3. 签名证书必须与当前应用签名（含密钥轮换历史）一致，防止被替换安装包。
 */
class ApkVerifier(private val context: Context) {
    fun verify(apkFile: File): ApkVerification {
        if (!apkFile.isFile) {
            return ApkVerification.Invalid("安装包文件不存在")
        }
        val packageManager = context.packageManager
        val archive = try {
            packageManager.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_SIGNING_CERTIFICATES)
        } catch (_: Exception) {
            null
        } ?: return ApkVerification.Invalid("无法解析安装包")

        if (archive.packageName != context.packageName) {
            return ApkVerification.Invalid("安装包包名与当前应用不一致")
        }
        val archiveVersionCode = archive.longVersionCode
        if (archiveVersionCode <= BuildConfig.VERSION_CODE.toLong()) {
            return ApkVerification.Invalid("安装包版本不高于当前版本")
        }

        val newSigners = archive.signingInfo
            ?.apkContentsSigners
            ?.map { signature -> signature.sha256() }
            ?.toSet()
            .orEmpty()
        if (newSigners.isEmpty()) {
            return ApkVerification.Invalid("安装包缺少签名信息")
        }

        val currentInfo = try {
            packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        } catch (_: PackageManager.NameNotFoundException) {
            return ApkVerification.Invalid("无法读取当前应用签名")
        }
        val trustedSigners = currentInfo.signingInfo
            ?.signingCertificateHistory
            ?.map { signature -> signature.sha256() }
            ?.toSet()
            .orEmpty()
        if (trustedSigners.isEmpty()) {
            return ApkVerification.Invalid("无法读取当前应用签名")
        }
        if (!trustedSigners.containsAll(newSigners)) {
            return ApkVerification.Invalid("安装包签名与当前应用不一致")
        }

        return ApkVerification.Valid(archiveVersionCode)
    }

    private fun android.content.pm.Signature.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(toByteArray())
        return digest.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }
    }
}
