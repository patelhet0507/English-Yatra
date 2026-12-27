package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardShopScreen(
    profile: UserProfile,
    onPurchase: (ShopItemDef) -> Unit,
    onEquipFrame: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Reward Shop", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold)
                    GujaratiText("જેમ્સથી ફ્રીઝ, હાર્ટ્સ અને ફ્રેમ્સ મેળવો", fontSize = 12.sp)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Diamond, contentDescription = "Gems balance", tint = Color(0xFF00897B), modifier = Modifier.size(18.dp))
                        Text("${profile.gems}", fontFamily = FredokaDisplay, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                UserAvatar(
                                    photoUrl = profile.photoUrl,
                                    emoji = profile.avatarEmoji,
                                    frameId = profile.equippedFrame,
                                    size = 60.dp,
                                    contentDescription = "Preview your Google profile picture with equipped frame"
                                )
                                Column {
                                    Text("Your Inventory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = Color(0xFF0288D1), modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("${profile.streakFreezes} Freezes", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = HeartCoral, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("${profile.hearts}/5 Hearts", style = MaterialTheme.typography.labelMedium)
                                        }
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

                items(StoriesAndClinicData.shopItems, key = { it.id }) { item ->
                    val ownedFrame = item.kind == ShopItemKind.FRAME && item.id in profile.unlockedFrames
                    val equipped = item.kind == ShopItemKind.FRAME && item.id == profile.equippedFrame
                    val canAfford = profile.gems >= item.costGems

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (equipped) SuccessContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = if (equipped) BorderStroke(2.dp, SuccessGreen) else null,
                        modifier = Modifier.fillMaxWidth().testTag("shop_item_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                                    OutlinedButton(onClick = { onEquipFrame(item.id) }) {
                                        Text("Equip")
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onPurchase(item) },
                                        enabled = canAfford,
                                        colors = ButtonDefaults.buttonColors(containerColor = item.accentColor)
                                    ) {
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${item.costGems}")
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
