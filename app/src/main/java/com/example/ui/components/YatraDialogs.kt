package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke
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
 * Art-directed animated modal system replacing raw Material AlertDialogs across English Yatra.
 * Features spring entrance, semantic top emblem, >= 48dp dismiss button, scrollable body,
 * and cohesive YatraButtons action hierarchy.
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
    val scale = remember { Animatable(if (reducedMotion) 1f else 0.90f) }
    val alpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(reducedMotion) {
        if (!reducedMotion) {
            launch { scale.animateTo(1f, animationSpec = YatraMotion.SnappySpring) }
            launch { alpha.animateTo(1f, animationSpec = tween(YatraMotion.DurationFast)) }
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
        YatraModalVariant.ACHIEVEMENT -> MaterialTheme.colorScheme.secondaryContainer
    }
    val resolvedIcon = icon ?: when (variant) {
        YatraModalVariant.CONFIRMATION -> Icons.Rounded.HelpOutline
        YatraModalVariant.DESTRUCTIVE -> Icons.Rounded.WarningAmber
        YatraModalVariant.SUCCESS -> Icons.Rounded.CheckCircle
        YatraModalVariant.ERROR -> Icons.Rounded.ErrorOutline
        YatraModalVariant.LEARNING_TIP -> Icons.Rounded.AutoAwesome
        YatraModalVariant.ACHIEVEMENT -> Icons.Rounded.EmojiEvents
    }

    Dialog(
        onDismissRequest = { if (dismissible) onDismissRequest() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = dismissible,
            dismissOnClickOutside = dismissible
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
                color = YatraColors.elevatedSurface,
                border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder),
                shadowElevation = YatraElevation.modal,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Thin tonal signature rule across the top of the paper
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(accentColor.copy(alpha = 0.80f))
                    )
                    if (dismissible) {
                        YatraCircularIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close dialog",
                            onClick = onDismissRequest,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            borderColor = Color.Transparent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = YatraSpacing.sm, end = YatraSpacing.sm)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = YatraSpacing.xl,
                                end = YatraSpacing.xl,
                                top = YatraSpacing.xl,
                                bottom = YatraSpacing.lg
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Calm semantic icon container
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(YatraRadius.chip))
                                .background(emblemBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = resolvedIcon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(25.dp)
                            )
                        }

                        if (!badgeText.isNullOrBlank()) {
                            Spacer(Modifier.height(YatraSpacing.sm))
                            YatraPillBadge(
                                text = badgeText,
                                containerColor = emblemBg,
                                contentColor = accentColor
                            )
                        }

                        Spacer(Modifier.height(YatraSpacing.md))

                        Text(
                            text = title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Normal,
                            fontSize = 26.sp,
                            lineHeight = 31.sp,
                            letterSpacing = (-0.2).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        if (!subtitleGu.isNullOrBlank()) {
                            Spacer(Modifier.height(YatraSpacing.xxs))
                            GujaratiText(
                                text = subtitleGu,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(YatraSpacing.md))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm),
                            content = body
                        )

                        if (confirmText != null || dismissText != null) {
                            Spacer(Modifier.height(YatraSpacing.lg))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (dismissText != null) {
                                    YatraSecondaryButton(
                                        text = dismissText,
                                        onClick = onDismissAction ?: onDismissRequest,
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
                                                onClick = onConfirm,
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
                                                onClick = onConfirm,
                                                enabled = confirmEnabled,
                                                loading = confirmLoading,
                                                height = YatraLayout.buttonHeightCompact,
                                                modifier = confirmModifier
                                            )
                                        }
                                        YatraModalVariant.ACHIEVEMENT -> {
                                            YatraAccentButton(
                                                text = confirmText,
                                                onClick = onConfirm,
                                                enabled = confirmEnabled,
                                                loading = confirmLoading,
                                                height = YatraLayout.buttonHeightCompact,
                                                modifier = confirmModifier
                                            )
                                        }
                                        else -> {
                                            YatraPrimaryButton(
                                                text = confirmText,
                                                onClick = onConfirm,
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
}

/**
 * Standard blocking-error popup: destructive emblem, plain-language message,
 * one clear recovery action. Use for auth expiry, failures that need a
 * decision, and destructive confirmations belong in [YatraModalVariant.DESTRUCTIVE].
 * Transient results should use a snackbar instead; field errors use
 * [YatraInlineError] at the point of failure.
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
        confirmText = confirmText,
        onConfirm = onConfirm ?: onDismissRequest,
        confirmTestTag = confirmTestTag,
        dismissText = dismissText
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YatraSpacing.sm)
        )
    }
}
