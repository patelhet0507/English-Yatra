package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ChangelogCategory
import com.example.core.ChangelogEntry
import com.example.core.ChangelogItem
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPillBadge
import com.example.ui.components.YatraTopBar
import com.example.ui.components.changelogCategoryStyle
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraRadius

@Composable
fun ChangelogScreen(
    releases: List<ChangelogEntry>,
    installedVersionName: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var selectedCategory by remember { mutableStateOf<ChangelogCategory?>(null) }
    val expandedMap = remember(releases) {
        mutableStateMapOf<String, Boolean>().apply {
            releases.firstOrNull()?.let { put(it.version, true) }
        }
    }

    val filteredReleases = remember(releases, selectedCategory) {
        if (selectedCategory == null) {
            releases
        } else {
            releases.mapNotNull { release ->
                val matched = release.items.filter { it.category == selectedCategory }
                if (matched.isEmpty()) null else release.copy(items = matched)
            }
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Release History",
                subtitleGu = "નવા ફેરફારો અને અપડેટ્સની વિગતો",
                onBack = onBack,
                backTestTag = "changelog_back_button",
                leadingIcon = Icons.Outlined.NewReleases
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                ) {
                    // Editorial intro & category filter strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Every meaningful step forward",
                            fontFamily = EditorialSerif,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = "Installed version: v$installedVersionName · ${releases.size} published ${if (releases.size == 1) "release" else "releases"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("All") },
                                shape = RoundedCornerShape(YatraRadius.chip),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                        items(ChangelogCategory.entries) { category ->
                            val active = selectedCategory == category
                            val style = changelogCategoryStyle(category)
                            FilterChip(
                                selected = active,
                                onClick = { selectedCategory = if (active) null else category },
                                label = { Text(category.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = style.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = RoundedCornerShape(YatraRadius.chip),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = style.containerColor,
                                    selectedLabelColor = style.contentColor,
                                    selectedLeadingIconColor = style.contentColor
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

                    if (filteredReleases.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            YatraEmptyState(
                                icon = Icons.Outlined.NewReleases,
                                title = "No entries in this category",
                                subtitleGu = "અન્ય ફિલ્ટર પસંદ કરીને બધા અપડેટ્સ જુઓ.",
                                actionLabel = if (selectedCategory != null) "Show All Releases" else null,
                                onAction = { selectedCategory = null }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
                        ) {
                            itemsIndexed(
                                items = filteredReleases,
                                key = { _, release -> release.version }
                            ) { index, release ->
                                val isLatest = index == 0 && selectedCategory == null
                                val isLast = index == filteredReleases.lastIndex
                                val isExpanded = if (selectedCategory != null) {
                                    true
                                } else {
                                    expandedMap[release.version] ?: (index == 0)
                                }
                                ReleaseTimelineItem(
                                    release = release,
                                    isLatest = isLatest,
                                    isInstalled = release.version == installedVersionName,
                                    isLast = isLast,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        expandedMap[release.version] = !isExpanded
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseTimelineItem(
    release: ChangelogEntry,
    isLatest: Boolean,
    isInstalled: Boolean,
    isLast: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val reducedMotion = rememberPrefersReducedMotion()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .testTag("changelog_release_${release.version}")
    ) {
        // Editorial timeline rail
        Column(
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(if (isLatest) 14.dp else 10.dp)
                    .background(
                        color = if (isLatest) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .padding(vertical = 6.dp)
                        .background(MaterialTheme.colorScheme.outline)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        // Release editorial card
        Surface(
            shape = RoundedCornerShape(YatraRadius.card),
            color = if (isLatest) YatraColors.sageWash else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (isLatest) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 8.dp else 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Expandable header (accessible >= 48dp touch target)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleExpand)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            YatraPillBadge(
                                text = "v${release.version}",
                                containerColor = if (isLatest) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isLatest) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isLatest) {
                                YatraPillBadge(
                                    text = "Latest",
                                    containerColor = YatraColors.clayWash,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            } else if (isInstalled) {
                                YatraPillBadge(
                                    text = "Installed",
                                    containerColor = YatraColors.tealWash,
                                    contentColor = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            if (release.releaseDate.isNotBlank()) {
                                Text(
                                    text = release.releaseDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = release.title,
                            fontFamily = EditorialSerif,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 27.sp
                        )

                        if (release.titleGu.isNotBlank()) {
                            GujaratiText(
                                text = release.titleGu,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (release.summary.isNotBlank()) {
                            Text(
                                text = release.summary,
                                fontFamily = ReadingSerif,
                                style = MaterialTheme.typography.bodySmall,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse release notes" else "Expand release notes",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = if (reducedMotion) fadeIn(tween(0))
                    else fadeIn(tween(YatraMotion.DurationStandard)) + expandVertically(tween(YatraMotion.DurationStandard)),
                    exit = if (reducedMotion) fadeOut(tween(0))
                    else fadeOut(tween(YatraMotion.DurationFast)) + shrinkVertically(tween(YatraMotion.DurationFast))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                        val grouped = remember(release.items) {
                            release.items.groupBy { it.category }
                        }
                        ChangelogCategory.entries.forEach { cat ->
                            val catItems = grouped[cat].orEmpty()
                            if (catItems.isNotEmpty()) {
                                ReleaseCategoryGroup(category = cat, items = catItems)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseCategoryGroup(
    category: ChangelogCategory,
    items: List<ChangelogItem>
) {
    val style = changelogCategoryStyle(category)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(style.containerColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = style.label,
                    tint = style.contentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = when (category) {
                    ChangelogCategory.NEW_FEATURE -> "New Features"
                    ChangelogCategory.IMPROVEMENT -> "Improvements"
                    ChangelogCategory.UI_UX -> "Design & Experience"
                    ChangelogCategory.BUG_FIX -> "Bug Fixes"
                    ChangelogCategory.SECURITY_PERFORMANCE -> "Security & Performance"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = style.contentColor
            )
        }

        Column(
            modifier = Modifier.padding(start = 34.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.details.isNotBlank()) {
                        Text(
                            text = item.details,
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
