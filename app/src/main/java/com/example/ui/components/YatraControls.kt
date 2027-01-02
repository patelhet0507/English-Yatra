package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraComponentTokens
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

// ─────────────────────────────────────────────────────────────────────────────
// TEXT INPUTS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun YatraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    shape: RoundedCornerShape = RoundedCornerShape(YatraRadius.field)
) {
    val scheme = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        label = label?.let { { Text(it, style = MaterialTheme.typography.labelMedium) } },
        placeholder = placeholder?.let { { Text(it, style = MaterialTheme.typography.bodyMedium, color = YatraColors.onSurfaceMuted) } },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(20.dp)) } },
        trailingIcon = trailingIcon,
        isError = isError,
        supportingText = supportingText?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        shape = shape,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            disabledTextColor = scheme.onSurfaceVariant.copy(alpha = 0.6f),
            focusedContainerColor = scheme.surface,
            unfocusedContainerColor = scheme.surface,
            disabledContainerColor = YatraColors.mutedSurface.copy(alpha = 0.6f),
            errorContainerColor = scheme.surface,
            cursorColor = scheme.primary,
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outline,
            disabledBorderColor = scheme.outline.copy(alpha = 0.5f),
            errorBorderColor = scheme.error,
            focusedLabelColor = scheme.primary,
            unfocusedLabelColor = scheme.onSurfaceVariant,
            focusedLeadingIconColor = scheme.primary,
            unfocusedLeadingIconColor = scheme.onSurfaceVariant,
            focusedPlaceholderColor = YatraColors.onSurfaceMuted,
            unfocusedPlaceholderColor = YatraColors.onSurfaceMuted
        )
    )
}

@Composable
fun YatraSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    trailing: (@Composable () -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = YatraColors.onSurfaceMuted) },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(YatraLayout.minTouchTarget)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            } else {
                trailing?.invoke()
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(YatraRadius.field),
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            focusedContainerColor = scheme.surface,
            unfocusedContainerColor = scheme.surface,
            cursorColor = scheme.primary,
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = YatraColors.hairlineBorder,
            focusedLeadingIconColor = scheme.primary,
            unfocusedLeadingIconColor = scheme.onSurfaceVariant,
            focusedPlaceholderColor = YatraColors.onSurfaceMuted,
            unfocusedPlaceholderColor = YatraColors.onSurfaceMuted
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// SELECTION CONTROLS
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Sliding-indicator segmented control. The indicator glides with the standard
 * Yatra ease and the whole control respects 48dp touch height.
 */
@Composable
fun YatraSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (options.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(YatraRadius.chip),
        color = YatraColors.mutedSurface,
        border = BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
            val itemWidth = maxWidth / options.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * safeIndex,
                animationSpec = tween(YatraMotion.DurationStandard, easing = YatraMotion.StandardEase),
                label = "segmented_indicator"
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .heightIn(min = YatraLayout.segmentedHeight)
                    .clip(RoundedCornerShape(YatraRadius.xs))
                    .background(scheme.surface)
                    .border(YatraStroke.hairline, YatraColors.hairlineBorder, RoundedCornerShape(YatraRadius.xs))
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, option ->
                    val selected = index == safeIndex
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                        animationSpec = tween(YatraMotion.DurationFast),
                        label = "segmented_label"
                    )
                    Box(
                        modifier = Modifier
                            .width(itemWidth)
                            .heightIn(min = YatraLayout.segmentedHeight)
                            .clip(RoundedCornerShape(YatraRadius.xs))
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(index) },
                                role = Role.RadioButton,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current
                            )
                            .semantics { this.selected = selected }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun YatraFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    selectedContainerColor: Color? = null,
    selectedContentColor: Color? = null
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val container by animateColorAsState(
        targetValue = if (selected) (selectedContainerColor ?: scheme.primary) else scheme.surface,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "chip_container"
    )
    val content by animateColorAsState(
        targetValue = if (selected) (selectedContentColor ?: scheme.onPrimary) else scheme.onSurface,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "chip_content"
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(YatraRadius.stamp),
        color = container,
        border = BorderStroke(YatraStroke.hairline, if (selected) Color.Transparent else YatraColors.hairlineBorder),
        modifier = modifier
            .tactilePressScale(interaction, pressedScale = 0.96f, enabled = enabled)
            .semantics { this.selected = selected }
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = YatraLayout.chipHeight)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LIST ROWS & SETTINGS ROWS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun YatraIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    size: Int = 40
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(YatraRadius.chip))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((size * 0.48f).dp)
        )
    }
}

