package dev.toby.trove

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.toby.trove.data.CatalogSync
import dev.toby.trove.data.SiteStatusStore
import dev.toby.trove.data.TrovePrefs
import dev.toby.trove.ui.Cat
import dev.toby.trove.ui.Catalog
import dev.toby.trove.ui.Entry
import dev.toby.trove.ui.Platform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TroveViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = TrovePrefs(app)

    private val catalog = MutableStateFlow(Catalog.load(app))
    val all: StateFlow<List<Entry>> = catalog.asStateFlow()

    val query = MutableStateFlow("")
    val category = MutableStateFlow(Cat.ALL)
    val platform = MutableStateFlow(Platform.ANY)
    val tagFilter = MutableStateFlow<String?>(null)

    val favorites = MutableStateFlow(prefs.favorites)

    val themeMode = MutableStateFlow(prefs.themeMode)
    val dynamicColor = MutableStateFlow(prefs.dynamicColor)
    val picksFirst = MutableStateFlow(prefs.picksFirst)
    val statusChecks = MutableStateFlow(prefs.statusChecks)
    val autoUpdate = MutableStateFlow(prefs.autoUpdate)
    val syncing = MutableStateFlow(false)
    val syncMessage = MutableStateFlow<String?>(null)
    val lastSync = MutableStateFlow(prefs.lastSync)
    val lastSyncCount = MutableStateFlow(prefs.lastSyncCount)

    private data class Filters(
        val query: String,
        val category: Cat,
        val platform: Platform,
        val tag: String?,
        val picksFirst: Boolean,
    )

    private val filters = combine(
        query,
        category,
        platform,
        tagFilter,
        picksFirst,
    ) { q, cat, plat, tag, picksFirst ->
        Filters(q, cat, plat, tag, picksFirst)
    }

    val results: StateFlow<List<Entry>> = combine(catalog, filters) { entries, f ->
        val needle = f.query.trim().lowercase()
        entries.asSequence()
            .filter { f.category == Cat.ALL || it.cat == f.category }
            .filter { f.platform == Platform.ANY || it.platform == f.platform }
            .filter { f.tag == null || it.tags.any { t -> t.equals(f.tag, ignoreCase = true) } }
            .filter {
                needle.isEmpty() ||
                    it.name.lowercase().contains(needle) ||
                    it.domain.lowercase().contains(needle) ||
                    it.note.lowercase().contains(needle) ||
                    it.tags.any { t -> t.lowercase().contains(needle) }
            }
            .sortedWith(
                if (f.picksFirst) {
                    compareByDescending<Entry> { it.pick }
                } else {
                    compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
                },
            )
            .toList()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = catalog.value,
    )

    init {
        SiteStatusStore.enabled = prefs.statusChecks
        if (prefs.autoUpdate && System.currentTimeMillis() - prefs.lastSync > 12 * 60 * 60 * 1000L) {
            refreshCatalog()
        }
    }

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

    fun setStatusChecks(on: Boolean) {
        statusChecks.value = on
        prefs.statusChecks = on
        SiteStatusStore.enabled = on
        if (on) SiteStatusStore.clear()
    }

    fun setAutoUpdate(on: Boolean) {
        autoUpdate.value = on
        prefs.autoUpdate = on
        if (on) refreshCatalog()
    }

    fun refreshCatalog() {
        if (syncing.value) return
        viewModelScope.launch {
            syncing.value = true
            val update = CatalogSync.refresh(getApplication())
            if (update != null) {
                prefs.lastSync = System.currentTimeMillis()
                prefs.lastSyncCount = update.entries.size
                lastSync.value = prefs.lastSync
                lastSyncCount.value = prefs.lastSyncCount
                if (update.changed) {
                    catalog.value = update.entries
                    syncMessage.value = "Catalogue updated · ${update.entries.size} entries"
                } else {
                    syncMessage.value = "Catalogue is already up to date"
                }
            } else {
                syncMessage.value = "Could not reach GitHub — staying on the bundled catalogue"
            }
            syncing.value = false
        }
    }

    fun clearSyncMessage() {
        syncMessage.value = null
    }

    fun surprise(): Entry? = results.value.randomOrNull() ?: all.value.randomOrNull()

    fun saved(): List<Entry> {
        val ids = favorites.value
        return all.value.filter { it.id in ids }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }
}
