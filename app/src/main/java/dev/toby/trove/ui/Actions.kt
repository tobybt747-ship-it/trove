package dev.toby.trove.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.getSystemService

fun openEntry(context: Context, url: String) {
    runCatching {
        val tabs = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .build()
        tabs.launchUrl(context, Uri.parse(url))
    }.onFailure {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}

fun copyEntry(context: Context, url: String) {
    val clipboard = context.getSystemService<ClipboardManager>() ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Trove link", url))
}

fun shareEntry(context: Context, entry: Entry) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, entry.name)
        putExtra(Intent.EXTRA_TEXT, "${entry.name} — ${entry.url}\n\nFound in Trove")
    }
    context.startActivity(Intent.createChooser(send, "Share ${entry.name}"))
}
