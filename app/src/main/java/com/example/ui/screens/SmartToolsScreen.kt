package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SuccessContainer
import com.example.ui.viewmodel.PolishUiState
import com.example.ui.viewmodel.SmartToolsViewModel
import com.example.ui.viewmodel.TextToolState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartToolsScreen(
    smartViewModel: SmartToolsViewModel,
    initialTab: Int = 0, // 0: Photo Translator, 1: Email & Message Writer
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Smart AI Tools", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("ફોટો ટ્રાન્સલેટર અને ઈમેલ રાઈટર", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("smart_tools_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Photo Translator") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Email & Reply") })
        }

        if (activeTab == 0) {
            PhotoTranslatorTab(smartViewModel)
        } else {
            MessageWriterTab(smartViewModel)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            GujaratiText(
                "પુસ્તકનું પાનું, બોર્ડ, મેનૂ કે નોટ્સનો ફોટો પસંદ કરો — Mitra AI તેનો ગુજરાતી અર્થ અને વ્યાકરણ સમજાવશે.",
                fontSize = 14.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("pick_photo_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Gallery")
                }
                OutlinedButton(
                    onClick = { takeSnapshot.launch(null) },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("take_photo_button")
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Camera")
                }
            }

            if (selectedBitmap != null) {
                Image(
                    bitmap = selectedBitmap!!.asImageBitmap(),
                    contentDescription = "Selected photo for translation",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            }

            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                label = { Text("Optional question (e.g. Explain this notice)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { selectedBitmap?.let { smartViewModel.analyzePhoto(it, question) } },
                enabled = selectedBitmap != null && photoState !is TextToolState.Loading,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("analyze_photo_button")
            ) {
                if (photoState is TextToolState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Translate & Explain")
                }
            }

            when (val st = photoState) {
                is TextToolState.Success -> {
                    Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("AI Explanation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                SpeakerIconButton(onClick = { tts.speak(st.text.take(300)) })
                            }
                            Text(st.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is TextToolState.Error -> {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                        Text(st.message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                    }
                }
                else -> Unit
            }
        }
    }
}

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
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Choose a Template", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(StoriesAndClinicData.messageTemplates, key = { it.id }) { tpl ->
                    FilterChip(
                        selected = selectedTemplate.id == tpl.id,
                        onClick = {
                            selectedTemplate = tpl
                            draft = tpl.starterDraft
                            smartViewModel.resetPolish()
                        },
                        label = { Text("${tpl.emoji} ${tpl.title}") }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Formal & Polite", "Friendly", "Short & Direct").forEach { option ->
                    FilterChip(
                        selected = tone == option,
                        onClick = { tone = option },
                        label = { Text(option) }
                    )
                }
            }

            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Your rough draft (English or Hinglish)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("writer_draft_input")
            )

            Button(
                onClick = { smartViewModel.polishMessage(selectedTemplate.kind, tone, draft) },
                enabled = draft.isNotBlank() && polishState !is PolishUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("writer_polish_button")
            ) {
                if (polishState is PolishUiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Polish with AI")
                }
            }

            when (val st = polishState) {
                is PolishUiState.Success -> {
                    val res = st.result
                    Surface(shape = RoundedCornerShape(18.dp), color = SuccessContainer, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (res.subject.isNotBlank()) {
                                Text("Subject: ${res.subject}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                            Text(res.polishedEnglish, style = MaterialTheme.typography.bodyLarge)
                            if (res.tipGujarati.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface) {
                                    GujaratiText("💡 ${res.tipGujarati}", fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SpeakerIconButton(onClick = { tts.speak(res.polishedEnglish) })
                                OutlinedButton(onClick = {
                                    val shareBody = if (res.subject.isNotBlank()) "Subject: ${res.subject}\n\n${res.polishedEnglish}" else res.polishedEnglish
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareBody)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Send message"))
                                }) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share / Send")
                                }
                            }
                        }
                    }
                }
                is PolishUiState.Error -> {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                        Text(st.message, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                    }
                }
                else -> Unit
            }
        }
    }
}
