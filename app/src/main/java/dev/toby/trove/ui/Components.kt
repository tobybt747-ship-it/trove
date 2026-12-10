package dev.toby.trove.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.toby.trove.data.SiteStatus
import dev.toby.trove.data.SiteStatusStore

@Composable
fun AccentGlow(modifier: Modifier = Modifier, accent: Color) {
    Canvas(modifier) {
        val center = Offset(size.width * 0.88f, size.height * 0.05f)
        val radius = size.minDimension * 0.85f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
}

@Composable
fun TagPill(text: String, accent: Color, dim: Boolean = false) {
    Surface(
        color = accent.copy(alpha = if (dim) 0.10f else 0.16f),
        shape = CircleShape,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = lerp(accent, MaterialTheme.colorScheme.onSurface, 0.22f),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
        )
    }
}

private val adTagNames = setOf("popup-free", "free with ads", "no ads", "ad toggle")

/** Ad tags are redundant now that every card carries an ads chip. */
fun displayTags(tags: List<String>): List<String> =
    tags.filterNot { it.lowercase() in adTagNames }

/** Green, amber or red chip spelling out a site's ad load. */
@Composable
fun AdsBadge(level: AdsLevel, modifier: Modifier = Modifier, tint: Color? = null) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val dotColor = when (level) {
        AdsLevel.NONE -> Color(0xFF34A853)
        AdsLevel.LIGHT -> Color(0xFFF9AB00)
        AdsLevel.HEAVY -> Color(0xFFEA4335)
    }
    val content = tint ?: when (level) {
        AdsLevel.NONE -> if (dark) Color(0xFF8FE3A3) else Color(0xFF1E7B34)
        AdsLevel.LIGHT -> if (dark) Color(0xFFF5C451) else Color(0xFF8A5A00)
        AdsLevel.HEAVY -> if (dark) Color(0xFFF2A6A0) else Color(0xFFB3261E)
    }
    Surface(
        color = content.copy(alpha = if (tint != null) 0.18f else 0.16f),
        shape = CircleShape,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            Spacer(Modifier.width(4.dp))
            Text(
                text = level.label,
                style = MaterialTheme.typography.labelSmall,
                color = content,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SiteStatusDot(status: SiteStatus, ring: Color, modifier: Modifier = Modifier) {
    val color = when (status) {
        SiteStatus.UP -> Color(0xFF34A853)
        SiteStatus.UNSURE -> Color(0xFFF9AB00)
        SiteStatus.DOWN -> Color(0xFFEA4335)
        else -> Color(0xFF9AA0A6)
    }
    Box(
        modifier = modifier
            .size(11.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.5.dp, ring, CircleShape),
    )
}

/** Kicks off (or reuses) a background reachability check for this entry. */
@Composable
fun SiteStatusBadge(entry: Entry, ring: Color, modifier: Modifier = Modifier) {
    LaunchedEffect(entry.url) { SiteStatusStore.ensure(entry.domain, entry.url) }
    SiteStatusDot(SiteStatusStore.status(entry.domain), ring, modifier)
}

/** Dot plus a one-word verdict, for the detail hero. */
@Composable
fun SiteStatusText(entry: Entry, tint: Color, modifier: Modifier = Modifier) {
    LaunchedEffect(entry.url) { SiteStatusStore.ensure(entry.domain, entry.url) }
    val status = SiteStatusStore.status(entry.domain)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        SiteStatusDot(status, tint.copy(alpha = 0.35f))
        Spacer(Modifier.width(5.dp))
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint.copy(alpha = 0.85f),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EntryCard(
    entry: Entry,
    favorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = catAccent(entry.cat, scheme)
    var menu by remember { mutableStateOf(false) }

    Box(modifier) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = tintFor(accent, scheme),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .combinedClickable(
                    onClick = onOpen,
                    onLongClick = { menu = true },
                ),
        ) {
            Row(
                modifier = Modifier.padding(start = 11.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    EntryIcon(entry = entry, accent = accent)
                    SiteStatusBadge(
                        entry = entry,
                        ring = tintFor(accent, scheme),
                        modifier = Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (entry.pick) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = "Editor's pick",
                                tint = accent,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(1.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.domain,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(4.dp))
                        AdsBadge(entry.ads)
                    }
                    if (entry.tags.isNotEmpty()) {
                        Spacer(Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            displayTags(entry.tags).take(3).forEach { TagPill(it, accent) }
                        }
                    }
                }
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = if (favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = if (favorite) "Remove from saved" else "Save",
                        tint = if (favorite) accent else scheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            DropdownMenuItem(
                text = { Text("Open") },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, null) },
                onClick = { menu = false; onOpen() },
            )
            DropdownMenuItem(
                text = { Text(if (favorite) "Remove from saved" else "Save") },
                leadingIcon = {
                    Icon(if (favorite) Icons.Rounded.Star else Icons.Rounded.StarBorder, null)
                },
                onClick = { menu = false; onToggleFavorite() },
            )
            DropdownMenuItem(
                text = { Text("Copy link") },
                leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                onClick = { menu = false; onCopy() },
            )
            DropdownMenuItem(
                text = { Text("Share") },
                leadingIcon = { Icon(Icons.Rounded.Share, null) },
                onClick = { menu = false; onShare() },
            )
        }
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    Surface(
        color = scheme.surfaceContainerHigh,
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            "Search sites, apps or tags",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    inner()
                },
            )
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Rounded.Close, "Clear", modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
fun CategoryChips(
    selected: Cat,
    onSelect: (Cat) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
    ) {
        items(Cat.entries, key = { it.key }) { cat ->
            val accent = catAccent(cat, scheme)
            val isOn = selected == cat
            val bg by animateColorAsState(
                if (isOn) accent else scheme.surfaceContainerHigh,
                label = "chip-bg",
            )
            val fg by animateColorAsState(
                if (isOn) onAccent(accent) else scheme.onSurfaceVariant,
                label = "chip-fg",
            )
            Surface(
                color = bg,
                shape = CircleShape,
                onClick = { onSelect(cat) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(cat.icon, null, tint = fg, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        cat.short,
                        style = MaterialTheme.typography.labelLarge,
                        color = fg,
                    )
                }
            }
        }
    }
}

@Composable
fun CollectionCard(
    title: String,
    subtitle: String,
    cat: Cat,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = catAccent(cat, scheme)
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.width(164.dp).height(92.dp),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent,
                            lerp(accent, scheme.primary, 0.55f),
                        ),
                    ),
                )
                .padding(13.dp),
        ) {
            Icon(
                icon,
                null,
                tint = onAccent(accent).copy(alpha = 0.9f),
                modifier = Modifier.size(22.dp).align(Alignment.TopEnd),
            )
            Column(Modifier.align(Alignment.BottomStart)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = onAccent(accent),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = onAccent(accent).copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = scheme.surfaceContainerHigh,
            shape = CircleShape,
        ) {
            Icon(
                icon,
                null,
                tint = scheme.primary,
                modifier = Modifier.padding(18.dp).size(28.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}
