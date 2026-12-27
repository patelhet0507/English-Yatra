package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ApkDownloadState
import com.example.core.AppUpdateManager
import com.example.core.GitHubReleaseUpdater
import com.example.data.model.AppUpdateConfig
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryBright
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AppUpdateDialog(
    config: AppUpdateConfig,
    isBuildUpdate: Boolean,
    downloadState: ApkDownloadState = ApkDownloadState.Idle,
    onUpdateNow: () -> Unit,
    onGrantInstallPermission: () -> Unit = {},
    onInstallApk: () -> Unit = {},
    onOpenReleasesPage: () -> Unit = {},
    onLater: () -> Unit
) {
    val isDownloading = downloadState is ApkDownloadState.Downloading
    val isMandatory = isBuildUpdate && config.forceUpdate
    val hasLink = AppUpdateManager.hasPublicDownloadUrl(config.downloadUrl)
    val isDirectApk = isBuildUpdate && GitHubReleaseUpdater.isDirectApkUrl(config.downloadUrl)
    val isGitHub = config.publishedBy == GitHubReleaseUpdater.SOURCE_LABEL
    val canDismiss = !isMandatory && !isDownloading

    val reducedMotion = rememberPrefersReducedMotion()
    val scale = remember { Animatable(if (reducedMotion) 1f else 0.90f) }
    val alpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            launch { scale.animateTo(1f, animationSpec = YatraMotion.SnappySpring) }
            launch { alpha.animateTo(1f, animationSpec = tween(YatraMotion.DurationFast)) }
        }
    }

    Dialog(
        onDismissRequest = { if (canDismiss) onLater() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = canDismiss,
            dismissOnClickOutside = canDismiss
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YatraSpacing.xl, vertical = YatraSpacing.md),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.dialog),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                shadowElevation = YatraElevation.modal,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header banner with optional dismiss control
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(TealPrimary, TealPrimaryBright)))
                            .padding(vertical = 22.dp, horizontal = 20.dp)
                    ) {
                        if (canDismiss) {
                            YatraCircularIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Dismiss update prompt",
                                onClick = onLater,
                                tint = Color.White,
                                containerColor = Color.White.copy(alpha = 0.18f),
                                borderColor = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier.size(62.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when {
                                            downloadState is ApkDownloadState.ReadyToInstall -> Icons.Rounded.InstallMobile
                                            isDownloading -> Icons.Rounded.Download
                                            isBuildUpdate -> Icons.Rounded.RocketLaunch
                                            else -> Icons.Rounded.Sync
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = config.title.ifBlank { if (isBuildUpdate) "New Update Available" else "Live Content Update" },
                                fontFamily = FredokaDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            if (config.titleGu.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                GujaratiText(
                                    text = config.titleGu,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (isGitHub) {
                                Spacer(Modifier.height(8.dp))
                                YatraPillBadge(
                                    text = if (isDirectApk) "GitHub Releases • Direct APK" else "GitHub Releases",
                                    containerColor = Color.White.copy(alpha = 0.22f),
                                    contentColor = Color.White
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Version comparison pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                .padding(vertical = 10.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "v${AppUpdateManager.installedVersionName} (#${AppUpdateManager.installedVersionCode})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = SaffronSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            YatraPillBadge(
                                text = if (isBuildUpdate) "v${config.latestVersionName} (#${config.latestVersionCode})"
                                else "Rev #${config.contentRevision}",
                                containerColor = SaffronSecondary.copy(alpha = 0.16f),
                                contentColor = SaffronSecondary
                            )
                        }

                        if (config.releaseNotesEn.isNotBlank() || config.releaseNotesGu.isNotBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "What's New",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (config.releaseNotesEn.isNotBlank()) {
                                    Text(
                                        text = config.releaseNotesEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 6
                                    )
                                }
                                if (config.releaseNotesGu.isNotBlank()) {
                                    GujaratiText(
                                        text = config.releaseNotesGu,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        when (downloadState) {
                            is ApkDownloadState.Downloading -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Downloading APK...",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (downloadState.progressPercent >= 0) "${downloadState.progressPercent}%"
                                            else formatMb(downloadState.downloadedBytes),
                                            style = TabularMetricStyle,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (downloadState.progressPercent >= 0) {
                                        AnimatedProgressBar(
                                            progress = downloadState.progressPercent / 100f,
                                            height = 8.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                    }
                                    if (downloadState.totalBytes > 0L) {
                                        Text(
                                            text = "${formatMb(downloadState.downloadedBytes)} / ${formatMb(downloadState.totalBytes)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            is ApkDownloadState.NeedsInstallPermission -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Security,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "APK downloaded! Allow \"Install unknown apps\" once for English Yatra, then come back to complete installation.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            is ApkDownloadState.ReadyToInstall -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Update v${downloadState.versionName} is downloaded and ready. Tap Install to open Android's installer.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is ApkDownloadState.Error -> {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = downloadState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            ApkDownloadState.Idle -> {
                                if (isBuildUpdate && !hasLink) {
                                    Text(
                                        text = "No APK asset is attached yet. Live content will sync now.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Primary & secondary actions using unified YatraButtons
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (downloadState) {
                                is ApkDownloadState.Downloading -> {
                                    YatraPrimaryButton(
                                        text = "Downloading Update...",
                                        onClick = {},
                                        enabled = false,
                                        loading = true,
                                        loadingText = "Downloading Update...",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_downloading_button")
                                    )
                                }
                                is ApkDownloadState.NeedsInstallPermission -> {
                                    YatraAccentButton(
                                        text = "Allow Installs & Continue",
                                        onClick = onGrantInstallPermission,
                                        leadingIcon = Icons.Rounded.Security,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_grant_install_button")
                                    )
                                }
                                is ApkDownloadState.ReadyToInstall -> {
                                    YatraAccentButton(
                                        text = "Install Update Now",
                                        onClick = onInstallApk,
                                        leadingIcon = Icons.Rounded.InstallMobile,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_install_button")
                                    )
                                }
                                is ApkDownloadState.Error -> {
                                    YatraAccentButton(
                                        text = "Retry Download",
                                        onClick = onUpdateNow,
                                        leadingIcon = Icons.Rounded.Refresh,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_retry_button")
                                    )
                                    YatraSecondaryButton(
                                        text = "Open GitHub Releases",
                                        onClick = onOpenReleasesPage,
                                        leadingIcon = Icons.Rounded.OpenInBrowser,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_open_releases_button")
                                    )
                                }
                                ApkDownloadState.Idle -> {
                                    YatraAccentButton(
                                        text = when {
                                            isDirectApk -> "Download & Install"
                                            isBuildUpdate && hasLink -> "Open Release"
                                            isBuildUpdate -> "Sync Updates Now"
                                            else -> "Apply Live Update"
                                        },
                                        onClick = onUpdateNow,
                                        leadingIcon = when {
                                            isDirectApk -> Icons.Rounded.Download
                                            hasLink && isBuildUpdate -> Icons.Rounded.OpenInBrowser
                                            else -> Icons.Rounded.Sync
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_now_button")
                                    )
                                }
                            }

                            if (canDismiss) {
                                YatraGhostButton(
                                    text = "Maybe Later",
                                    onClick = onLater,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("app_update_later_button")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMb(bytes: Long): String {
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
