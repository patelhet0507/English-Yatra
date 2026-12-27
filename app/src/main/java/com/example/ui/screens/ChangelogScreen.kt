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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ChangelogCategory
import com.example.core.ChangelogEntry
import com.example.core.ChangelogItem
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTopBar
import com.example.ui.components.changelogCategoryStyle
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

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
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize()
                ) {
                    // ── Masthead: Field Notes / Editions ────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = YatraLayout.screenHorizontal)
                            .padding(top = 16.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        YatraEyebrow("Field notes · Editions")
                        Text(
                            text = "Every meaningful step forward",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            letterSpacing = (-0.3).sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.semantics { heading() }
                        )
                        GujaratiText(
                            text = "દરેક સંસ્કરણમાં ઉમેરાયેલા ફેરફારોની સંપૂર્ણ નોંધ.",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(
                            modifier = Modifier.padding(top = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                YatraStamp(
                                    text = "Installed version",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "v$installedVersionName",
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 20.sp,
                                    lineHeight = 23.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${releases.size} published ${if (releases.size == 1) "release" else "releases"} in the ledger",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Category filter strip
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null },
                                label = { Text("All") },
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(YatraRadius.chip),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                modifier = Modifier.minimumInteractiveComponentSize(),
                                shape = RoundedCornerShape(YatraRadius.chip),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = style.containerColor,
                                    selectedLabelColor = style.contentColor,
                                    selectedLeadingIconColor = style.contentColor
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    YatraRouteRule(modifier = Modifier.padding(horizontal = YatraLayout.screenHorizontal))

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
                            contentPadding = PaddingValues(
                                start = YatraLayout.screenHorizontal,
                                end = YatraLayout.screenHorizontal,
                                top = 12.dp,
                                bottom = 24.dp
                            )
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
                                ReleaseEditionEntry(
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
private fun ReleaseEditionEntry(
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
        // Edition gutter: serif version stamp + waypoint rail
        Column(
            modifier = Modifier
                .width(64.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "v${release.version}",
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 19.sp,
                lineHeight = 22.sp,
                color = if (isLatest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 12.dp)
            )
            Spacer(Modifier.height(9.dp))
            Box(
                modifier = Modifier
                    .padding(start = 3.dp)
                    .size(7.dp)
                    .rotate(45f)
                    .background(
                        color = if (isLatest) MaterialTheme.colorScheme.secondary else YatraColors.borderStrong,
                        shape = RoundedCornerShape(1.dp)
                    )
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp, top = 5.dp, bottom = 6.dp)
                        .width(1.dp)
                        .weight(1f)
                        .background(YatraColors.hairlineBorder)
                )
            }
        }
        Spacer(Modifier.width(10.dp))

        if (isLatest) {
            // Latest edition: tonal wash card with accent rail
            Surface(
                shape = RoundedCornerShape(YatraRadius.card),
                color = YatraColors.sageWash,
                border = BorderStroke(
                    YatraStroke.hairline,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                ),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = if (isLast) 8.dp else 18.dp)
            ) {
                ReleaseEditionContent(
                    release = release,
                    isLatest = true,
                    isInstalled = isInstalled,
                    isExpanded = isExpanded,
                    reducedMotion = reducedMotion,
                    onToggleExpand = onToggleExpand
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = if (isLast) 8.dp else 18.dp)
            ) {
                ReleaseEditionContent(
                    release = release,
                    isLatest = false,
                    isInstalled = isInstalled,
                    isExpanded = isExpanded,
                    reducedMotion = reducedMotion,
                    onToggleExpand = onToggleExpand
                )
                if (!isLast) {
                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider(color = YatraColors.hairlineBorder)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReleaseEditionContent(
    release: ChangelogEntry,
    isLatest: Boolean,
    isInstalled: Boolean,
    isExpanded: Boolean,
    reducedMotion: Boolean,
    onToggleExpand: () -> Unit
) {
    val hPad = if (isLatest) 16.dp else 0.dp
    Column(modifier = Modifier.fillMaxWidth()) {
        // Expandable header (>= 48dp touch target)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .padding(start = hPad, end = hPad, top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isLatest) {
                        YatraStamp(
                            text = "Latest edition",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    if (isInstalled) {
                        YatraStamp(
                            text = "Installed",
                            containerColor = YatraColors.tealWash,
                            contentColor = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    if (release.releaseDate.isNotBlank()) {
                        Box(
                            modifier = Modifier.heightIn(min = 22.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = release.releaseDate.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 0.9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Text(
                    text = release.title,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 23.sp,
                    lineHeight = 27.sp,
                    letterSpacing = (-0.2).sp,
                    color = MaterialTheme.colorScheme.onSurface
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
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f)
                    )
                }
            }

            Box(
                modifier = Modifier.size(40.dp),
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
                    .padding(
                        start = hPad,
                        end = hPad,
                        bottom = if (isLatest) 16.dp else 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorizontalDivider(color = YatraColors.hairlineBorder)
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

@Composable
private fun ReleaseCategoryGroup(
    category: ChangelogCategory,
    items: List<ChangelogItem>
) {
    val style = changelogCategoryStyle(category)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        YatraStroke.hairline,
                        YatraColors.hairlineBorder,
                        RoundedCornerShape(YatraRadius.xs)
                    ),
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
                }.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.0.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Numbered editorial notes
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = (index + 1).toString().padStart(2, '0'),
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.width(22.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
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
}
