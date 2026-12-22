package io.github.bodyaant.expressivebypass.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.platform.UriHandler

internal fun openSafeUri(
    uriHandler: UriHandler,
    context: Context,
    url: String,
) {
    try {
        uriHandler.openUri(url)
    } catch (_: Exception) {
        Toast.makeText(context, url, Toast.LENGTH_SHORT).show()
    }
}

internal fun copyToClipboard(
    context: Context,
    label: String,
    text: String,
) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    // minSdk is 34, so Android already displays a system clipboard confirmation overlay.
}
