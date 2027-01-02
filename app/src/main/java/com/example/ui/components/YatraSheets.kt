package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

/**
 * The unified Yatra bottom sheet: elevated slate/white surface, subtle top tonal wash,
 * crisp drag handle, optional icon medallion, header divider, and inset-safe scrollable body.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YatraBottomSheet(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitleGu: String? = null,
    showCloseButton: Boolean = false,
    icon: ImageVector? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = YatraColors.isDark
    val headerWash = Brush.verticalGradient(
        colors = listOf(
            accentColor.copy(alpha = if (isDark) 0.16f else 0.08f),
            Color.Transparent
        )
    )

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = YatraRadius.sheet, topEnd = YatraRadius.sheet),
        containerColor = YatraColors.elevatedSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = YatraColors.scrim.copy(alpha = 0.56f),
        dragHandle = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerWash),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(YatraColors.borderStrong.copy(alpha = 0.85f))
                )
            }
        }
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = YatraSpacing.xl,
                        end = if (showCloseButton) YatraSpacing.md else YatraSpacing.xl,
                        top = YatraSpacing.xs,
                        bottom = YatraSpacing.md
                    ),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(accentColor.copy(alpha = if (isDark) 0.20f else 0.12f))
                            .border(
                                1.dp,
                                accentColor.copy(alpha = 0.26f),
                                RoundedCornerShape(13.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!eyebrow.isNullOrBlank()) {
                        YatraEyebrow(eyebrow, color = accentColor)
                    }
                    Text(
                        text = title,
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 25.sp,
                        lineHeight = 30.sp,
                        letterSpacing = (-0.25).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (!subtitleGu.isNullOrBlank()) {
                        GujaratiText(
                            text = subtitleGu,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (showCloseButton) {
                    YatraCircularIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close sheet",
                        onClick = onDismissRequest,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        containerColor = YatraColors.mutedSurface,
                        borderColor = YatraColors.hairlineBorder
                    )
                }
            }
            HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.85f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = YatraSpacing.xl, vertical = YatraSpacing.md)
                    .padding(bottom = YatraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(YatraSpacing.sm),
                content = content
            )
        }
    }
}

/**
 * Compact confirmation sheet for destructive or high-stakes choices that benefit
 * from more explanation than an inline dialog offers.
 */
@Composable
fun YatraConfirmationSheet(
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    dismissText: String = "Cancel",
    eyebrow: String? = null,
    destructive: Boolean = false,
    confirmLoading: Boolean = false
) {
    val accent = if (destructive) YatraColors.destructive else MaterialTheme.colorScheme.primary
    val messageBg = if (destructive) YatraColors.destructiveContainer.copy(alpha = 0.55f) else YatraColors.mutedSurface
    YatraBottomSheet(
        onDismissRequest = onDismissRequest,
        title = title,
        eyebrow = eyebrow ?: if (destructive) "Please confirm" else "Confirm action",
        icon = if (destructive) Icons.Rounded.WarningAmber else Icons.Rounded.HelpOutline,
        accentColor = accent,
        showCloseButton = true
    ) {
        Surface(
            shape = RoundedCornerShape(YatraRadius.field),
            color = messageBg,
            border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = if (destructive) 0.24f else 0.14f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (destructive) YatraColors.onDestructiveContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = YatraSpacing.md, vertical = YatraSpacing.sm)
            )
        }
        Spacer(Modifier.height(YatraSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
        ) {
            YatraSecondaryButton(
                text = dismissText,
                onClick = onDismissRequest,
                enabled = !confirmLoading,
                height = YatraLayout.buttonHeightCompact,
                modifier = Modifier.weight(1f)
            )
            if (destructive) {
                YatraDestructiveButton(
                    text = confirmText,
                    onClick = onConfirm,
                    loading = confirmLoading,
                    softTint = false,
                    height = YatraLayout.buttonHeightCompact,
                    modifier = Modifier.weight(1f)
                )
            } else {
                YatraPrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                    loading = confirmLoading,
                    height = YatraLayout.buttonHeightCompact,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
