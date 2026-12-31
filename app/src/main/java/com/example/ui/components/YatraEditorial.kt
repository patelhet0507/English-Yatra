package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraRadius

/**
 * The signature editorial eyebrow: a small clay lozenge followed by tracked
 * uppercase micro-type. Used above mastheads, sections and card titles.
 */
@Composable
fun YatraEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    markerColor: Color = color
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(markerColor)
        )
        Text(
            text = text.uppercase(),
            style = YatraEyebrowStyle,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Tab-root masthead: eyebrow, large Instrument Serif title, Gujarati subtitle
 * and optional trailing actions on a single editorial block.
 */
@Composable
fun YatraMasthead(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitleGu: String? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!eyebrow.isNullOrBlank()) {
                    YatraEyebrow(eyebrow)
                }
                Text(
                    text = title,
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 33.sp,
                    lineHeight = 37.sp,
                    letterSpacing = (-0.4).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = trailing
            )
        }
        if (!subtitleGu.isNullOrBlank()) {
            GujaratiText(
                text = subtitleGu,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * A field-journal "route rule": hairline with a small diamond waypoint at the
 * start and a plain terminal. Used to separate chapters of content with identity.
 */
@Composable
fun YatraRouteRule(
    modifier: Modifier = Modifier,
    color: Color = YatraColors.hairlineBorder,
    accent: Color = MaterialTheme.colorScheme.secondary
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val cy = size.height / 2f
        val diamond = 4.5.dp.toPx()
        // Leading lozenge
        val path = Path().apply {
            moveTo(diamond, cy - diamond)
            lineTo(diamond * 2f, cy)
            lineTo(diamond, cy + diamond)
            lineTo(0f, cy)
            close()
        }
        drawPath(path, color = accent)
        // Hairline to the right edge
        drawLine(
            color = color,
            start = Offset(diamond * 2f + 8.dp.toPx(), cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx()
        )
    }
}

/**
 * Structured screen section: editorial header (eyebrow → serif title →
 * Gujarati subtitle, optional trailing action) with consistent 14dp rhythm
 * into its content. Use for every major section instead of hand-rolled
 * title + spacer stacks. Sections are separated by [YatraSpacing.section]
 * in the parent column.
 */
@Composable
fun YatraSection(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitleGu: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeader(
            title = title,
            subtitleGu = subtitleGu,
            actionLabel = actionLabel,
            onAction = onAction,
            eyebrow = eyebrow
        )
        content()
    }
}

/**
 * "Double-bezel" section card: a muted outer shell with a hairline ring and
 * 6dp inset, wrapping a paper inner core with a concentric smaller radius.
 * Use for grouped settings/ledgers so sections read as machined plates
 * rather than flat generic cards.
 */
@Composable
fun YatraSectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(YatraRadius.hero))
            .background(YatraColors.mutedSurface.copy(alpha = 0.55f))
            .padding(6.dp)
    ) {
        YatraCard(
            shape = RoundedCornerShape(YatraRadius.card),
            containerColor = containerColor,
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/**
 * Compact page-section marker inside sheets & dialogs: a fixed-width accent
 * stroke followed by a small uppercase label. Keeps dense sheets legible.
 */
@Composable
fun YatraSheetSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.secondary
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp, 2.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(accent)
        )
        Text(text = text.uppercase(), style = YatraEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Vertical breathing room helper used at the end of lazy lists. */
@Composable
fun YatraBottomSpacer(height: Int = 16) {
    Spacer(Modifier.height(height.dp))
}
