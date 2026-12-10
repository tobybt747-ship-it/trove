package dev.toby.trove.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    entry: Entry,
    favorite: Boolean,
    all: List<Entry>,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onOpenEntry: (Entry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = catAccent(entry.cat, scheme)
    val related = all.asSequence()
        .filter { it.cat == entry.cat && it.id != entry.id }
        .sortedByDescending { it.pick }
        .take(12)
        .toList()

    Surface(modifier.fillMaxSize(), color = scheme.background) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            modifier = Modifier.navigationBarsPadding(),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = if (favorite) "Remove from saved" else "Save",
                            tint = if (favorite) accent else scheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share")
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    accent,
                                    androidx.compose.ui.graphics.lerp(accent, scheme.primary, 0.62f),
                                ),
                            ),
                        )
                        .padding(18.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EntryIcon(
                                entry = entry,
                                accent = accent,
                                size = 58.dp,
                                corner = 18.dp,
                                letterStyle = MaterialTheme.typography.headlineSmall,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    entry.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = onAccent(accent),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    entry.domain,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = onAccent(accent).copy(alpha = 0.8f),
                                )
                                Spacer(Modifier.height(3.dp))
                                SiteStatusText(entry = entry, tint = onAccent(accent))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ChipOnAccent(
                                label = entry.platform.label,
                                accent = accent,
                            )
                            ChipOnAccent(label = entry.cat.short, accent = accent)
                            if (entry.pick) ChipOnAccent(label = "Pick", accent = accent)
                            AdsBadge(entry.ads, tint = onAccent(accent))
                        }
                        if (entry.tags.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                displayTags(entry.tags).forEach { tag ->
                                    Surface(
                                        color = onAccent(accent).copy(alpha = 0.14f),
                                        shape = CircleShape,
                                    ) {
                                        Text(
                                            tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = onAccent(accent),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onOpen,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open site")
                    }
                    FilledTonalButton(
                        onClick = onCopy,
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Text("Why it's here", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(7.dp))
                    Surface(
                        color = tintFor(accent, scheme),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                entry.note.ifBlank { "A curated entry from the Trove index." },
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            if (entry.pick) {
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Verified,
                                        null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Editor's pick — a first stop when others fail",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (related.isNotEmpty()) {
                item {
                    Column {
                        SectionTitle(
                            title = "More in ${entry.cat.label}",
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(related, key = { it.id }) { other ->
                                MiniEntryCard(
                                    entry = other,
                                    onClick = { onOpenEntry(other) },
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                    Text(
                        "Links can move or expire. Trove bundles the catalogue on-device and only checks sites for the status dots. Use an ad blocker, and a VPN where your local law asks for one.",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Catalogue checked 10 Dec 2026 · ${all.size} entries",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.outline,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipOnAccent(label: String, accent: Color) {
    Surface(color = onAccent(accent).copy(alpha = 0.18f), shape = CircleShape) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = onAccent(accent),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun MiniEntryCard(entry: Entry, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val accent = catAccent(entry.cat, scheme)
    Surface(
        onClick = onClick,
        color = tintFor(accent, scheme),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(152.dp),
    ) {
        Column(Modifier.padding(11.dp)) {
            EntryIcon(
                entry = entry,
                accent = accent,
                size = 30.dp,
                corner = 9.dp,
                letterStyle = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                entry.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                entry.domain,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
