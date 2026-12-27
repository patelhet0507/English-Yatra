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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.ShopItemDef
import com.example.data.curriculum.ShopItemKind
import com.example.data.curriculum.StoriesAndClinicData
import com.example.data.model.UserProfile
import com.example.ui.components.GujaratiText
import com.example.ui.components.UserAvatar
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.YatraCard
import com.example.ui.components.YatraPrimaryButton
import com.example.ui.components.YatraSecondaryButton
import com.example.ui.components.YatraTopBar
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.GemCyan
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TabularMetricStyle
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout

@Composable
fun RewardShopScreen(
    profile: UserProfile,
    onPurchase: (ShopItemDef) -> Unit,
    onEquipFrame: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    YatraAtmosphericBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            YatraTopBar(
                title = "Reward Shop",
                subtitleGu = "જેમ્સથી ફ્રીઝ, હાર્ટ્સ અને ફ્રેમ્સ મેળવો",
                onBack = onBack,
                backTestTag = "shop_back_button",
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = "Gems balance", tint = GemCyan, modifier = Modifier.size(18.dp))
                            Text("${profile.gems}", style = TabularMetricStyle, fontSize = 15.sp)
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
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        YatraCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                UserAvatar(
                                    photoUrl = profile.photoUrl,
                                    emoji = profile.avatarEmoji,
                                    frameId = profile.equippedFrame,
                                    size = 60.dp,
                                    contentDescription = "Preview your Google profile picture with equipped frame"
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        "Your Inventory",
                                        fontFamily = FredokaDisplay,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = GemCyan, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${profile.streakFreezes} Freezes", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = HeartCoral, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${profile.hearts}/5 Hearts", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GujaratiText(
                            "પાઠ, વાર્તાઓ, રોલપ્લે અને ક્લિનિક પૂર્ણ કરીને દરરોજ +5 થી +15 Gems મેળવો!",
                            fontSize = 13.sp
                        )
                    }

                    if (useTwoCol) {
                        val pairs = StoriesAndClinicData.shopItems.chunked(2)
                        items(pairs, key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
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
                        items(StoriesAndClinicData.shopItems, key = { it.id }) { item ->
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

    YatraCard(
        containerColor = if (equipped) SuccessContainer else MaterialTheme.colorScheme.surface,
        borderColor = if (equipped) SuccessGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.72f),
        borderWidth = if (equipped) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_item_${item.id}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(item.accentColor.copy(alpha = 0.16f))
                    .border(2.dp, item.accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(item.emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    item.title,
                    fontFamily = FredokaDisplay,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                GujaratiText(item.titleGu, fontSize = 13.sp, color = item.accentColor)
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            when {
                equipped -> {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Equipped", tint = SuccessGreen, modifier = Modifier.size(20.dp))
                        Text("Active", style = MaterialTheme.typography.labelMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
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
                        height = YatraLayout.buttonHeightCompact,
                        containerColor = item.accentColor,
                        contentColor = Color.White
                    )
                }
            }
        }
    }
}
