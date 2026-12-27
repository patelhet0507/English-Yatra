package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ADMIN_EMAIL
import com.example.core.AppUpdateManager
import com.example.core.isCurrentUserAdmin
import com.example.data.model.AppUpdateConfig
import com.example.data.model.ContentReport
import com.example.data.model.CurriculumOverride
import com.example.data.model.LeaderboardEntry
import com.example.ui.components.GujaratiText
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraGhostButton
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraLayout

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    leaderboardCount: Int,
    overrides: List<CurriculumOverride>,
    reports: List<ContentReport>,
    leaderboard: List<LeaderboardEntry>,
    updateConfig: AppUpdateConfig? = null,
    onPublishAppUpdate: (
        versionCode: Long,
        versionName: String,
        title: String,
        titleGu: String,
        notesEn: String,
        notesGu: String,
        downloadUrl: String,
        forceUpdate: Boolean,
        contentRevision: Long
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onPublishOverride: (kind: String, title: String, gujaratiTitle: String, levelIndex: Int, body: String, gujaratiBody: String) -> Unit,
    onDeleteOverride: (id: String) -> Unit,
    onResolveReport: (id: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    if (!isAdmin || !isCurrentUserAdmin()) {
        YatraAtmosphericBackground {
            Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Admin Studio",
                onBack = onBack,
                backTestTag = "admin_locked_back_button"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                YatraCard(
                    shape = RoundedCornerShape(24.dp),
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            "Access Denied",
                            fontFamily = FredokaDisplay,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            "Admin Studio is strictly locked to the owner account ($ADMIN_EMAIL). Please sign in with that account to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
        }
        return
    }

    var kind by remember { mutableStateOf("announcement") }
    var title by remember { mutableStateOf("") }
    var titleGu by remember { mutableStateOf("") }
    var levelIdx by remember { mutableIntStateOf(0) }
    var body by remember { mutableStateOf("") }
    var bodyGu by remember { mutableStateOf("") }

    var updVersionName by remember(updateConfig?.latestVersionName) {
        mutableStateOf(updateConfig?.latestVersionName?.takeIf { it.isNotBlank() } ?: "1.1.0")
    }
    var updVersionCode by remember(updateConfig?.latestVersionCode) {
        mutableStateOf(((updateConfig?.latestVersionCode ?: AppUpdateManager.installedVersionCode.toLong()) + 1L).toString())
    }
    var updTitle by remember(updateConfig?.title) { mutableStateOf(updateConfig?.title?.ifBlank { "New Update Available" } ?: "New Update Available") }
    var updTitleGu by remember(updateConfig?.titleGu) { mutableStateOf(updateConfig?.titleGu?.ifBlank { "નવું અપડેટ ઉપલબ્ધ છે" } ?: "નવું અપડેટ ઉપલબ્ધ છે") }
    var updNotesEn by remember { mutableStateOf("") }
    var updNotesGu by remember { mutableStateOf("") }
    var updUrl by remember(updateConfig?.downloadUrl) {
        val existing = updateConfig?.downloadUrl.orEmpty()
        mutableStateOf(if (AppUpdateManager.isEphemeralPreviewUrl(existing)) "" else existing)
    }
    var updForce by remember(updateConfig?.forceUpdate) { mutableStateOf(updateConfig?.forceUpdate ?: false) }

    val openReports = remember(reports) { reports.filter { it.status == "open" } }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Admin Studio",
                subtitleGu = "પાઠ, અપડેટ્સ અને રિપોર્ટ્સ મેનેજ કરો",
                onBack = onBack,
                backTestTag = "admin_back_button",
                leadingIcon = Icons.Rounded.AdminPanelSettings
            )

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminStatTile("Learners", "${maxOf(leaderboardCount, leaderboard.size)}", Modifier.weight(1f))
                        AdminStatTile("Published", "${overrides.size}", Modifier.weight(1f))
                        AdminStatTile("Open Reports", "${openReports.size}", Modifier.weight(1f))
                    }
                }

                item {
                    YatraCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Publish App Update (Live)",
                                    fontFamily = FredokaDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Installed: v${AppUpdateManager.installedVersionName} (#${AppUpdateManager.installedVersionCode}) • Live cloud: " +
                                    (updateConfig?.let { "v${it.latestVersionName} (#${it.latestVersionCode}, ${it.publishedBy.ifBlank { "Cloud" }})" } ?: "Checking GitHub Releases") +
                                    "\nAPK updates are detected automatically from github.com/patelhet0507/English-Yatra/releases on every push. Use this panel only for live content notices or forced prompts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = updVersionName,
                                    onValueChange = { updVersionName = it },
                                    label = { Text("Version Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = updVersionCode,
                                    onValueChange = { updVersionCode = it.filter(Char::isDigit) },
                                    label = { Text("Build #") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                            OutlinedTextField(
                                value = updTitle,
                                onValueChange = { updTitle = it },
                                label = { Text("Update Headline (English)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = updTitleGu,
                                onValueChange = { updTitleGu = it },
                                label = { Text("Update Headline (ગુજરાતી)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = updNotesEn,
                                onValueChange = { updNotesEn = it },
                                label = { Text("What's New (English)") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = updNotesGu,
                                onValueChange = { updNotesGu = it },
                                label = { Text("નવા ફેરફારો (ગુજરાતી)") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = updUrl,
                                onValueChange = { updUrl = it },
                                label = { Text("Public HTTPS APK / Release URL (Optional)") },
                                placeholder = { Text("https://github.com/.../releases/latest") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            val isPreviewLink = remember(updUrl) { AppUpdateManager.isEphemeralPreviewUrl(updUrl) }
                            Text(
                                text = if (isPreviewLink) {
                                    "Warning: AI Studio preview links (ais-pre / ais-dev) often show \"not available\" to users. Use a public GitHub Releases, Google Drive, or Firebase Hosting HTTPS link instead, or leave empty."
                                } else {
                                    "Paste a public HTTPS APK download link (e.g., GitHub Releases or Google Drive). Leave blank to push a live in-app notice without opening a browser."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isPreviewLink) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (updUrl.isNotBlank()) {
                                YatraGhostButton(
                                    text = "Clear URL (In-app sync only)",
                                    onClick = { updUrl = "" }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Required Update Prompt", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("Hide \"Maybe Later\" when build number is higher", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = updForce, onCheckedChange = { updForce = it })
                            }
                            YatraPrimaryButton(
                                text = "Publish App Update Live",
                                onClick = {
                                    val code = updVersionCode.toLongOrNull() ?: (AppUpdateManager.installedVersionCode + 1L)
                                    val nextRev = (updateConfig?.contentRevision ?: 0L) + 1L
                                    onPublishAppUpdate(
                                        code,
                                        updVersionName.trim(),
                                        updTitle.trim(),
                                        updTitleGu.trim(),
                                        updNotesEn.trim(),
                                        updNotesGu.trim(),
                                        updUrl.trim(),
                                        updForce,
                                        nextRev
                                    )
                                    updNotesEn = ""
                                    updNotesGu = ""
                                },
                                enabled = updVersionName.isNotBlank() && updTitle.isNotBlank(),
                                leadingIcon = Icons.Rounded.RocketLaunch,
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_publish_app_update_button")
                            )
                        }
                    }
                }

                item {
                    YatraCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Publish Curriculum Update",
                                fontFamily = FredokaDisplay,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("announcement", "lesson", "vocab").forEach { option ->
                                    FilterChip(
                                        selected = kind == option,
                                        onClick = { kind = option },
                                        label = { Text(option.replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("English Title") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_title_input")
                            )
                            OutlinedTextField(
                                value = titleGu,
                                onValueChange = { titleGu = it },
                                label = { Text("Gujarati Title (ગુજરાતી શીર્ષક)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                (0..5).forEach { lvl ->
                                    FilterChip(
                                        selected = levelIdx == lvl,
                                        onClick = { levelIdx = lvl },
                                        label = { Text("L$lvl") }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = body,
                                onValueChange = { body = it },
                                label = { Text("English Content") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bodyGu,
                                onValueChange = { bodyGu = it },
                                label = { Text("Gujarati Content") },
                                minLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            YatraPrimaryButton(
                                text = "Publish to All Learners",
                                onClick = {
                                    onPublishOverride(kind, title.trim(), titleGu.trim(), levelIdx, body.trim(), bodyGu.trim())
                                    title = ""
                                    titleGu = ""
                                    body = ""
                                    bodyGu = ""
                                },
                                enabled = title.isNotBlank() && body.isNotBlank(),
                                leadingIcon = Icons.Rounded.Publish,
                                height = YatraLayout.buttonHeightCompact,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_publish_button")
                            )
                        }
                    }
                }

                item {
                    Text(
                        "Published Updates (${overrides.size})",
                        fontFamily = FredokaDisplay,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (overrides.isEmpty()) {
                    item {
                        Text("No overrides published yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(overrides, key = { it.id.ifBlank { it.title } }) { ov ->
                        YatraCard(
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(14.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${ov.kind.uppercase()} • Level ${ov.levelIndex}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(ov.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (ov.gujaratiTitle.isNotBlank()) {
                                        GujaratiText(ov.gujaratiTitle, fontSize = 12.sp)
                                    }
                                    Text(ov.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteOverride(ov.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete update", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Content Reports (${reports.size})",
                        fontFamily = FredokaDisplay,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (reports.isEmpty()) {
                    item {
                        Text("No reports submitted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(reports, key = { it.id.ifBlank { "${it.reporterId}_${it.reason}" } }) { rep ->
                        val resolved = rep.status == "resolved"
                        YatraCard(
                            shape = RoundedCornerShape(18.dp),
                            containerColor = if (resolved) SuccessContainer else MaterialTheme.colorScheme.surface,
                            borderColor = if (resolved) SuccessGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.72f),
                            contentPadding = PaddingValues(14.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${rep.contentType} • ${rep.contentId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(rep.reason, style = MaterialTheme.typography.bodyMedium)
                                }
                                if (resolved) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Resolved", tint = SuccessGreen, modifier = Modifier.size(22.dp))
                                } else {
                                    YatraSecondaryButton(
                                        text = "Resolve",
                                        onClick = { onResolveReport(rep.id) }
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
}

@Composable
private fun AdminStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    YatraCard(
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        contentPadding = PaddingValues(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = TabularMetricStyle, fontSize = 22.sp)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
