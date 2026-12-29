package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalendarDay
import com.example.data.CalendarViewMode
import com.example.data.ContentLanguage
import com.example.data.PlannedPost
import com.example.data.PlannerCalendarUtils
import com.example.data.PlannerPlatform
import com.example.data.PostStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColor
import com.example.ui.components.badgeColors
import com.example.ui.components.containerColor
import com.example.ui.components.shortLabel
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.DimSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TrendBoostGradients

@Composable
fun CalendarViewToggle(
    viewMode: CalendarViewMode,
    onSelectMode: (CalendarViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MidnightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MidnightBorder)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CalendarViewMode.entries.forEach { mode ->
                val selected = viewMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .then(
                            if (selected) Modifier.background(TrendBoostGradients.BrandPrimary)
                            else Modifier.background(Color.Transparent)
                        )
                        .clickable { onSelectMode(mode) }
                        .testTag("planner_mode_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarPeriodHeader(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.testTag("planner_prev_period")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Période précédente",
                    tint = PureWhite
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("planner_next_period")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Période suivante",
                    tint = PureWhite
                )
            }
        }

        Surface(
            color = ElectricBlueContainer,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToday)
                .testTag("planner_today_button")
        ) {
            Text(
                text = "Auj.",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = ElectricBlue,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun PlatformLegendBar(
    posts: List<PlannedPost>,
    selectedPlatform: PlannerPlatform?,
    onTogglePlatform: (PlannerPlatform?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val allSelected = selectedPlatform == null
        Surface(
            color = if (allSelected) ElectricBlueContainer else MidnightCard,
            shape = CircleShape,
            border = BorderStroke(1.dp, if (allSelected) ElectricBlue else MidnightBorder),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable { onTogglePlatform(null) }
                .testTag("planner_platform_filter_all")
        ) {
            Text(
                text = "Toutes (${posts.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (allSelected) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        PlannerPlatform.entries.forEach { platform ->
            val accent = platform.accentColor()
            val container = platform.containerColor()
            val isSelected = selectedPlatform == platform
            val count = posts.count { PlannerPlatform.fromRaw(it.platform) == platform }
            Surface(
                color = if (isSelected) container else MidnightCard,
                shape = CircleShape,
                border = BorderStroke(1.dp, if (isSelected) accent else MidnightBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable {
                        onTogglePlatform(if (isSelected) null else platform)
                    }
                    .testTag("planner_platform_filter_${platform.name.lowercase()}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "${platform.shortLabel()} ($count)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) accent else PureWhite
                    )
                }
            }
        }
    }
}

@Composable
fun PlannerSummaryRow(posts: List<PlannedPost>) {
    val plannedCount = posts.count { PostStatus.fromRaw(it.status).canonical() == PostStatus.IDEA }
    val readyCount = posts.count { PostStatus.fromRaw(it.status).canonical() == PostStatus.SCRIPTED }
    val publishedCount = posts.count { PostStatus.fromRaw(it.status).canonical() == PostStatus.PUBLISHED }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PlannerStatTile(
            label = "Planifiés",
            count = plannedCount,
            accent = ElectricBlue,
            container = ElectricBlueContainer.copy(alpha = 0.65f),
            modifier = Modifier.weight(1f)
        )
        PlannerStatTile(
            label = "Prêts",
            count = readyCount,
            accent = AmberWarning,
            container = AmberContainer.copy(alpha = 0.65f),
            modifier = Modifier.weight(1f)
        )
        PlannerStatTile(
            label = "Publiés",
            count = publishedCount,
            accent = EmeraldSuccess,
            container = EmeraldContainer.copy(alpha = 0.65f),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlannerStatTile(
    label: String,
    count: Int,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = container,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun WeeklyCalendarStrip(
    weekDays: List<CalendarDay>,
    selectedDateIso: String,
    postsByDate: Map<String, List<PlannedPost>>,
    onSelectDate: (String) -> Unit
) {
    val headers = PlannerCalendarUtils.weekdayHeaders(ContentLanguage.FRENCH)
    GlassCard(
        contentPadding = PaddingValues(12.dp),
        borderColor = MidnightBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weekDays.forEachIndexed { idx, day ->
                val dayPosts = postsByDate[day.isoDate].orEmpty()
                val isSelected = day.isoDate == selectedDateIso
                val bgColor by animateColorAsState(
                    targetValue = when {
                        isSelected -> ElectricBlueContainer
                        day.isToday -> MidnightCardElevated
                        else -> MidnightDeep.copy(alpha = 0.65f)
                    },
                    label = "week_day_bg"
                )
                val borderColor = when {
                    isSelected -> ElectricBlue
                    day.isToday -> ElectricBlue.copy(alpha = 0.45f)
                    else -> MidnightBorder.copy(alpha = 0.65f)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 78.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                        .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(14.dp))
                        .clickable { onSelectDate(day.isoDate) }
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                        .testTag("calendar_day_${day.isoDate}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = headers.getOrElse(idx) { "" },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected || day.isToday) PureWhite else PureWhite.copy(alpha = 0.9f)
                    )
                    PlatformIndicatorDots(posts = dayPosts)
                }
            }
        }
    }
}

@Composable
fun MonthlyCalendarGrid(
    monthDays: List<CalendarDay>,
    selectedDateIso: String,
    postsByDate: Map<String, List<PlannedPost>>,
    onSelectDate: (String) -> Unit
) {
    val headers = PlannerCalendarUtils.weekdayHeaders(ContentLanguage.FRENCH)
    GlassCard(
        contentPadding = PaddingValues(12.dp),
        borderColor = MidnightBorder
    ) {
        // Weekday header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            headers.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            monthDays.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    week.forEach { day ->
                        val dayPosts = postsByDate[day.isoDate].orEmpty()
                        val isSelected = day.isoDate == selectedDateIso
                        val bgColor = when {
                            isSelected -> ElectricBlueContainer
                            day.isToday -> MidnightCardElevated
                            day.isCurrentMonth -> MidnightDeep.copy(alpha = 0.55f)
                            else -> Color.Transparent
                        }
                        val borderColor = when {
                            isSelected -> ElectricBlue
                            day.isToday -> ElectricBlue.copy(alpha = 0.5f)
                            day.isCurrentMonth -> MidnightBorder.copy(alpha = 0.35f)
                            else -> Color.Transparent
                        }
                        val textColor = when {
                            isSelected -> PureWhite
                            day.isToday -> ElectricBlue
                            day.isCurrentMonth -> PureWhite
                            else -> DimSlate.copy(alpha = 0.5f)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                                .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(10.dp))
                                .clickable { onSelectDate(day.isoDate) }
                                .padding(vertical = 6.dp, horizontal = 2.dp)
                                .testTag("calendar_month_day_${day.isoDate}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
                                color = textColor
                            )
                            PlatformIndicatorDots(posts = dayPosts)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlatformIndicatorDots(posts: List<PlannedPost>) {
    if (posts.isEmpty()) {
        Spacer(Modifier.height(6.dp))
        return
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        posts.take(3).forEach { post ->
            val color = PlannerPlatform.fromRaw(post.platform).accentColor()
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        if (posts.size > 3) {
            Text(
                text = "+",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite
            )
        }
    }
}

@Composable
fun PlannerPostCard(
    post: PlannedPost,
    onCycleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val status = PostStatus.fromRaw(post.status).canonical()
    val platform = PlannerPlatform.fromRaw(post.platform)
    val platformAccent = platform.accentColor()
    val platformContainer = platform.containerColor()
    val (statusBg, statusFg) = status.badgeColors()

    GlassCard(
        contentPadding = PaddingValues(0.dp),
        borderColor = platformAccent.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
        ) {
            // Left platform color stripe
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(platformAccent)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(
                        text = platform.displayName,
                        containerColor = platformContainer,
                        contentColor = platformAccent
                    )
                    Surface(
                        color = statusBg,
                        shape = CircleShape,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onCycleStatus)
                            .testTag("planner_status_${post.id}")
                    ) {
                        Text(
                            text = "${status.displayName} ↻",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = PureWhite
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = platformAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = PlannerCalendarUtils.formatFriendlyDate(post.scheduledDate),
                            style = MaterialTheme.typography.bodySmall,
                            color = platformAccent
                        )
                    }
                    if (post.scheduledTime.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = post.scheduledTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (post.notes.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = post.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("planner_edit_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Modifier la publication",
                            tint = ElectricBluePrimary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("planner_delete_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Supprimer la publication",
                            tint = CoralError
                        )
                    }
                }
            }
        }
    }
}
