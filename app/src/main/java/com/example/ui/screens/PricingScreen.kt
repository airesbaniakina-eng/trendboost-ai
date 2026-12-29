package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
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

private data class PricingTier(
    val id: String,
    val name: String,
    val monthlyPrice: String,
    val annualPrice: String,
    val subtitle: String,
    val badge: String,
    val accent: Color,
    val container: Color,
    val features: List<String>,
    val isActive: Boolean,
    val isPopular: Boolean = false
)

private val PRICING_TIERS = listOf(
    PricingTier(
        id = "free",
        name = "Free",
        monthlyPrice = "0 €",
        annualPrice = "0 €",
        subtitle = "Idéal pour découvrir TrendBoost AI sans risque",
        badge = "ACTIF • GRATUIT",
        accent = EmeraldSuccess,
        container = EmeraldContainer,
        features = listOf(
            "Accès aux 5 outils IA en FR & EN",
            "Générateur de Scripts, Hashtags, Idées & Descriptions",
            "Calendrier éditorial hebdo & mensuel local",
            "Historique et favoris pour réutiliser vos résultats",
            "Mode Démo instantané sans carte bancaire"
        ),
        isActive = true
    ),
    PricingTier(
        id = "starter",
        name = "Starter",
        monthlyPrice = "9 €",
        annualPrice = "7 €",
        subtitle = "Pour les créateurs réguliers qui publient chaque semaine",
        badge = "POPULAIRE • BIENTÔT",
        accent = ElectricBlue,
        container = ElectricBlueContainer,
        features = listOf(
            "Tout ce qui est inclus dans Free",
            "Quotas IA étendus pour une création quotidienne",
            "Stratégies hebdomadaires IA personnalisées",
            "Synchronisation multi-appareils prioritaire",
            "Export rapide vers votre workflow vidéo"
        ),
        isActive = false,
        isPopular = true
    ),
    PricingTier(
        id = "pro",
        name = "Pro",
        monthlyPrice = "24 €",
        annualPrice = "19 €",
        subtitle = "Pour les créateurs ambitieux, équipes et studios",
        badge = "PRO • BIENTÔT",
        accent = NeonPurple,
        container = PurpleContainer,
        features = listOf(
            "Tout ce qui est inclus dans Starter",
            "Générations haute capacité sans friction",
            "Calendriers multi-marques & séries virales",
            "Modèles de hooks et tons éditoriaux avancés",
            "Support prioritaire dédié"
        ),
        isActive = false
    )
)

