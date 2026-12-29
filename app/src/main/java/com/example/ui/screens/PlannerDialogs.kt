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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ContentLanguage
import com.example.data.PlannedPost
import com.example.data.PlannerCalendarUtils
import com.example.data.PlannerPlatform
import com.example.data.PlannerStrategyState
import com.example.data.PostStatus
import com.example.data.WeeklyStrategySuggestion
import com.example.ui.PlannerPrefill
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColor
import com.example.ui.components.badgeColors
import com.example.ui.components.containerColor
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.CoralErrorContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostEditorDialog(
    editingPost: PlannedPost?,
    prefill: PlannerPrefill?,
    defaultDateIso: String,
    onDismiss: () -> Unit,
    onSave: (String, PlannerPlatform, String, String, PostStatus, String) -> Unit
) {
    val today = remember { PlannerCalendarUtils.todayIso() }
    var title by remember { mutableStateOf(editingPost?.title ?: prefill?.title.orEmpty()) }
    var platform by remember {
        mutableStateOf(
            if (editingPost != null) PlannerPlatform.fromRaw(editingPost.platform)
            else prefill?.platform ?: PlannerPlatform.TIKTOK
        )
    }
    var date by remember {
        mutableStateOf(editingPost?.scheduledDate ?: defaultDateIso.ifBlank { today })
    }
    var time by remember {
        mutableStateOf(editingPost?.scheduledTime?.ifBlank { "18:30" } ?: "18:30")
    }
    var status by remember {
        mutableStateOf(
            if (editingPost != null) PostStatus.fromRaw(editingPost.status).canonical()
            else if (prefill != null) PostStatus.SCRIPTED
            else PostStatus.IDEA
        )
    }
    var notes by remember { mutableStateOf(editingPost?.notes ?: prefill?.notes.orEmpty()) }
    var localError by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightCard,
        title = {
            Text(
                text = if (editingPost == null) "Nouvelle publication" else "Modifier la publication",
                color = PureWhite,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(140) },
                    label = { Text("Titre de la publication") },
                    placeholder = { Text("Ex : 3 astuces montage rapide") },
                    singleLine = true,
                    colors = plannerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("planner_title_input")
                )

                Text(
                    text = "Plateforme",
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlannerPlatform.entries.forEach { p ->
                        val accent = p.accentColor()
                        val container = p.containerColor()
                        val selected = platform == p
                        FilterChip(
                            selected = selected,
                            onClick = { platform = p },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                            },
                            label = { Text(p.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = container,
                                selectedLabelColor = accent,
                                containerColor = MidnightDeep,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("planner_dialog_platform_${p.name.lowercase()}")
                        )
                    }
                }

                Text(
                    text = "Date et heure de publication",
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite
                )

                // Quick date shortcuts
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Auj." to 0, "Demain" to 1, "+3 j" to 3, "+7 j" to 7).forEach { (label, offset) ->
                        val targetDate = PlannerCalendarUtils.offsetDateIso(today, offset)
                        val selected = date == targetDate
                        Surface(
                            color = if (selected) ElectricBlueContainer else MidnightSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) ElectricBlue else MidnightBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { date = targetDate }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ElectricBlue else PureWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Visual Date & Time pickers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MidnightDeep,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showDatePicker = true }
                            .testTag("planner_pick_date_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = "Choisir la date",
                                tint = ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = date.ifBlank { "AAAA-MM-JJ" },
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }
                    }

                    Surface(
                        color = MidnightDeep,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MidnightBorder),
                        modifier = Modifier
                            .weight(0.75f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showTimePicker = true }
                            .testTag("planner_pick_time_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Choisir l'heure",
                                tint = NeonPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = time.ifBlank { "HH:mm" },
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }
                    }
                }

                Text(
                    text = "Statut",
                    style = MaterialTheme.typography.labelMedium,
                    color = PureWhite
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PostStatus.plannerStatuses.forEach { st ->
                        val (bg, fg) = st.badgeColors()
                        val selected = status == st
                        FilterChip(
                            selected = selected,
                            onClick = { status = st },
                            label = { Text(st.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = bg,
                                selectedLabelColor = fg,
                                containerColor = MidnightDeep,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("planner_dialog_status_${st.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(4000) },
                    label = { Text("Description du contenu / Notes") },
                    placeholder = { Text("Idée principale, hook, appel à l'action, hashtags…") },
                    minLines = 3,
                    maxLines = 5,
                    colors = plannerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("planner_notes_input")
                )

                localError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoralError
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanDate = date.trim()
                    val cleanTime = time.trim()
                    when {
                        cleanTitle.isEmpty() -> localError = "Veuillez saisir un titre."
                        !PlannerCalendarUtils.isValidIsoDate(cleanDate) -> localError = "Date invalide (AAAA-MM-JJ)."
                        cleanTime.isNotEmpty() && !PlannerCalendarUtils.isValidTime(cleanTime) -> localError = "Heure invalide (HH:mm)."
                        else -> {
                            localError = null
                            onSave(cleanTitle, platform, cleanDate, cleanTime, status, notes.trim())
                        }
                    }
                },
                modifier = Modifier.testTag("planner_dialog_save_button")
            ) {
                Text("Enregistrer", color = ElectricBlue, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )

    if (showDatePicker) {
        val initialMillis = remember(date) {
            val utcFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            runCatching { utcFmt.parse(date)?.time }.getOrNull() ?: System.currentTimeMillis()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = MidnightCard),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val utcFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            date = utcFmt.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = MidnightCard,
                    titleContentColor = PureWhite,
                    headlineContentColor = PureWhite,
                    weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    dayContentColor = PureWhite,
                    selectedDayContainerColor = ElectricBlue,
                    selectedDayContentColor = MidnightDeep,
                    todayDateBorderColor = ElectricBlue,
                    todayContentColor = ElectricBlue
                )
            )
        }
    }

    if (showTimePicker) {
        val parts = time.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 18
        val initMin = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = MidnightCard,
            title = { Text("Choisir l'heure", color = PureWhite) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = MidnightDeep,
                            selectorColor = ElectricBlue,
                            timeSelectorSelectedContainerColor = ElectricBlueContainer,
                            timeSelectorSelectedContentColor = ElectricBlue,
                            timeSelectorUnselectedContainerColor = MidnightSurface,
                            timeSelectorUnselectedContentColor = PureWhite
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        time = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    }
                ) {
                    Text("OK", color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Annuler", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun AiWeeklyStrategyDialog(
    weekStartIso: String,
    strategyState: PlannerStrategyState,
    isDemoMode: Boolean,
    onGenerate: (niche: String, language: ContentLanguage) -> Unit,
    onAddSuggestion: (WeeklyStrategySuggestion) -> Unit,
    onAddAll: (List<WeeklyStrategySuggestion>) -> Unit,
    onDismiss: () -> Unit
) {
    var niche by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(ContentLanguage.FRENCH) }
    val addedIds = remember { mutableStateListOf<String>() }
    val isEnglish = language == ContentLanguage.ENGLISH
    val weekDays = remember(weekStartIso) { PlannerCalendarUtils.weekDaysFor(weekStartIso) }
    val weekLabel = remember(weekDays, language) { PlannerCalendarUtils.formatWeekRange(weekDays, language) }

    val quickNiches = if (isEnglish) {
        listOf("Fitness & wellness", "Quick recipes", "Personal finance", "Tech & AI tips")
    } else {
        listOf("Fitness & bien-être", "Recettes rapides", "Finance jeunes actifs", "Astuces tech & IA")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightCard,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PurpleContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isEnglish) "AI Weekly Strategy" else "Stratégie Hebdo IA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite
                        )
                        Text(
                            text = weekLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Fermer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = niche,
                    onValueChange = { niche = it.take(120) },
                    label = { Text(if (isEnglish) "Your content niche" else "Votre niche de contenu") },
                    placeholder = {
                        Text(
                            if (isEnglish) "e.g. Beginner photography" else "Ex : Montage vidéo débutant"
                        )
                    },
                    singleLine = true,
                    colors = plannerTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("planner_strategy_niche_input")
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickNiches.forEach { sample ->
                        Surface(
                            color = MidnightSurface,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MidnightBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { niche = sample }
                        ) {
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Language selector
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEnglish) "Language" else "Langue",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureWhite
                    )
                    ContentLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { language = lang },
                            label = { Text(lang.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlueContainer,
                                selectedLabelColor = ElectricBlue,
                                containerColor = MidnightDeep,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                GradientPrimaryButton(
                    text = if (strategyState is PlannerStrategyState.Loading) {
                        if (isEnglish) "Building your week..." else "Création de la semaine..."
                    } else {
                        if (isEnglish) "Generate 7-Day Strategy" else "Générer la stratégie 7 jours"
                    },
                    onClick = {
                        addedIds.clear()
                        onGenerate(niche, language)
                    },
                    isLoading = strategyState is PlannerStrategyState.Loading,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "planner_strategy_generate_button"
                )

                if (isDemoMode) {
                    StatusPill(
                        text = if (isEnglish) "Mode Démo • Offline sample strategy" else "Mode Démo • Stratégie d'exemple locale",
                        containerColor = AmberContainer,
                        contentColor = AmberWarning
                    )
                }

                when (strategyState) {
                    is PlannerStrategyState.Idle -> Unit

                    is PlannerStrategyState.Loading -> {
                        StrategyLoadingSkeleton()
                    }

                    is PlannerStrategyState.Error -> {
                        Surface(
                            color = CoralErrorContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strategyState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CoralError,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    is PlannerStrategyState.Success -> {
                        val suggestions = strategyState.suggestions
                        val notYetAdded = suggestions.filterNot { it.id in addedIds }

                        if (notYetAdded.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    onAddAll(notYetAdded)
                                    notYetAdded.forEach { addedIds.add(it.id) }
                                },
                                border = BorderStroke(1.dp, ElectricBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("planner_strategy_add_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isEnglish) {
                                        "Add all ${notYetAdded.size} posts to calendar"
                                    } else {
                                        "Tout ajouter au calendrier (${notYetAdded.size})"
                                    },
                                    color = ElectricBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            suggestions.forEach { item ->
                                val isAdded = item.id in addedIds
                                val pAccent = item.platform.accentColor()
                                val pContainer = item.platform.containerColor()
                                GlassCard(
                                    contentPadding = PaddingValues(12.dp),
                                    borderColor = pAccent.copy(alpha = 0.35f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            StatusPill(
                                                text = item.platform.displayName,
                                                containerColor = pContainer,
                                                contentColor = pAccent
                                            )
                                            Text(
                                                text = "${item.dayLabel} • ${item.time}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PureWhite
                                    )
                                    if (item.description.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Surface(
                                        color = if (isAdded) EmeraldContainer else ElectricBlueContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isAdded) EmeraldSuccess.copy(alpha = 0.5f) else ElectricBlue.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(enabled = !isAdded) {
                                                onAddSuggestion(item)
                                                addedIds.add(item.id)
                                            }
                                            .testTag("planner_strategy_add_${item.dayIndex}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = if (isAdded) EmeraldSuccess else ElectricBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isAdded) {
                                                    if (isEnglish) "Added" else "Ajouté"
                                                } else {
                                                    if (isEnglish) "Add to calendar" else "Ajouter au calendrier"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isAdded) EmeraldSuccess else ElectricBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isEnglish) "Done" else "Terminer",
                    color = ElectricBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun StrategyLoadingSkeleton() {
    val transition = rememberInfiniteTransition(label = "strategy_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "strategy_alpha"
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .alpha(alpha)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightCardElevated)
            )
        }
    }
}

@Composable
private fun plannerTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricBlue,
    unfocusedBorderColor = MidnightBorder,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedContainerColor = MidnightDeep,
    unfocusedContainerColor = MidnightDeep,
    focusedLabelColor = ElectricBlue,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
)
