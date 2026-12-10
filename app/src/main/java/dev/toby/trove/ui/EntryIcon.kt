package dev.toby.trove.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Small in-memory cache so scrolling does not decode the same 128 px icon twice. */
private val iconCache = object : LruCache<String, ImageBitmap>(6 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
}

private val iconMisses = java.util.Collections.synchronizedSet(HashSet<String>())

private fun decode(bytes: ByteArray): ImageBitmap? =
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()

private fun bundled(context: Context, id: String): ImageBitmap? = runCatching {
    context.assets.open("icons/$id.png").use { stream ->
        BitmapFactory.decodeStream(stream)?.asImageBitmap()
    }
}.getOrNull()

private fun remoteIcon(domain: String): ByteArray? {
    val quoted = URLEncoder.encode(domain, "UTF-8")
    val sources = listOf(
        "https://www.google.com/s2/favicons?domain=$quoted&sz=128",
        "https://icons.duckduckgo.com/ip3/$quoted.ico",
    )
    for (source in sources) {
        var connection: HttpURLConnection? = null
        try {
            connection = URL(source).openConnection() as HttpURLConnection
            connection.apply {
                connectTimeout = 6_000
                readTimeout = 6_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) Chrome/126.0")
            }
            if (connection.responseCode == 200) {
                val bytes = connection.inputStream.use { it.readBytes() }
                if (bytes.size in 100..1_000_000) return bytes
            }
        } catch (_: Exception) {
            // Try the next source, then fall back to the tinted initial.
        } finally {
            connection?.disconnect()
        }
    }
    return null
}

private suspend fun load(context: Context, entry: Entry): ImageBitmap? {
    bundled(context, entry.id)?.let { return it }

    val cached = File(context.filesDir, "icons/${entry.id}.img")
    if (cached.exists()) {
        decode(runCatching { cached.readBytes() }.getOrNull() ?: ByteArray(0))?.let { return it }
    }
    if (entry.id in iconMisses) return null

    val bytes = remoteIcon(entry.domain)
    if (bytes == null) {
        iconMisses += entry.id
        return null
    }
    val bitmap = decode(bytes)
    if (bitmap == null) {
        iconMisses += entry.id
        return null
    }
    runCatching {
        cached.parentFile?.mkdirs()
        cached.writeBytes(bytes)
    }
    return bitmap
}

/**
 * The site's own icon, bundled in assets and tinted by its section accent.
 * Entries without a usable icon fall back to their initial, so the grid never
 * shows holes.
 */
@Composable
fun EntryIcon(
    entry: Entry,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    corner: Dp = 14.dp,
    letterStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val cached = remember(entry.id) { iconCache.get(entry.id) }
    val image by produceState<ImageBitmap?>(initialValue = cached, entry.id) {
        if (value == null) {
            val loaded = withContext(Dispatchers.IO) { load(context, entry) }
            if (loaded != null) iconCache.put(entry.id, loaded)
            value = loaded
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    listOf(accent, lerp(accent, scheme.primary, 0.45f)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = image
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = entry.name.take(1).uppercase(),
                style = letterStyle,
                fontWeight = FontWeight.Bold,
                color = onAccent(accent),
            )
        }
    }
}
