package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CertificateShareHelper
import com.example.core.DateUtils
import com.example.core.OfflinePackItem
import com.example.core.OfflinePackManager
import com.example.core.OfflinePackMeta
import com.example.core.rememberTtsManager
import com.example.data.model.StudyCircle
import com.example.data.model.StudyCircleMember
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold
import com.example.ui.theme.YatraLayout

@Composable
fun CertificatesScreen(
    profile: UserProfile,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val today = remember { DateUtils.todayKey() }
    var cardMode by remember { mutableIntStateOf(0) } // 0: Level Certificate, 1: Streak Card
    val reducedMotion = rememberPrefersReducedMotion()

    val previewBitmap = remember(profile.displayName, profile.currentLevel, profile.streakDays, profile.xp, cardMode) {
        if (cardMode == 0) {
            CertificateShareHelper.generateCertificateBitmap(
                learnerName = profile.displayName,
                title = "Certificate of Achievement",
                subtitleGu = "અંગ્રેજી યાત્રામાં લેવલ ${profile.currentLevel} સુધીની સફળ પ્રગતિ",
                badgeLabel = "LEVEL ${profile.currentLevel} • ${profile.xp} XP",
                dateLabel = today
            )
        } else {
            CertificateShareHelper.generateCertificateBitmap(
                learnerName = profile.displayName,
                title = "Daily Streak Champion",
                subtitleGu = "સતત ${profile.streakDays} દિવસ અંગ્રેજી શીખવાનો અદભૂત સંકલ્પ!",
                badgeLabel = "${profile.streakDays} DAY STREAK 🔥",
                dateLabel = today
            )
        }
    }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Certificates & Cards",
                subtitleGu = "તમારી સિદ્ધિઓ મિત્રો સાથે શેર કરો",
                onBack = onBack,
                backTestTag = "certificates_back_button",
                leadingIcon = Icons.Rounded.CardMembership
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        if (cardMode == 0) {
                            YatraPrimaryButton(
                                text = "Level Certificate",
                                onClick = { cardMode = 0 },
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier.weight(1f)
                            )
                            YatraSecondaryButton(
                                text = "Streak Card",
                                onClick = { cardMode = 1 },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            YatraSecondaryButton(
                                text = "Level Certificate",
                                onClick = { cardMode = 0 },
                                modifier = Modifier.weight(1f)
                            )
                            YatraPrimaryButton(
                                text = "Streak Card",
                                onClick = { cardMode = 1 },
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = previewBitmap,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                            }
                        },
                        label = "certificate_preview_transition"
                    ) { bmp ->
                        YatraCard(
                            contentPadding = PaddingValues(6.dp),
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Shareable achievement certificate preview",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                            )
                        }
                    }

                    YatraPrimaryButton(
                        text = "Share Certificate Image",
                        onClick = {
                            CertificateShareHelper.shareBitmap(
                                context = context,
                                bitmap = previewBitmap,
                                fileName = if (cardMode == 0) "yatra_level_${profile.currentLevel}" else "yatra_streak_${profile.streakDays}",
                                shareText = "I am learning English on English Yatra – અંગ્રેજી યાત્રા! Level ${profile.currentLevel} • ${profile.xp} XP • ${profile.streakDays}-day streak."
                            )
                        },
                        leadingIcon = Icons.Rounded.Share,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_certificate_button")
                    )
                }
            }
        }
    }
}

