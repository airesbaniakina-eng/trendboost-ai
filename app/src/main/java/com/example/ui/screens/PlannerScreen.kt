package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CalendarViewMode
import com.example.data.ContentLanguage
import com.example.data.PlannedPost
import com.example.data.PlannerCalendarUtils
import com.example.data.PlannerPlatform
import com.example.data.PlannerStrategyState
import com.example.data.PostStatus
import com.example.data.UiState
import com.example.data.WeeklyStrategySuggestion
import com.example.ui.PlannerPrefill
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.badgeColors
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer

@Composable
fun PlannerScreen(
    isWide: Boolean,
    isDemoMode: Boolean,
    postsState: UiState<List<PlannedPost>>,
    strategyState: PlannerStrategyState,
    prefill: PlannerPrefill?,
    onConsumePrefill: () -> Unit,
    onCreatePost: (String, PlannerPlatform, String, String, PostStatus, String) -> Unit,
    onUpdatePost: (String, String, PlannerPlatform, String, String, PostStatus, String) -> Unit,
    onUpdateStatus: (PlannedPost, PostStatus) -> Unit,
    onDeletePost: (String) -> Unit,
    onGenerateWeeklyStrategy: (niche: String, weekStartIso: String, language: ContentLanguage) -> Unit,
    onAddStrategySuggestion: (WeeklyStrategySuggestion) -> Unit,
    onAddAllStrategySuggestions: (List<WeeklyStrategySuggestion>) -> Unit,
    onClearStrategy: () -> Unit
) {
    val todayIso = remember { PlannerCalendarUtils.todayIso() }
    val initialYearMonth = remember { PlannerCalendarUtils.currentYearMonth() }

    var viewMode by remember { mutableStateOf(CalendarViewMode.WEEK) }
    var selectedDateIso by remember { mutableStateOf(todayIso) }
    var displayedYear by remember { mutableIntStateOf(initialYearMonth.first) }
    var displayedMonth by remember { mutableIntStateOf(initialYearMonth.second) }
    var filterBySelectedDay by remember { mutableStateOf(false) }

    var statusFilter by remember { mutableStateOf<PostStatus?>(null) }
    var platformFilter by remember { mutableStateOf<PlannerPlatform?>(null) }

    var showEditor by remember { mutableStateOf(false) }
    var showStrategyDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<PlannedPost?>(null) }
    var prefillData by remember { mutableStateOf<PlannerPrefill?>(null) }
    var pendingDelete by remember { mutableStateOf<PlannedPost?>(null) }

    LaunchedEffect(prefill) {
        if (prefill != null) {
            editingPost = null
            prefillData = prefill
            showEditor = true
            onConsumePrefill()
        }
    }

    val weekDays = remember(selectedDateIso, todayIso) {
        PlannerCalendarUtils.weekDaysFor(selectedDateIso, todayIso)
    }
    val monthDays = remember(displayedYear, displayedMonth, todayIso) {
        PlannerCalendarUtils.monthGridFor(displayedYear, displayedMonth, todayIso)
    }
    val weekStartIso = remember(weekDays) {
        weekDays.firstOrNull()?.isoDate ?: todayIso
    }
    val periodLabel = remember(viewMode, weekDays, displayedYear, displayedMonth) {
        if (viewMode == CalendarViewMode.WEEK) {
            PlannerCalendarUtils.formatWeekRange(weekDays)
        } else {
            PlannerCalendarUtils.formatMonthTitle(displayedYear, displayedMonth)
        }
    }

    val allPosts = (postsState as? UiState.Success)?.data.orEmpty()
    val postsByDate = remember(allPosts, platformFilter) {
        allPosts
            .filter { platformFilter == null || PlannerPlatform.fromRaw(it.platform) == platformFilter }
            .groupBy { it.scheduledDate }
    }

    val filteredPosts = remember(allPosts, statusFilter, platformFilter, filterBySelectedDay, selectedDateIso) {
        allPosts.filter { post ->
            val statusMatches = statusFilter == null || PostStatus.fromRaw(post.status).canonical() == statusFilter
            val platformMatches = platformFilter == null || PlannerPlatform.fromRaw(post.platform) == platformFilter
            val dayMatches = !filterBySelectedDay || post.scheduledDate == selectedDateIso
            statusMatches && platformMatches && dayMatches
        }
    }

    val selectDate: (String) -> Unit = { iso ->
        selectedDateIso = iso
        filterBySelectedDay = true
        PlannerCalendarUtils.parseIsoDate(iso)?.let { cal ->
            displayedYear = cal.get(java.util.Calendar.YEAR)
            displayedMonth = cal.get(java.util.Calendar.MONTH)
        }
    }

    val goPreviousPeriod: () -> Unit = {
        if (viewMode == CalendarViewMode.WEEK) {
            val prev = PlannerCalendarUtils.offsetDateIso(selectedDateIso, -7)
            selectedDateIso = prev
            PlannerCalendarUtils.parseIsoDate(prev)?.let { cal ->
                displayedYear = cal.get(java.util.Calendar.YEAR)
                displayedMonth = cal.get(java.util.Calendar.MONTH)
            }
        } else {
            val (y, m) = PlannerCalendarUtils.offsetMonth(displayedYear, displayedMonth, -1)
            displayedYear = y
            displayedMonth = m
        }
    }

    val goNextPeriod: () -> Unit = {
        if (viewMode == CalendarViewMode.WEEK) {
            val next = PlannerCalendarUtils.offsetDateIso(selectedDateIso, 7)
            selectedDateIso = next
            PlannerCalendarUtils.parseIsoDate(next)?.let { cal ->
                displayedYear = cal.get(java.util.Calendar.YEAR)
                displayedMonth = cal.get(java.util.Calendar.MONTH)
            }
        } else {
            val (y, m) = PlannerCalendarUtils.offsetMonth(displayedYear, displayedMonth, 1)
            displayedYear = y
            displayedMonth = m
        }
    }

    val goToday: () -> Unit = {
        selectedDateIso = todayIso
        displayedYear = initialYearMonth.first
        displayedMonth = initialYearMonth.second
        filterBySelectedDay = false
    }

    val openNewPost: () -> Unit = {
        editingPost = null
        prefillData = null
        showEditor = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp)
        ) {
            // Header with title, local persistence badge, AI Strategy button & New Post CTA
            PlannerHeader(
                isWide = isWide,
                isDemoMode = isDemoMode,
                onOpenStrategy = { showStrategyDialog = true },
                onAddPost = openNewPost
            )

            Spacer(Modifier.height(12.dp))

            if (isWide) {
                // Tablet / Desktop side-by-side layout
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalendarViewToggle(
                            viewMode = viewMode,
                            onSelectMode = { viewMode = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        CalendarPeriodHeader(
                            label = periodLabel,
                            onPrevious = goPreviousPeriod,
                            onNext = goNextPeriod,
                            onToday = goToday
                        )
                        if (viewMode == CalendarViewMode.WEEK) {
                            WeeklyCalendarStrip(
                                weekDays = weekDays,
                                selectedDateIso = selectedDateIso,
                                postsByDate = postsByDate,
                                onSelectDate = selectDate
                            )
                        } else {
                            MonthlyCalendarGrid(
                                monthDays = monthDays,
                                selectedDateIso = selectedDateIso,
                                postsByDate = postsByDate,
                                onSelectDate = selectDate
                            )
                        }
                        PlatformLegendBar(
                            posts = allPosts,
                            selectedPlatform = platformFilter,
                            onTogglePlatform = { platformFilter = it }
                        )
                        PlannerSummaryRow(posts = allPosts)
                        Spacer(Modifier.height(80.dp))
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AgendaFiltersSection(
                            allPosts = allPosts,
                            selectedDateIso = selectedDateIso,
                            filterBySelectedDay = filterBySelectedDay,
                            statusFilter = statusFilter,
                            onToggleDayFilter = { filterBySelectedDay = it },
                            onSelectStatus = { statusFilter = it }
                        )
                        PlannerPostList(
                            postsState = postsState,
                            filteredPosts = filteredPosts,
                            hasAnyPosts = allPosts.isNotEmpty(),
                            filterBySelectedDay = filterBySelectedDay,
                            selectedDateIso = selectedDateIso,
                            onShowAllDays = { filterBySelectedDay = false },
                            onAddClick = openNewPost,
                            onCycleStatus = { post ->
                                onUpdateStatus(post, PostStatus.fromRaw(post.status).nextStatus())
                            },
                            onEdit = { post ->
                                editingPost = post
                                prefillData = null
                                showEditor = true
                            },
                            onDelete = { pendingDelete = it }
                        )
                    }
                }
            } else {
                // Phone responsive layout — single scrollable list with calendar header
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "summary") {
                        PlannerSummaryRow(posts = allPosts)
                    }

                    item(key = "calendar_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CalendarViewToggle(
                                viewMode = viewMode,
                                onSelectMode = { viewMode = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                            CalendarPeriodHeader(
                                label = periodLabel,
                                onPrevious = goPreviousPeriod,
                                onNext = goNextPeriod,
                                onToday = goToday
                            )
                            if (viewMode == CalendarViewMode.WEEK) {
                                WeeklyCalendarStrip(
                                    weekDays = weekDays,
                                    selectedDateIso = selectedDateIso,
                                    postsByDate = postsByDate,
                                    onSelectDate = selectDate
                                )
                            } else {
                                MonthlyCalendarGrid(
                                    monthDays = monthDays,
                                    selectedDateIso = selectedDateIso,
                                    postsByDate = postsByDate,
                                    onSelectDate = selectDate
                                )
                            }
                            PlatformLegendBar(
                                posts = allPosts,
                                selectedPlatform = platformFilter,
                                onTogglePlatform = { platformFilter = it }
                            )
                        }
                    }

                    item(key = "agenda_filters") {
                        AgendaFiltersSection(
                            allPosts = allPosts,
                            selectedDateIso = selectedDateIso,
                            filterBySelectedDay = filterBySelectedDay,
                            statusFilter = statusFilter,
                            onToggleDayFilter = { filterBySelectedDay = it },
                            onSelectStatus = { statusFilter = it }
                        )
                    }

                    when (postsState) {
                        is UiState.Loading -> {
                            item(key = "loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = ElectricBlue)
                                }
                            }
                        }

                        is UiState.Error -> {
                            item(key = "error") {
                                ErrorBanner(message = postsState.message)
                            }
                        }

                        is UiState.Success -> {
                            if (filteredPosts.isEmpty()) {
                                item(key = "empty") {
                                    PlannerEmptyState(
                                        hasAnyPosts = allPosts.isNotEmpty(),
                                        filterBySelectedDay = filterBySelectedDay,
                                        selectedDateIso = selectedDateIso,
                                        onShowAllDays = { filterBySelectedDay = false },
                                        onAddClick = openNewPost
                                    )
                                }
                            } else {
                                items(filteredPosts, key = { it.id }) { post ->
                                    PlannerPostCard(
                                        post = post,
                                        onCycleStatus = {
                                            onUpdateStatus(post, PostStatus.fromRaw(post.status).nextStatus())
                                        },
                                        onEdit = {
                                            editingPost = post
                                            prefillData = null
                                            showEditor = true
                                        },
                                        onDelete = { pendingDelete = post }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = openNewPost,
            containerColor = ElectricBluePrimary,
            contentColor = PureWhite,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("planner_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Ajouter une publication")
        }
    }

    if (showEditor) {
        PostEditorDialog(
            editingPost = editingPost,
            prefill = prefillData,
            defaultDateIso = selectedDateIso,
            onDismiss = {
                showEditor = false
                editingPost = null
                prefillData = null
            },
            onSave = { title, platform, date, time, status, notes ->
                val existing = editingPost
                if (existing == null) {
                    onCreatePost(title, platform, date, time, status, notes)
                } else {
                    onUpdatePost(existing.id, title, platform, date, time, status, notes)
                }
                selectedDateIso = date
                showEditor = false
                editingPost = null
                prefillData = null
            }
        )
    }

    if (showStrategyDialog) {
        AiWeeklyStrategyDialog(
            weekStartIso = weekStartIso,
            strategyState = strategyState,
            isDemoMode = isDemoMode,
            onGenerate = { niche, lang ->
                onGenerateWeeklyStrategy(niche, weekStartIso, lang)
            },
            onAddSuggestion = { suggestion ->
                onAddStrategySuggestion(suggestion)
            },
            onAddAll = { suggestions ->
                onAddAllStrategySuggestions(suggestions)
            },
            onDismiss = {
                showStrategyDialog = false
                onClearStrategy()
            }
        )
    }

    pendingDelete?.let { post ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = MidnightCard,
            title = { Text("Supprimer cette publication ?", color = PureWhite) },
            text = {
                Text(
                    "« ${post.title} » sera retirée définitivement de votre calendrier.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePost(post.id)
                        pendingDelete = null
                    },
                    modifier = Modifier.testTag("planner_confirm_delete_button")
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
private fun PlannerHeader(
    isWide: Boolean,
    isDemoMode: Boolean,
    onOpenStrategy: () -> Unit,
    onAddPost: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Planificateur",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = EmeraldContainer.copy(alpha = 0.75f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = if (isDemoMode) Icons.Rounded.Save else Icons.Rounded.CloudDone,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isDemoMode) "Sauvegardé localement" else "Local + Cloud synchronisés",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AiStrategyOutlinedButton(onClick = onOpenStrategy)
                    GradientPrimaryButton(
                        text = "Planifier",
                        onClick = onAddPost,
                        icon = Icons.Rounded.Add,
                        testTag = "planner_add_top_button"
                    )
                }
            }
        }

        if (!isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AiStrategyOutlinedButton(
                    onClick = onOpenStrategy,
                    modifier = Modifier.weight(1f)
                )
                GradientPrimaryButton(
                    text = "Planifier",
                    onClick = onAddPost,
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.weight(1f),
                    testTag = "planner_add_top_button"
                )
            }
        }
    }
}

