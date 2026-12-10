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

data class Entry(
    val id: String,
    val name: String,
    val url: String,
    val cat: Cat,
    val platform: Platform,
    val tags: List<String>,
    val note: String,
    val pick: Boolean,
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

    fun load(context: Context): List<Entry> {
        val raw = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        val out = ArrayList<Entry>(array.length())
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val cat = Cat.entries.firstOrNull { it.key == o.getString("cat") } ?: Cat.MOVIES
            val platform = Platform.entries.firstOrNull { it.key == o.optString("platform") } ?: Platform.WEB
            val tags = o.optJSONArray("tags")?.let { a ->
                List(a.length()) { a.getString(it) }
            } ?: emptyList()
            out += Entry(
                id = o.getString("id"),
                name = o.getString("name"),
                url = o.getString("url"),
                cat = cat,
                platform = platform,
                tags = tags,
                note = o.optString("note"),
                pick = o.optBoolean("pick"),
            )
        }
        return out
    }
}
