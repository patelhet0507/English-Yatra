package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.core.CertificatePdfExporter
import com.example.core.CertificateShareHelper
import com.example.core.DateUtils
import com.example.core.LocalLearningStore
import com.example.core.OfflinePackItem
import com.example.core.OfflinePackManager
import com.example.core.OfflinePackMeta
import com.example.core.TtsManager
import com.example.core.rememberTtsManager
import com.example.data.model.StudyCircle
import com.example.data.model.StudyCircleMember
import com.example.data.model.UserProfile
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.GujaratiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCircularIconButton
import com.example.ui.components.YatraEmptyState
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraStamp
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// CERTIFICATES & CARDS
// ─────────────────────────────────────────────────────────────────────────────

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

    val cardTitle = if (cardMode == 0) "Certificate of Achievement" else "Daily Streak Champion"
    val cardMeta = if (cardMode == 0) {
        "Level ${profile.currentLevel} · ${profile.xp} XP"
    } else {
        "${profile.streakDays}-day streak · 🔥"
    }
    val learnerLine = "Awarded to ${profile.displayName.trim().ifBlank { "English Yatra learner" }}"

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
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = YatraLayout.screenHorizontal, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Masthead
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        YatraEyebrow("Certificates · Milestones")
                        Text(
                            text = "A record of your journey",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            letterSpacing = (-0.3).sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.semantics { heading() }
                        )
                        GujaratiText(
                            text = "તમારી મહેનતની સુંદર સ્મૃતિ — ડાઉનલોડ કરો અને મિત્રો સાથે શેર કરો.",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Two-cell card style switch
                    CertificateModeSwitch(
                        cardMode = cardMode,
                        onSelect = { cardMode = it }
                    )

                    // Formal folio preview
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
                        Surface(
                            shape = RoundedCornerShape(YatraRadius.hero),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Shareable achievement certificate preview",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(YatraRadius.card))
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "YATRA ACHIEVEMENT FOLIO",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.0.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = today,
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 0.4.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Seal emblem + card title + meta line
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = YatraColors.mutedSurface,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(YatraColors.goldContainer)
                                    .border(YatraStroke.hairline, YatraColors.gold.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (cardMode == 0) Icons.Rounded.Star else Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = YatraColors.onGoldContainer,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                YatraEyebrow(text = cardMeta)
                                Text(
                                    text = cardTitle,
                                    fontFamily = EditorialSerif,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 22.sp,
                                    lineHeight = 26.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = learnerLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Share CTA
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
                    YatraSecondaryButton(
                        text = "Download / Share PDF Certificate",
                        leadingIcon = Icons.Rounded.Download,
                        onClick = {
                            val title = if (cardMode == 0) "Level ${profile.currentLevel} Milestone" else "${profile.streakDays}-Day Streak Honour"
                            val pdf = CertificatePdfExporter.generatePdf(
                                context = context,
                                profile = profile,
                                milestoneTitle = title,
                                milestoneLevel = profile.currentLevel.toInt()
                            )
                            if (pdf != null) {
                                runCatching {
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        pdf
                                    )
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(Intent.EXTRA_SUBJECT, "English Yatra Certificate")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Save or share PDF certificate"))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_certificate_pdf_button")
                    )
                    Text(
                        text = "Save as a crisp A4 PDF or share as a PNG image for WhatsApp, LinkedIn, or print.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CertificateModeSwitch(
    cardMode: Int,
    onSelect: (Int) -> Unit
) {
    val options = listOf("Level Certificate" to 0, "Streak Card" to 1)
    Surface(
        shape = RoundedCornerShape(YatraRadius.chip),
        color = YatraColors.mutedSurface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { (label, index) ->
                val selected = cardMode == index
                val container by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else YatraColors.mutedSurface,
                    animationSpec = tween(YatraMotion.DurationFast),
                    label = "cert_mode_container"
                )
                val content by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    animationSpec = tween(YatraMotion.DurationFast),
                    label = "cert_mode_content"
                )
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = { onSelect(index) },
                    interactionSource = interaction,
                    shape = RoundedCornerShape(YatraRadius.xs),
                    color = container,
                    contentColor = content,
                    border = if (selected) null else BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = YatraLayout.minTouchTarget)
                        .tactilePressScale(interaction, pressedScale = 0.97f)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// STUDY CIRCLES
// ─────────────────────────────────────────────────────────────────────────────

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
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "circles_masthead") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            YatraEyebrow("Travel companions · Study Circles")
                            Text(
                                text = "Better together.",
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Normal,
                                fontSize = 32.sp,
                                lineHeight = 36.sp,
                                letterSpacing = (-0.4).sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.semantics { heading() }
                            )
                            GujaratiText(
                                text = "મિત્રો સાથે મળીને રોજ થોડું થોડું અંગ્રેજી શીખો અને એકબીજાને પ્રોત્સાહિત કરો.",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                        .border(YatraStroke.hairline, YatraColors.hairlineBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = profile.avatarEmoji.ifBlank { "🦚" },
                                        fontSize = 17.sp
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = "TRAVELLING AS",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 0.9.sp,
                                        color = YatraColors.onSurfaceMuted
                                    )
                                    Text(
                                        text = "${profile.displayName.trim().ifBlank { "Traveller" }} · Level ${profile.currentLevel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                YatraStamp(
                                    text = "${profile.xp} XP",
                                    containerColor = YatraColors.goldContainer,
                                    contentColor = YatraColors.onGoldContainer
                                )
                            }
                        }
                    }

                    if (activeCircle == null) {
                        item(key = "circles_forms") {
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.card),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // 01 — Create
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        NumberedHeading(
                                            number = "01",
                                            title = "Create a Study Circle",
                                            subtitleGu = "નવો સમૂહ બનાવો અને મિત્રોને આમંત્રિત કરો."
                                        )
                                        YatraTextField(
                                            value = newCircleName,
                                            onValueChange = { newCircleName = it },
                                            label = "Circle Name (e.g. Surat Batch 2026)",
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("circle_name_input")
                                        )
                                        YatraPrimaryButton(
                                            text = "Create & Get Invite Code",
                                            onClick = { onCreateCircle(newCircleName) },
                                            enabled = newCircleName.trim().length >= 2,
                                            leadingIcon = Icons.Rounded.GroupAdd,
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    HorizontalDivider(
                                        color = YatraColors.hairlineBorder,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    // 02 — Join
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        NumberedHeading(
                                            number = "02",
                                            title = "Join with Invite Code",
                                            subtitleGu = "મિત્રનો 6 અક્ષરનો કોડ દાખલ કરીને જોડાઓ."
                                        )
                                        YatraTextField(
                                            value = joinCode,
                                            onValueChange = { joinCode = it.uppercase() },
                                            label = "6-Character Code",
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Characters
                                            ),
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
                        }
                    } else {
                        // Active circle pass
                        item(key = "circle_pass") {
                            Surface(
                                shape = RoundedCornerShape(YatraRadius.hero),
                                color = YatraColors.heroSurface,
                                border = BorderStroke(YatraStroke.hairline, YatraColors.heroAccent.copy(alpha = 0.30f)),
                                shadowElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(RoundedCornerShape(1.dp))
                                                .background(YatraColors.heroAccent)
                                        )
                                        Text(
                                            text = "STUDY CIRCLE PASS",
                                            style = MaterialTheme.typography.labelSmall,
                                            letterSpacing = 1.4.sp,
                                            color = YatraColors.heroAccent
                                        )
                                    }
                                    Text(
                                        text = activeCircle.name.ifBlank { "Your study circle" },
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 27.sp,
                                        lineHeight = 31.sp,
                                        letterSpacing = (-0.2).sp,
                                        color = YatraColors.onHeroSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "INVITE CODE",
                                            style = MaterialTheme.typography.labelSmall,
                                            letterSpacing = 1.1.sp,
                                            color = YatraColors.onHeroSurfaceMuted
                                        )
                                        Text(
                                            text = activeCircle.code.ifBlank { "—" },
                                            fontFamily = EditorialSerif,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 25.sp,
                                            lineHeight = 29.sp,
                                            letterSpacing = 4.sp,
                                            color = YatraColors.heroAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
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
                                            height = YatraLayout.buttonHeightCompact,
                                            containerColor = YatraColors.heroAccent,
                                            contentColor = YatraColors.heroSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        YatraSecondaryButton(
                                            text = "Leave",
                                            onClick = onLeaveCircle,
                                            containerColor = YatraColors.heroSurface,
                                            contentColor = YatraColors.onHeroSurface,
                                            borderColor = YatraColors.onHeroSurfaceMuted.copy(alpha = 0.45f)
                                        )
                                    }
                                    Text(
                                        text = "${members.size} ${if (members.size == 1) "traveller" else "travellers"} aboard · share the code to invite friends",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = YatraColors.onHeroSurfaceMuted
                                    )
                                }
                            }
                        }
                        item(key = "members_header") {
                            SectionHeader(
                                title = "Members (${members.size})",
                                eyebrow = "Fellow travellers",
                                subtitleGu = "એકબીજાને પ્રોત્સાહિત કરો અને સાથે આગળ વધો."
                            )
                        }
                        if (members.isEmpty()) {
                            item(key = "members_empty") {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.card),
                                    color = YatraColors.mutedSurface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(YatraRadius.stamp))
                                                .background(MaterialTheme.colorScheme.surface)
                                                .border(
                                                    YatraStroke.hairline,
                                                    YatraColors.hairlineBorder,
                                                    RoundedCornerShape(YatraRadius.stamp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Groups,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "No fellow travellers yet",
                                                fontFamily = EditorialSerif,
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 20.sp,
                                                lineHeight = 24.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            GujaratiText(
                                                text = "તમારો ઇન્વાઇટ કોડ શેર કરો, જેથી મિત્રો જોડાઈ શકે.",
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = members,
                                key = { _, member -> member.userId }
                            ) { index, member ->
                                val isMe = member.userId == currentUserId
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    StudyCircleMemberRow(
                                        member = member,
                                        isMe = isMe,
                                        onCheer = { onCheerMember(member) }
                                    )
                                    if (index != members.lastIndex) {
                                        HorizontalDivider(
                                            color = YatraColors.hairlineBorder,
                                            modifier = Modifier.padding(top = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "circles_bottom_spacer") { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun NumberedHeading(
    number: String,
    title: String,
    subtitleGu: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = number,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 26.sp,
            lineHeight = 28.sp,
            color = MaterialTheme.colorScheme.secondary
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 21.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            GujaratiText(
                text = subtitleGu,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudyCircleMemberRow(
    member: StudyCircleMember,
    isMe: Boolean,
    onCheer: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .border(YatraStroke.hairline, YatraColors.hairlineBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = member.avatarEmoji.ifBlank { "🦚" },
                fontSize = 21.sp
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = member.displayName.trim().ifBlank { "Traveller" } + if (isMe) " (You)" else "",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = YatraColors.gold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${member.weeklyXp} XP",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.3.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${member.streakDays}d",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.3.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = "🎉 ${member.cheers}",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.3.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        if (!isMe) {
            CheerButton(onClick = onCheer)
        }
    }
}

@Composable
private fun CheerButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = Modifier
            .size(YatraLayout.minTouchTarget)
            .tactilePressScale(interaction, pressedScale = 0.94f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.Celebration,
                contentDescription = "Send cheer",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// OFFLINE STUDY PACKS
// ─────────────────────────────────────────────────────────────────────────────

private enum class PackDownloadStage { QUEUED, DOWNLOADING, COMPLETE }

private data class PackDownloadUi(
    val packId: String,
    val stage: PackDownloadStage,
    val progress: Float
)

private data class OfflinePackSnapshot(
    val pack: OfflinePackMeta,
    val downloaded: Boolean,
    val sizeKb: Long
)

@Composable
fun OfflinePacksScreen(
    onBack: () -> Unit,
    onSyncQueueNow: () -> Unit = {}
) {
    var viewingPack by remember { mutableStateOf<OfflinePackMeta?>(null) }
    val reducedMotion = rememberPrefersReducedMotion()
    val context = LocalContext.current
    val tts = rememberTtsManager()
    var refreshKey by remember { mutableIntStateOf(0) }
    var downloadUi by remember { mutableStateOf<PackDownloadUi?>(null) }
    val scope = rememberCoroutineScope()

    BackHandler {
        if (viewingPack != null) viewingPack = null else onBack()
    }

    val startDownload: (OfflinePackMeta) -> Unit = { pack ->
        if (downloadUi == null) {
            OfflinePackManager.downloadPack(context, pack.id)
            refreshKey++
            downloadUi = PackDownloadUi(pack.id, PackDownloadStage.QUEUED, 0f)
            scope.launch {
                delay(180)
                downloadUi = PackDownloadUi(pack.id, PackDownloadStage.DOWNLOADING, 0.35f)
                delay(220)
                downloadUi = PackDownloadUi(pack.id, PackDownloadStage.DOWNLOADING, 0.78f)
                delay(200)
                downloadUi = PackDownloadUi(pack.id, PackDownloadStage.COMPLETE, 1f)
                delay(1000)
                downloadUi = null
            }
        }
    }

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
                OfflinePackDetail(
                    openMeta = openMeta,
                    context = context,
                    tts = tts,
                    onBack = { viewingPack = null }
                )
            } else {
                OfflinePacksList(
                    context = context,
                    refreshKey = refreshKey,
                    downloadUi = downloadUi,
                    onOpen = { viewingPack = it },
                    onDelete = { pack ->
                        OfflinePackManager.deletePack(context, pack.id)
                        refreshKey++
                    },
                    onDownload = startDownload,
                    onSyncQueueNow = {
                        onSyncQueueNow()
                        refreshKey++
                    },
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
private fun OfflinePacksList(
    context: Context,
    refreshKey: Int,
    downloadUi: PackDownloadUi?,
    onOpen: (OfflinePackMeta) -> Unit,
    onDelete: (OfflinePackMeta) -> Unit,
    onDownload: (OfflinePackMeta) -> Unit,
    onSyncQueueNow: () -> Unit,
    onBack: () -> Unit
) {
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
            val snapshots = remember(refreshKey, context) {
                OfflinePackManager.availablePacks.map { pack ->
                    OfflinePackSnapshot(
                        pack = pack,
                        downloaded = OfflinePackManager.isDownloaded(context, pack.id),
                        sizeKb = OfflinePackManager.getPackSizeKb(context, pack.id)
                    )
                }
            }
            val downloadedCount = snapshots.count { it.downloaded }
            val storedKb = snapshots.filter { it.downloaded }.sumOf { it.sizeKb }
            val storedItems = snapshots.filter { it.downloaded }.sumOf { it.pack.itemCount }
            val totalItems = snapshots.sumOf { it.pack.itemCount }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "offline_masthead") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        YatraEyebrow("Pocket library · Offline packs")
                        Text(
                            text = "Learn beyond the signal",
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            letterSpacing = (-0.3).sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.semantics { heading() }
                        )
                        GujaratiText(
                            text = "એક વાર ડાઉનલોડ કરો, પછી ઇન્ટરનેટ વગર પણ શબ્દો અને વ્યાકરણનો અભ્યાસ કરો.",
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item(key = "offline_storage_$refreshKey") {
                    OfflineStorageLedger(
                        downloadedCount = downloadedCount,
                        totalCount = snapshots.size,
                        storedKb = storedKb,
                        storedItems = storedItems,
                        totalItems = totalItems
                    )
                }
                item(key = "offline_sync_queue_$refreshKey") {
                    val pendingQueue = remember(refreshKey, context) { LocalLearningStore.getSyncQueue(context) }
                    val isOnline = remember(refreshKey, context) { LocalLearningStore.isOnline(context) }
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = if (pendingQueue.isEmpty()) YatraColors.mutedSurface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                        modifier = Modifier.fillMaxWidth().testTag("offline_sync_queue_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (pendingQueue.isEmpty()) "XP Sync Queue · Up to date" else "${pendingQueue.size} offline XP item${if (pendingQueue.size == 1) "" else "s"} waiting",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isOnline) "Online — queued progress syncs automatically." else "Offline — earned XP is saved safely on device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (pendingQueue.isNotEmpty()) {
                                YatraSecondaryButton(
                                    text = "Sync now",
                                    enabled = isOnline,
                                    onClick = onSyncQueueNow,
                                    modifier = Modifier.testTag("offline_sync_now_button")
                                )
                            }
                        }
                    }
                }
                if (useTwoCol) {
                    val pairs = snapshots.chunked(2)
                    items(
                        items = pairs,
                        key = { row -> row.joinToString("_") { "${it.pack.id}_$refreshKey" } }
                    ) { rowPacks ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            rowPacks.forEach { snapshot ->
                                Box(modifier = Modifier.weight(1f)) {
                                    OfflinePackCard(
                                        snapshot = snapshot,
                                        downloadUi = downloadUi?.takeIf { it.packId == snapshot.pack.id },
                                        downloadsBusy = downloadUi != null,
                                        onOpen = { onOpen(snapshot.pack) },
                                        onDelete = { onDelete(snapshot.pack) },
                                        onDownload = { onDownload(snapshot.pack) }
                                    )
                                }
                            }
                            if (rowPacks.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                    items(
                        items = snapshots,
                        key = { "${it.pack.id}_$refreshKey" }
                    ) { snapshot ->
                        OfflinePackCard(
                            snapshot = snapshot,
                            downloadUi = downloadUi?.takeIf { it.packId == snapshot.pack.id },
                            downloadsBusy = downloadUi != null,
                            onOpen = { onOpen(snapshot.pack) },
                            onDelete = { onDelete(snapshot.pack) },
                            onDownload = { onDownload(snapshot.pack) }
                        )
                    }
                }
                item(key = "offline_bottom_spacer") { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun OfflineStorageLedger(
    downloadedCount: Int,
    totalCount: Int,
    storedKb: Long,
    storedItems: Int,
    totalItems: Int
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                YatraEyebrow("Offline library")
                Text(
                    text = if (downloadedCount == 0) {
                        "Nothing stored yet"
                    } else {
                        "$downloadedCount of $totalCount packs on device"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LedgerMetric(
                    value = "$downloadedCount/$totalCount",
                    label = "PACKS",
                    modifier = Modifier.weight(1f)
                )
                LedgerDivider()
                LedgerMetric(
                    value = "${storedKb}KB",
                    label = "STORED",
                    modifier = Modifier.weight(1f)
                )
                LedgerDivider()
                LedgerMetric(
                    value = "$storedItems/$totalItems",
                    label = "ITEMS",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LedgerMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 21.sp,
            lineHeight = 24.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            letterSpacing = 0.9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LedgerDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(YatraColors.hairlineBorder)
    )
}

@Composable
private fun OfflinePackCard(
    snapshot: OfflinePackSnapshot,
    downloadUi: PackDownloadUi?,
    downloadsBusy: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onDownload: () -> Unit
) {
    val pack = snapshot.pack
    val downloaded = snapshot.downloaded
    val activeUi = downloadUi
    val isInProgress = activeUi != null && activeUi.stage != PackDownloadStage.COMPLETE

    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            YatraStroke.hairline,
            if (isInProgress) YatraColors.learningProgress.copy(alpha = 0.45f) else YatraColors.hairlineBorder
        ),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = pack.title,
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 21.sp,
                        lineHeight = 25.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    GujaratiText(
                        text = pack.titleGu,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                when {
                    activeUi != null && activeUi.stage == PackDownloadStage.QUEUED -> {
                        YatraStamp(
                            text = "Queued",
                            containerColor = YatraColors.infoContainer,
                            contentColor = YatraColors.onInfoContainer,
                            borderColor = YatraColors.info.copy(alpha = 0.28f)
                        )
                    }
                    activeUi != null && activeUi.stage == PackDownloadStage.DOWNLOADING -> {
                        YatraStamp(
                            text = "Downloading",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            borderColor = YatraColors.learningProgress.copy(alpha = 0.35f)
                        )
                    }
                    activeUi != null && activeUi.stage == PackDownloadStage.COMPLETE -> {
                        DownloadedStamp(sizeKb = snapshot.sizeKb, label = "Saved")
                    }
                    downloaded -> {
                        DownloadedStamp(sizeKb = snapshot.sizeKb)
                    }
                    else -> {
                        YatraStamp(
                            text = "${pack.itemCount} items",
                            containerColor = YatraColors.mutedSurface,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text(
                text = pack.description,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when {
                activeUi != null && activeUi.stage == PackDownloadStage.QUEUED -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimatedProgressBar(
                            progress = 0.04f,
                            height = 6.dp,
                            color = YatraColors.info,
                            trackColor = YatraColors.infoContainer,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Waiting to save pack on this device…",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.3.sp,
                            color = YatraColors.onInfoContainer
                        )
                    }
                }
                activeUi != null && activeUi.stage == PackDownloadStage.DOWNLOADING -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimatedProgressBar(
                            progress = activeUi.progress,
                            height = 6.dp,
                            color = YatraColors.learningProgress,
                            trackColor = YatraColors.learningTrack,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Saving ${pack.itemCount} items offline…",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 0.3.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(activeUi.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 0.3.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                activeUi != null && activeUi.stage == PackDownloadStage.COMPLETE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimatedProgressBar(
                            progress = 1f,
                            height = 6.dp,
                            color = YatraColors.success,
                            trackColor = YatraColors.successContainer,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = YatraColors.success,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Ready offline · ${snapshot.sizeKb}KB saved",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 0.3.sp,
                                color = YatraColors.onSuccessContainer
                            )
                        }
                    }
                }
                downloaded -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        YatraPrimaryButton(
                            text = "Open Offline",
                            onClick = onOpen,
                            height = YatraLayout.buttonHeightCompact,
                            modifier = Modifier.weight(1f)
                        )
                        YatraCircularIconButton(
                            icon = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete pack",
                            onClick = onDelete,
                            tint = MaterialTheme.colorScheme.error,
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = YatraColors.hairlineBorder,
                            iconSize = 20.dp
                        )
                    }
                }
                else -> {
                    YatraPrimaryButton(
                        text = "Download (${pack.itemCount} items)",
                        onClick = onDownload,
                        enabled = !downloadsBusy,
                        leadingIcon = Icons.Rounded.Download,
                        height = YatraLayout.buttonHeightCompact,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadedStamp(
    sizeKb: Long,
    label: String? = null
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.stamp),
        color = YatraColors.successContainer,
        border = BorderStroke(YatraStroke.hairline, YatraColors.success.copy(alpha = 0.28f)),
        modifier = Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = YatraColors.success,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (label != null) "$label · ${sizeKb}KB" else "${sizeKb}KB",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.5.sp,
                color = YatraColors.onSuccessContainer,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OfflinePackDetail(
    openMeta: OfflinePackMeta,
    context: Context,
    tts: TtsManager,
    onBack: () -> Unit
) {
    val items: List<OfflinePackItem> = remember(openMeta.id) { OfflinePackManager.loadPackItems(context, openMeta.id) }

    Column(modifier = Modifier.fillMaxSize()) {
        YatraTopBar(
            title = openMeta.title,
            subtitleGu = openMeta.titleGu,
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 16.dp),
                modifier = Modifier
                    .widthIn(max = YatraLayout.maxContentWidth)
                    .fillMaxWidth()
            ) {
                item(key = "pack_detail_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            YatraEyebrow("Offline pack · ${items.size} entries")
                            DownloadedStamp(sizeKb = OfflinePackManager.getPackSizeKb(context, openMeta.id))
                        }
                        Text(
                            text = openMeta.description,
                            fontFamily = ReadingSerif,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        YatraRouteRule(modifier = Modifier.padding(top = 2.dp))
                    }
                }
                if (items.isEmpty()) {
                    item(key = "pack_detail_empty") {
                        YatraEmptyState(
                            icon = Icons.Outlined.CloudOff,
                            title = "This pack has no items yet",
                            subtitleGu = "પેક ફરીથી ડાઉનલોડ કરવાનો પ્રયાસ કરો.",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    itemsIndexed(
                        items = items,
                        key = { index, item -> "${openMeta.id}_${index}_${item.word}" }
                    ) { index, item ->
                        OfflineVocabularyRow(
                            index = index + 1,
                            item = item,
                            onSpeak = { tts.speak(item.word) }
                        )
                    }
                }
                item(key = "pack_detail_bottom_spacer") { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun OfflineVocabularyRow(
    index: Int,
    item: OfflinePackItem,
    onSpeak: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontFamily = EditorialSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.width(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.word,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 21.sp,
                    lineHeight = 25.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.gujarati.isNotBlank()) {
                    GujaratiText(
                        text = item.gujarati,
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (item.exampleEn.isNotBlank()) {
                    Text(
                        text = item.exampleEn,
                        fontFamily = ReadingSerif,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            SpeakerIconButton(onClick = onSpeak)
        }
        HorizontalDivider(color = YatraColors.hairlineBorder)
    }
}
