package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.TrendBoostLogoMark
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralErrorContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.TrendBoostGradients
import com.example.ui.theme.VibrantPurple

private enum class AuthPageMode {
    LANDING,
    LOGIN,
    SIGNUP,
    PRICING_PREVIEW
}

@Composable
fun AuthLandingScreen(
    onAuthSuccess: () -> Unit,
    onEnterDemoMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var mode by remember { mutableStateOf(AuthPageMode.LANDING) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (mode != AuthPageMode.LANDING) {
        BackHandler {
            errorMessage = null
            mode = AuthPageMode.LANDING
        }
    }

    val triggerGoogleSignIn: () -> Unit = {
        errorMessage = null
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
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TrendBoostGradients.AmbientBackground)
            .safeDrawingPadding()
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 840.dp
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = if (isWide) 40.dp else 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp)
                ) {
                    // Top SaaS Navigation Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    errorMessage = null
                                    mode = AuthPageMode.LANDING
                                }
                                .padding(end = 8.dp, top = 6.dp, bottom = 6.dp)
                        ) {
                            TrendBoostLogoMark(size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = stringResource(R.string.tagline),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isWide) {
                                TextButton(
                                    onClick = { mode = AuthPageMode.PRICING_PREVIEW },
                                    modifier = Modifier.testTag("landing_pricing_nav_button")
                                ) {
                                    Text("Tarifs", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(
                                    onClick = {
                                        errorMessage = null
                                        mode = AuthPageMode.LOGIN
                                    },
                                    modifier = Modifier.testTag("landing_login_nav_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.auth_tab_login),
                                        color = PureWhite
                                    )
                                }
                                GradientPrimaryButton(
                                    text = stringResource(R.string.auth_try_free),
                                    onClick = onEnterDemoMode,
                                    icon = Icons.Rounded.RocketLaunch,
                                    testTag = "landing_top_try_free_button"
                                )
                            } else {
                                TextButton(
                                    onClick = {
                                        errorMessage = null
                                        mode = AuthPageMode.LOGIN
                                    },
                                    modifier = Modifier.testTag("landing_login_nav_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.auth_tab_login),
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    when (mode) {
                        AuthPageMode.LANDING -> LandingContent(
                            isWide = isWide,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onEnterDemoMode = onEnterDemoMode,
                            onStartFree = { mode = AuthPageMode.SIGNUP },
                            onGoLogin = { mode = AuthPageMode.LOGIN },
                            onViewPricing = { mode = AuthPageMode.PRICING_PREVIEW },
                            onGoogleSignIn = triggerGoogleSignIn
                        )

                        AuthPageMode.LOGIN, AuthPageMode.SIGNUP -> AuthCardSection(
                            isSignUp = mode == AuthPageMode.SIGNUP,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onEnterDemoMode = onEnterDemoMode,
                            onSwitchMode = { newIsSignUp ->
                                errorMessage = null
                                mode = if (newIsSignUp) AuthPageMode.SIGNUP else AuthPageMode.LOGIN
                            },
                            onBack = {
                                errorMessage = null
                                mode = AuthPageMode.LANDING
                            },
                            onGoogleSignIn = triggerGoogleSignIn
                        )

                        AuthPageMode.PRICING_PREVIEW -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                IconButton(
                                    onClick = { mode = AuthPageMode.LANDING },
                                    modifier = Modifier.testTag("pricing_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.auth_back_landing),
                                        tint = PureWhite
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.auth_back_landing),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            PricingContent(
                                isWide = isWide,
                                userEmail = null,
                                userDisplayName = null,
                                onSignOut = null,
                                onGetStarted = onEnterDemoMode
                            )
                        }
                    }

                    Spacer(Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
private fun LandingContent(
    isWide: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onEnterDemoMode: () -> Unit,
    onStartFree: () -> Unit,
    onGoLogin: () -> Unit,
    onViewPricing: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.1f)) {
                HeroTextBlock(
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    onEnterDemoMode = onEnterDemoMode,
                    onGoogleSignIn = onGoogleSignIn,
                    onStartFree = onStartFree,
                    onViewPricing = onViewPricing
                )
            }
            Box(modifier = Modifier.weight(0.9f)) {
                HeroVisualBanner()
            }
        }
    } else {
        HeroVisualBanner()
        Spacer(Modifier.height(20.dp))
        HeroTextBlock(
            isLoading = isLoading,
            errorMessage = errorMessage,
            onEnterDemoMode = onEnterDemoMode,
            onGoogleSignIn = onGoogleSignIn,
            onStartFree = onStartFree,
            onViewPricing = onViewPricing
        )
    }

    Spacer(Modifier.height(26.dp))

    // SaaS Metrics / Highlights Strip
    val highlights = listOf(
        Triple("5 outils IA", "Studio complet", ElectricBlue),
        Triple("FR & EN", "Bilingue natif", NeonPurple),
        Triple("20 tags / clic", "SEO & viralité", Color(0xFFF59E0B)),
        Triple("100 % privé", "Stockage local", EmeraldSuccess)
    )
    val hlCols = if (isWide) 4 else 2
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        highlights.chunked(hlCols).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { (value, label, accent) ->
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        borderColor = accent.copy(alpha = 0.28f),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(30.dp))

    Text(
        text = "Tout ce qu'il faut pour percer sur TikTok & YouTube Shorts",
        style = MaterialTheme.typography.headlineMedium,
        color = PureWhite
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Conçu pour les créateurs débutants comme confirmés.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(16.dp))

    val features = listOf(
        Triple(Icons.Rounded.Movie, "Scripts IA viraux", "Hooks 0–3s, rythme et CTA prêts à filmer en FR ou EN.") to ElectricBlue,
        Triple(Icons.Rounded.Tag, "Hashtags ciblés", "20 hashtags classés : populaires, niche et descriptifs.") to NeonPurple,
        Triple(Icons.Rounded.Lightbulb, "Idées tendance", "10 idées vidéo originales avec hook et format adaptés à votre niche.") to Color(0xFFF59E0B),
        Triple(Icons.Rounded.ShortText, "Descriptions SEO", "5 légendes engageantes avec accroche, CTA et hashtags.") to EmeraldSuccess,
        Triple(Icons.Rounded.CalendarMonth, "Planificateur", "Calendrier hebdo & mensuel sauvegardé localement.") to ElectricBluePrimary,
        Triple(Icons.Rounded.History, "Historique & favoris", "Retrouvez, mettez en favoris et réutilisez chaque génération.") to VibrantPurple
    )

    val columns = if (isWide) 3 else 1
    features.chunked(columns).forEach { rowItems ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rowItems.forEach { (triple, color) ->
                FeatureTile(
                    icon = triple.first,
                    title = triple.second,
                    description = triple.third,
                    accent = color,
                    modifier = Modifier.weight(1f)
                )
            }
            repeat(columns - rowItems.size) {
                Spacer(Modifier.weight(1f))
            }
        }
    }

    Spacer(Modifier.height(22.dp))

    // 3-Step Workflow Section
    Text(
        text = "Comment ça marche",
        style = MaterialTheme.typography.headlineMedium,
        color = PureWhite
    )
    Spacer(Modifier.height(12.dp))
    val steps = listOf(
        Triple("01", "Choisissez un outil", "Scripts, hashtags, idées virales, descriptions ou planning hebdo.") to ElectricBlue,
        Triple("02", "Générez en quelques secondes", "Personnalisez plateforme, langue et ton puis copiez en 1 clic.") to NeonPurple,
        Triple("03", "Planifiez & publiez", "Enregistrez vos favoris et organisez votre calendrier éditorial.") to EmeraldSuccess
    )
    if (isWide) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            steps.forEach { (triple, accent) ->
                WorkflowStepCard(
                    number = triple.first,
                    title = triple.second,
                    description = triple.third,
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            steps.forEach { (triple, accent) ->
                WorkflowStepCard(
                    number = triple.first,
                    title = triple.second,
                    description = triple.third,
                    accent = accent
                )
            }
        }
    }

    Spacer(Modifier.height(22.dp))

    // Bottom Call To Action & Security Reassurance
    GlassCard(
        borderColor = ElectricBluePrimary.copy(alpha = 0.45f),
        backgroundColor = MidnightCard,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(
                    text = "SÉCURISÉ • SANS ENGAGEMENT",
                    containerColor = EmeraldContainer,
                    contentColor = EmeraldSuccess
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Prêt à lancer votre prochaine vidéo virale ?",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Testez les 5 outils dès maintenant sans compte, sans téléphone et sans carte bancaire. Aucun service payant n'est activé automatiquement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            IconButton(
                onClick = onEnterDemoMode,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ElectricBlueContainer)
                    .testTag("cta_demo_icon_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = "Essayer gratuitement en Mode Démo",
                    tint = ElectricBlue
                )
            }
        }
    }

    Spacer(Modifier.height(20.dp))

    // SaaS Footer
    if (isWide) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TrendBoost AI • Create. Grow. Go Viral.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onViewPricing) {
                    Text("Tarifs", color = ElectricBlue)
                }
                TextButton(onClick = onGoLogin) {
                    Text("Connexion", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "TrendBoost AI • Create. Grow. Go Viral.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = onViewPricing) {
                    Text("Tarifs", color = ElectricBlue)
                }
                TextButton(onClick = onGoLogin) {
                    Text("Connexion", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun WorkflowStepCard(
    number: String,
    title: String,
    description: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.28f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PureWhite
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HeroVisualBanner() {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_studio)
    } else {
        null
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(24.dp))
            .border(
                BorderStroke(1.dp, ElectricBluePrimary.copy(alpha = 0.35f)),
                RoundedCornerShape(24.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_hero_studio,
            contentDescription = "Illustration futuriste du studio TrendBoost AI",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TrendBoostGradients.HeroOverlay)
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusPill(
                text = "STUDIO IA ACTIF",
                containerColor = ElectricBlueContainer.copy(alpha = 0.9f),
                contentColor = ElectricBlue
            )
            StatusPill(
                text = "TIKTOK • SHORTS",
                containerColor = PurpleContainer.copy(alpha = 0.9f),
                contentColor = NeonPurple
            )
        }
    }
}

@Composable
private fun HeroTextBlock(
    isLoading: Boolean,
    errorMessage: String?,
    onEnterDemoMode: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onStartFree: () -> Unit,
    onViewPricing: () -> Unit
) {
    StatusPill(
        text = stringResource(R.string.auth_badge),
        containerColor = PurpleContainer,
        contentColor = NeonPurple
    )
    Spacer(Modifier.height(14.dp))
    Text(
        text = stringResource(R.string.auth_hero_title),
        style = MaterialTheme.typography.displayLarge,
        color = PureWhite
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = stringResource(R.string.auth_hero_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(20.dp))

    GradientPrimaryButton(
        text = stringResource(R.string.auth_try_free),
        onClick = onEnterDemoMode,
        icon = Icons.Rounded.RocketLaunch,
        modifier = Modifier.fillMaxWidth(),
        testTag = "try_free_demo_button"
    )

    Spacer(Modifier.height(10.dp))

    OutlinedButton(
        onClick = onGoogleSignIn,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("google_sign_in_button"),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ElectricBluePrimary.copy(alpha = 0.55f))
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = ElectricBlue
            )
            Spacer(Modifier.width(8.dp))
            Text("Connexion en cours…", color = PureWhite)
        } else {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = ElectricBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.auth_sign_in_google_optional),
                color = PureWhite
            )
        }
    }

    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onStartFree,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("open_signup_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MidnightBorder)
        ) {
            Text(
                text = stringResource(R.string.auth_tab_signup),
                color = PureWhite
            )
        }
        OutlinedButton(
            onClick = onViewPricing,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("open_pricing_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MidnightBorder)
        ) {
            Text(
                text = stringResource(R.string.auth_explore_pricing),
                color = ElectricBlue
            )
        }
    }

    AnimatedVisibility(visible = errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
        if (errorMessage != null) {
            ErrorBanner(
                message = errorMessage,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }

    Spacer(Modifier.height(12.dp))
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldSuccess,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = stringResource(R.string.auth_demo_free_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AuthCardSection(
    isSignUp: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    onEnterDemoMode: () -> Unit,
    onSwitchMode: (Boolean) -> Unit,
    onBack: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("auth_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.auth_back_landing),
                    tint = PureWhite
                )
            }
            Text(
                text = stringResource(R.string.auth_back_landing),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            borderColor = ElectricBluePrimary.copy(alpha = 0.4f),
            contentPadding = PaddingValues(24.dp)
        ) {
            // Segmented Login / Sign-up toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightDeep)
                    .padding(4.dp)
            ) {
                AuthToggleTab(
                    label = stringResource(R.string.auth_tab_login),
                    selected = !isSignUp,
                    onClick = { onSwitchMode(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_tab_login")
                )
                AuthToggleTab(
                    label = stringResource(R.string.auth_tab_signup),
                    selected = isSignUp,
                    onClick = { onSwitchMode(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_tab_signup")
                )
            }

            Spacer(Modifier.height(22.dp))

            TrendBoostLogoMark(size = 48.dp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(14.dp))

            Text(
                text = if (isSignUp) "Créez votre compte gratuit" else "Content de vous revoir",
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isSignUp) {
                    stringResource(R.string.auth_signup_subtitle)
                } else {
                    stringResource(R.string.auth_login_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            GradientPrimaryButton(
                text = if (isLoading) {
                    "Authentification…"
                } else if (isSignUp) {
                    "S'inscrire avec Google"
                } else {
                    stringResource(R.string.auth_sign_in_google)
                },
                onClick = onGoogleSignIn,
                isLoading = isLoading,
                icon = Icons.Rounded.AutoAwesome,
                modifier = Modifier.fillMaxWidth(),
                testTag = "auth_card_google_button"
            )

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onEnterDemoMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("auth_card_demo_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ElectricBluePrimary.copy(alpha = 0.45f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.RocketLaunch,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Essayer gratuitement (Mode Démo)",
                    color = ElectricBlue
                )
            }

            AnimatedVisibility(visible = errorMessage != null) {
                if (errorMessage != null) {
                    ErrorBanner(
                        message = errorMessage,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MidnightBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Connexion sécurisée via Google. Vos clés IA Gemini restent protégées côté serveur et aucune carte bancaire n'est demandée.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthToggleTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) ElectricBluePrimary else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FeatureTile(
    icon: ImageVector,
    title: String,
    description: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CoralErrorContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Erreur",
                tint = CoralError,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite
            )
        }
    }
}
