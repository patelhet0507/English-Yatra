package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.isCurrentUserAdmin
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraStamp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

private data class HubRowData(
    val title: String,
    val subtitleGu: String,
    val route: String,
    val accent: Boolean = false,
    val badgeText: String? = null,
    val showDot: Boolean = false
)

@Composable
fun MoreHubScreen(
    profile: UserProfile,
    unlockedBadgesCount: Int,
    isAdmin: Boolean,
    latestVersion: String = "1.2.0",
    hasUnseenChangelog: Boolean = false,
    unreadNotificationsCount: Int = 0,
    onOpenRoute: (String) -> Unit
) {
    val practiceItems = listOf(
        HubRowData("Roleplay Studio", "સાચા જીવનની વાતચીતનો AI અભ્યાસ", "roleplay"),
        HubRowData("Bilingual Stories", "વાર્તાઓ, 0.75x ઓડિયો અને શબ્દાર્થ", "stories"),
        HubRowData("Mistakes Clinic", "સામાન્ય ગુજરાતી-અંગ્રેજી ભૂલો સુધારો", "clinic"),
        HubRowData("Speaking Practice", "માઈક્રોફોન વડે ઉચ્ચાર સુધારો", "speaking"),
        HubRowData("Assessments & Tests", "સ્તર કસોટી અને લેવલ પરીક્ષાઓ", "assessments")
    )
    val smartItems = listOf(
        HubRowData("Photo Translator", "ફોટો પરથી અંગ્રેજી સમજો", "photo_translator"),
        HubRowData("Email & Message Writer", "ઈમેલ અને વોટ્સએપ જવાબ સુધારો", "message_writer"),
        HubRowData("Offline Study Packs", "ઇન્ટરનેટ વગર અભ્યાસ માટે ડાઉનલોડ", "offline_packs")
    )
    val rewardItems = listOf(
        HubRowData("Reward Shop (${profile.gems} Gems)", "સ્ટ્રીક ફ્રીઝ, હાર્ટ્સ અને ફ્રેમ્સ", "shop"),
        HubRowData("Study Circles", "મિત્રો સાથે સાપ્તાહિક ચેલેન્જ", "circles"),
        HubRowData("Certificates & Streak Cards", "તમારી સિદ્ધિઓ શેર કરો", "certificates"),
        HubRowData("Leaderboard", "સાપ્તાહિક અને ગ્લોબલ રેન્કિંગ", "leaderboard"),
        HubRowData("Achievements ($unlockedBadgesCount)", "તમારા જીતેલા બેજ અને સિદ્ધિઓ", "achievements"),
        HubRowData("Progress Analytics", "તમારી પ્રગતિ અને XP ઇતિહાસ", "analytics")
    )
    val accountItems = buildList {
        add(
            HubRowData(
                title = "English Yatra Pro",
                subtitleGu = "પ્લાન્સ અને પ્રીમિયમ સુવિધાઓ",
                route = "pricing",
                accent = true,
                badgeText = "Pro"
            )
        )
        add(
            HubRowData(
                title = if (hasUnseenChangelog) "What's New · v$latestVersion (New)" else "What's New & Release History",
                subtitleGu = "નવા ફેરફારો અને અપડેટ્સની સંપૂર્ણ વિગતો",
                route = "changelog",
                accent = hasUnseenChangelog,
                showDot = hasUnseenChangelog
            )
        )
        add(
            HubRowData(
                title = if (unreadNotificationsCount > 0) {
                    "Coach Inbox ($unreadNotificationsCount new)"
                } else {
                    "Notification History & AI Coach"
                },
                subtitleGu = "AI કોચ નોટ્સ અને નોટિફિકેશન ઇતિહાસ",
                route = "notification_history",
                accent = unreadNotificationsCount > 0,
                badgeText = if (unreadNotificationsCount > 0) "New" else null
            )
        )
        add(
            HubRowData(
                title = "Settings & Streak Alerts",
                subtitleGu = "થીમ, ફોન્ટ સાઇઝ, રિમાઇન્ડર અને લૉગઆઉટ",
                route = "settings"
            )
        )
        if (isAdmin) {
            add(
                HubRowData(
                    title = "Admin Console",
                    subtitleGu = "પાઠ, શબ્દો, આંકડા અને રિપોર્ટ્સ",
                    route = "admin",
                    accent = true
                )
            )
        }
    }
    val smartStart = 1 + practiceItems.size
    val rewardStart = smartStart + smartItems.size
    val accountStart = rewardStart + rewardItems.size

    YatraAtmosphericBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 740.dp
<<<<<<< Updated upstream
            val practiceItems = listOf(
                HubRowData("Roleplay Studio", "સાચા જીવનની વાતચીતનો AI અભ્યાસ", Icons.Outlined.RecordVoiceOver, "roleplay"),
                HubRowData("Bilingual Stories", "વાર્તાઓ, 0.75x ઓડિયો અને શબ્દાર્થ", Icons.Outlined.AutoStories, "stories"),
                HubRowData("Mistakes Clinic", "સામાન્ય ગુજરાતી-અંગ્રેજી ભૂલો સુધારો", Icons.Outlined.Healing, "clinic"),
                HubRowData("Speaking Practice", "માઈક્રોફોન વડે ઉચ્ચાર સુધારો", Icons.Outlined.GraphicEq, "speaking"),
                HubRowData("Assessments & Tests", "સ્તર કસોટી અને લેવલ પરીક્ષાઓ", Icons.Outlined.Assignment, "assessments")
            )
            val smartItems = listOf(
                HubRowData("Photo Translator", "ફોટો પરથી અંગ્રેજી સમજો", Icons.Outlined.CameraAlt, "photo_translator"),
                HubRowData("Email & Message Writer", "ઈમેલ અને વોટ્સએપ જવાબ સુધારો", Icons.Outlined.Email, "message_writer"),
                HubRowData("Offline Study Packs", "ઇન્ટરનેટ વગર અભ્યાસ માટે ડાઉનલોડ", Icons.Outlined.CloudDownload, "offline_packs")
            )
            val rewardItems = listOf(
                HubRowData("Reward Shop (${profile.gems} Gems)", "સ્ટ્રીક ફ્રીઝ, હાર્ટ્સ અને ફ્રેમ્સ", Icons.Outlined.Diamond, "shop"),
                HubRowData("Study Circles", "મિત્રો સાથે સાપ્તાહિક ચેલેન્જ", Icons.Outlined.Groups, "circles"),
                HubRowData("Certificates & Streak Cards", "તમારી સિદ્ધિઓ શેર કરો", Icons.Outlined.CardMembership, "certificates"),
                HubRowData("Leaderboard", "સાપ્તાહિક અને ગ્લોબલ રેન્કિંગ", Icons.Outlined.Leaderboard, "leaderboard"),
                HubRowData("Achievements ($unlockedBadgesCount)", "તમારા જીતેલા બેજ અને સિદ્ધિઓ", Icons.Outlined.EmojiEvents, "achievements"),
                HubRowData("Progress Analytics", "તમારી પ્રગતિ અને XP ઇતિહાસ", Icons.Outlined.Analytics, "analytics")
            )
            val accountRows = buildList {
                add(HubRowData("English Yatra Pro", "પ્લાન્સ અને પ્રીમિયમ સુવિધાઓ", Icons.Outlined.WorkspacePremium, "pricing", accent = true))
                add(
                    HubRowData(
                        title = if (hasUnseenChangelog) "What's New · v$latestVersion (New)" else "What's New & Release History",
                        subtitleGu = "નવા ફેરફારો અને અપડેટ્સની સંપૂર્ણ વિગતો",
                        icon = Icons.Outlined.NewReleases,
                        route = "changelog",
                        accent = hasUnseenChangelog
                    )
                )
                add(HubRowData("Settings & Streak Alerts", "થીમ, ફોન્ટ સાઈઝ, રિમાઇન્ડર અને લૉગઆઉટ", Icons.Outlined.Settings, "settings"))
                if (isAdmin && isCurrentUserAdmin()) {
                    add(
                        HubRowData(
                            title = if (unreadNotificationsCount > 0) "Notification History & AI Coach ($unreadNotificationsCount new)" else "Notification History & AI Coach",
                            subtitleGu = "AI કોચ નોટ્સ, નોટિફિકેશન ઇતિહાસ અને બ્રૉડકાસ્ટ",
                            icon = Icons.Outlined.NotificationsNone,
                            route = "notification_history",
                            accent = unreadNotificationsCount > 0
                        )
                    )
                    add(HubRowData("Admin Console", "પાઠ, શબ્દો, આંકડા અને રિપોર્ટ્સ", Icons.Outlined.AdminPanelSettings, "admin", accent = true))
                }
            }
=======
>>>>>>> Stashed changes
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = if (isWide) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = YatraSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(YatraSpacing.section)
            ) {
                // ── Folio line, profile masthead & field passport ────────────────
                item {
                    StaggeredEntrance(index = 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(YatraSpacing.md)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                YatraEyebrow("Index")
                                Text(
                                    text = "ENGLISH YATRA  ·  v$latestVersion",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.1.sp,
                                    color = YatraColors.onSurfaceMuted,
                                    maxLines = 1
                                )
                            }

                            val profileInteraction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp)
                                    .clip(RoundedCornerShape(YatraRadius.card))
                                    .clickable(
                                        interactionSource = profileInteraction,
                                        indication = LocalIndication.current,
                                        onClick = { onOpenRoute("settings") }
                                    )
                                    .testTag("hub_profile_masthead")
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                UserAvatar(
                                    photoUrl = profile.photoUrl,
                                    emoji = profile.avatarEmoji,
                                    frameId = profile.equippedFrame,
                                    size = 64.dp,
                                    contentDescription = "Your Google profile photo"
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = profile.displayName.ifBlank { "Traveller" },
                                        fontFamily = EditorialSerif,
                                        fontSize = 30.sp,
                                        lineHeight = 34.sp,
                                        fontWeight = FontWeight.Normal,
                                        letterSpacing = (-0.3).sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Level ${profile.currentLevel}  ·  ${profile.lessonsCompleted} lessons  ·  ${profile.wordsLearned} words",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    GujaratiText(
                                        text = "તમારી શીખવાની યાત્રાનું અનુક્રમણિકા",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open settings",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            FieldPassportCard(
                                profile = profile,
                                unlockedBadgesCount = unlockedBadgesCount,
                                hasUnseenChangelog = hasUnseenChangelog,
                                unreadNotificationsCount = unreadNotificationsCount
                            )
                        }
                    }
                }

                // ── Table of contents, grouped as numbered chapters ──────────────
                if (isWide) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(28.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(YatraSpacing.section)
                            ) {
                                EditorialHubSection(
                                    chapter = "01",
                                    title = "Practice & Fluency",
                                    startIndex = 1,
                                    items = practiceItems,
                                    onOpenRoute = onOpenRoute
                                )
                                EditorialHubSection(
                                    chapter = "02",
                                    title = "Tools & Offline",
                                    startIndex = smartStart,
                                    items = smartItems,
                                    onOpenRoute = onOpenRoute
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(YatraSpacing.section)
                            ) {
                                EditorialHubSection(
                                    chapter = "03",
                                    title = "Community & Progress",
                                    startIndex = rewardStart,
                                    items = rewardItems,
                                    onOpenRoute = onOpenRoute
                                )
                                EditorialHubSection(
                                    chapter = "04",
                                    title = "Account",
                                    startIndex = accountStart,
                                    items = accountItems,
                                    onOpenRoute = onOpenRoute
                                )
                            }
                        }
                    }
                } else {
                    item {
                        EditorialHubSection(
                            chapter = "01",
                            title = "Practice & Fluency",
                            startIndex = 1,
                            items = practiceItems,
                            onOpenRoute = onOpenRoute
                        )
                    }
                    item {
                        EditorialHubSection(
                            chapter = "02",
                            title = "Tools & Offline",
                            startIndex = smartStart,
                            items = smartItems,
                            onOpenRoute = onOpenRoute
                        )
                    }
                    item {
                        EditorialHubSection(
                            chapter = "03",
                            title = "Community & Progress",
                            startIndex = rewardStart,
                            items = rewardItems,
                            onOpenRoute = onOpenRoute
                        )
                    }
                    item {
                        EditorialHubSection(
                            chapter = "04",
                            title = "Account",
                            startIndex = accountStart,
                            items = accountItems,
                            onOpenRoute = onOpenRoute
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = YatraSpacing.xs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ENGLISH YATRA  ·  FIELD INDEX",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.1.sp,
                            color = YatraColors.onSurfaceMuted,
                            textAlign = TextAlign.Center
                        )
                        GujaratiText(
                            text = "નવું શીખવા માટે કોઈપણ પ્રકરણ પસંદ કરો.",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldPassportCard(
    profile: UserProfile,
    unlockedBadgesCount: Int,
    hasUnseenChangelog: Boolean,
    unreadNotificationsCount: Int
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = YatraColors.elevatedSurface,
        contentColor = scheme.onSurface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.borderStrong),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                YatraEyebrow("Field passport")
                when {
                    unreadNotificationsCount > 0 -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(scheme.secondary)
                        )
                        Text(
                            text = "$unreadNotificationsCount unread",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.6.sp,
                            color = scheme.secondary,
                            maxLines = 1
                        )
                    }
                    hasUnseenChangelog -> Text(
                        text = "New release notes",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.6.sp,
                        color = scheme.secondary,
                        maxLines = 1
                    )
                    else -> Text(
                        text = "All caught up",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.6.sp,
                        color = YatraColors.onSurfaceMuted,
                        maxLines = 1
                    )
                }
            }
            HorizontalDivider(color = YatraColors.hairlineBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PassportStat(
                    value = "${profile.xp}",
                    label = "Total XP",
                    valueColor = scheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                PassportStatDivider()
                PassportStat(
                    value = "${profile.streakDays}d",
                    label = "Streak",
                    valueColor = scheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                PassportStatDivider()
                PassportStat(
                    value = "$unlockedBadgesCount",
                    label = "Badges",
                    valueColor = scheme.primary,
                    modifier = Modifier.weight(1f)
                )
                PassportStatDivider()
                PassportStat(
                    value = "${profile.gems}",
                    label = "Gems",
                    valueColor = YatraColors.gold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PassportStat(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = EditorialSerif,
            fontSize = 21.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.5.sp,
            letterSpacing = 0.9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun PassportStatDivider() {
    VerticalDivider(
        modifier = Modifier.height(30.dp),
        thickness = YatraStroke.hairline,
        color = YatraColors.hairlineBorder
    )
}

@Composable
private fun EditorialHubSection(
    chapter: String,
    title: String,
    startIndex: Int,
    items: List<HubRowData>,
    onOpenRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                YatraEyebrow("Chapter $chapter")
                Text(
                    text = title,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    letterSpacing = (-0.2).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (items.isNotEmpty()) {
                val firstIndex = startIndex.toString().padStart(2, '0')
                val lastIndex = (startIndex + items.lastIndex).toString().padStart(2, '0')
                Text(
                    text = "$firstIndex — $lastIndex",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = YatraColors.onSurfaceMuted,
                    modifier = Modifier.padding(bottom = 5.dp),
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(
            thickness = YatraStroke.hairline,
            color = YatraColors.borderStrong
        )
        items.forEachIndexed { idx, item ->
            IndexEntryRow(
                index = startIndex + idx,
                item = item,
                onOpenRoute = onOpenRoute
            )
        }
    }
}

@Composable
private fun IndexEntryRow(
    index: Int,
    item: HubRowData,
    onOpenRoute: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val rowInteraction = remember(item.route) { MutableInteractionSource() }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .clickable(
                    interactionSource = rowInteraction,
                    indication = LocalIndication.current,
                    onClick = { onOpenRoute(item.route) }
                )
                .testTag("hub_row_${item.route}")
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontSize = 19.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Normal,
                color = if (item.accent) scheme.secondary else YatraColors.onSurfaceMuted,
                modifier = Modifier.width(26.dp),
                maxLines = 1
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                GujaratiText(
                    text = item.subtitleGu,
                    fontSize = 12.sp,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            if (item.showDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(scheme.secondary)
                        .semantics { contentDescription = "Unseen release notes" }
                )
            }
            val badge = item.badgeText
            if (!badge.isNullOrBlank()) {
                val badgeContainer = when (item.route) {
                    "notification_history" -> scheme.primaryContainer
                    "pricing" -> YatraColors.goldContainer
                    else -> scheme.secondaryContainer
                }
                val badgeContent = when (item.route) {
                    "notification_history" -> scheme.onPrimaryContainer
                    "pricing" -> YatraColors.onGoldContainer
                    else -> scheme.onSecondaryContainer
                }
                YatraStamp(
                    text = badge,
                    containerColor = badgeContainer,
                    contentColor = badgeContent
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = YatraColors.onSurfaceMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(
            thickness = YatraStroke.hairline,
            color = YatraColors.hairlineBorder
        )
    }
}
