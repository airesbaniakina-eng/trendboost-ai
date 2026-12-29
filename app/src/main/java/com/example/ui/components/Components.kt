package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AiToolType
import com.example.data.PostStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.TrendBoostGradients
import com.example.ui.theme.VibrantPurple

@Composable
fun TrendBoostLogoMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(TrendBoostGradients.BrandElectric),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = "Logo TrendBoost AI",
            tint = PureWhite,
            modifier = Modifier.size(size * 0.62f)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MidnightBorder.copy(alpha = 0.85f),
    backgroundColor: Color = MidnightCard.copy(alpha = 0.92f),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val baseModifier = modifier
        .clip(shape)
        .background(backgroundColor)
        .border(BorderStroke(1.dp, borderColor), shape)
    val interactiveModifier = if (onClick != null) {
        baseModifier.clickable(onClick = onClick)
    } else {
        baseModifier
    }
    Column(
        modifier = interactiveModifier.padding(contentPadding),
        content = content
    )
}

@Composable
fun GradientPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = Icons.Rounded.AutoAwesome,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    val bgBrush = if (enabled) {
        TrendBoostGradients.BrandPrimary
    } else {
        Brush.horizontalGradient(
            listOf(MidnightCardElevated, MidnightCardElevated)
        )
    }
    val tagModifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Box(
        modifier = modifier
            .then(tagModifier)
            .height(52.dp)
            .clip(shape)
            .background(bgBrush)
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = PureWhite,
                    strokeWidth = 2.dp
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = CircleShape
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

fun AiToolType.icon(): ImageVector = when (this) {
    AiToolType.SCRIPT -> Icons.Rounded.Movie
    AiToolType.HASHTAGS -> Icons.Rounded.Tag
    AiToolType.IDEAS -> Icons.Rounded.Lightbulb
    AiToolType.DESCRIPTION -> Icons.Rounded.ShortText
}

fun AiToolType.accentColor(): Color = when (this) {
    AiToolType.SCRIPT -> ElectricBlue
    AiToolType.HASHTAGS -> NeonPurple
    AiToolType.IDEAS -> AmberWarning
    AiToolType.DESCRIPTION -> EmeraldSuccess
}

fun AiToolType.containerColor(): Color = when (this) {
    AiToolType.SCRIPT -> ElectricBlueContainer
    AiToolType.HASHTAGS -> PurpleContainer
    AiToolType.IDEAS -> AmberContainer
    AiToolType.DESCRIPTION -> EmeraldContainer
}

fun PostStatus.badgeColors(): Pair<Color, Color> = when (this.canonical()) {
    PostStatus.IDEA -> ElectricBlueContainer to ElectricBlue
    PostStatus.SCRIPTED, PostStatus.FILMING -> AmberContainer to AmberWarning
    PostStatus.PUBLISHED -> EmeraldContainer to EmeraldSuccess
}

fun com.example.data.PlannerPlatform.accentColor(): Color = when (this) {
    com.example.data.PlannerPlatform.TIKTOK -> ElectricBlue
    com.example.data.PlannerPlatform.YOUTUBE_SHORTS -> com.example.ui.theme.CoralError
    com.example.data.PlannerPlatform.INSTAGRAM_REELS -> NeonPurple
}

fun com.example.data.PlannerPlatform.containerColor(): Color = when (this) {
    com.example.data.PlannerPlatform.TIKTOK -> ElectricBlueContainer
    com.example.data.PlannerPlatform.YOUTUBE_SHORTS -> com.example.ui.theme.CoralErrorContainer
    com.example.data.PlannerPlatform.INSTAGRAM_REELS -> PurpleContainer
}

fun com.example.data.PlannerPlatform.shortLabel(): String = when (this) {
    com.example.data.PlannerPlatform.TIKTOK -> "TikTok"
    com.example.data.PlannerPlatform.YOUTUBE_SHORTS -> "Shorts"
    com.example.data.PlannerPlatform.INSTAGRAM_REELS -> "Reels"
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}
