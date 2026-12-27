package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ShopItemDef
import com.example.data.curriculum.ShopItemKind
import com.example.data.curriculum.StoriesAndClinicData
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraStroke

@Composable
fun RewardShopScreen(
    profile: UserProfile,
    onPurchase: (ShopItemDef) -> Unit,
    onEquipFrame: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val supplies = remember { StoriesAndClinicData.shopItems.filter { it.kind != ShopItemKind.FRAME } }
    val frames = remember { StoriesAndClinicData.shopItems.filter { it.kind == ShopItemKind.FRAME } }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Reward Shop",
                subtitleGu = "જેમ્સથી ફ્રીઝ, હાર્ટ્સ અને ફ્રેમ્સ મેળવો",
                onBack = onBack,
                backTestTag = "shop_back_button",
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(YatraRadius.chip),
                        color = YatraColors.goldContainer,
                        border = BorderStroke(YatraStroke.hairline, YatraColors.gold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Diamond,
                                contentDescription = "Gems balance",
                                tint = YatraColors.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${profile.gems}",
                                style = TabularMetricStyle,
                                fontSize = 14.sp,
                                color = YatraColors.onGoldContainer
                            )
                        }
                    }
                }
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val useTwoCol = maxWidth >= 680.dp
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = if (useTwoCol) YatraLayout.maxWideWidth else YatraLayout.maxContentWidth),
                    contentPadding = PaddingValues(
                        start = YatraLayout.screenHorizontal,
                        end = YatraLayout.screenHorizontal,
                        top = 16.dp,
                        bottom = 28.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "passport_exchange_hero") {
                        PassportExchangeHero(profile)
                    }

                    item(key = "earning_guide") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            GujaratiText(
                                text = "પાઠ, વાર્તાઓ, રોલપ્લે અને ક્લિનિક પૂર્ણ કરીને દરરોજ +5 થી +15 Gems મેળવો!",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (supplies.isNotEmpty()) {
                        item(key = "supplies_header") {
                            Box(modifier = Modifier.padding(top = 6.dp)) {
                                SectionHeader(
                                    title = "Supplies",
                                    subtitleGu = "સ્ટ્રીક ફ્રીઝ અને હાર્ટ્સ",
                                    eyebrow = "Bazaar · Counter 01"
                                )
                            }
                        }
                        if (useTwoCol) {
                            items(
                                items = supplies.chunked(2),
                                key = { row -> row.joinToString("_") { it.id } }
                            ) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            ShopItemCard(
                                                item = item,
                                                profile = profile,
                                                onPurchase = onPurchase,
                                                onEquipFrame = onEquipFrame
                                            )
                                        }
                                    }
                                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(supplies, key = { it.id }) { item ->
                                ShopItemCard(
                                    item = item,
                                    profile = profile,
                                    onPurchase = onPurchase,
                                    onEquipFrame = onEquipFrame
                                )
                            }
                        }
                    }

                    if (frames.isNotEmpty()) {
                        item(key = "frames_header") {
                            Box(modifier = Modifier.padding(top = 6.dp)) {
                                SectionHeader(
                                    title = "Avatar Frames",
                                    subtitleGu = "અવતાર ફ્રેમ્સ",
                                    eyebrow = "Bazaar · Counter 02"
                                )
                            }
                        }
                        if (useTwoCol) {
                            items(
                                items = frames.chunked(2),
                                key = { row -> row.joinToString("_") { it.id } }
                            ) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { item ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            ShopItemCard(
                                                item = item,
                                                profile = profile,
                                                onPurchase = onPurchase,
                                                onEquipFrame = onEquipFrame
                                            )
                                        }
                                    }
                                    if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(frames, key = { it.id }) { item ->
                                ShopItemCard(
                                    item = item,
                                    profile = profile,
                                    onPurchase = onPurchase,
                                    onEquipFrame = onEquipFrame
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PassportExchangeHero(profile: UserProfile) {
    val heroText = YatraColors.onHeroSurface
    val heroMuted = YatraColors.onHeroSurfaceMuted
    val accent = YatraColors.heroAccent
    val totalFrames = remember { StoriesAndClinicData.shopItems.count { it.kind == ShopItemKind.FRAME } }
    val ownedFrames = remember(profile.unlockedFrames) {
        StoriesAndClinicData.shopItems.count { it.kind == ShopItemKind.FRAME && it.id in profile.unlockedFrames }
    }

    Surface(
        shape = RoundedCornerShape(YatraRadius.hero),
        color = YatraColors.heroSurface,
        border = BorderStroke(YatraStroke.hairline, heroText.copy(alpha = 0.12f)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    YatraEyebrow(
                        text = "Passport exchange",
                        color = accent,
                        markerColor = accent
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${profile.gems}",
                            fontFamily = EditorialSerif,
                            fontSize = 40.sp,
                            lineHeight = 42.sp,
                            letterSpacing = (-0.4).sp,
                            color = heroText,
                            maxLines = 1
                        )
                        Text(
                            text = "gems",
                            style = MaterialTheme.typography.labelMedium,
                            color = heroMuted,
                            modifier = Modifier.padding(bottom = 7.dp)
                        )
                    }
                    Text(
                        text = "Spend them on supplies and frames below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = heroMuted
                    )
                }
                UserAvatar(
                    photoUrl = profile.photoUrl,
                    emoji = profile.avatarEmoji,
                    frameId = profile.equippedFrame,
                    size = 62.dp,
                    contentDescription = "Preview your Google profile picture with equipped frame"
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(heroText.copy(alpha = 0.14f))
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "YOUR INVENTORY",
                    style = YatraEyebrowStyle,
                    color = heroMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroInventoryStat(
                        icon = Icons.Rounded.AcUnit,
                        label = "Freezes",
                        value = "${profile.streakFreezes}",
                        iconTint = accent,
                        labelColor = heroMuted,
                        valueColor = heroText,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(heroText.copy(alpha = 0.14f))
                    )
                    HeroInventoryStat(
                        icon = Icons.Rounded.Favorite,
                        label = "Hearts",
                        value = "${profile.hearts}/5",
                        iconTint = accent,
                        labelColor = heroMuted,
                        valueColor = heroText,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(heroText.copy(alpha = 0.14f))
                    )
                    HeroInventoryStat(
                        icon = Icons.Rounded.WorkspacePremium,
                        label = "Frames",
                        value = "$ownedFrames/$totalFrames",
                        iconTint = accent,
                        labelColor = heroMuted,
                        valueColor = heroText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroInventoryStat(
    icon: ImageVector,
    label: String,
    value: String,
    iconTint: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label.uppercase(),
            style = YatraEyebrowStyle,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                fontFamily = EditorialSerif,
                fontSize = 20.sp,
                lineHeight = 22.sp,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItemDef,
    profile: UserProfile,
    onPurchase: (ShopItemDef) -> Unit,
    onEquipFrame: (String) -> Unit
) {
    val ownedFrame = item.kind == ShopItemKind.FRAME && item.id in profile.unlockedFrames
    val equipped = item.kind == ShopItemKind.FRAME && item.id == profile.equippedFrame
    val canAfford = profile.gems >= item.costGems

    val accent = when (item.kind) {
        ShopItemKind.FREEZE -> MaterialTheme.colorScheme.tertiary
        ShopItemKind.HEARTS -> YatraColors.destructive
        ShopItemKind.FRAME -> YatraColors.gold
    }
    val wash = when (item.kind) {
        ShopItemKind.FREEZE -> YatraColors.tealWash
        ShopItemKind.HEARTS -> YatraColors.destructiveContainer
        ShopItemKind.FRAME -> YatraColors.goldContainer
    }

    val cardColor = if (equipped) YatraColors.successContainer else MaterialTheme.colorScheme.surface
    val cardBorder = if (equipped) {
        BorderStroke(YatraStroke.selected, YatraColors.success)
    } else {
        BorderStroke(YatraStroke.hairline, YatraColors.hairlineBorder)
    }
    val titleColor = if (equipped) YatraColors.onSuccessContainer else MaterialTheme.colorScheme.onSurface
    val bodyColor = if (equipped) {
        YatraColors.onSuccessContainer.copy(alpha = 0.82f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val guColor = if (equipped) YatraColors.success else MaterialTheme.colorScheme.onSurfaceVariant
    val ruleColor = if (equipped) YatraColors.success.copy(alpha = 0.24f) else YatraColors.hairlineBorder
    val tileColor = if (equipped) MaterialTheme.colorScheme.surface else wash
    val priceColor = if (canAfford) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(YatraRadius.card),
        color = cardColor,
        border = cardBorder,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_item_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(YatraRadius.chip))
                        .background(tileColor)
                        .border(YatraStroke.hairline, accent.copy(alpha = 0.35f), RoundedCornerShape(YatraRadius.chip)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.emoji, fontSize = 23.sp)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.title,
                        fontFamily = EditorialSerif,
                        fontSize = 21.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.15).sp,
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    GujaratiText(
                        text = item.titleGu,
                        fontSize = 12.5.sp,
                        color = guColor,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = bodyColor
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ruleColor)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    when {
                        equipped -> {
                            Text(
                                text = "STATUS",
                                style = YatraEyebrowStyle,
                                color = YatraColors.success
                            )
                            Text(
                                text = "In your passport",
                                style = MaterialTheme.typography.labelMedium,
                                color = YatraColors.onSuccessContainer
                            )
                        }
                        ownedFrame -> {
                            Text(
                                text = "COLLECTION",
                                style = YatraEyebrowStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Owned",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        else -> {
                            Text(
                                text = "PRICE",
                                style = YatraEyebrowStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = if (canAfford) YatraColors.gold else YatraColors.onSurfaceMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${item.costGems} gems",
                                    style = TabularMetricStyle,
                                    fontSize = 13.sp,
                                    color = priceColor
                                )
                            }
                            if (!canAfford) {
                                Text(
                                    text = "Need ${item.costGems - profile.gems} more gems",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = YatraColors.destructive
                                )
                            }
                        }
                    }
                }

                when {
                    equipped -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Equipped",
                                tint = YatraColors.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelLarge,
                                color = YatraColors.success
                            )
                        }
                    }
                    ownedFrame -> {
                        YatraSecondaryButton(
                            text = "Equip",
                            onClick = { onEquipFrame(item.id) }
                        )
                    }
                    else -> {
                        YatraPrimaryButton(
                            text = "${item.costGems}",
                            onClick = { onPurchase(item) },
                            enabled = canAfford,
                            leadingIcon = Icons.Rounded.Diamond,
                            height = YatraLayout.buttonHeightCompact
                        )
                    }
                }
            }
        }
    }
}
