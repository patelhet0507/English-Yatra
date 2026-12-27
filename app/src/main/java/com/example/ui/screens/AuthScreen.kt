package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.Offset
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
import com.example.ui.components.YatraCard
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.FredokaDisplay
import com.example.ui.theme.HeartCoral
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.SaffronSecondary
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealPrimaryBright
import com.example.ui.theme.YatraElevation
import com.example.ui.theme.YatraLayout
import com.example.ui.theme.YatraRadius
import com.example.ui.theme.YatraSpacing
import com.example.ui.theme.YatraStroke

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val performSignIn: () -> Unit = {
        if (!isLoading) {
            errorMsg = null
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    errorMsg = msg
                },
                scope = scope,
                onAuthCancelled = {
                    isLoading = false
                }
            )
        }
    }

    YatraAtmosphericBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                // Split Editorial Composition for Tablets & Foldables
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(YatraSpacing.xl),
                    horizontalArrangement = Arrangement.spacedBy(YatraSpacing.xl, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 460.dp)
                            .height(480.dp)
                            .clip(RoundedCornerShape(YatraRadius.hero))
                    ) {
                        HeroArtworkCanvas(modifier = Modifier.fillMaxSize())
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(YatraSpacing.xl),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.height(YatraSpacing.xs))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AppLogoBadge(
                                    size = 84.dp,
                                    cornerRadius = 26.dp,
                                    mood = StreakLogoMood.HAPPY
                                )
                                Spacer(Modifier.height(YatraSpacing.md))
                                HeroLanguageBadge()
                                Spacer(Modifier.height(YatraSpacing.md))
                                Text(
                                    text = "English Yatra",
                                    fontFamily = FredokaDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 38.sp,
                                    color = Color.White,
                                    letterSpacing = (-0.5).sp
                                )
                                Spacer(Modifier.height(6.dp))
                                GujaratiText(
                                    text = "અંગ્રેજી યાત્રા — શરૂઆતથી પ્રવાહિતા સુધી",
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                text = "48 Structured Lessons • AI Mitra • Offline Ready",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 520.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AuthContentColumn(
                            isLoading = isLoading,
                            errorMsg = errorMsg,
                            onSignIn = performSignIn
                        )
                    }
                }
            } else {
                // Balanced Portrait Flow with Clean Curved Seam
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                    ) {
                        HeroArtworkCanvas(modifier = Modifier.fillMaxSize())

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .align(Alignment.Center)
                                .padding(horizontal = YatraSpacing.xl, vertical = YatraSpacing.md),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HeroLanguageBadge()
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "English Yatra",
                                fontFamily = FredokaDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = Color.White,
                                letterSpacing = (-0.5).sp
                            )
                            Spacer(Modifier.height(4.dp))
                            GujaratiText(
                                text = "અંગ્રેજી યાત્રા — શરૂઆતથી પ્રવાહિતા સુધી",
                                color = Color.White.copy(alpha = 0.94f),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .align(Alignment.BottomCenter)
                        ) {}
                    }

                    // Floating dynamic logo overlapping seam cleanly
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.offset(y = (-38).dp)) {
                            AppLogoBadge(
                                size = 76.dp,
                                cornerRadius = 24.dp,
                                mood = StreakLogoMood.HAPPY
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = YatraLayout.maxNarrowWidth)
                            .padding(horizontal = YatraSpacing.lg)
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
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
private fun HeroArtworkCanvas(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    Box(modifier = modifier) {
        if (isPreview) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_journey),
                contentDescription = "English Yatra learning journey illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(R.drawable.img_hero_journey)
                    .crossfade(true)
                    .build(),
                contentDescription = "English Yatra learning journey illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF3A5A40).copy(alpha = 0.72f),
                            Color(0xFF588157).copy(alpha = 0.56f),
                            Color(0xFF2D4331).copy(alpha = 0.88f)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.14f)
            )
            drawCircle(
                color = SaffronSecondary.copy(alpha = 0.16f),
                radius = size.width * 0.24f,
                center = Offset(size.width * 0.08f, size.height * 0.28f)
            )
        }
    }
}

@Composable
private fun HeroLanguageBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.18f),
        border = BorderStroke(YatraStroke.hairline, Color.White.copy(alpha = 0.35f))
    ) {
        Text(
            text = "GUJARATI  →  ENGLISH",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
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
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StaggeredEntrance(index = 0) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Speak English with Confidence",
                    fontFamily = FredokaDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(6.dp))
                GujaratiText(
                    text = "A-Z થી શરૂ કરીને AI શિક્ષક, વાર્તાઓ, રોલપ્લે અને બોલવાના અભ્યાસ સાથે દરરોજ શીખો.",
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        StaggeredEntrance(index = 1) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    FeatureGridCard(
                        icon = Icons.Rounded.SportsEsports,
                        title = "Levels 0–5 Map",
                        subtitleGu = "48 પાઠ • XP અને બેજ",
                        tint = TealPrimaryBright,
                        modifier = Modifier.weight(1f)
                    )
                    FeatureGridCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "325+ Words",
                        subtitleGu = "ગુજરાતી ઉચ્ચાર સાથે",
                        tint = SaffronSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    FeatureGridCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "AI Tutor Mitra",
                        subtitleGu = "રોલપ્લે અને ફોટો અનુવાદ",
                        tint = IndigoTertiary,
                        modifier = Modifier.weight(1f)
                    )
                    FeatureGridCard(
                        icon = Icons.Rounded.GraphicEq,
                        title = "Speaking Coach",
                        subtitleGu = "માઈક્રોફોન વડે અભ્યાસ",
                        tint = HeartCoral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        if (errorMsg != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                border = BorderStroke(YatraStroke.hairline, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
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

        val signInInteraction = remember { MutableInteractionSource() }
        Surface(
            onClick = onSignIn,
            enabled = !isLoading,
            interactionSource = signInInteraction,
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = YatraElevation.raised,
            modifier = Modifier
                .fillMaxWidth()
                .height(YatraLayout.buttonHeightHero)
                .tactilePressScale(signInInteraction, pressedScale = 0.97f, enabled = !isLoading)
                .testTag("google_sign_in_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Signing in...",
                        fontFamily = FredokaDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "G",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = TealPrimary
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Continue with Google  •  શરૂ કરો",
                        fontFamily = FredokaDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Streaks, XP & vocabulary sync securely with Google",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FeatureGridCard(
    icon: ImageVector,
    title: String,
    subtitleGu: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    YatraCard(
        shape = RoundedCornerShape(YatraRadius.card),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                fontFamily = FredokaDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            GujaratiText(
                subtitleGu,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
