package dev.toby.trove.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.toby.trove.TroveViewModel

@Composable
fun AboutScreen(vm: TroveViewModel, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val themeMode by vm.themeMode.collectAsState()
    val dynamic by vm.dynamicColor.collectAsState()
    val picksFirst by vm.picksFirst.collectAsState()
    val context = LocalContext.current
    val accent = catAccent(Cat.ANIME, scheme)
    val picks = vm.all.count { it.pick }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 14.dp,
            bottom = 108.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("About", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(3.dp))
                Text(
                    "A local shortlist of places to watch — no accounts, no tracking.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile("${vm.all.size}", "entries", Modifier.weight(1f), accent)
                StatTile("$picks", "picks", Modifier.weight(1f), catAccent(Cat.MOVIES, scheme))
                StatTile("${Cat.entries.size - 1}", "sections", Modifier.weight(1f), catAccent(Cat.LIVE, scheme))
            }
        }

        item {
            Surface(
                color = scheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        val labels = listOf("System", "Light", "Dark")
                        labels.forEachIndexed { index, label ->
                            SegmentedButton(
                                selected = themeMode == index,
                                onClick = { vm.setTheme(index) },
                                shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                            ) { Text(label, style = MaterialTheme.typography.labelMedium) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SettingSwitch(
                        title = "Dynamic colour",
                        subtitle = "Take the palette straight from your wallpaper (Material You, Android 12+).",
                        checked = dynamic,
                        onCheckedChange = { vm.setDynamic(it) },
                    )
                    SettingSwitch(
                        title = "Editor's picks first",
                        subtitle = "Keep the strongest entries at the top of every list.",
                        checked = picksFirst,
                        onCheckedChange = { vm.togglePicksFirst() },
                    )
                }
            }
        }

        item {
            Surface(
                color = scheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("How to use it", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Step("1", "Find a place", "Search or pick a section. Verified ticks mark editor's picks.")
                    Step("2", "Open in one tap", "Cards open in a Custom Tab. Long-press a card for copy, share and save.")
                    Step("3", "Save what works", "Star the sites that survive; they live in Saved, on this device only.")
                }
            }
        }

        item {
            Surface(
                color = scheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Built from", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    SourceRow("FMHY", "https://fmhy.net/videopiracyguide", accent)
                    SourceRow("EverythingMoe", "https://everythingmoe.com/", accent)
                    SourceRow("Wotaku", "https://wotaku.wiki/websites?t=download", accent)
                    SourceRow("The Index", "https://theindex.moe/collection/ddl", accent)
                    SourceRow("JustIndex", "https://justindex.cc/", accent)
                    SourceRow("TV Channel Lists", "https://www.tvchannellists.com/", accent)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Curated 10 Dec 2026. Domains rotate constantly — a dead link here is a mirror elsewhere.",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Surface(
                color = catAccent(Cat.LEGAL, scheme).copy(alpha = 0.12f),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "Trove hosts nothing",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Every entry is a third-party link, included for discovery. Nothing is downloaded, proxied or rehosted. Use an ad blocker, avoid signing in with real accounts, and follow the law where you live.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        item {
            Column(Modifier.padding(top = 4.dp)) {
                Text(
                    "Trove 1.0.0 · dev.toby.trove",
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                )
                Text(
                    "Local only. No network calls, no analytics, no accounts.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.outline,
                )
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier, accent: androidx.compose.ui.graphics.Color) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier,
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun Step(number: String, title: String, body: String) {
    Row(Modifier.padding(vertical = 5.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            shape = RoundedCornerShape(10.dp),
        ) {
            Text(
                number,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SourceRow(name: String, url: String, accent: androidx.compose.ui.graphics.Color) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { openEntry(context, url) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(15.dp),
        )
    }
}
