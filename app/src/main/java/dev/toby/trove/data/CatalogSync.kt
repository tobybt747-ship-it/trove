package dev.toby.trove.data

import android.content.Context
import dev.toby.trove.ui.Catalog
import dev.toby.trove.ui.Entry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class CatalogUpdate(
    val changed: Boolean,
    val entries: List<Entry>,
)

/**
 * The catalogue is also published in the repo. Once a day the app can pull the
 * latest JSON, keep a validated copy in filesDir and fall back to the bundled
 * asset if anything looks wrong. Icons for brand-new entries are fetched lazily
 * by EntryIcon; everything else is already in the APK.
 */
object CatalogSync {

    private const val API =
        "https://api.github.com/repos/tobybt747-ship-it/trove/contents/app/src/main/assets/catalog.json"
    private const val RAW =
        "https://raw.githubusercontent.com/tobybt747-ship-it/trove/main/app/src/main/assets/catalog.json"
    private const val UA = "Trove/1.1 (+https://github.com/tobybt747-ship-it/trove)"

    suspend fun refresh(context: Context): CatalogUpdate? = withContext(Dispatchers.IO) {
        val raw = download() ?: return@withContext null
        if (Catalog.versionOf(raw) < Catalog.SCHEMA_VERSION) {
            android.util.Log.w("CatalogSync", "Ignoring schema ${Catalog.versionOf(raw)}")
            return@withContext null
        }
        val entries = runCatching { Catalog.parse(raw) }.getOrNull()
        if (entries == null) {
            android.util.Log.w("CatalogSync", "Parse failed")
            return@withContext null
        }

        val target = File(context.filesDir, "catalog.json")
        val baseline = if (target.exists()) {
            runCatching { target.readText() }.getOrNull()
        } else {
            null
        } ?: context.assets.open("catalog.json").bufferedReader().use { it.readText() }

        if (digest(raw) == digest(baseline)) {
            return@withContext CatalogUpdate(changed = false, entries = entries)
        }

        val temp = File(context.filesDir, "catalog.json.tmp")
        temp.writeText(raw)
        if (!temp.renameTo(target)) {
            target.delete()
            temp.renameTo(target)
        }
        CatalogUpdate(changed = true, entries = entries)
    }

    private fun download(): String? =
        fetch("$API?ref=main", "application/vnd.github.raw")
            ?: fetch("$RAW?ts=${System.currentTimeMillis() / 60_000}", "application/json")

    private fun fetch(url: String, accept: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(url).openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", UA)
                setRequestProperty("Accept", accept)
            }
            if (connection.responseCode != 200) {
                android.util.Log.w("CatalogSync", "HTTP ${connection.responseCode} for $url")
                return null
            }
            val bytes = connection.inputStream.use { it.readBytes() }
            if (bytes.isEmpty() || bytes.size > 4_000_000) {
                android.util.Log.w("CatalogSync", "Bad payload: ${bytes.size} bytes")
                return null
            }
            String(bytes, Charsets.UTF_8)
        } catch (e: Exception) {
            android.util.Log.w("CatalogSync", "Download failed for $url", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun digest(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
}