@Composable
fun YatraListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconContainer: Color = MaterialTheme.colorScheme.primaryContainer,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
    enabled: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) {
            YatraIconTile(icon = icon, tint = iconTint, containerColor = iconContainer)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) trailing()
        if (showChevron) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = YatraColors.onSurfaceMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun YatraSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    switchTestTag: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(YatraRadius.chip))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled
            ) { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) {
            YatraIconTile(
                icon = icon,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                containerColor = if (checked) MaterialTheme.colorScheme.primaryContainer else YatraColors.mutedSurface
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = YatraColors.borderStrong
            )
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BANNERS & SNACKBARS
// ─────────────────────────────────────────────────────────────────────────────

enum class YatraBannerTone { INFO, WARM, SUCCESS, DANGER }

/**
 * Machined editorial notice strip used for streak nudges, updates, warnings
 * and inline tips. Features a leading semantic rail, subtle tonal gradient wash,
 * crisp icon medallion, optional eyebrow & dismiss button, and 48dp action pill.
 */
@Composable
fun YatraNoticeBanner(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector? = null,
    tone: YatraBannerTone = YatraBannerTone.INFO,
    eyebrow: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val isDark = YatraColors.isDark
    val (container, accent) = when (tone) {
        YatraBannerTone.INFO -> YatraColors.tealWash to scheme.tertiary
        YatraBannerTone.WARM -> YatraColors.clayWash to scheme.secondary
        YatraBannerTone.SUCCESS -> YatraColors.successContainer to YatraColors.success
        YatraBannerTone.DANGER -> YatraColors.destructiveContainer to YatraColors.destructive
    }
    val gradientWash = androidx.compose.ui.graphics.Brush.horizontalGradient(
        colors = listOf(
            container.copy(alpha = if (isDark) 0.96f else 1f),
            androidx.compose.ui.graphics.lerp(container, YatraColors.elevatedSurface, if (isDark) 0.25f else 0.45f)
        )
    )
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(YatraRadius.card)
    Surface(
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = if (isDark) 0.36f else 0.24f)),
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .tactilePressScale(interaction, pressedScale = 0.985f)
                        .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
                } else Modifier
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientWash)
        ) {
            // Crisp leading semantic rail
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(accent)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = if (onDismiss != null) 6.dp else 14.dp,
                        top = 12.dp,
                        bottom = 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(YatraRadius.chip))
                            .background(accent.copy(alpha = if (isDark) 0.22f else 0.14f))
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.26f),
                                shape = RoundedCornerShape(YatraRadius.chip)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            letterSpacing = 1.0.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface
                    )
                    if (!message.isNullOrBlank()) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                val effectiveAction = onAction ?: onClick
                if (actionLabel != null && effectiveAction != null) {
                    Surface(
                        onClick = effectiveAction,
                        shape = RoundedCornerShape(YatraRadius.chip),
                        color = accent,
                        shadowElevation = 0.dp,
                        modifier = Modifier.heightIn(min = YatraLayout.minTouchTarget)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark && tone != YatraBannerTone.DANGER) Color(0xFF0B1120) else Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(YatraLayout.minTouchTarget)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss notice",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Inline field/quiz error shown at the point of failure: destructive rail,
 * icon medallion + crisp copy, optional action/retry and dismiss.
 */
@Composable
fun YatraInlineError(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    if (message.isBlank()) return
    val accent = YatraColors.destructive
    Surface(
        shape = RoundedCornerShape(YatraRadius.field),
        color = YatraColors.destructiveContainer,
        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.30f)),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(3.5.dp)
                        .background(accent)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(start = 14.dp, end = if (onDismiss != null) 4.dp else 12.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = YatraColors.onDestructiveContainer,
                    modifier = Modifier.weight(1f)
                )
                if (actionLabel != null && onAction != null) {
                    Surface(
                        onClick = onAction,
                        shape = RoundedCornerShape(YatraRadius.xs),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(YatraStroke.hairline, accent.copy(alpha = 0.35f)),
                        modifier = Modifier.heightIn(min = YatraLayout.minTouchTarget)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = YatraColors.onDestructiveContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (onDismiss != null) {
                    IconButton(onClick = onDismiss, modifier = Modifier.size(YatraLayout.minTouchTarget)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss error",
                            tint = YatraColors.onDestructiveContainer,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Cohesive app-wide floating snackbar matching the bold emerald/slate EdTech design.
 */
@Composable
fun YatraSnackbarHost(
    hostState: androidx.compose.material3.SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val isDark = YatraColors.isDark
    val container = if (isDark) YatraColors.elevatedSurface else YatraColors.heroSurface
    val content = if (isDark) MaterialTheme.colorScheme.onSurface else YatraColors.onHeroSurface
    val border = if (isDark) YatraColors.borderStrong else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    val accentDot = if (isDark) MaterialTheme.colorScheme.primary else YatraColors.heroAccent

    androidx.compose.material3.SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    ) { data ->
        Surface(
            shape = RoundedCornerShape(YatraRadius.card),
            color = container,
            border = BorderStroke(YatraStroke.hairline, border),
            shadowElevation = YatraElevation.modalSoft,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = YatraComponentTokens.snackbarMaxWidth)
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .padding(start = 16.dp, end = if (data.visuals.actionLabel != null) 8.dp else 16.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(accentDot)
                )
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = content,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                data.visuals.actionLabel?.let { label ->
                    Surface(
                        onClick = { data.performAction() },
                        shape = RoundedCornerShape(YatraRadius.stamp),
                        color = accentDot.copy(alpha = 0.18f),
                        modifier = Modifier.heightIn(min = YatraLayout.minTouchTarget)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentDot,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Small tonal status stamp used for level codes, categories and metadata. */
@Composable
fun YatraStamp(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color? = null
) {
    Surface(
        shape = RoundedCornerShape(YatraRadius.xs),
        color = containerColor,
        border = borderColor?.let { BorderStroke(YatraStroke.hairline, it) },
        modifier = modifier
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.9.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/** Circular check indicator used for completed steps. */
@Composable
fun YatraCheckDot(checked: Boolean, modifier: Modifier = Modifier, size: Int = 22) {
    val container = if (checked) YatraColors.success else Color.Transparent
    val border = if (checked) YatraColors.success else YatraColors.borderStrong
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(container)
            .border(YatraStroke.emphasis, border, RoundedCornerShape(percent = 50)),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size((size * 0.62f).dp)
            )
        }
    }
}

/** Placeholder-safe trailing/leading spacer used in dense rows. */
@Composable
fun YatraHSpacer(width: Int) {
    Spacer(Modifier.width(width.dp))
}

@Composable
fun YatraVSpacer(height: Int) {
    Spacer(Modifier.size(0.dp, height.dp))
}

/** Dense content wrapper constraining reading width on tablets and foldables. */
fun Modifier.yatraContentWidth(maxWidth: androidx.compose.ui.unit.Dp = YatraLayout.maxContentWidth): Modifier =
    this.widthIn(max = maxWidth)

/** Common padded screen column content padding. */
val YatraScreenPadding = PaddingValues(horizontal = YatraLayout.screenHorizontal, vertical = 18.dp)
