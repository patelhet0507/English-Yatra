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
import com.example.ui.components.YatraRouteBackdrop
import com.example.ui.components.YatraEyebrow
import com.example.ui.components.YatraNoticeBanner
import com.example.ui.components.YatraRouteRule
import com.example.ui.components.tactilePressScale
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.YatraColors
import com.example.ui.theme.YatraEyebrowStyle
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
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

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
            if (credentialManager != null) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    scope = scope,
                    onAuthSuccess = onAuthSuccess,
                    onUnauthenticated = {}
                )
            }
        }
    }

    YatraAtmosphericBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            YatraRouteBackdrop(modifier = Modifier.fillMaxSize())
            val isWide = maxWidth >= 820.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(YatraSpacing.xl),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    JournalCoverPanel(
                        modifier = Modifier
                            .weight(1.06f)
                            .fillMaxHeight()
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.94f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            AuthContentColumn(
                                isLoading = isLoading,
                                errorMsg = errorMsg,
                                onSignIn = performSignIn
                            )
                        }
                    }
                }
            } else {
                // Frontispiece layout: pine "cover plate" above, paper colophon below.
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    CompactCoverPlate()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentWidthCompat()
                            .padding(horizontal = 24.dp)
                            .padding(top = 26.dp)
                            .navigationBarsPadding()
                    ) {
                        AuthContentColumn(
                            isLoading = isLoading,
                            errorMsg = errorMsg,
                            onSignIn = performSignIn
                        )
                        Spacer(Modifier.height(28.dp))
                    }
                }
            }
        }
    }
}

/** Center the content column on compact screens while keeping the background full-bleed. */
private fun Modifier.wrapContentWidthCompat(): Modifier = this.widthIn(max = YatraLayout.maxNarrowWidth).fillMaxWidth()

@Composable
private fun CompactCoverPlate() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .background(YatraColors.heroSurface)
    ) {
        EditorialHeroArtwork(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to YatraColors.heroSurface.copy(alpha = 0.86f),
                            0.55f to YatraColors.heroSurface.copy(alpha = 0.62f),
                            1.0f to YatraColors.heroSurface.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppLogoBadge(size = 42.dp, cornerRadius = 12.dp, mood = StreakLogoMood.HAPPY)
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "English Yatra",
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 23.sp,
                        lineHeight = 26.sp,
                        color = YatraColors.onHeroSurface
                    )
                    Text(
                        text = "THE ALMANAC EDITION",
                        style = YatraEyebrowStyle,
                        fontSize = 9.5.sp,
                        color = YatraColors.heroAccent
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ગુજરાતીથી અંગ્રેજી સુધીની શાંત યાત્રા",
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 28.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.2).sp,
                    color = YatraColors.onHeroSurface
                )
                Text(
                    text = "A quiet daily practice in reading, listening, speaking and everyday English.",
                    style = MaterialTheme.typography.bodySmall,
                    color = YatraColors.onHeroSurfaceMuted,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun JournalCoverPanel(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(YatraRadius.hero))
            .background(YatraColors.heroSurface)
    ) {
        EditorialHeroArtwork(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(YatraRadius.hero))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to YatraColors.heroSurface.copy(alpha = 0.78f),
                            0.42f to YatraColors.heroSurface.copy(alpha = 0.46f),
                            1.0f to YatraColors.heroSurface.copy(alpha = 0.96f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppLogoBadge(size = 44.dp, cornerRadius = 13.dp, mood = StreakLogoMood.CALM)
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "English Yatra",
                        fontFamily = EditorialSerif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                        lineHeight = 27.sp,
                        color = YatraColors.onHeroSurface
                    )
                    Text(
                        text = "THE ALMANAC EDITION · VOL. 01",
                        style = YatraEyebrowStyle,
                        fontSize = 9.5.sp,
                        color = YatraColors.heroAccent
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp, 1.5.dp)
                            .background(YatraColors.heroAccent)
                    )
                    Text(
                        text = "GUJARATI  →  ENGLISH",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.8.sp,
                        color = YatraColors.heroAccent
                    )
                }
                Text(
                    text = "A calm daily sanctuary for fluent English.",
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 44.sp,
                    lineHeight = 47.sp,
                    letterSpacing = (-0.5).sp,
                    color = YatraColors.onHeroSurface
                )
                GujaratiText(
                    text = "અંગ્રેજી યાત્રા — શરૂઆતથી આત્મવિશ્વાસ સુધી, દરરોજ થોડું થોડું.",
                    color = YatraColors.onHeroSurfaceMuted,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(YatraColors.onHeroSurface.copy(alpha = 0.16f))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    CoverMetric("48", "Guided lessons")
                    CoverMetric("325+", "Bilingual words")
                    CoverMetric("24×7", "AI Mitra")
                }
            }
        }
    }
}

@Composable
private fun CoverMetric(value: String, label: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            fontFamily = EditorialSerif,
            fontSize = 24.sp,
            lineHeight = 27.sp,
            color = YatraColors.onHeroSurface
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.5.sp,
            letterSpacing = 1.sp,
            color = YatraColors.onHeroSurfaceMuted
        )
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                YatraEyebrow("Begin the journey")
                Text(
                    text = "Learn English gently, at your own pace.",
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Normal,
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    letterSpacing = (-0.35).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                GujaratiText(
                    text = "A-Z થી શરૂ કરીને AI શિક્ષક, વાર્તાઓ, રોલપ્લે અને બોલવાના અભ્યાસ સાથે દરરોજ શાંતિથી શીખો.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        StaggeredEntrance(index = 1) {
            Column(modifier = Modifier.fillMaxWidth()) {
                YatraRouteRule(modifier = Modifier.padding(bottom = 2.dp))
                AuthFeatureRow(
                    index = "01",
                    icon = Icons.Outlined.Route,
                    title = "Guided Levels 0–5 Path",
                    subtitleGu = "48 પાઠ • સ્ટેપ-બાય-સ્ટેપ પ્રગતિ"
                )
                HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.8f))
                AuthFeatureRow(
                    index = "02",
                    icon = Icons.Outlined.MenuBook,
                    title = "325+ Bilingual Lexicon",
                    subtitleGu = "ગુજરાતી ઉચ્ચાર અને ફ્લેશકાર્ડ્સ"
                )
                HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.8f))
                AuthFeatureRow(
                    index = "03",
                    icon = Icons.Outlined.AutoAwesome,
                    title = "AI Mitra & Roleplay Studio",
                    subtitleGu = "વાતચીત, ફોટો અનુવાદ અને લેખન સહાય"
                )
                HorizontalDivider(color = YatraColors.hairlineBorder.copy(alpha = 0.8f))
                AuthFeatureRow(
                    index = "04",
                    icon = Icons.Outlined.GraphicEq,
                    title = "Calm Speaking Coach",
                    subtitleGu = "માઈક્રોફોન વડે ઉચ્ચાર અભ્યાસ"
                )
            }
        }

        if (errorMsg != null) {
            YatraNoticeBanner(
                eyebrow = "Sign-in issue",
                title = "Couldn't sign you in",
                message = errorMsg,
                tone = com.example.ui.components.YatraBannerTone.DANGER,
                icon = Icons.Outlined.VerifiedUser
            )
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
                            color = YatraColors.onHeroSurface,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "G",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = YatraColors.heroSurface
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "· શરૂ કરો",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.74f)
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    index: String,
    icon: ImageVector,
    title: String,
    subtitleGu: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = index,
            fontFamily = EditorialSerif,
            fontSize = 19.sp,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.width(26.dp)
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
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
