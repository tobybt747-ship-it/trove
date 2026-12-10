package dev.toby.trove.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.toby.trove.TroveViewModel

private data class Collection(
    val title: String,
    val subtitle: String,
    val cat: Cat,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String? = null,
    val platform: Platform = Platform.ANY,
)

private val collections = listOf(
    Collection("4K picks", "Sharpest streams", Cat.ALL, Icons.Rounded.Movie, tag = "4K"),
    Collection("Popup-free", "No redirect roulette", Cat.ALL, Icons.Rounded.Block, tag = "Popup-free"),
    Collection("Anime DDL", "Batch downloads", Cat.DOWNLOADS, Icons.Rounded.CloudDownload),
    Collection("Live sports", "Match day", Cat.LIVE, Icons.Rounded.SportsSoccer, tag = "Sports"),
    Collection("Android apps", "Install and go", Cat.APPS, Icons.Rounded.Android, platform = Platform.ANDROID),
    Collection("Free & legal", "No eyepatch", Cat.LEGAL, Icons.Rounded.Verified),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    vm: TroveViewModel,
    onOpenEntry: (Entry) -> Unit,
    onCopy: (Entry) -> Unit,
    onShare: (Entry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val query by vm.query.collectAsStateWithLifecycle()
    val category by vm.category.collectAsStateWithLifecycle()
    val platform by vm.platform.collectAsStateWithLifecycle()
    val tag by vm.tagFilter.collectAsStateWithLifecycle()
    val picksFirst by vm.picksFirst.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val results by vm.results.collectAsStateWithLifecycle()
    val all by vm.all.collectAsStateWithLifecycle()

    val scheme = MaterialTheme.colorScheme
    val accent = catAccent(if (category == Cat.ALL) Cat.ALL else category, scheme)

    Box(modifier.fillMaxSize()) {
        AccentGlow(
            modifier = Modifier.fillMaxWidth().height(280.dp),
            accent = accent,
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp)) {
                    Text(
                        "Trove",
                        style = MaterialTheme.typography.displaySmall,
                        color = scheme.onBackground,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "${all.size} hand-checked places to stream films, TV, anime and live sport.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SearchField(
                    value = query,
                    onValueChange = { vm.query.value = it },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }

            item {
                CategoryChips(
                    selected = category,
                    onSelect = {
                        vm.category.value = it
                        vm.platform.value = Platform.ANY
                        vm.tagFilter.value = null
                    },
                )
            }

            if (query.isBlank()) {
                item {
                    Column(Modifier.padding(top = 14.dp)) {
                        SectionTitle(
                            title = "Collections",
                            subtitle = "Jump straight into a shortlist",
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(collections) { c ->
                                CollectionCard(
                                    title = c.title,
                                    subtitle = c.subtitle,
                                    cat = c.cat,
                                    icon = c.icon,
                                    onClick = {
                                        vm.query.value = ""
                                        vm.category.value = c.cat
                                        vm.platform.value = c.platform
                                        vm.tagFilter.value = c.tag
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 12.dp, top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            when {
                                query.isNotBlank() -> "Results"
                                category == Cat.ALL -> "All places"
                                else -> category.label
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            buildString {
                                append("${results.size} ${if (results.size == 1) "entry" else "entries"}")
                                tag?.let { append(" · $it") }
                                if (platform != Platform.ANY) append(" · ${platform.label}")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    if (tag != null || platform != Platform.ANY) {
                        Surface(
                            onClick = {
                                vm.tagFilter.value = null
                                vm.platform.value = Platform.ANY
                            },
                            shape = CircleShape,
                            color = scheme.surfaceContainerHigh,
                        ) {
                            Row(
                                Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "Clear",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                                Icon(
                                    Icons.Rounded.Close,
                                    null,
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    TextButton(onClick = { vm.togglePicksFirst() }) {
                        Icon(
                            Icons.Rounded.SwapVert,
                            contentDescription = "Sort",
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (picksFirst) "Picks" else "A–Z",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            if (results.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "Nothing here",
                        body = "Try a different word, or clear the filters. Domains rotate, so a missing entry is not always gone.",
                    )
                }
            } else {
                items(results, key = { it.id }) { entry ->
                    EntryCard(
                        entry = entry,
                        favorite = entry.id in favorites,
                        onOpen = { onOpenEntry(entry) },
                        onToggleFavorite = { vm.toggleFavorite(entry.id) },
                        onCopy = { onCopy(entry) },
                        onShare = { onShare(entry) },
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .animateItem(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedScreen(
    vm: TroveViewModel,
    onOpenEntry: (Entry) -> Unit,
    onCopy: (Entry) -> Unit,
    onShare: (Entry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val all by vm.all.collectAsStateWithLifecycle()
    val saved = all.filter { it.id in favorites }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    val scheme = MaterialTheme.colorScheme

    Box(modifier.fillMaxSize()) {
        AccentGlow(
            modifier = Modifier.fillMaxWidth().height(200.dp),
            accent = catAccent(Cat.ALL, scheme),
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Column {
                    Text("Saved", style = MaterialTheme.typography.displaySmall)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (saved.isEmpty()) "Your shortlist lives here."
                        else "${saved.size} saved ${if (saved.size == 1) "place" else "places"}, stored on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            item { Spacer(Modifier.height(6.dp)) }
            if (saved.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.StarBorder,
                        title = "No favourites yet",
                        body = "Tap the star on any card to pin it here. Everything stays local — no account, no sync.",
                    )
                }
            } else {
                items(saved, key = { it.id }) { entry ->
                    EntryCard(
                        entry = entry,
                        favorite = true,
                        onOpen = { onOpenEntry(entry) },
                        onToggleFavorite = { vm.toggleFavorite(entry.id) },
                        onCopy = { onCopy(entry) },
                        onShare = { onShare(entry) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}