@Composable
private fun AiStrategyOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.7f)),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            containerColor = PurpleContainer.copy(alpha = 0.65f),
            contentColor = PureWhite
        ),
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag("planner_ai_strategy_button")
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = NeonPurple,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "Stratégie IA",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = PureWhite,
            maxLines = 1
        )
    }
}

@Composable
private fun AgendaFiltersSection(
    allPosts: List<PlannedPost>,
    selectedDateIso: String,
    filterBySelectedDay: Boolean,
    statusFilter: PostStatus?,
    onToggleDayFilter: (Boolean) -> Unit,
    onSelectStatus: (PostStatus?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (filterBySelectedDay) {
                    PlannerCalendarUtils.formatFriendlyDate(selectedDateIso)
                } else {
                    "Toutes les publications"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = PureWhite
            )

            Surface(
                color = if (filterBySelectedDay) ElectricBlueContainer else MidnightCard,
                shape = CircleShape,
                border = BorderStroke(1.dp, if (filterBySelectedDay) ElectricBlue else MidnightBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable { onToggleDayFilter(!filterBySelectedDay) }
                    .testTag("planner_toggle_day_filter")
            ) {
                Text(
                    text = if (filterBySelectedDay) "Tout afficher" else "Jour sélectionné",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (filterBySelectedDay) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        // Status filter chips (Planifié / Prêt / Publié)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = statusFilter == null,
                onClick = { onSelectStatus(null) },
                label = { Text("Tous (${allPosts.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlueContainer,
                    selectedLabelColor = ElectricBlue,
                    containerColor = MidnightCard,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("planner_status_filter_all")
            )
            PostStatus.plannerStatuses.forEach { st ->
                val count = allPosts.count { PostStatus.fromRaw(it.status).canonical() == st }
                val (bg, fg) = st.badgeColors()
                FilterChip(
                    selected = statusFilter == st,
                    onClick = { onSelectStatus(if (statusFilter == st) null else st) },
                    label = { Text("${st.displayName} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = bg,
                        selectedLabelColor = fg,
                        containerColor = MidnightCard,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("planner_status_filter_${st.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun PlannerPostList(
    postsState: UiState<List<PlannedPost>>,
    filteredPosts: List<PlannedPost>,
    hasAnyPosts: Boolean,
    filterBySelectedDay: Boolean,
    selectedDateIso: String,
    onShowAllDays: () -> Unit,
    onAddClick: () -> Unit,
    onCycleStatus: (PlannedPost) -> Unit,
    onEdit: (PlannedPost) -> Unit,
    onDelete: (PlannedPost) -> Unit
) {
    when (postsState) {
        is UiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ElectricBlue)
            }
        }

        is UiState.Error -> {
            ErrorBanner(message = postsState.message)
        }

        is UiState.Success -> {
            if (filteredPosts.isEmpty()) {
                PlannerEmptyState(
                    hasAnyPosts = hasAnyPosts,
                    filterBySelectedDay = filterBySelectedDay,
                    selectedDateIso = selectedDateIso,
                    onShowAllDays = onShowAllDays,
                    onAddClick = onAddClick
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPosts, key = { it.id }) { post ->
                        PlannerPostCard(
                            post = post,
                            onCycleStatus = { onCycleStatus(post) },
                            onEdit = { onEdit(post) },
                            onDelete = { onDelete(post) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerEmptyState(
    hasAnyPosts: Boolean,
    filterBySelectedDay: Boolean,
    selectedDateIso: String,
    onShowAllDays: () -> Unit,
    onAddClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_planner)
    } else {
        null
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasAnyPosts) {
            AsyncImage(
                model = R.drawable.img_empty_planner,
                contentDescription = "Calendrier éditorial vide",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.68f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(22.dp))
            )
        }
        Text(
            text = when {
                filterBySelectedDay -> "Rien de prévu le ${PlannerCalendarUtils.formatFriendlyDate(selectedDateIso)}"
                hasAnyPosts -> "Aucune publication dans ce filtre"
                else -> "Votre calendrier est prêt"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PureWhite
        )
        Text(
            text = when {
                filterBySelectedDay -> "Planifiez une vidéo pour ce jour ou affichez tout le calendrier."
                hasAnyPosts -> "Essayez un autre statut ou plateforme, ou ajoutez une nouvelle vidéo."
                else -> "Planifiez vos publications TikTok, Shorts et Reels ou lancez la stratégie hebdo IA."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (filterBySelectedDay && hasAnyPosts) {
                OutlinedButton(
                    onClick = onShowAllDays,
                    border = BorderStroke(1.dp, ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Tout voir", color = ElectricBlue)
                }
            }
            GradientPrimaryButton(
                text = if (filterBySelectedDay) "Ajouter ce jour" else "Planifier une vidéo",
                onClick = onAddClick,
                icon = Icons.Rounded.Add,
                testTag = "planner_empty_cta"
            )
        }
    }
}