@Composable
fun StudyCirclesScreen(
    profile: UserProfile,
    currentUserId: String,
    activeCircle: StudyCircle?,
    members: List<StudyCircleMember>,
    onCreateCircle: (String) -> Unit,
    onJoinCircle: (String) -> Unit,
    onLeaveCircle: () -> Unit,
    onCheerMember: (StudyCircleMember) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var newCircleName by remember { mutableStateOf("") }
    var joinCode by remember { mutableStateOf("") }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Study Circles",
                subtitleGu = "મિત્રો સાથે મળીને અંગ્રેજી શીખો",
                onBack = onBack,
                backTestTag = "circles_back_button",
                leadingIcon = Icons.Rounded.Groups
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeCircle == null) {
                        item {
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "Create a Study Circle",
                                            fontFamily = FredokaDisplay,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedTextField(
                                        value = newCircleName,
                                        onValueChange = { newCircleName = it },
                                        label = { Text("Circle Name (e.g. Surat Batch 2026)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("circle_name_input")
                                    )
                                    YatraPrimaryButton(
                                        text = "Create & Get Invite Code",
                                        onClick = { onCreateCircle(newCircleName) },
                                        enabled = newCircleName.trim().length >= 2,
                                        height = YatraLayout.buttonHeightCompact,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        item {
                            YatraCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "Join with Invite Code",
                                            fontFamily = FredokaDisplay,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedTextField(
                                        value = joinCode,
                                        onValueChange = { joinCode = it.uppercase() },
                                        label = { Text("6-Character Code") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("circle_code_input")
                                    )
                                    YatraSecondaryButton(
                                        text = "Join Circle",
                                        onClick = { onJoinCircle(joinCode) },
                                        enabled = joinCode.trim().length >= 4,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            YatraCard(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(activeCircle.name, fontFamily = FredokaDisplay, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Invite Code: ${activeCircle.code}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        YatraPrimaryButton(
                                            text = "Share Code",
                                            onClick = {
                                                val share = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, "Join my English Yatra study circle '${activeCircle.name}'! Use invite code: ${activeCircle.code}")
                                                }
                                                context.startActivity(Intent.createChooser(share, "Share invite code"))
                                            },
                                            leadingIcon = Icons.Rounded.Share,
                                            height = YatraLayout.buttonHeightCompact
                                        )
                                        YatraSecondaryButton(
                                            text = "Leave",
                                            onClick = onLeaveCircle
                                        )
                                    }
                                }
                            }
                        }
                    item {
                        Text(
                            "Members (${members.size})",
                            fontFamily = FredokaDisplay,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(members, key = { it.userId }) { member ->
                        val isMe = member.userId == currentUserId
                        YatraCard(
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(12.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(member.avatarEmoji.ifBlank { "🦚" }, fontSize = 22.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        member.displayName + if (isMe) " (You)" else "",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = XpGold, modifier = Modifier.size(14.dp))
                                            Text("${member.weeklyXp} XP", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(14.dp))
                                            Text("${member.streakDays}d", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text("🎉 ${member.cheers}", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                if (!isMe) {
                                    IconButton(onClick = { onCheerMember(member) }) {
                                        Icon(Icons.Rounded.Celebration, contentDescription = "Send cheer", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
fun OfflinePacksScreen(
    onBack: () -> Unit
) {
    var viewingPack by remember { mutableStateOf<OfflinePackMeta?>(null) }
    val reducedMotion = rememberPrefersReducedMotion()

    BackHandler {
        if (viewingPack != null) viewingPack = null else onBack()
    }

    val context = LocalContext.current
    val tts = rememberTtsManager()
    var refreshKey by remember { mutableIntStateOf(0) }

    YatraAtmosphericBackground {
        AnimatedContent(
            targetState = viewingPack,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(YatraMotion.DurationStandard)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                }
            },
            label = "offline_pack_nav",
            modifier = Modifier.fillMaxSize()
        ) { openMeta ->
            if (openMeta != null) {
                val items: List<OfflinePackItem> = remember(openMeta.id) { OfflinePackManager.loadPackItems(context, openMeta.id) }
                Column(modifier = Modifier.fillMaxSize()) {
                    YatraTopBar(
                        title = openMeta.title,
                        subtitleGu = openMeta.titleGu,
                        onBack = { viewingPack = null }
                    )
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = YatraLayout.maxContentWidth)
                            .align(Alignment.CenterHorizontally)
                    ) {
                        items(items) { item ->
                            YatraCard(
                                shape = RoundedCornerShape(18.dp),
                                contentPadding = PaddingValues(14.dp),
                                shadowElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(item.word, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        GujaratiText(item.gujarati, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                        Text(item.exampleEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    SpeakerIconButton(onClick = { tts.speak(item.word) })
                                }
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    YatraTopBar(
                        title = "Offline Study Packs",
                        subtitleGu = "ઇન્ટરનેટ વગર અભ્યાસ માટે ડાઉનલોડ કરો",
                        onBack = onBack,
                        backTestTag = "offline_back_button",
                        leadingIcon = Icons.Rounded.CloudDownload
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        val useTwoCol = maxWidth >= 680.dp
                        val allPacks = OfflinePackManager.availablePacks
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (useTwoCol) {
                                val pairs = allPacks.chunked(2)
                                items(pairs, key = { row -> row.joinToString("_") { "${it.id}_$refreshKey" } }) { rowPacks ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowPacks.forEach { pack ->
                                            Box(modifier = Modifier.weight(1f)) {
                                                OfflinePackCard(
                                                    pack = pack,
                                                    downloaded = OfflinePackManager.isDownloaded(context, pack.id),
                                                    sizeKb = OfflinePackManager.getPackSizeKb(context, pack.id),
                                                    onOpen = { viewingPack = pack },
                                                    onDelete = {
                                                        OfflinePackManager.deletePack(context, pack.id)
                                                        refreshKey++
                                                    },
                                                    onDownload = {
                                                        OfflinePackManager.downloadPack(context, pack.id)
                                                        refreshKey++
                                                    }
                                                )
                                            }
                                        }
                                        if (rowPacks.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else {
                                items(allPacks, key = { "${it.id}_$refreshKey" }) { pack ->
                                    OfflinePackCard(
                                        pack = pack,
                                        downloaded = OfflinePackManager.isDownloaded(context, pack.id),
                                        sizeKb = OfflinePackManager.getPackSizeKb(context, pack.id),
                                        onOpen = { viewingPack = pack },
                                        onDelete = {
                                            OfflinePackManager.deletePack(context, pack.id)
                                            refreshKey++
                                        },
                                        onDownload = {
                                            OfflinePackManager.downloadPack(context, pack.id)
                                            refreshKey++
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
}

@Composable
private fun OfflinePackCard(
    pack: OfflinePackMeta,
    downloaded: Boolean,
    sizeKb: Long,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onDownload: () -> Unit
) {
    YatraCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        pack.title,
                        fontFamily = FredokaDisplay,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    GujaratiText(pack.titleGu, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                }
                if (downloaded) {
                    Surface(shape = RoundedCornerShape(50), color = SuccessContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${sizeKb}KB", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Text(pack.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (downloaded) {
                    YatraPrimaryButton(
                        text = "Open Offline",
                        onClick = onOpen,
                        height = YatraLayout.buttonHeightCompact,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete pack", tint = MaterialTheme.colorScheme.error)
                    }
                } else {
                    YatraPrimaryButton(
                        text = "Download (${pack.itemCount} items)",
                        onClick = onDownload,
                        leadingIcon = Icons.Rounded.Download,
                        height = YatraLayout.buttonHeightCompact,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
