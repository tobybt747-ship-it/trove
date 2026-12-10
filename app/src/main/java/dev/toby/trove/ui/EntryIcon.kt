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

/** Small in-memory cache so scrolling does not decode the same 128 px icon twice. */
private val iconCache = object : LruCache<String, ImageBitmap>(6 * 1024 * 1024) {
    override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
}

private fun load(context: Context, id: String): ImageBitmap? = runCatching {
    context.assets.open("icons/$id.png").use { stream ->
        BitmapFactory.decodeStream(stream)?.asImageBitmap()
    }
}.getOrNull()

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
            val loaded = withContext(Dispatchers.IO) { load(context, entry.id) }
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
