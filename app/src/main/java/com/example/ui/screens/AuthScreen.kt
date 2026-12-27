package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.core.attemptAutoSignIn
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.AppLogoBadge
import com.example.ui.components.GujaratiText
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.StreakLogoMood
import com.example.ui.components.YatraAtmosphericBackground
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var autoAttempted by remember { mutableStateOf(false) }

    val performSignIn: () -> Unit = {
        if (!isLoading) {
            isLoading = true
            errorMsg = null
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    errorMsg = msg
                },
                onAuthCancelled = {
                    isLoading = false
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        if (!autoAttempted) {
            autoAttempted = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = onAuthSuccess,
                onUnauthenticated = {}
            )
        }
    }

    YatraAtmosphericBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 760.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(YatraSpacing.xl),
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xl),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp))
                    ) {
                        EditorialHeroArtwork(modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFF162F27).copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(YatraSpacing.xxl),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppLogoBadge(size = 44.dp, cornerRadius = 13.dp, mood = StreakLogoMood.HAPPY)
                                Text(
                                    text = "English Yatra",
                                    fontFamily = EditorialSerif,
                                    fontSize = 26.sp,
                                    color = Color(0xFF1E3F35)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "GUJARATI  TO  ENGLISH",
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 1.6.sp,
                                    color = Color(0xFFF7F3EC).copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "A calm daily sanctuary for fluent English.",
                                    fontFamily = EditorialSerif,
                                    fontSize = 38.sp,
                                    lineHeight = 42.sp,
                                    color = Color(0xFFF7F3EC)
                                )
                                GujaratiText(
                                    text = "અંગ્રેજી યાત્રા — શરૂઆતથી આત્મવિશ્વાસ સુધી",
                                    color = Color(0xFFF7F3EC).copy(alpha = 0.88f),
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .widthIn(max = 480.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.Start
                    ) {
                        AuthContentColumn(
                            isLoading = isLoading,
                            errorMsg = errorMsg,
                            onSignIn = performSignIn
                        )
                    }
                }
            } else {
                // Serene Full-Bleed Botanical Editorial Portrait Layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp)
                    ) {
                        EditorialHeroArtwork(modifier = Modifier.fillMaxSize())

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .align(Alignment.TopCenter)
                                .padding(top = 24.dp, start = 24.dp, end = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLogoBadge(
                                size = 50.dp,
                                cornerRadius = 15.dp,
                                mood = StreakLogoMood.HAPPY
                            )
                            Text(
                                text = "English Yatra",
                                fontFamily = EditorialSerif,
                                fontSize = 38.sp,
                                lineHeight = 40.sp,
                                color = Color(0xFF1E3F35),
                                textAlign = TextAlign.Center
                            )
                            GujaratiText(
                                text = "અંગ્રેજી યાત્રા",
                                color = Color(0xFF1E3F35).copy(alpha = 0.78f),
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Soft curved warm ivory blend at bottom horizon
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.background
                                        )
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = YatraLayout.maxNarrowWidth)
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                            .navigationBarsPadding()
                    ) {
                        AuthContentColumn(
                            isLoading = isLoading,
                            errorMsg = errorMsg,
                            onSignIn = performSignIn
                        )
                        Spacer(Modifier.height(YatraSpacing.xl))
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialHeroArtwork(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    if (isPreview) {
        Image(
            painter = painterResource(id = R.drawable.img_editorial_hero_1798365415404),
            contentDescription = "Calm botanical path illustrating the English Yatra journey",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(R.drawable.img_editorial_hero_1798365415404)
                .crossfade(true)
                .build(),
            contentDescription = "Calm botanical path illustrating the English Yatra journey",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
private fun AuthContentColumn(
    isLoading: Boolean,
    errorMsg: String?,
    onSignIn: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        StaggeredEntrance(index = 0) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "GUJARATI  →  ENGLISH",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.4.sp,
                    color = SaffronSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Learn English gently, at your own pace.",
                    fontFamily = EditorialSerif,
                    fontSize = 31.sp,
                    lineHeight = 35.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                GujaratiText(
                    text = "A-Z થી શરૂ કરીને AI શિક્ષક, વાર્તાઓ, રોલપ્લે અને બોલવાના અભ્યાસ સાથે દરરોજ શાંતિથી શીખો.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Open, cardless editorial feature list separated by whisper-soft linen rules
        StaggeredEntrance(index = 1) {
            Column(modifier = Modifier.fillMaxWidth()) {
                AuthFeatureRow(
                    icon = Icons.Outlined.Route,
                    title = "Guided Levels 0–5 Path",
                    subtitleGu = "48 પાઠ • સ્ટેપ-બાય-સ્ટેપ પ્રગતિ"
                )
                HorizontalDivider(color = YatraColors.hairlineBorder)
                AuthFeatureRow(
                    icon = Icons.Outlined.MenuBook,
                    title = "325+ Bilingual Lexicon",
                    subtitleGu = "ગુજરાતી ઉચ્ચાર અને ફ્લેશકાર્ડ્સ"
                )
                HorizontalDivider(color = YatraColors.hairlineBorder)
                AuthFeatureRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "AI Mitra & Roleplay Studio",
                    subtitleGu = "વાતચીત, ફોટો અનુવાદ અને લેખન સહાય"
                )
                HorizontalDivider(color = YatraColors.hairlineBorder)
                AuthFeatureRow(
                    icon = Icons.Outlined.GraphicEq,
                    title = "Calm Speaking Coach",
                    subtitleGu = "માઈક્રોફોન વડે ઉચ્ચાર અભ્યાસ"
                )
            }
        }

        if (errorMsg != null) {
            Surface(
                shape = RoundedCornerShape(YatraRadius.button),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.error.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(14.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            val signInInteraction = remember { MutableInteractionSource() }
            Surface(
                onClick = onSignIn,
                enabled = !isLoading,
                interactionSource = signInInteraction,
                shape = RoundedCornerShape(YatraRadius.button),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(YatraLayout.buttonHeightHero)
                    .tactilePressScale(signInInteraction, pressedScale = 0.985f, enabled = !isLoading)
                    .testTag("google_sign_in_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Signing in...",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFFDFA),
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "G",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TealPrimary
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google  ·  શરૂ કરો",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Your progress syncs securely with Google",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    title: String,
    subtitleGu: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            GujaratiText(
                text = subtitleGu,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
