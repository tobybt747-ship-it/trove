package dev.toby.trove

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.toby.trove.data.TrovePrefs
import dev.toby.trove.ui.Cat
import dev.toby.trove.ui.Catalog
import dev.toby.trove.ui.Entry
import dev.toby.trove.ui.Platform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class TroveViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = TrovePrefs(app)

    val all: List<Entry> = Catalog.load(app)

    val query = MutableStateFlow("")
    val category = MutableStateFlow(Cat.ALL)
    val platform = MutableStateFlow(Platform.ANY)
    val tagFilter = MutableStateFlow<String?>(null)

    val favorites = MutableStateFlow(prefs.favorites)

    val themeMode = MutableStateFlow(prefs.themeMode)
    val dynamicColor = MutableStateFlow(prefs.dynamicColor)
    val picksFirst = MutableStateFlow(prefs.picksFirst)

    val results: StateFlow<List<Entry>> = combine(
        query,
        category,
        platform,
        tagFilter,
        picksFirst,
    ) { q, cat, plat, tag, picksFirst ->
        val needle = q.trim().lowercase()
        all.asSequence()
            .filter { cat == Cat.ALL || it.cat == cat }
            .filter { plat == Platform.ANY || it.platform == plat }
            .filter { tag == null || it.tags.any { t -> t.equals(tag, ignoreCase = true) } }
            .filter {
                needle.isEmpty() ||
                    it.name.lowercase().contains(needle) ||
                    it.domain.lowercase().contains(needle) ||
                    it.note.lowercase().contains(needle) ||
                    it.tags.any { t -> t.lowercase().contains(needle) }
            }
            .sortedWith(
                if (picksFirst) {
                    compareByDescending<Entry> { it.pick }
                } else {
                    compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
                },
            )
            .toList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = all,
    )

    fun toggleFavorite(id: String) {
        val next = favorites.value.toMutableSet()
        if (!next.add(id)) next.remove(id)
        favorites.value = next
        prefs.favorites = next
    }

    fun isFavorite(id: String): Boolean = favorites.value.contains(id)

    fun setTag(tag: String?) {
        tagFilter.value = tag
    }

    fun togglePicksFirst() {
        picksFirst.value = !picksFirst.value
        prefs.picksFirst = picksFirst.value
    }

    fun setTheme(mode: Int) {
        themeMode.value = mode
        prefs.themeMode = mode
    }

    fun setDynamic(on: Boolean) {
        dynamicColor.value = on
        prefs.dynamicColor = on
    }

    fun surprise(): Entry? = results.value.randomOrNull() ?: all.randomOrNull()

    fun saved(): List<Entry> {
        val ids = favorites.value
        return all.filter { it.id in ids }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }
}
