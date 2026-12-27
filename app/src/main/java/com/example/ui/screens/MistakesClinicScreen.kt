package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.rememberTtsManager
import com.example.data.curriculum.StoriesAndClinicData
import com.example.ui.components.GujaratiText
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistakesClinicScreen(
    onAwardXp: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val tts = rememberTtsManager()
    val items = StoriesAndClinicData.mistakesClinic
    var idx by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }

    if (done) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("Mistakes Clinic", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🎯", fontSize = 56.sp)
                    Text("Clinic Complete!", fontFamily = FredokaDisplay, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    GujaratiText("તમે $correctCount / ${items.size} સામાન્ય ભૂલો સુધારી લીધી! (+20 XP & +5 Gems)")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = {
                            idx = 0; selected = null; correctCount = 0; done = false
                        }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Practice Again")
                        }
                        Button(onClick = onBack) { Text("Done") }
                    }
                }
            }
        }
        return
    }

    val item = items[idx]
    val answered = selected != null
    val isRight = selected == item.correctOption

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Mistakes Clinic", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("સામાન્ય ગુજરાતી-અંગ્રેજી ભૂલો સુધારો (${idx + 1}/${items.size})", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("clinic_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )
        LinearProgressIndicator(
            progress = { (idx + 1).toFloat() / items.size.toFloat() },
            modifier = Modifier.fillMaxWidth().height(6.dp)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        item.category,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("COMMON MISTAKE", style = MaterialTheme.typography.labelSmall, color = HeartCoral, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = HeartCoral)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                item.wrongSentence,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (answered) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                        if (answered) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    item.rightSentence,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { tts.speak(item.rightSentence) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen correct sentence", tint = SuccessGreen)
                                }
                            }
                        }
                    }
                }

                GujaratiText(item.promptGu, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                item.options.forEach { option ->
                    val chosen = selected == option
                    val correctOpt = option == item.correctOption
                    val bg = when {
                        answered && correctOpt -> SuccessContainer
                        chosen && !correctOpt -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val border = when {
                        answered && correctOpt -> SuccessGreen
                        chosen && !correctOpt -> HeartCoral
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    }
                    Surface(
                        onClick = {
                            if (!answered) {
                                selected = option
                                if (option == item.correctOption) correctCount++
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = bg,
                        border = BorderStroke(if (chosen || (answered && correctOpt)) 2.dp else 1.dp, border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(option, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, modifier = Modifier.padding(16.dp))
                    }
                }

                if (answered) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isRight) SuccessContainer else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GujaratiText(
                            (if (isRight) "શાબાશ! " else "યાદ રાખો: ") + item.explanationGu,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Button(
                        onClick = {
                            if (idx < items.lastIndex) {
                                idx++
                                selected = null
                            } else {
                                onAwardXp()
                                done = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text(if (idx < items.lastIndex) "Next Mistake" else "Finish Clinic")
                    }
                }
            }
        }
    }
}
