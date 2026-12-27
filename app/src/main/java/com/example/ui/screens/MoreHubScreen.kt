package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryBright
import com.example.ui.theme.YatraLayout

private data class HubRowData(
    val title: String,
    val subtitleGu: String,
    val icon: ImageVector,
    val tint: Color,
    val route: String
)

@Composable
fun MoreHubScreen(
    profile: UserProfile,
    unlockedBadgesCount: Int,
    isAdmin: Boolean,
    onOpenRoute: (String) -> Unit
) {
    YatraAtmosphericBackground {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 740.dp
            val practiceItems = listOf(
                HubRowData("Roleplay Studio", "સાચા જીવનની વાતચીતનો AI અભ્યાસ", Icons.Rounded.RecordVoiceOver, TealPrimary, "roleplay"),
                HubRowData("Bilingual Stories", "વાર્તાઓ, 0.75x ઓડિયો અને શબ્દાર્થ", Icons.Rounded.AutoStories, IndigoTertiary, "stories"),
                HubRowData("Mistakes Clinic", "સામાન્ય ગુજરાતી-અંગ્રેજી ભૂલો સુધારો", Icons.Rounded.Healing, HeartCoral, "clinic"),
                HubRowData("Speaking Practice", "માઈક્રોફોન વડે ઉચ્ચાર સુધારો", Icons.Rounded.GraphicEq, Color(0xFFC27B66), "speaking"),
                HubRowData("Assessments & Tests", "સ્તર કસોટી અને લેવલ પરીક્ષાઓ", Icons.Rounded.Assignment, SaffronSecondary, "assessments")
            )
            val smartItems = listOf(
                HubRowData("Photo Translator", "ફોટો પરથી અંગ્રેજી સમજો", Icons.Rounded.CameraAlt, GemCyan, "photo_translator"),
                HubRowData("Email & Message Writer", "ઈમેલ અને વોટ્સએપ જવાબ સુધારો", Icons.Rounded.Email, Color(0xFF8D7FA6), "message_writer"),
                HubRowData("Offline Study Packs", "ઇન્ટરનેટ વગર અભ્યાસ માટે ડાઉનલોડ", Icons.Rounded.CloudDownload, Color(0xFF6B8DA3), "offline_packs")
            )
            val rewardItems = listOf(
                HubRowData("Reward Shop (${profile.gems} Gems)", "સ્ટ્રીક ફ્રીઝ, હાર્ટ્સ અને ફ્રેમ્સ", Icons.Rounded.Diamond, GemCyan, "shop"),
                HubRowData("Study Circles", "મિત્રો સાથે સાપ્તાહિક ચેલેન્જ", Icons.Rounded.Groups, SuccessGreen, "circles"),
                HubRowData("Certificates & Streak Cards", "તમારી સિદ્ધિઓ શેર કરો", Icons.Rounded.CardMembership, Color(0xFFBC8A3E), "certificates"),
                HubRowData("Leaderboard", "સાપ્તાહિક અને ગ્લોબલ રેન્કિંગ", Icons.Rounded.Leaderboard, TealPrimary, "leaderboard"),
                HubRowData("Achievements ($unlockedBadgesCount)", "તમારા જીતેલા બેજ અને સિદ્ધિઓ", Icons.Rounded.EmojiEvents, SaffronSecondary, "achievements"),
                HubRowData("Progress Analytics", "તમારી પ્રગતિ અને XP ઇતિહાસ", Icons.Rounded.Analytics, IndigoTertiary, "analytics")
            )
            val accountRows = buildList {
                add(HubRowData("English Yatra Pro", "પ્લાન્સ અને પ્રીમિયમ સુવિધાઓ", Icons.Rounded.WorkspacePremium, SaffronSecondary, "pricing"))
                add(HubRowData("Settings & Streak Alerts", "થીમ, ફોન્ટ સાઈઝ, રિમાઇન્ડર અને લૉગઆઉટ", Icons.Rounded.Settings, MaterialTheme.colorScheme.onSurfaceVariant, "settings"))
                if (isAdmin) {
                    add(HubRowData("Admin Console", "પાઠ, શબ્દો, આંકડા અને રિપોર્ટ્સ", Icons.Rounded.AdminPanelSettings, TealPrimary, "admin"))
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = if (isWide) 980.dp else YatraLayout.maxContentWidth),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
            item {
                StaggeredEntrance(index = 0) {
                    val heroInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactilePressScale(heroInteraction, pressedScale = 0.985f)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(listOf(TealPrimary, TealPrimaryBright))
                            )
                            .clickable(
                                interactionSource = heroInteraction,
                                indication = LocalIndication.current,
                                onClick = { onOpenRoute("settings") }
                            )
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = size.height * 0.8f,
                                center = Offset(size.width * 0.92f, size.height * 0.05f)
                            )
                        }
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(
                                    photoUrl = profile.photoUrl,
                                    emoji = profile.avatarEmoji,
                                    frameId = profile.equippedFrame,
                                    size = 72.dp,
                                    contentDescription = "Your Google profile photo"
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        profile.displayName,
                                        fontFamily = FredokaDisplay,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        profile.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.86f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            "Level ${profile.currentLevel}  •  ${profile.lessonsCompleted} lessons  •  ${profile.wordsLearned} words",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                ProfileStatColumn("${profile.xp}", "Total XP")
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(Color.White.copy(alpha = 0.25f))
                                        .align(Alignment.CenterVertically)
                                )
                                ProfileStatColumn("${profile.streakDays}d", "Streak")
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(Color.White.copy(alpha = 0.25f))
                                        .align(Alignment.CenterVertically)
                                )
                                ProfileStatColumn("${profile.gems}", "Gems")
                            }
                        }
                    }
                }
            }

            if (isWide) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            StaggeredEntrance(index = 1) {
                                GroupedHubSection("Practice & Fluency", practiceItems, onOpenRoute)
                            }
                            StaggeredEntrance(index = 2) {
                                GroupedHubSection("Smart AI & Offline Tools", smartItems, onOpenRoute)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            StaggeredEntrance(index = 3) {
                                GroupedHubSection("Rewards & Community", rewardItems, onOpenRoute)
                            }
                            StaggeredEntrance(index = 4) {
                                GroupedHubSection("Account & Settings", accountRows, onOpenRoute)
                            }
                        }
                    }
                }
            } else {
                item {
                    StaggeredEntrance(index = 1) {
                        GroupedHubSection("Practice & Fluency", practiceItems, onOpenRoute)
                    }
                }
                item {
                    StaggeredEntrance(index = 2) {
                        GroupedHubSection("Smart AI & Offline Tools", smartItems, onOpenRoute)
                    }
                }
                item {
                    StaggeredEntrance(index = 3) {
                        GroupedHubSection("Rewards & Community", rewardItems, onOpenRoute)
                    }
                }
                item {
                    StaggeredEntrance(index = 4) {
                        GroupedHubSection("Account & Settings", accountRows, onOpenRoute)
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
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
            fontSize = 18.sp,
            color = Color.White
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun GroupedHubSection(
    title: String,
    items: List<HubRowData>,
    onOpenRoute: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            fontFamily = FredokaDisplay,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.72f)),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                items.forEachIndexed { idx, item ->
                    val rowInteraction = remember(item.route) { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactilePressScale(rowInteraction, pressedScale = 0.985f)
                            .clickable(
                                interactionSource = rowInteraction,
                                indication = LocalIndication.current,
                                onClick = { onOpenRoute(item.route) }
                            )
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(item.tint.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            GujaratiText(item.subtitleGu, fontSize = 12.sp, maxLines = 1)
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    if (idx < items.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}