@Composable
fun PricingScreen(
    isWide: Boolean,
    userEmail: String?,
    userDisplayName: String?,
    onSignOut: () -> Unit,
    isDemoMode: Boolean = false,
    onExitDemo: (() -> Unit)? = null,
    onConnectGoogle: (() -> Unit)? = null,
    onGetStarted: (() -> Unit)? = null
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp)
    ) {
        PricingContent(
            isWide = isWide,
            userEmail = userEmail,
            userDisplayName = userDisplayName,
            onSignOut = if (isDemoMode) null else onSignOut,
            onGetStarted = onGetStarted,
            isDemoMode = isDemoMode,
            onExitDemo = onExitDemo,
            onConnectGoogle = onConnectGoogle
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun PricingContent(
    isWide: Boolean,
    userEmail: String?,
    userDisplayName: String?,
    onSignOut: (() -> Unit)?,
    onGetStarted: (() -> Unit)?,
    isDemoMode: Boolean = false,
    onExitDemo: (() -> Unit)? = null,
    onConnectGoogle: (() -> Unit)? = null
) {
    var selectedPreviewTier by remember { mutableStateOf<PricingTier?>(null) }
    var annualBilling by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Des plans pensés pour grandir",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Comparez Free, Starter et Pro. Aucune facturation automatique.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isDemoMode) {
                StatusPill(
                    text = "MODE DÉMO",
                    containerColor = AmberContainer,
                    contentColor = AmberWarning,
                    modifier = Modifier.testTag("pricing_demo_badge")
                )
            }
        }

        // Billing cycle toggle (preview only — no automatic charges)
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MidnightBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!annualBilling) ElectricBlueContainer else Color.Transparent)
                        .clickable { annualBilling = false }
                        .testTag("pricing_billing_monthly"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mensuel",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!annualBilling) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (annualBilling) Modifier.background(TrendBoostGradients.BrandPrimary)
                            else Modifier.background(Color.Transparent)
                        )
                        .clickable { annualBilling = true }
                        .testTag("pricing_billing_annual"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Annuel  (-20 %)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (annualBilling) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Security & No-Auto-Charge reassurance banner
        Surface(
            color = EmeraldContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Aucun paiement requis et aucun service payant ne sera activé automatiquement. Vos données restent privées et les clés API sont protégées côté serveur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite
                )
            }
        }

        // Free / Starter / Pro Pricing Cards
        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PRICING_TIERS.forEach { tier ->
                    PricingTierCard(
                        tier = tier,
                        annualBilling = annualBilling,
                        fillHeight = true,
                        onAction = {
                            if (tier.isActive) {
                                onGetStarted?.invoke()
                            } else {
                                selectedPreviewTier = tier
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            PRICING_TIERS.forEach { tier ->
                PricingTierCard(
                    tier = tier,
                    annualBilling = annualBilling,
                    onAction = {
                        if (tier.isActive) {
                            onGetStarted?.invoke()
                        } else {
                            selectedPreviewTier = tier
                        }
                    }
                )
            }
        }

        // Privacy / API Security card
        GlassCard(
            contentPadding = PaddingValues(16.dp),
            borderColor = MidnightBorder
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sécurité & confidentialité",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                    Text(
                        text = "Aucune clé API n'est exposée dans le client. Vos publications et créations en Mode Démo restent enregistrées uniquement sur votre appareil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Demo session card or Account & Sign-Out Card
        if (isDemoMode) {
            GlassCard(
                contentPadding = PaddingValues(16.dp),
                borderColor = AmberWarning.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            tint = AmberWarning
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Session Mode Démo",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Contenus d'exemple & calendrier local • Aucun compte requis",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onConnectGoogle != null) {
                    Spacer(Modifier.height(14.dp))
                    GradientPrimaryButton(
                        text = "Connecter Google (optionnel)",
                        onClick = onConnectGoogle,
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "demo_connect_google_button"
                    )
                }
                if (onExitDemo != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onExitDemo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("exit_demo_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MidnightBorder)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Quitter le Mode Démo", color = PureWhite)
                    }
                }
            }
        } else if (onSignOut != null) {
            GlassCard(
                contentPadding = PaddingValues(16.dp),
                borderColor = MidnightBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ElectricBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = ElectricBlue
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName ?: "Compte Google",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = userEmail ?: "Connecté avec Google",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CoralError.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = CoralError,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Déconnexion", color = CoralError)
                }
            }
        }
    }

    selectedPreviewTier?.let { tier ->
        AlertDialog(
            onDismissRequest = { selectedPreviewTier = null },
            containerColor = MidnightCard,
            title = { Text("Plan ${tier.name} — Aperçu", color = PureWhite) },
            text = {
                Text(
                    "Le plan ${tier.name} sera disponible dans une future mise à jour de TrendBoost AI. Aucun paiement n'est demandé et aucun service payant ne s'active automatiquement.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedPreviewTier = null }) {
                    Text("Compris", color = ElectricBlue)
                }
            }
        )
    }
}

@Composable
private fun PricingTierCard(
    tier: PricingTier,
    annualBilling: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false
) {
    val displayedPrice = if (annualBilling) tier.annualPrice else tier.monthlyPrice
    val borderColor = when {
        tier.isPopular -> ElectricBlue.copy(alpha = 0.72f)
        tier.isActive -> EmeraldSuccess.copy(alpha = 0.6f)
        else -> MidnightBorder
    }

    GlassCard(
        modifier = modifier,
        borderColor = borderColor,
        backgroundColor = if (tier.isPopular) MidnightDeep.copy(alpha = 0.94f) else MidnightCard.copy(alpha = 0.92f),
        contentPadding = PaddingValues(18.dp)
    ) {
        StatusPill(
            text = tier.badge,
            containerColor = tier.container,
            contentColor = tier.accent
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = tier.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = displayedPrice,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = tier.accent
            )
            Text(
                text = "/ mois",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = tier.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        tier.features.forEach { feature ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = tier.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = feature,
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite
                )
            }
        }
        if (fillHeight) {
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(16.dp))
        } else {
            Spacer(Modifier.height(16.dp))
        }
        if (tier.isActive) {
            GradientPrimaryButton(
                text = "Forfait actuel (Free)",
                onClick = onAction,
                icon = null,
                modifier = Modifier.fillMaxWidth(),
                testTag = "pricing_tier_free_button"
            )
        } else {
            OutlinedButton(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pricing_tier_${tier.id}_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (tier.isPopular) ElectricBlue else ElectricBluePrimary.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "Découvrir ${tier.name}",
                    color = if (tier.isPopular) ElectricBlue else PureWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
