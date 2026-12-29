package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiToolType
import com.example.data.ContentPlatform
import com.example.data.GeneratedContent
import com.example.data.UiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColor
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

private enum class HistoryFilter(val label: String) {
    ALL("Tous"),
    FAVORITES("Favoris"),
    SCRIPT("Scripts"),
    HASHTAGS("Hashtags"),
    IDEAS("Idées"),
    DESCRIPTION("Descriptions")
}

@Composable
fun HistoryScreen(
    isWide: Boolean,
    contentsState: UiState<List<GeneratedContent>>,
    initialFavoritesOnly: Boolean = false,
    onConsumeFavoritesRequest: () -> Unit = {},
    onToggleFavorite: (GeneratedContent) -> Unit,
    onReuse: (GeneratedContent) -> Unit = {},
    onDelete: (String) -> Unit,
    onSendToPlanner: (String, ContentPlatform, String) -> Unit,
    onOpenTools: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var pendingDelete by remember { mutableStateOf<GeneratedContent?>(null) }

    LaunchedEffect(initialFavoritesOnly) {
        if (initialFavoritesOnly) {
            selectedFilter = HistoryFilter.FAVORITES
            onConsumeFavoritesRequest()
        }
    }

    val allItems = (contentsState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Historique & Favoris",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Text(
                    text = "Consultez, mettez en favoris et réutilisez vos créations IA",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (allItems.isNotEmpty()) {
                StatusPill(
                    text = "${allItems.size} sauvée(s)",
                    containerColor = ElectricBlueContainer,
                    contentColor = ElectricBlue
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Rechercher un script, un sujet, un hashtag…") },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("history_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Effacer la recherche",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MidnightBorder,
                focusedContainerColor = MidnightDeep,
                unfocusedContainerColor = MidnightDeep,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("history_search_input")
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryFilter.entries.forEach { filter ->
                val count = when (filter) {
                    HistoryFilter.ALL -> allItems.size
                    HistoryFilter.FAVORITES -> allItems.count { it.favorite }
                    HistoryFilter.SCRIPT -> allItems.count { it.toolType == AiToolType.SCRIPT.name }
                    HistoryFilter.HASHTAGS -> allItems.count { it.toolType == AiToolType.HASHTAGS.name }
                    HistoryFilter.IDEAS -> allItems.count { it.toolType == AiToolType.IDEAS.name }
                    HistoryFilter.DESCRIPTION -> allItems.count { it.toolType == AiToolType.DESCRIPTION.name }
                }
                val isFavorites = filter == HistoryFilter.FAVORITES
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    leadingIcon = if (isFavorites) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = if (selectedFilter == filter) CoralError else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = { Text("${filter.label} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (isFavorites) CoralError.copy(alpha = 0.2f) else PurpleContainer,
                        selectedLabelColor = if (isFavorites) CoralError else NeonPurple,
                        containerColor = MidnightCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        when (contentsState) {
            is UiState.Loading -> {
                HistoryLoadingSkeleton()
            }

            is UiState.Error -> {
                ErrorBanner(message = contentsState.message)
            }

            is UiState.Success -> {
                val filtered = contentsState.data.filter { item ->
                    val matchesFilter = when (selectedFilter) {
                        HistoryFilter.ALL -> true
                        HistoryFilter.FAVORITES -> item.favorite
                        HistoryFilter.SCRIPT -> item.toolType == AiToolType.SCRIPT.name
                        HistoryFilter.HASHTAGS -> item.toolType == AiToolType.HASHTAGS.name
                        HistoryFilter.IDEAS -> item.toolType == AiToolType.IDEAS.name
                        HistoryFilter.DESCRIPTION -> item.toolType == AiToolType.DESCRIPTION.name
                    }
                    val q = searchQuery.trim().lowercase()
                    val matchesSearch = q.isEmpty() ||
                        item.title.lowercase().contains(q) ||
                        item.topic.lowercase().contains(q) ||
                        item.output.lowercase().contains(q)
                    matchesFilter && matchesSearch
                }

                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (selectedFilter == HistoryFilter.FAVORITES) CoralError.copy(alpha = 0.16f) else PurpleContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedFilter == HistoryFilter.FAVORITES) Icons.Rounded.FavoriteBorder else Icons.Rounded.History,
                                contentDescription = null,
                                tint = if (selectedFilter == HistoryFilter.FAVORITES) CoralError else NeonPurple,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = when {
                                contentsState.data.isEmpty() -> "Aucun contenu sauvegardé"
                                selectedFilter == HistoryFilter.FAVORITES -> "Aucun favori pour l'instant"
                                else -> "Aucun résultat trouvé"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = when {
                                contentsState.data.isEmpty() -> "Générez un script, des hashtags, des idées ou une description puis sauvegardez-le."
                                selectedFilter == HistoryFilter.FAVORITES -> "Touchez le cœur sur vos meilleurs résultats IA pour les retrouver ici."
                                else -> "Modifiez votre recherche ou réinitialisez les filtres."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (contentsState.data.isEmpty()) {
                            GradientPrimaryButton(
                                text = "Ouvrir les outils IA",
                                onClick = onOpenTools,
                                icon = Icons.Rounded.AutoAwesome,
                                testTag = "history_empty_cta"
                            )
                        } else if (selectedFilter != HistoryFilter.ALL || searchQuery.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    selectedFilter = HistoryFilter.ALL
                                    searchQuery = ""
                                },
                                border = BorderStroke(1.dp, ElectricBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("history_reset_filters_button")
                            ) {
                                Text("Afficher tout", color = ElectricBlue)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            HistoryItemCard(
                                item = item,
                                onToggleFavorite = { onToggleFavorite(item) },
                                onReuse = { onReuse(item) },
                                onCopy = {
                                    clipboardManager.setText(AnnotatedString(item.output))
                                    onShowToast("Contenu copié !")
                                },
                                onPlan = {
                                    onSendToPlanner(
                                        item.title,
                                        ContentPlatform.fromRaw(item.platform),
                                        item.output
                                    )
                                },
                                onDelete = { pendingDelete = item }
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MidnightCard,
            title = { Text("Supprimer ce contenu ?", color = PureWhite) },
            text = {
                Text(
                    "« ${item.title} » sera supprimé définitivement de votre historique.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(item.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("history_confirm_delete_button")
                ) {
                    Text("Supprimer", color = CoralError)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Annuler", color = PureWhite)
                }
            }
        )
    }
}

@Composable
private fun HistoryLoadingSkeleton() {
    val transition = rememberInfiniteTransition(label = "history_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "history_alpha"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .alpha(alpha)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MidnightCardElevated)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryItemCard(
    item: GeneratedContent,
    onToggleFavorite: () -> Unit,
    onReuse: () -> Unit,
    onCopy: () -> Unit,
    onPlan: () -> Unit,
    onDelete: () -> Unit
) {
    val tool = AiToolType.fromRaw(item.toolType)
    val platform = ContentPlatform.fromRaw(item.platform)
    var expanded by remember { mutableStateOf(false) }

    val formattedDate = remember(item.createdAt) {
        val ts = item.createdAt ?: Timestamp.now()
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.FRENCH).format(ts.toDate())
    }

    GlassCard(
        contentPadding = PaddingValues(16.dp),
        borderColor = if (item.favorite) CoralError.copy(alpha = 0.45f) else MidnightBorder,
        onClick = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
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
                StatusPill(
                    text = tool.shortName,
                    containerColor = tool.containerColor(),
                    contentColor = tool.accentColor()
                )
                StatusPill(
                    text = platform.displayName,
                    containerColor = ElectricBlueContainer,
                    contentColor = ElectricBlue
                )
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("history_fav_${item.id}")
            ) {
                Icon(
                    imageVector = if (item.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (item.favorite) "Retirer des favoris" else "Ajouter aux favoris",
                    tint = if (item.favorite) CoralError else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PureWhite
        )
        Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(10.dp))
        Text(
            text = item.output,
            style = MaterialTheme.typography.bodyMedium,
            color = PureWhite.copy(alpha = 0.9f),
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onReuse,
                    color = ElectricBlueContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("history_reuse_${item.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Réutiliser ce contenu",
                            tint = ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Réutiliser",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ElectricBlue
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (expanded) "Réduire" else "Voir",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("history_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copier",
                        tint = ElectricBlue
                    )
                }
                IconButton(
                    onClick = onPlan,
                    modifier = Modifier.testTag("history_plan_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Planifier",
                        tint = NeonPurple
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("history_delete_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Supprimer",
                        tint = CoralError
                    )
                }
            }
        }
    }
}
