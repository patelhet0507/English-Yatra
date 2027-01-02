package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

/**
 * Reusable editorial button system for English Yatra.
 * Guarantees consistent corner radii, >= 48.dp touch targets, smooth tactile press-scale,
 * loading states, and icon spacing across every screen and dialog.
 */
@Composable
fun YatraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    loadingText: String = text,
    height: Dp = YatraLayout.buttonHeightPrimary,
    fontSize: TextUnit = 15.sp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    shape: Shape = RoundedCornerShape(YatraRadius.button),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val active = enabled && !loading
    Button(
        onClick = onClick,
        enabled = active,
        interactionSource = interactionSource,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.72f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = YatraElevation.flat,
            pressedElevation = YatraElevation.flat,
            disabledElevation = YatraElevation.flat
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = height.coerceAtLeast(YatraLayout.minTouchTarget))
            .tactilePressScale(interactionSource, pressedScale = 0.985f, enabled = active)
    ) {
        YatraButtonContent(
            text = if (loading) loadingText else text,
            loading = loading,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            spinnerColor = contentColor,
            fontSize = fontSize,
            useDisplayFont = false
        )
    }
}

@Composable
fun YatraAccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = YatraLayout.buttonHeightPrimary,
    fontSize: TextUnit = 15.sp,
    containerColor: Color = MaterialTheme.colorScheme.secondary,
    contentColor: Color = MaterialTheme.colorScheme.onSecondary,
    shape: Shape = RoundedCornerShape(YatraRadius.button),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
) {
    YatraPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        height = height,
        fontSize = fontSize,
        containerColor = containerColor,
        contentColor = contentColor,
        shape = shape,
        contentPadding = contentPadding
    )
}

@Composable
fun YatraSuccessButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = YatraLayout.buttonHeightPrimary,
    fontSize: TextUnit = 15.sp
) {
    YatraPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        height = height,
        fontSize = fontSize,
        containerColor = YatraColors.success,
        contentColor = YatraColors.onSuccess
    )
}

@Composable
fun YatraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = YatraLayout.buttonHeightCompact,
    fontSize: TextUnit = 14.sp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = YatraColors.hairlineBorder,
    shape: Shape = RoundedCornerShape(YatraRadius.button),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val active = enabled && !loading
    OutlinedButton(
        onClick = onClick,
        enabled = active,
        interactionSource = interactionSource,
        shape = shape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.55f),
            disabledContentColor = contentColor.copy(alpha = 0.42f)
        ),
        border = BorderStroke(
            width = YatraStroke.hairline,
            color = if (active) borderColor else borderColor.copy(alpha = 0.42f)
        ),
        contentPadding = contentPadding,
        modifier = modifier
            .heightIn(min = height.coerceAtLeast(YatraLayout.minTouchTarget))
            .tactilePressScale(interactionSource, pressedScale = 0.975f, enabled = active)
    ) {
        YatraButtonContent(
            text = text,
            loading = loading,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            spinnerColor = contentColor,
            fontSize = fontSize,
            useDisplayFont = false
        )
    }
}

@Composable
fun YatraGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    contentColor: Color = MaterialTheme.colorScheme.primary,
    fontSize: TextUnit = 14.sp
) {
    val interactionSource = remember { MutableInteractionSource() }
    TextButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(YatraRadius.chip),
        colors = ButtonDefaults.textButtonColors(
            contentColor = contentColor,
            disabledContentColor = contentColor.copy(alpha = 0.42f)
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = modifier
            .defaultMinSize(minHeight = YatraLayout.minTouchTarget)
            .tactilePressScale(interactionSource, pressedScale = 0.97f, enabled = enabled)
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Tertiary (gray-fill) button: the quiet middle tier between outlined
 * secondary and ghost. Muted well fill, no border — used for dialog
 * dismiss actions and low-emphasis confirmations.
 */
@Composable
fun YatraTertiaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    height: Dp = YatraLayout.buttonHeightCompact,
    fontSize: TextUnit = 14.sp,
    containerColor: Color = YatraColors.mutedSurface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    YatraPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        height = height,
        fontSize = fontSize,
        containerColor = containerColor,
        contentColor = contentColor
    )
}

/**
 * Floating circular action button (voice, compose, capture): raised
 * circular surface with spring press feedback and a 48dp touch floor.
 * Callers may chain extra modifiers (pulse scale, testTag) via [modifier].
 */
@Composable
fun YatraFloatingButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onPrimary,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    iconSize: Dp = 26.dp,
    size: Dp = 64.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = containerColor,
        shadowElevation = YatraElevation.raised,
        modifier = modifier
            .size(size.coerceAtLeast(YatraLayout.minTouchTarget))
            .tactilePressScale(interactionSource, pressedScale = 0.94f, enabled = enabled)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun YatraDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    softTint: Boolean = true,
    height: Dp = YatraLayout.buttonHeightPrimary
) {
    val container = if (softTint) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.error
    val content = if (softTint) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onError
    YatraPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        leadingIcon = leadingIcon,
        height = height,
        containerColor = container,
        contentColor = content
    )
}

@Composable
fun YatraCircularIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = YatraColors.hairlineBorder,
    iconSize: Dp = 20.dp,
    size: Dp = YatraLayout.minTouchTarget
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(YatraRadius.chip),
        color = containerColor,
        border = BorderStroke(YatraStroke.hairline, borderColor),
        shadowElevation = YatraElevation.flat,
        modifier = modifier
            .size(size.coerceAtLeast(YatraLayout.minTouchTarget))
            .tactilePressScale(interactionSource, pressedScale = 0.95f, enabled = enabled)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun YatraButtonContent(
    text: String,
    loading: Boolean,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
    spinnerColor: Color,
    fontSize: TextUnit,
    useDisplayFont: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(17.dp),
                color = spinnerColor,
                strokeWidth = 2.dp
            )
            if (text.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
            }
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        if (text.isNotBlank()) {
            Text(
                text = text,
                fontFamily = if (useDisplayFont) EditorialSerif else MaterialTheme.typography.labelLarge.fontFamily,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.15.sp,
                fontSize = fontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!loading && trailingIcon != null) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun YatraPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = borderColor?.let { BorderStroke(YatraStroke.hairline, it) },
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.35.sp,
                fontSize = 11.sp,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
