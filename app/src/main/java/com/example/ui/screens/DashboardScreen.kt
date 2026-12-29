package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AiToolType
import com.example.data.GeneratedContent
import com.example.data.PlannedPost
import com.example.data.PlannerPlatform
import com.example.data.PostStatus
import com.example.data.UiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColor
import com.example.ui.components.badgeColors
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.TrendBoostGradients
import com.example.ui.theme.VibrantPurple

import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning

@Composable
fun DashboardScreen(
    isWide: Boolean,
    userDisplayName: String?,
    contentsState: UiState<List<GeneratedContent>>,
    plannedPostsState: UiState<List<PlannedPost>>,
    onOpenTool: (AiToolType) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFavorites: () -> Unit = onOpenHistory,
    onOpenPlanner: () -> Unit,
    onOpenPricing: () -> Unit,
    isDemoMode: Boolean = false
) {
    val firstName = userDisplayName
        ?.trim()
        ?.split(" ")
        ?.firstOrNull()
        ?.takeIf { it.isNotBlank() }
        ?: "Créateur"

    val contents = (contentsState as? UiState.Success)?.data.orEmpty()
    val posts = (plannedPostsState as? UiState.Success)?.data.orEmpty()
    val favoriteCount = contents.count { it.favorite }
    val publishedCount = posts.count { PostStatus.fromRaw(it.status).canonical() == PostStatus.PUBLISHED }

    val scriptCount = contents.count { it.toolType == AiToolType.SCRIPT.name }
    val hashtagsCount = contents.count { it.toolType == AiToolType.HASHTAGS.name }
    val ideasCount = contents.count { it.toolType == AiToolType.IDEAS.name }
    val descriptionsCount = contents.count { it.toolType == AiToolType.DESCRIPTION.name }

    val animTotal by animateIntAsState(contents.size, tween(450), label = "total_ai")
    val animFav by animateIntAsState(favoriteCount, tween(450), label = "fav_count")
    val animPlanned by animateIntAsState(posts.size, tween(450), label = "planned_count")
    val animPublished by animateIntAsState(publishedCount, tween(450), label = "published_count")

    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Greeting Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bonjour, $firstName 👋",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Prêt à créer votre prochain contenu viral ?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isDemoMode) {
                StatusPill(
                    text = "MODE DÉMO",
                    containerColor = AmberContainer,
                    contentColor = AmberWarning,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenPricing)
                        .testTag("dashboard_demo_badge")
                )
            } else {
                StatusPill(
                    text = "GRATUIT",
                    containerColor = EmeraldContainer,
                    contentColor = EmeraldSuccess,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onOpenPricing)
                        .testTag("dashboard_plan_badge")
                )
            }
        }

        // Hero Studio Card with generated artwork
        DashboardHeroBanner(
            isDemoMode = isDemoMode,
            onCreateScript = { onOpenTool(AiToolType.SCRIPT) }
        )

        // KPI Stats Grid (clickable shortcuts)
        val stats = listOf(
            StatData("Contenus IA", animTotal.toString(), Icons.Rounded.AutoAwesome, ElectricBlue, onOpenHistory),
            StatData("Favoris", animFav.toString(), Icons.Rounded.Favorite, NeonPurple, onOpenFavorites),
            StatData("Planifiés", animPlanned.toString(), Icons.Rounded.CalendarMonth, ElectricBluePrimary, onOpenPlanner),
            StatData("Publiés", animPublished.toString(), Icons.Rounded.TaskAlt, EmeraldSuccess, onOpenPlanner)
        )
        val statCols = if (isWide) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            stats.chunked(statCols).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { stat ->
                        StatCard(stat = stat, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Detailed Per-Tool AI Generation Statistics
        ToolBreakdownStatsSection(
            scriptCount = scriptCount,
            hashtagsCount = hashtagsCount,
            ideasCount = ideasCount,
            descriptionsCount = descriptionsCount,
            isWide = isWide,
            onOpenTool = onOpenTool
        )

        // Quick Launch AI Tools
        SectionHeader(
            title = if (isDemoMode) "Studio IA (Mode Démo)" else "Studio IA Gemini",
            subtitle = if (isDemoMode) {
                "Testez les 5 outils librement avec des contenus d'exemple"
            } else {
                "Choisissez un outil pour démarrer en 1 clic"
            }
        )
        val toolCols = if (isWide) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AiToolType.entries.chunked(toolCols).forEach { rowTools ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowTools.forEach { tool ->
                        QuickToolCard(
                            tool = tool,
                            onClick = { onOpenTool(tool) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            // 5th core tool shortcut: Content Planner
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quick_tool_planner"),
                onClick = onOpenPlanner,
                borderColor = EmeraldSuccess.copy(alpha = 0.42f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Ouvrir le Planificateur de contenu",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Planificateur de contenu",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Calendrier hebdomadaire & mensuel local avec stratégie IA 7 jours",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Recent Activity & Upcoming Posts
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                RecentHistoryBlock(
                    contentsState = contentsState,
                    onOpenHistory = onOpenHistory,
                    onOpenTool = { onOpenTool(AiToolType.SCRIPT) },
                    modifier = Modifier.weight(1f)
                )
                UpcomingPlannerBlock(
                    postsState = plannedPostsState,
                    onOpenPlanner = onOpenPlanner,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            UpcomingPlannerBlock(
                postsState = plannedPostsState,
                onOpenPlanner = onOpenPlanner
            )
            RecentHistoryBlock(
                contentsState = contentsState,
                onOpenHistory = onOpenHistory,
                onOpenTool = { onOpenTool(AiToolType.SCRIPT) }
            )
        }

        // Beginner tip card
        GlassCard(
            borderColor = VibrantPurple.copy(alpha = 0.4f),
            backgroundColor = PurpleContainer.copy(alpha = 0.4f),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TipsAndUpdates,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Astuce pour débuter",
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Les 3 premières secondes décident de tout. Générez un script puis envoyez-le directement dans votre planning pour garder un rythme régulier (3 vidéos/semaine).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DashboardHeroBanner(
    isDemoMode: Boolean,
    onCreateScript: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_studio_banner)
    } else {
        null
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(
                BorderStroke(1.dp, ElectricBluePrimary.copy(alpha = 0.4f)),
                RoundedCornerShape(22.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_ai_studio_banner,
            contentDescription = "Bannière du studio IA TrendBoost",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .background(
                    MidnightDeep.copy(alpha = 0.52f)
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusPill(
                text = if (isDemoMode) "MODE DÉMO • EXEMPLES" else "GEMINI IA INTÉGRÉ",
                containerColor = if (isDemoMode) AmberContainer.copy(alpha = 0.92f) else ElectricBlueContainer.copy(alpha = 0.9f),
                contentColor = if (isDemoMode) AmberWarning else ElectricBlue
            )
            Text(
                text = "Create. Grow. Go Viral.",
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite
            )
            Text(
                text = if (isDemoMode) {
                    "Explorez les scripts, hashtags, idées, descriptions et le planificateur sans créer de compte."
                } else {
                    "Générez des scripts, hashtags et idées en français en quelques secondes."
                },
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.85f)
            )
            GradientPrimaryButton(
                text = "Créer un script viral",
                onClick = onCreateScript,
                icon = Icons.Rounded.RocketLaunch,
                modifier = Modifier.fillMaxWidth(),
                testTag = "dashboard_hero_cta"
            )
        }
    }
}

private data class StatData(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: (() -> Unit)? = null
)

@Composable
private fun StatCard(
    stat: StatData,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.testTag("dashboard_stat_${stat.label.lowercase().replace(" ", "_")}"),
        onClick = stat.onClick,
        borderColor = stat.accent.copy(alpha = 0.25f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stat.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(stat.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = stat.icon,
                    contentDescription = null,
                    tint = stat.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stat.value,
            style = MaterialTheme.typography.displayMedium,
            color = PureWhite
        )
    }
}

@Composable
private fun ToolBreakdownStatsSection(
    scriptCount: Int,
    hashtagsCount: Int,
    ideasCount: Int,
    descriptionsCount: Int,
    isWide: Boolean,
    onOpenTool: (AiToolType) -> Unit
) {
    val total = (scriptCount + hashtagsCount + ideasCount + descriptionsCount).coerceAtLeast(1)
    val items = listOf(
        Triple(AiToolType.SCRIPT, "Scripts générés", scriptCount),
        Triple(AiToolType.HASHTAGS, "Hashtags générés", hashtagsCount),
        Triple(AiToolType.IDEAS, "Idées générées", ideasCount),
        Triple(AiToolType.DESCRIPTION, "Descriptions générées", descriptionsCount)
    )

    GlassCard(
        borderColor = ElectricBluePrimary.copy(alpha = 0.3f),
        contentPadding = PaddingValues(16.dp)
    ) {
        SectionHeader(
            title = "Statistiques par outil IA",
            subtitle = "Répartition de vos créations sauvegardées"
        )
        Spacer(Modifier.height(12.dp))

        // Proportional horizontal stacked activity bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MidnightDeep),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items.forEach { (tool, _, count) ->
                val rawWeight = if (scriptCount + hashtagsCount + ideasCount + descriptionsCount == 0) {
                    0.25f
                } else {
                    (count.toFloat() / total.toFloat())
                }
                if (rawWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(rawWeight)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                if (scriptCount + hashtagsCount + ideasCount + descriptionsCount == 0) {
                                    tool.accentColor().copy(alpha = 0.25f)
                                } else {
                                    tool.accentColor()
                                }
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        val cols = if (isWide) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.chunked(cols).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (tool, label, count) ->
                        val animatedCount by animateIntAsState(count, tween(450), label = "tool_cnt_${tool.name}")
                        val pct by animateFloatAsState(
                            targetValue = if (scriptCount + hashtagsCount + ideasCount + descriptionsCount == 0) 0f else count.toFloat() / total.toFloat(),
                            animationSpec = tween(450),
                            label = "tool_pct_${tool.name}"
                        )
                        val accent = tool.accentColor()
                        Surface(
                            color = MidnightDeep.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenTool(tool) }
                                .testTag("dashboard_tool_stat_${tool.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = tool.icon(),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = tool.shortName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = animatedCount.toString(),
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "$label • ${(pct * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
private fun QuickToolCard(
    tool: AiToolType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = tool.accentColor()
    val container = tool.containerColor()
    GlassCard(
        modifier = modifier.testTag("quick_tool_${tool.name.lowercase()}"),
        onClick = onClick,
        borderColor = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(container),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = tool.icon(),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = tool.shortName,
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tool.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UpcomingPlannerBlock(
    postsState: UiState<List<PlannedPost>>,
    onOpenPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = "Prochaines publications",
            trailing = {
                TextButton(
                    onClick = onOpenPlanner,
                    modifier = Modifier.testTag("dashboard_see_planner")
                ) {
                    Text("Voir tout", color = ElectricBlue)
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = ElectricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        when (postsState) {
            is UiState.Loading -> {
                DashboardListSkeleton(accent = ElectricBlue)
            }
            is UiState.Error -> {
                ErrorBanner(message = postsState.message)
            }
            is UiState.Success -> {
                val upcoming = postsState.data.take(3)
                if (upcoming.isEmpty()) {
                    GlassCard(onClick = onOpenPlanner) {
                        Text(
                            text = "Aucune vidéo planifiée",
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Appuyez ici pour ajouter votre première date de publication.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    upcoming.forEach { post ->
                        val status = PostStatus.fromRaw(post.status).canonical()
                        val (bg, fg) = status.badgeColors()
                        val plat = PlannerPlatform.fromRaw(post.platform)
                        GlassCard(
                            onClick = onOpenPlanner,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = post.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${plat.displayName} • ${post.scheduledDate}${if (post.scheduledTime.isNotBlank()) " à ${post.scheduledTime}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                StatusPill(text = status.displayName, containerColor = bg, contentColor = fg)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentHistoryBlock(
    contentsState: UiState<List<GeneratedContent>>,
    onOpenHistory: () -> Unit,
    onOpenTool: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = "Générations récentes",
            trailing = {
                TextButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("dashboard_see_history")
                ) {
                    Text("Historique", color = NeonPurple)
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        when (contentsState) {
            is UiState.Loading -> {
                DashboardListSkeleton(accent = NeonPurple)
            }
            is UiState.Error -> {
                ErrorBanner(message = contentsState.message)
            }
            is UiState.Success -> {
                val recent = contentsState.data.take(3)
                if (recent.isEmpty()) {
                    GlassCard(onClick = onOpenTool) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = NeonPurple
                            )
                            Column {
                                Text(
                                    text = "Votre historique est vide",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Lancez votre premier script avec Gemini IA.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    recent.forEach { item ->
                        val tool = AiToolType.fromRaw(item.toolType)
                        GlassCard(
                            onClick = onOpenHistory,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(tool.containerColor()),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tool.icon(),
                                        contentDescription = null,
                                        tint = tool.accentColor(),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.output.replace("\n", " "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardListSkeleton(accent: Color) {
    val transition = rememberInfiniteTransition(label = "dashboard_skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dashboard_skeleton_alpha"
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(2) {
            GlassCard(
                contentPadding = PaddingValues(14.dp),
                borderColor = accent.copy(alpha = 0.18f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = alpha * 0.45f))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(PureWhite.copy(alpha = alpha * 0.35f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(PureWhite.copy(alpha = alpha * 0.2f))
                        )
                    }
                }
            }
        }
    }
}

