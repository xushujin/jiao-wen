package com.jiaowen.app.util

import android.content.Context
import android.content.Intent

/** 调起系统分享面板分享纯文本卦象。 */
fun sharePlainText(context: Context, text: String, chooserTitle: String = "分享卦象") {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
}
