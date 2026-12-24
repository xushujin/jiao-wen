package com.jiaowen.app.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.graphics.createBitmap
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 把界面捕获到的结果卡片保存为 PNG：
 * - Android 10+ 写入 MediaStore 的 Pictures/筊问，不需要存储权限，相册可直接看到；
 * - Android 9 写入应用专属 Pictures/JiaoWen 目录并触发媒体扫描（不需要存储权限）。
 *
 * @param background 画布底色（与界面页面底色一致），让卡片圆角外不出现透明黑边
 * @param paddingPx 卡片四周留白（像素）
 * @return 面向用户展示的保存位置
 */
suspend fun saveResultImage(
    context: Context,
    image: ImageBitmap,
    background: Int,
    paddingPx: Int,
): String = withContext(Dispatchers.IO) {
    val source = image.asAndroidBitmap()
    val content = if (source.config == Bitmap.Config.ARGB_8888) {
        source
    } else {
        source.copy(Bitmap.Config.ARGB_8888, false)
    }
    val width = content.width + paddingPx * 2
    val height = content.height + paddingPx * 2
    val canvasBitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
    Canvas(canvasBitmap).apply {
        drawColor(background)
        drawBitmap(content, paddingPx.toFloat(), paddingPx.toFloat(), null)
    }

    val fileName = "jiaowen_${System.currentTimeMillis()}.png"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/JiaoWen")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("无法创建图片文件")
        try {
            resolver.openOutputStream(uri)?.use { out ->
                if (!canvasBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    error("图片编码失败")
                }
            } ?: error("无法写入图片")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (t: Throwable) {
            resolver.delete(uri, null, null)
            throw t
        }
        "Pictures/JiaoWen/$fileName"
    } else {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "JiaoWen").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            if (!canvasBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                error("图片编码失败")
            }
        }
        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("image/png"), null)
        file.absolutePath
    }
}
