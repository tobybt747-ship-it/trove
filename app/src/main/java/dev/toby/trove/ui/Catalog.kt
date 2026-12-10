package dev.toby.trove.ui

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.ui.graphics.vector.ImageVector
import org.json.JSONArray
import org.json.JSONObject

enum class Cat(
    val key: String,
    val label: String,
    val short: String,
    val hue: Float,
    val icon: ImageVector,
) {
    ALL("all", "Everything", "All", 0f, Icons.Rounded.Apps),
    MOVIES("movies", "Movies & TV", "Movies", 208f, Icons.Rounded.Movie),
    ANIME("anime", "Anime", "Anime", 282f, Icons.Rounded.AutoAwesome),
    DRAMA("drama", "Asian drama", "Drama", 338f, Icons.Rounded.Theaters),
    LIVE("live", "Live TV & sports", "Live", 24f, Icons.Rounded.LiveTv),
    DOWNLOADS("downloads", "Downloads", "DDL", 164f, Icons.Rounded.CloudDownload),
    APPS("apps", "Apps", "Apps", 122f, Icons.Rounded.Android),
    LEGAL("legal", "Free & legal", "Legal", 48f, Icons.Rounded.Verified),
}

enum class Platform(val key: String, val label: String) {
    ANY("any", "Any"),
    WEB("web", "Web"),
    ANDROID("android", "Android"),
    IOS("ios", "iOS"),
}

/** How noisy a site's advertising is, shown as a chip on every card. */
enum class AdsLevel(val label: String) {
    NONE("No ads"),
    LIGHT("Light ads"),
    HEAVY("Ads"),
}

data class Entry(
    val id: String,
    val name: String,
    val url: String,
    val cat: Cat,
    val platform: Platform,
    val tags: List<String>,
    val note: String,
    val pick: Boolean,
    val ads: AdsLevel = AdsLevel.LIGHT,
) {
    val domain: String
        get() = url
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore('/')
            .substringBefore('?')
}

/** Compact hand-built catalogue. Bundled JSON lives in assets/catalog.json. */
object Catalog {

    const val SCHEMA_VERSION = 2

    private val ID = Regex("[a-z0-9-]{1,64}")

    /** Older builds published a bare array; version 2 wraps it with a schema number. */
    fun versionOf(raw: String): Int = runCatching {
        val trimmed = raw.trimStart()
        if (trimmed.startsWith("{")) JSONObject(trimmed).optInt("version", 1) else 1
    }.getOrDefault(0)

    fun load(context: Context): List<Entry> {
        val cached = java.io.File(context.filesDir, "catalog.json")
        if (cached.exists()) {
            val raw = runCatching { cached.readText() }.getOrNull()
            if (raw != null && versionOf(raw) >= SCHEMA_VERSION) {
                runCatching { parse(raw) }.getOrNull()?.let { return it }
            }
            cached.delete()
        }
        val raw = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
        return parse(raw)
    }

    fun parse(raw: String): List<Entry> {
        val trimmed = raw.trimStart()
        val array = if (trimmed.startsWith("{")) {
            JSONObject(trimmed).getJSONArray("entries")
        } else {
            JSONArray(trimmed)
        }
        val out = ArrayList<Entry>(array.length())
        val seen = HashSet<String>()
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val name = o.optString("name").trim()
            val url = o.optString("url").trim()
            if (!ID.matches(id) || name.isBlank() || !seen.add(id)) continue
            if (!url.startsWith("https://") && !url.startsWith("http://")) continue
            val cat = Cat.entries.firstOrNull { it.key == o.optString("cat") } ?: Cat.MOVIES
            val platform = Platform.entries.firstOrNull { it.key == o.optString("platform") } ?: Platform.WEB
            val ads = AdsLevel.entries.firstOrNull {
                it.name.equals(o.optString("ads"), ignoreCase = true)
            } ?: AdsLevel.LIGHT
            val tags = o.optJSONArray("tags")?.let { a ->
                buildList { for (t in 0 until minOf(a.length(), 6)) a.optString(t).takeIf { it.isNotBlank() }?.let(::add) }
            } ?: emptyList()
            out += Entry(
                id = id,
                name = name,
                url = url,
                cat = cat,
                platform = platform,
                tags = tags,
                note = o.optString("note").trim(),
                pick = o.optBoolean("pick"),
                ads = ads,
            )
        }
        require(out.size >= 150) { "Catalogue too small: ${out.size}" }
        return out
    }
}
