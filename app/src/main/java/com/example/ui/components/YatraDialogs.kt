package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraComponentTokens
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class YatraModalVariant {
    CONFIRMATION,
    DESTRUCTIVE,
    SUCCESS,
    ERROR,
    LEARNING_TIP,
    ACHIEVEMENT
}

/**
 * Art-directed animated modal system matching English Yatra's emerald/slate EdTech UI.
 * Features atmospheric tonal header wash, double-bezel icon medallion with spring pop,
 * crisp divider above scrollable actions, >= 48dp touch targets, and dark-mode contrast.
 */
@Composable
fun YatraModalDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitleGu: String? = null,
    variant: YatraModalVariant = YatraModalVariant.CONFIRMATION,
    icon: ImageVector? = null,
    badgeText: String? = null,
    dismissible: Boolean = true,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    confirmLoading: Boolean = false,
    confirmTestTag: String? = null,
    dismissText: String? = null,
    onDismissAction: (() -> Unit)? = null,
    dismissTestTag: String? = null,
    body: @Composable ColumnScope.() -> Unit = {}
) {
    val reducedMotion = rememberPrefersReducedMotion()
    // Entrance + exit share one `visible` driver: every dismissal path
    // (X, footer buttons, back press, outside tap) funnels through
    // requestExit so the card scales/fades out before the caller unmounts it.
    var visible by remember { mutableStateOf(false) }
    var exiting by remember { mutableStateOf(false) }
    val dialogScope = rememberCoroutineScope()

    LaunchedEffect(Unit) { visible = true }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.91f,
        animationSpec = if (reducedMotion) tween(0) else YatraMotion.SnappySpring,
        label = "dialog_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(YatraMotion.DurationFast),
        label = "dialog_alpha"
    )
    val badgePop by animateFloatAsState(
        targetValue = if (visible) 1f else 0.72f,
        animationSpec = if (reducedMotion) tween(0) else YatraMotion.BouncySpring,
        label = "dialog_badge_pop"
    )

    fun requestExit(action: () -> Unit) {
        if (exiting) return
        exiting = true
        visible = false
        dialogScope.launch {
            delay(if (reducedMotion) 0L else 160L)
            action()
        }
    }

    val accentColor = when (variant) {
        YatraModalVariant.CONFIRMATION -> MaterialTheme.colorScheme.primary
        YatraModalVariant.DESTRUCTIVE -> YatraColors.destructive
        YatraModalVariant.SUCCESS -> YatraColors.success
        YatraModalVariant.ERROR -> YatraColors.destructive
        YatraModalVariant.LEARNING_TIP -> MaterialTheme.colorScheme.primary
        YatraModalVariant.ACHIEVEMENT -> MaterialTheme.colorScheme.secondary
    }
    val emblemBg = when (variant) {
        YatraModalVariant.CONFIRMATION -> MaterialTheme.colorScheme.primaryContainer
        YatraModalVariant.DESTRUCTIVE -> YatraColors.destructiveContainer
        YatraModalVariant.SUCCESS -> YatraColors.successContainer
        YatraModalVariant.ERROR -> YatraColors.destructiveContainer
        YatraModalVariant.LEARNING_TIP -> MaterialTheme.colorScheme.primaryContainer
        YatraModalVariant.ACHIEVEMENT -> YatraColors.goldContainer
    }
    val resolvedIcon = icon ?: when (variant) {
        YatraModalVariant.CONFIRMATION -> Icons.Rounded.HelpOutline
        YatraModalVariant.DESTRUCTIVE -> Icons.Rounded.WarningAmber
        YatraModalVariant.SUCCESS -> Icons.Rounded.CheckCircle
        YatraModalVariant.ERROR -> Icons.Rounded.ErrorOutline
        YatraModalVariant.LEARNING_TIP -> Icons.Rounded.AutoAwesome
        YatraModalVariant.ACHIEVEMENT -> Icons.Rounded.EmojiEvents
    }
    val isDark = YatraColors.isDark
    val headerWash = Brush.verticalGradient(
        colors = listOf(
            accentColor.copy(alpha = if (isDark) 0.20f else 0.12f),
            accentColor.copy(alpha = if (isDark) 0.05f else 0.02f),
            Color.Transparent
        )
    )
    val dialogShape = RoundedCornerShape(YatraRadius.dialog)

    Dialog(
        onDismissRequest = { if (dismissible) requestExit(onDismissRequest) },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = YatraSpacing.lg, vertical = YatraSpacing.md),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = dialogShape,
                color = YatraColors.elevatedSurface,
                border = BorderStroke(
                    width = YatraStroke.hairline,
                    color = if (isDark) YatraColors.borderStrong.copy(alpha = 0.72f) else accentColor.copy(alpha = 0.20f)
                ),
                shadowElevation = YatraElevation.modal,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = YatraComponentTokens.dialogMaxWidth)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header zone with subtle atmospheric wash + top accent rule
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerWash)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(4.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            accentColor.copy(alpha = 0.55f),
                                            accentColor,
                                            accentColor.copy(alpha = 0.55f)
                                        )
                                    )
                                )
                        )

                        if (dismissible) {
                            YatraCircularIconButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close dialog",
                                onClick = { requestExit(onDismissRequest) },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.55f else 0.85f),
                                borderColor = YatraColors.hairlineBorder,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 12.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = YatraSpacing.xl,
                                    end = YatraSpacing.xl,
                                    top = 26.dp,
                                    bottom = YatraSpacing.md
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Double-bezel semantic icon medallion
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = badgePop
                                        scaleY = badgePop
                                    }
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(accentColor.copy(alpha = if (isDark) 0.16f else 0.10f))
                                    .border(
                                        width = 1.dp,
                                        color = accentColor.copy(alpha = 0.28f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .padding(5.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(emblemBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = resolvedIcon,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            if (!badgeText.isNullOrBlank()) {
                                Spacer(Modifier.height(12.dp))
                                YatraPillBadge(
                                    text = badgeText.uppercase(),
                                    containerColor = emblemBg,
                                    contentColor = accentColor,
                                    borderColor = accentColor.copy(alpha = 0.26f)
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = title,
                                fontFamily = EditorialSerif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 25.sp,
                                lineHeight = 30.sp,
                                letterSpacing = (-0.25).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.semantics { heading() }
                            )

                            if (!subtitleGu.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                GujaratiText(
                                    text = subtitleGu,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Scrollable body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(
                                start = YatraSpacing.xl,
                                end = YatraSpacing.xl,
                                top = YatraSpacing.xs,
                                bottom = YatraSpacing.lg
                            ),
                        verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm),
                        content = body
                    )

                    // Grounded action footer
                    if (confirmText != null || dismissText != null) {
                        HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.85f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    YatraColors.mutedSurface.copy(alpha = if (isDark) 0.40f else 0.55f)
                                )
                                .padding(horizontal = YatraSpacing.lg, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dismissText != null) {
                                YatraTertiaryButton(
                                    text = dismissText,
                                    onClick = { requestExit { (onDismissAction ?: onDismissRequest).invoke() } },
                                    height = YatraLayout.buttonHeightCompact,
                                    modifier = Modifier
                                        .weight(1f)
                                        .let { m -> if (dismissTestTag != null) m.testTag(dismissTestTag) else m }
                                )
                            }
                            if (confirmText != null && onConfirm != null) {
                                val confirmModifier = Modifier
                                    .weight(1f)
                                    .let { m -> if (confirmTestTag != null) m.testTag(confirmTestTag) else m }
                                when (variant) {
                                    YatraModalVariant.DESTRUCTIVE, YatraModalVariant.ERROR -> {
                                        YatraDestructiveButton(
                                            text = confirmText,
                                            onClick = { if (confirmLoading) onConfirm?.invoke() else requestExit { onConfirm?.invoke() } },
                                            enabled = confirmEnabled,
                                            loading = confirmLoading,
                                            softTint = false,
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = confirmModifier
                                        )
                                    }
                                    YatraModalVariant.SUCCESS -> {
                                        YatraSuccessButton(
                                            text = confirmText,
                                            onClick = { if (confirmLoading) onConfirm?.invoke() else requestExit { onConfirm?.invoke() } },
                                            enabled = confirmEnabled,
                                            loading = confirmLoading,
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = confirmModifier
                                        )
                                    }
                                    YatraModalVariant.ACHIEVEMENT -> {
                                        YatraAccentButton(
                                            text = confirmText,
                                            onClick = { if (confirmLoading) onConfirm?.invoke() else requestExit { onConfirm?.invoke() } },
                                            enabled = confirmEnabled,
                                            loading = confirmLoading,
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = confirmModifier
                                        )
                                    }
                                    else -> {
                                        YatraPrimaryButton(
                                            text = confirmText,
                                            onClick = { if (confirmLoading) onConfirm?.invoke() else requestExit { onConfirm?.invoke() } },
                                            enabled = confirmEnabled,
                                            loading = confirmLoading,
                                            height = YatraLayout.buttonHeightCompact,
                                            modifier = confirmModifier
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

/**
 * Standard blocking-error popup: destructive medallion, plain-language message,
 * one clear recovery action.
 */
@Composable
fun YatraErrorDialog(
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    subtitleGu: String? = null,
    confirmText: String = "Try again",
    onConfirm: (() -> Unit)? = null,
    confirmTestTag: String? = null,
    dismissText: String? = null
) {
    YatraModalDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        modifier = modifier,
        subtitleGu = subtitleGu,
        variant = YatraModalVariant.ERROR,
        badgeText = "Action Needed",
        confirmText = confirmText,
        onConfirm = onConfirm ?: onDismissRequest,
        confirmTestTag = confirmTestTag,
        dismissText = dismissText
    ) {
        Surface(
            shape = RoundedCornerShape(YatraRadius.field),
            color = YatraColors.destructiveContainer.copy(alpha = 0.6f),
            border = BorderStroke(YatraStroke.hairline, YatraColors.destructive.copy(alpha = 0.22f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = YatraColors.onDestructiveContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = YatraSpacing.md, vertical = YatraSpacing.sm)
            )
        }
    }
}
