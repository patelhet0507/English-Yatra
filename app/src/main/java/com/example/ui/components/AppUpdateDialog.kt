package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.ApkDownloadState
import com.example.core.AppUpdateManager
import com.example.core.GitHubReleaseUpdater
import com.example.data.model.AppUpdateConfig
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryDark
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
    onCancelDownload: () -> Unit = {},
    onRedownload: () -> Unit = onUpdateNow,
    onGrantInstallPermission: () -> Unit = {},
    onInstallApk: () -> Unit = {},
    onOpenReleasesPage: () -> Unit = {},
    onLater: () -> Unit
) {
    val context = LocalContext.current
    val isDownloading = downloadState is ApkDownloadState.Downloading
    val isVerifying = downloadState is ApkDownloadState.Verifying
    val isBusy = isDownloading || isVerifying
    val isMandatory = isBuildUpdate && config.forceUpdate
    val hasLink = AppUpdateManager.hasPublicDownloadUrl(config.downloadUrl)
    val isDirectApk = isBuildUpdate && GitHubReleaseUpdater.isDirectApkUrl(config.downloadUrl)
    val isGitHub = config.publishedBy == GitHubReleaseUpdater.SOURCE_LABEL
    val canDismiss = !isMandatory && !isBusy

    val expectedSizeBytes = remember(config.latestVersionName, downloadState) {
        when (downloadState) {
            is ApkDownloadState.ReadyToInstall -> downloadState.fileSizeBytes
            is ApkDownloadState.NeedsInstallPermission -> downloadState.fileSizeBytes
            is ApkDownloadState.Downloading -> if (downloadState.totalBytes > 0L) downloadState.totalBytes
            else AppUpdateManager.getExpectedApkSize(context, config.latestVersionName)
            else -> AppUpdateManager.getExpectedApkSize(context, config.latestVersionName)
        }
    }
    val publishedDate = remember(config.latestVersionName) {
        AppUpdateManager.getReleasePublishedDateFormatted(context, config.latestVersionName)
    }

    val reducedMotion = rememberPrefersReducedMotion()
    val scale = remember { Animatable(if (reducedMotion) 1f else 0.92f) }
    val alpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            launch { scale.animateTo(1f, animationSpec = YatraMotion.SnappySpring) }
            launch { alpha.animateTo(1f, animationSpec = tween(YatraMotion.DurationFast)) }
        }
    }

    val headerGradient = remember {
        Brush.linearGradient(listOf(TealPrimaryDark, TealPrimary))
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
                .padding(horizontal = YatraSpacing.lg, vertical = YatraSpacing.md),
            contentAlignment = Alignment.Center
        ) {
            val isDark = YatraColors.isDark
            Surface(
                shape = RoundedCornerShape(YatraRadius.dialog),
                color = YatraColors.elevatedSurface,
                border = BorderStroke(
                    YatraStroke.hairline,
                    if (isDark) YatraColors.borderStrong.copy(alpha = 0.72f) else YatraColors.hairlineBorder
                ),
                shadowElevation = YatraElevation.modal,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .heightIn(max = 680.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // High-contrast deep emerald hero header (never fades into light surface)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerGradient)
                            .padding(top = 20.dp, bottom = 20.dp, start = 20.dp, end = 20.dp)
                    ) {
                        if (canDismiss) {
                            YatraCircularIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Dismiss update prompt",
                                onClick = onLater,
                                tint = Color.White,
                                containerColor = Color.White.copy(alpha = 0.16f),
                                borderColor = Color.White.copy(alpha = 0.28f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .testTag("app_update_close_button")
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (downloadState) {
                                            is ApkDownloadState.ReadyToInstall -> Icons.Rounded.InstallMobile
                                            is ApkDownloadState.NeedsInstallPermission -> Icons.Rounded.Security
                                            is ApkDownloadState.Verifying -> Icons.Rounded.VerifiedUser
                                            is ApkDownloadState.Downloading -> Icons.Rounded.Download
                                            is ApkDownloadState.Error -> Icons.Rounded.ErrorOutline
                                            ApkDownloadState.Idle -> if (isBuildUpdate) Icons.Rounded.RocketLaunch else Icons.Rounded.Sync
                                        },
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = when (downloadState) {
                                    is ApkDownloadState.ReadyToInstall -> "Ready to Install"
                                    is ApkDownloadState.NeedsInstallPermission -> "One Quick Permission"
                                    is ApkDownloadState.Verifying -> "Verifying Package"
                                    is ApkDownloadState.Downloading -> "Downloading Update"
                                    is ApkDownloadState.Error -> "Update Interrupted"
                                    ApkDownloadState.Idle -> config.title.ifBlank {
                                        if (isBuildUpdate) "New Update Available" else "Live Content Update"
                                    }
                                },
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 23.sp,
                                lineHeight = 27.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            if (config.titleGu.isNotBlank() && downloadState is ApkDownloadState.Idle) {
                                Spacer(Modifier.height(3.dp))
                                GujaratiText(
                                    text = config.titleGu,
                                    color = Color.White.copy(alpha = 0.90f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isGitHub) {
                                    YatraPillBadge(
                                        text = if (isDirectApk) "Direct APK" else "GitHub Releases",
                                        containerColor = Color.White.copy(alpha = 0.20f),
                                        contentColor = Color.White
                                    )
                                }
                                if (expectedSizeBytes > 0L) {
                                    YatraPillBadge(
                                        text = formatMb(expectedSizeBytes),
                                        containerColor = Color.White.copy(alpha = 0.20f),
                                        contentColor = Color.White
                                    )
                                }
                                if (publishedDate.isNotBlank()) {
                                    YatraPillBadge(
                                        text = publishedDate,
                                        containerColor = Color.White.copy(alpha = 0.16f),
                                        contentColor = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Scrollable body
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Version comparison bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(YatraRadius.field))
                                .background(YatraColors.mutedSurface)
                                .padding(vertical = 10.dp, horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "v${AppUpdateManager.installedVersionName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            YatraPillBadge(
                                text = if (isBuildUpdate) "v${config.latestVersionName}" else "Rev #${config.contentRevision}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // 3-step visual progress tracker for direct APK updates
                        if (isDirectApk) {
                            UpdateStepTracker(downloadState = downloadState)
                        }

                        // Animated status panel
                        AnimatedContent(
                            targetState = downloadState,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                            },
                            label = "update_status_panel"
                        ) { state ->
                            when (state) {
                                is ApkDownloadState.Downloading -> {
                                    DownloadingProgressCard(state = state)
                                }
                                is ApkDownloadState.Verifying -> {
                                    StatusInfoCard(
                                        title = "Checking APK integrity…",
                                        body = "Making sure the update package is complete and matches English Yatra before opening Android's installer.",
                                        icon = Icons.Rounded.VerifiedUser,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        accentColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                                is ApkDownloadState.NeedsInstallPermission -> {
                                    StatusInfoCard(
                                        title = "Almost done — allow installs once",
                                        body = "Your update (${formatMb(state.fileSizeBytes)}) is already downloaded. Turn on \"Allow from this source\" in Settings, then return here to install.",
                                        icon = Icons.Rounded.Security,
                                        containerColor = YatraColors.clayWash,
                                        accentColor = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                is ApkDownloadState.ReadyToInstall -> {
                                    StatusInfoCard(
                                        title = "Verified & ready (${formatMb(state.fileSizeBytes)})",
                                        body = "English Yatra v${state.versionName} is verified and saved on your device. Tap Install Update Now to finish.",
                                        icon = Icons.Rounded.CheckCircle,
                                        containerColor = YatraColors.successContainer,
                                        accentColor = YatraColors.success
                                    )
                                }
                                is ApkDownloadState.Error -> {
                                    StatusInfoCard(
                                        title = if (state.isPackageInvalid) "Package check failed" else "Download issue",
                                        body = state.message,
                                        icon = Icons.Rounded.ErrorOutline,
                                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
                                        accentColor = MaterialTheme.colorScheme.error
                                    )
                                }
                                ApkDownloadState.Idle -> {
                                    if (config.releaseNotesEn.isNotBlank() || config.releaseNotesGu.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(YatraRadius.field),
                                            color = YatraColors.mutedSurface,
                                            border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "What's new",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (config.releaseNotesEn.isNotBlank()) {
                                                    Text(
                                                        text = config.releaseNotesEn,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        lineHeight = 19.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 8,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (config.releaseNotesGu.isNotBlank()) {
                                                    GujaratiText(
                                                        text = config.releaseNotesGu,
                                                        fontSize = 12.5.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    } else if (isBuildUpdate && !hasLink) {
                                        Text(
                                            text = "No APK file is attached to this release yet. You can check GitHub Releases or sync live lessons now.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.85f))

                    // Grounded action footer — crisp emerald primary + high-contrast secondary/ghost actions
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(YatraColors.mutedSurface.copy(alpha = if (isDark) 0.40f else 0.55f))
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (downloadState) {
                                is ApkDownloadState.Downloading -> {
                                    YatraSecondaryButton(
                                        text = "Cancel Download",
                                        onClick = onCancelDownload,
                                        leadingIcon = Icons.Rounded.Close,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("app_update_cancel_button")
                                    )
                                }
                                is ApkDownloadState.Verifying -> {
                                    YatraPrimaryButton(
                                        text = "Verifying APK...",
                                        onClick = {},
                                        enabled = false,
                                        loading = true,
                                        loadingText = "Verifying APK...",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_verifying_button")
                                    )
                                }
                                is ApkDownloadState.NeedsInstallPermission -> {
                                    YatraPrimaryButton(
                                        text = "Allow Installs in Settings",
                                        onClick = onGrantInstallPermission,
                                        leadingIcon = Icons.Rounded.Security,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_grant_install_button")
                                    )
                                    YatraSecondaryButton(
                                        text = "I Allowed It — Install Now",
                                        onClick = onInstallApk,
                                        leadingIcon = Icons.Rounded.InstallMobile,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_retry_install_after_perm")
                                    )
                                }
                                is ApkDownloadState.ReadyToInstall -> {
                                    YatraSuccessButton(
                                        text = "Install Update Now",
                                        onClick = onInstallApk,
                                        leadingIcon = Icons.Rounded.InstallMobile,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_install_button")
                                    )
                                    YatraGhostButton(
                                        text = "Re-download APK",
                                        onClick = onRedownload,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_redownload_button")
                                    )
                                }
                                is ApkDownloadState.Error -> {
                                    YatraPrimaryButton(
                                        text = "Retry Download",
                                        onClick = onRedownload,
                                        leadingIcon = Icons.Rounded.Refresh,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_retry_button")
                                    )
                                    YatraSecondaryButton(
                                        text = "Download in Browser",
                                        onClick = onOpenReleasesPage,
                                        leadingIcon = Icons.Rounded.OpenInBrowser,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("app_update_open_releases_button")
                                    )
                                }
                                ApkDownloadState.Idle -> {
                                    YatraPrimaryButton(
                                        text = when {
                                            isDirectApk -> "Download & Install"
                                            isBuildUpdate && hasLink -> "Open Release Page"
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
                                    if (isDirectApk) {
                                        YatraSecondaryButton(
                                            text = "Download in Browser",
                                            onClick = onOpenReleasesPage,
                                            leadingIcon = Icons.Rounded.OpenInBrowser,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("app_update_browser_fallback_button")
                                        )
                                    }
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

@Composable
private fun UpdateStepTracker(downloadState: ApkDownloadState) {
    val activeStep = when (downloadState) {
        ApkDownloadState.Idle -> 0
        is ApkDownloadState.Downloading -> 1
        is ApkDownloadState.Verifying -> 2
        is ApkDownloadState.NeedsInstallPermission -> 2
        is ApkDownloadState.ReadyToInstall -> 3
        is ApkDownloadState.Error -> 1
    }
    val steps = listOf("Download", "Verify", "Install")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(YatraRadius.field))
            .background(YatraColors.mutedSurface.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        steps.forEachIndexed { idx, label ->
            val stepNum = idx + 1
            val isDone = activeStep > stepNum || (activeStep == 3 && stepNum == 3)
            val isCurrent = activeStep == stepNum && !isDone
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDone -> YatraColors.success
                                isCurrent -> MaterialTheme.colorScheme.primary
                                else -> YatraColors.learningTrack
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isDone) "✓" else "$stepNum",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone || isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isCurrent || isDone) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isCurrent || isDone) MaterialTheme.colorScheme.onSurface else YatraColors.onSurfaceMuted,
                    maxLines = 1
                )
            }
            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (activeStep > stepNum) YatraColors.success
                            else YatraColors.learningTrack
                        )
                )
            }
        }
    }
}

@Composable
private fun DownloadingProgressCard(state: ApkDownloadState.Downloading) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(YatraRadius.field))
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
                text = "Downloading APK…",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (state.progressPercent >= 0) "${state.progressPercent}%"
                else formatMb(state.downloadedBytes),
                style = TabularMetricStyle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (state.progressPercent >= 0) {
            AnimatedProgressBar(
                progress = state.progressPercent / 100f,
                height = 8.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = YatraColors.learningTrack,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            LinearProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = YatraColors.learningTrack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bytesLabel = if (state.totalBytes > 0L) {
                "${formatMb(state.downloadedBytes)} / ${formatMb(state.totalBytes)}"
            } else {
                "${formatMb(state.downloadedBytes)} downloaded"
            }
            Text(
                text = bytesLabel,
                style = TabularMetricStyle,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val metaParts = buildList {
                if (state.speedBytesPerSec > 0L) add("${formatMb(state.speedBytesPerSec)}/s")
                if (state.etaSeconds > 0L) add(formatEta(state.etaSeconds))
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" · "),
                    style = TabularMetricStyle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StatusInfoCard(
    title: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.field),
        color = containerColor,
        border = BorderStroke(YatraStroke.hairline, accentColor.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 1.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatMb(bytes: Long): String {
    val mb = bytes.toDouble() / (1024.0 * 1024.0)
    return if (mb < 0.1 && bytes > 0L) {
        String.format(Locale.US, "%.0f KB", bytes / 1024.0)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}

private fun formatEta(seconds: Long): String = when {
    seconds < 60L -> "${seconds}s left"
    else -> "${seconds / 60L}m ${seconds % 60L}s left"
}
