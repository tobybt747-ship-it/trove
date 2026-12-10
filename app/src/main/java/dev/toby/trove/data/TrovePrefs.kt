package dev.toby.trove.data

import android.content.Context

/** Local-only preferences. Favourites are just a set of entry ids. */
class TrovePrefs(context: Context) {

    private val sp = context.getSharedPreferences("trove.prefs", Context.MODE_PRIVATE)

    var favorites: Set<String>
        get() = sp.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()
        set(value) = sp.edit().putStringSet("favorites", value).apply()

    /** 0 = follow system, 1 = light, 2 = dark. */
    var themeMode: Int
        get() = sp.getInt("theme", 0)
        set(value) = sp.edit().putInt("theme", value).apply()

    var dynamicColor: Boolean
        get() = sp.getBoolean("dynamic", true)
        set(value) = sp.edit().putBoolean("dynamic", value).apply()

    var picksFirst: Boolean
        get() = sp.getBoolean("picks_first", true)
        set(value) = sp.edit().putBoolean("picks_first", value).apply()
}
