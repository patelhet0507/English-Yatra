package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing

/**
 * The unified Yatra bottom sheet: paper surface, rounded top corners, a quiet
 * drag handle, editorial title block, optional dismissal header and scrollable body.
 * Dismissal (scrim, swipe, back press) is handled natively by ModalBottomSheet.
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
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = YatraRadius.sheet, topEnd = YatraRadius.sheet),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = YatraColors.scrim.copy(alpha = 0.48f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 2.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(YatraColors.borderStrong)
            )
        }
    ) {
        Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = YatraSpacing.xl, end = YatraSpacing.md, top = YatraSpacing.xs),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!eyebrow.isNullOrBlank()) {
                        YatraEyebrow(eyebrow)
                    }
                    Text(
                        text = title,
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.Normal,
                        fontSize = 26.sp,
                        lineHeight = 31.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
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
                        containerColor = YatraColors.mutedSurface,
                        borderColor = Color.Transparent
                    )
                }
            }
            Spacer(Modifier.height(YatraSpacing.md))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = YatraSpacing.xl)
                    .padding(bottom = YatraSpacing.xxl),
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
    YatraBottomSheet(
        onDismissRequest = onDismissRequest,
        title = title,
        eyebrow = eyebrow,
        showCloseButton = true
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(YatraSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YatraSpacing.sm)
        ) {
            YatraSecondaryButton(
                text = dismissText,
                onClick = onDismissRequest,
                enabled = !confirmLoading,
                modifier = Modifier.weight(1f)
            )
            if (destructive) {
                YatraDestructiveButton(
                    text = confirmText,
                    onClick = onConfirm,
                    loading = confirmLoading,
                    softTint = false,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
            } else {
                YatraPrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                    loading = confirmLoading,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
