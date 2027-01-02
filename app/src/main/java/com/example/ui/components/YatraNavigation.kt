package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

data class YatraNavItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

/**
 * Signature bottom navigation: a quiet paper bar with a hairline top rule and
 * a sliding moss capsule behind the active destination. Badges appear as a
 * small clay dot with a count, never a noisy red bubble.
 */
@Composable
fun YatraBottomNavBar(
    items: List<YatraNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Floating dock: elevated surface with rounded top corners lifts the
    // bar off the canvas; the scaffold reserves its height as before.
    Surface(
        shape = RoundedCornerShape(topStart = YatraRadius.hero, topEnd = YatraRadius.hero),
        color = YatraColors.elevatedSurface,
        shadowElevation = YatraElevation.raised,
        modifier = modifier.fillMaxWidth()
    ) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = item.id == selectedId
                NavBarCell(
                    item = item,
                    selected = selected,
                    onClick = { onSelect(item.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
    }
}

@Composable
private fun NavBarCell(
    item: YatraNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val iconColor by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.onSurfaceVariant,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "nav_icon_color"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.onSurfaceVariant,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "nav_label_color"
    )
    val capsuleScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        animationSpec = YatraMotion.SnappySpring,
        label = "nav_capsule_scale"
    )
    val capsuleAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(YatraMotion.DurationFast),
        label = "nav_capsule_alpha"
    )

    Column(
        modifier = modifier
            .testTag("nav_tab_${item.id}")
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = interaction,
                indication = null
            )
            .tactilePressScale(interaction, pressedScale = 0.94f)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(28.dp)
                    .graphicsLayer {
                        scaleX = capsuleScale
                        scaleY = capsuleScale
                        alpha = capsuleAlpha
                    }
                    .clip(RoundedCornerShape(50))
                    .background(scheme.primaryContainer)
            )
            Icon(
                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                tint = iconColor,
                modifier = Modifier.size(21.dp)
            )
            if (item.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 0.dp, end = 8.dp)
                        .height(15.dp)
                        .widthIn(min = 15.dp)
                        .clip(RoundedCornerShape(50))
                        .background(scheme.secondary)
                        .padding(horizontal = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (item.badgeCount > 9) "9+" else item.badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        letterSpacing = 0.sp,
                        color = scheme.onSecondary
                    )
                }
            }
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.5.sp,
            letterSpacing = 0.2.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = labelColor,
            maxLines = 1
        )
    }
}

/**
 * Adaptive side navigation used on tablets / foldables (expanded width).
 */
@Composable
fun YatraNavRail(
    items: List<YatraNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(88.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface)
                .padding(vertical = 10.dp)
                .selectableGroup(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (header != null) {
                header()
                Spacer(Modifier.height(14.dp))
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    val interaction = remember { MutableInteractionSource() }
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) scheme.primary else scheme.onSurfaceVariant,
                        animationSpec = tween(YatraMotion.DurationFast),
                        label = "rail_color"
                    )
                    val capsuleScale by animateFloatAsState(
                        targetValue = if (selected) 1f else 0f,
                        animationSpec = YatraMotion.SnappySpring,
                        label = "rail_capsule"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .testTag("nav_tab_${item.id}")
                            .selectable(
                                selected = selected,
                                onClick = { onSelect(item.id) },
                                role = Role.Tab,
                                interactionSource = interaction,
                                indication = null
                            )
                            .tactilePressScale(interaction, pressedScale = 0.94f)
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(56.dp, 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(52.dp)
                                    .height(30.dp)
                                    .graphicsLayer {
                                        scaleX = capsuleScale
                                        scaleY = capsuleScale
                                    }
                                    .clip(RoundedCornerShape(50))
                                    .background(scheme.primaryContainer)
                            )
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = labelColor,
                                modifier = Modifier.size(21.dp)
                            )
                            if (item.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(end = 4.dp)
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(scheme.secondary)
                                )
                            }
                        }
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        VerticalDivider(color = YatraColors.hairlineBorder)
    }
}
