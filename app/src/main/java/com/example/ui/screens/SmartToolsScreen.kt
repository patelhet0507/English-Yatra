package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.rememberTtsManager
import com.example.data.curriculum.StoriesAndClinicData
import com.example.ui.components.GujaratiText
import com.example.ui.components.SpeakerIconButton
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraFilterChip
import com.example.ui.components.YatraMotion
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraSegmentedControl
import com.example.ui.components.YatraTextField
import com.example.ui.components.YatraTopBar
import com.example.ui.components.rememberPrefersReducedMotion
import com.example.ui.components.shimmerPlaceholder
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.ReadingSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke
import com.example.ui.viewmodel.PolishUiState
import com.example.ui.viewmodel.SmartToolsViewModel
import com.example.ui.viewmodel.TextToolState

@Composable
fun SmartToolsScreen(
    smartViewModel: SmartToolsViewModel,
    initialTab: Int = 0, // 0: Photo Translator, 1: Email & Message Writer
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    val reducedMotion = rememberPrefersReducedMotion()

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Smart AI Tools",
                subtitleGu = "ફોટો ટ્રાન્સલેટર અને ઈમેલ રાઈટર",
                onBack = onBack,
                backTestTag = "smart_tools_back_button",
                leadingIcon = Icons.Rounded.AutoAwesome
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth)
                        .fillMaxSize()
                ) {
                    YatraSegmentedControl(
                        options = listOf("Photo Translator", "Email & Reply"),
                        selectedIndex = activeTab,
                        onSelect = { activeTab = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = YatraLayout.screenHorizontal, vertical = 10.dp)
                    )

                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                fadeIn(tween(YatraMotion.DurationFast)) togetherWith fadeOut(tween(YatraMotion.DurationFast))
                            }
                        },
                        label = "smart_tools_tab",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        if (tab == 0) {
                            PhotoTranslatorTab(smartViewModel)
                        } else {
                            MessageWriterTab(smartViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolMasthead(
    eyebrow: String,
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        YatraEyebrow(eyebrow)
        Text(
            text = title,
            fontFamily = EditorialSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.2).sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ToolProgressCard(
    eyebrow: String,
    messageGu: String
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            YatraEyebrow(eyebrow)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(11.dp)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .shimmerPlaceholder()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .shimmerPlaceholder()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(11.dp)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .shimmerPlaceholder()
            )
            GujaratiText(
                text = messageGu,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ToolErrorNotice(message: String) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = YatraColors.destructiveContainer,
        border = BorderStroke(YatraStroke.hairline, YatraColors.destructive.copy(alpha = 0.35f)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = YatraColors.destructive,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = YatraColors.onDestructiveContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PhotoTranslatorTab(smartViewModel: SmartToolsViewModel) {
    val context = LocalContext.current
    val tts = rememberTtsManager()
    val photoState by smartViewModel.photoState.collectAsStateWithLifecycle()
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var question by remember { mutableStateOf("") }

    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = BitmapFactory.decodeStream(stream)
                    if (raw != null) {
                        val maxSide = 1024
                        val ratio = minOf(maxSide.toFloat() / raw.width, maxSide.toFloat() / raw.height, 1f)
                        selectedBitmap = if (ratio < 1f) {
                            Bitmap.createScaledBitmap(raw, (raw.width * ratio).toInt().coerceAtLeast(1), (raw.height * ratio).toInt().coerceAtLeast(1), true)
                        } else raw
                        smartViewModel.resetPhoto()
                    }
                }
            }
        }
    }

    val takeSnapshot = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            selectedBitmap = bmp
            smartViewModel.resetPhoto()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YatraLayout.screenHorizontal)
                .padding(top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ToolMasthead(
                eyebrow = "Tool 01 · Lens",
                title = "Photo Translator",
                subtitle = "Read any page, board or notice with Mitra AI."
            )

            Surface(
                shape = RoundedCornerShape(YatraRadius.card),
                color = YatraColors.tealWash,
                border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    GujaratiText(
                        text = "પુસ્તકનું પાનું, બોર્ડ, મેનૂ કે નોટ્સનો ફોટો પસંદ કરો — Mitra AI તેનો ગુજરાતી અર્થ અને વ્યાકરણ સમજાવશે.",
                        fontSize = 13.5.sp,
                        color = YatraColors.onInfoContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                YatraPrimaryButton(
                    text = "Gallery",
                    onClick = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    leadingIcon = Icons.Rounded.PhotoLibrary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pick_photo_button")
                )
                YatraSecondaryButton(
                    text = "Camera",
                    onClick = { takeSnapshot.launch(null) },
                    leadingIcon = Icons.Rounded.CameraAlt,
                    height = YatraLayout.buttonHeightPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("take_photo_button")
                )
            }

            val bitmap = selectedBitmap
            if (bitmap != null) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    YatraEyebrow("Selected page")
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Selected photo for translation",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp)
                                .height(210.dp)
                                .clip(RoundedCornerShape(YatraRadius.chip))
                        )
                    }
                }
            }

            YatraTextField(
                value = question,
                onValueChange = { question = it },
                label = "Optional question (e.g. Explain this notice)",
                leadingIcon = Icons.Rounded.HelpOutline,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            YatraPrimaryButton(
                text = "Translate & Explain",
                onClick = { selectedBitmap?.let { smartViewModel.analyzePhoto(it, question) } },
                enabled = selectedBitmap != null,
                loading = photoState is TextToolState.Loading,
                loadingText = "Translating...",
                leadingIcon = Icons.Rounded.AutoAwesome,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analyze_photo_button")
            )

            if (photoState is TextToolState.Loading) {
                ToolProgressCard(
                    eyebrow = "Mitra is reading your page",
                    messageGu = "ફોટો વંચાય છે… થોડી વાર લાગશે."
                )
            }

            when (val st = photoState) {
                is TextToolState.Success -> {
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    YatraEyebrow("Mitra's reading")
                                    Text(
                                        text = "AI Explanation",
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 24.sp,
                                        lineHeight = 28.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                SpeakerIconButton(
                                    onClick = { tts.speak(st.text.take(300)) },
                                    contentDescription = "Listen to AI explanation"
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(YatraColors.hairlineBorder)
                            )
                            Text(
                                text = st.text,
                                fontFamily = ReadingSerif,
                                fontSize = 15.5.sp,
                                lineHeight = 25.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                is TextToolState.Error -> ToolErrorNotice(st.message)
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MessageWriterTab(smartViewModel: SmartToolsViewModel) {
    val context = LocalContext.current
    val tts = rememberTtsManager()
    val polishState by smartViewModel.polishState.collectAsStateWithLifecycle()

    var selectedTemplate by remember { mutableStateOf(StoriesAndClinicData.messageTemplates.first()) }
    var draft by remember { mutableStateOf(selectedTemplate.starterDraft) }
    var tone by remember { mutableStateOf("Formal & Polite") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = YatraLayout.maxContentWidth)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = YatraLayout.screenHorizontal)
                .padding(top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ToolMasthead(
                eyebrow = "Tool 02 · Correspondence",
                title = "Email & Message Writer",
                subtitle = "Turn a rough English or Hinglish draft into a polished message."
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YatraEyebrow("Step 01 · Choose a template")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(StoriesAndClinicData.messageTemplates, key = { it.id }) { tpl ->
                        YatraFilterChip(
                            text = "${tpl.emoji} ${tpl.title}",
                            selected = selectedTemplate.id == tpl.id,
                            onClick = {
                                selectedTemplate = tpl
                                draft = tpl.starterDraft
                                smartViewModel.resetPolish()
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    GujaratiText(
                        text = selectedTemplate.titleGu,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedTemplate.placeholderPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                YatraEyebrow("Step 02 · Pick a tone")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("Formal & Polite", "Friendly", "Short & Direct").forEach { option ->
                        YatraFilterChip(
                            text = option,
                            selected = tone == option,
                            onClick = { tone = option },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                YatraEyebrow("Step 03 · Write your rough draft")
                YatraTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = "Your rough draft (English or Hinglish)",
                    singleLine = false,
                    minLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writer_draft_input")
                )
            }

            YatraPrimaryButton(
                text = "Polish with AI",
                onClick = { smartViewModel.polishMessage(selectedTemplate.kind, tone, draft) },
                enabled = draft.isNotBlank(),
                loading = polishState is PolishUiState.Loading,
                loadingText = "Polishing...",
                leadingIcon = Icons.Rounded.AutoAwesome,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("writer_polish_button")
            )

            if (polishState is PolishUiState.Loading) {
                ToolProgressCard(
                    eyebrow = "Mitra is polishing your words",
                    messageGu = "તમારો ડ્રાફ્ટ સુધારવામાં આવી રહ્યો છે…"
                )
            }

            when (val st = polishState) {
                is PolishUiState.Success -> {
                    val res = st.result
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.card),
                        color = YatraColors.successContainer,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.success.copy(alpha = 0.45f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    YatraEyebrow(
                                        text = "Polished with Mitra",
                                        color = YatraColors.success,
                                        markerColor = YatraColors.success
                                    )
                                    Text(
                                        text = "Ready to send",
                                        fontFamily = EditorialSerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 24.sp,
                                        lineHeight = 28.sp,
                                        color = YatraColors.onSuccessContainer
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Polished successfully",
                                    tint = YatraColors.success,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            if (res.subject.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "SUBJECT",
                                        style = YatraEyebrowStyle,
                                        color = YatraColors.success
                                    )
                                    Text(
                                        text = res.subject,
                                        fontFamily = ReadingSerif,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp,
                                        lineHeight = 22.sp,
                                        color = YatraColors.onSuccessContainer
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(YatraColors.success.copy(alpha = 0.24f))
                            )
                            Text(
                                text = res.polishedEnglish,
                                fontFamily = ReadingSerif,
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                color = YatraColors.onSuccessContainer
                            )
                            if (res.tipGujarati.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(YatraRadius.chip),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                    shadowElevation = 0.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    GujaratiText(
                                        text = "💡 ${res.tipGujarati}",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SpeakerIconButton(
                                    onClick = { tts.speak(res.polishedEnglish) },
                                    contentDescription = "Listen to polished message",
                                    tint = YatraColors.success
                                )
                                YatraSecondaryButton(
                                    text = "Share / Send",
                                    onClick = {
                                        val shareBody = if (res.subject.isNotBlank()) "Subject: ${res.subject}\n\n${res.polishedEnglish}" else res.polishedEnglish
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareBody)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Send message"))
                                    },
                                    leadingIcon = Icons.Rounded.Share,
                                    height = YatraLayout.buttonHeightCompact,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                is PolishUiState.Error -> ToolErrorNotice(st.message)
                else -> Unit
            }
        }
    }
}
