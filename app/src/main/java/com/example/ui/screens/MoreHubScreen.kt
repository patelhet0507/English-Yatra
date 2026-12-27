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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.isCurrentUserAdmin
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraLayout

private data class HubRowData(
    val title: String,
    val subtitleGu: String,
    val icon: ImageVector,
    val route: String,
    val accent: Boolean = false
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
    YatraAtmosphericBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 740.dp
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWide) 960.dp else YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp)
            ) {
                // Quiet editorial profile masthead (no floating gradient hero box)
                item {
                    StaggeredEntrance(index = 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenRoute("settings") }
                        ) {
                            Text(
                                text = "INDEX",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.2.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                UserAvatar(
                                    photoUrl = profile.photoUrl,
                                    emoji = profile.avatarEmoji,
                                    frameId = profile.equippedFrame,
                                    size = 56.dp,
                                    contentDescription = "Your Google profile photo"
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.displayName,
                                        fontFamily = EditorialSerif,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Medium,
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
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Open settings",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProfileStatColumn("${profile.xp}", "TOTAL XP")
                                    Box(Modifier.width(1.dp).height(26.dp).background(MaterialTheme.colorScheme.outline))
                                    ProfileStatColumn("${profile.streakDays}d", "STREAK")
                                    Box(Modifier.width(1.dp).height(26.dp).background(MaterialTheme.colorScheme.outline))
                                    ProfileStatColumn("${profile.gems}", "GEMS")
                                }
                            }
                        }
                    }
                }

                if (isWide) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                                EditorialHubSection("Practice & Fluency", practiceItems, onOpenRoute)
                                EditorialHubSection("Tools & Offline", smartItems, onOpenRoute)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                                EditorialHubSection("Community & Progress", rewardItems, onOpenRoute)
                                EditorialHubSection("Account", accountRows, onOpenRoute)
                            }
                        }
                    }
                } else {
                    item { EditorialHubSection("Practice & Fluency", practiceItems, onOpenRoute) }
                    item { EditorialHubSection("Tools & Offline", smartItems, onOpenRoute) }
                    item { EditorialHubSection("Community & Progress", rewardItems, onOpenRoute) }
                    item { EditorialHubSection("Account", accountRows, onOpenRoute) }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ProfileStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = TabularMetricStyle,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.5.sp,
            letterSpacing = 0.8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditorialHubSection(
    title: String,
    items: List<HubRowData>,
    onOpenRoute: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.1.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        items.forEachIndexed { idx, item ->
            val rowInteraction = remember(item.route) { MutableInteractionSource() }
            val tint = if (item.accent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = rowInteraction,
                        indication = LocalIndication.current,
                        onClick = { onOpenRoute(item.route) }
                    )
                    .padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    GujaratiText(item.subtitleGu, fontSize = 12.sp, maxLines = 1)
                }
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        }
    }
}
