package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ContentLanguage
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCardElevated
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import kotlinx.coroutines.delay

internal data class VideoDescription(
    val number: Int,
    val style: String,
    val opening: String,
    val body: String,
    val cta: String,
    val hashtags: String
) {
    fun toClipboardText(): String = buildString {
        if (opening.isNotBlank()) appendLine(opening)
        if (body.isNotBlank()) {
            if (isNotEmpty()) appendLine()
            appendLine(body)
        }
        if (cta.isNotBlank()) {
            if (isNotEmpty()) appendLine()
            appendLine(cta)
        }
        if (hashtags.isNotBlank()) {
            if (isNotEmpty()) appendLine()
            append(hashtags)
        }
    }.trim()
}

internal data class ParsedDescriptions(
    val descriptions: List<VideoDescription>,
    val footnote: String? = null
)

private val DESCRIPTION_HEADER_REGEX = Regex(
    """^(?:\*{0,2}#{0,3}\s*)(?:DESCRIPTION|VERSION)\s+(\d+)\b.*$""",
    RegexOption.IGNORE_CASE
)
private val DESCRIPTION_FIELD_REGEX = Regex(
    """^(?:[•\-*]\s*)?(?:\*\*)?([A-Za-zÀ-ÿ\s'()-]+?)(?:\*\*)?\s*:\s*(.+)$"""
)

internal fun parseVideoDescriptions(rawText: String): ParsedDescriptions {
    val splitParts = rawText.split(Regex("""\n\s*—\s*\n"""), limit = 2)
    val mainText = splitParts.firstOrNull().orEmpty().trim()
    val footnote = splitParts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

    val items = mutableListOf<VideoDescription>()
    var currentNumber: Int? = null
    var style = ""
    var opening = ""
    var body = ""
    var cta = ""
    var hashtags = ""
    var lastField = ""

    fun flushCurrent() {
        if (currentNumber != null && (opening.isNotBlank() || body.isNotBlank())) {
            items.add(
                VideoDescription(
                    number = currentNumber!!,
                    style = style.trim().trim('*'),
                    opening = opening.trim(),
                    body = body.trim(),
                    cta = cta.trim(),
                    hashtags = hashtags.trim()
                )
            )
        }
        style = ""
        opening = ""
        body = ""
        cta = ""
        hashtags = ""
        lastField = ""
    }

    for (rawLine in mainText.lines()) {
        val line = rawLine.trim()
        if (line.isEmpty()) continue

        val headerMatch = DESCRIPTION_HEADER_REGEX.matchEntire(line)
        if (headerMatch != null) {
            flushCurrent()
            currentNumber = headerMatch.groupValues[1].toIntOrNull() ?: (items.size + 1)
            continue
        }

        val fieldMatch = DESCRIPTION_FIELD_REGEX.matchEntire(line)
        if (fieldMatch != null && currentNumber != null) {
            val label = fieldMatch.groupValues[1].trim().uppercase()
            val value = fieldMatch.groupValues[2].trim().removeSuffix("**").trim()
            when {
                label.startsWith("STYLE") || label.startsWith("ANGLE") -> {
                    style = value
                    lastField = "STYLE"
                }
                label.startsWith("ACCROCHE") || label.startsWith("OPENING") || label.startsWith("HOOK") -> {
                    opening = value
                    lastField = "OPENING"
                }
                label.startsWith("CORPS") || label.startsWith("BODY") || label.startsWith("DESCRIPTION") -> {
                    body = value
                    lastField = "BODY"
                }
                label.startsWith("CTA") || label.startsWith("CALL TO ACTION") || label.startsWith("APPEL") -> {
                    cta = value
                    lastField = "CTA"
                }
                label.startsWith("HASHTAG") || label.startsWith("TAGS") -> {
                    hashtags = value
                    lastField = "HASHTAGS"
                }
            }
            continue
        }

        if (currentNumber != null) {
            when (lastField) {
                "OPENING" -> opening = "$opening $line".trim()
                "BODY" -> body = "$body $line".trim()
                "CTA" -> cta = "$cta $line".trim()
                "HASHTAGS" -> hashtags = "$hashtags $line".trim()
                "STYLE" -> style = "$style $line".trim()
            }
        }
    }
    flushCurrent()

    return ParsedDescriptions(descriptions = items, footnote = footnote)
}

@Composable
internal fun DescriptionsLoadingCard(
    language: ContentLanguage,
    isDemoSample: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == ContentLanguage.ENGLISH
    val infiniteTransition = rememberInfiniteTransition(label = "descriptions_loading_shimmer")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "descriptions_skeleton_alpha"
    )

    val title = when {
        isDemoSample && isEnglish -> "Preparing 5 sample descriptions…"
        isDemoSample -> "Préparation de 5 descriptions d'exemple…"
        isEnglish -> "Gemini AI is writing 5 descriptions…"
        else -> "Gemini IA rédige 5 descriptions…"
    }
    val subtitle = if (isEnglish) {
        "Crafting opening sentences, engaging copy, CTAs, and hashtags."
    } else {
        "Rédaction des accroches, textes, appels à l'action et hashtags."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("descriptions_loading_animation"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = MidnightDeep,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ElectricBluePrimary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = EmeraldSuccess,
                        strokeWidth = 2.5.dp
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        repeat(3) { index ->
            val cardAlpha = (pulseAlpha * (1f - index * 0.08f)).coerceIn(0.2f, 0.78f)
            Surface(
                color = MidnightDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (index % 2 == 0) ElectricBlue.copy(alpha = 0.25f) else NeonPurple.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MidnightCardElevated.copy(alpha = cardAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .width(118.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PurpleContainer.copy(alpha = cardAlpha))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MidnightCardElevated.copy(alpha = cardAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.96f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MidnightCardElevated.copy(alpha = cardAlpha * 0.85f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(EmeraldContainer.copy(alpha = cardAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricBlueContainer.copy(alpha = cardAlpha))
                    )
                }
            }
        }
    }
}

@Composable
internal fun FormattedDescriptionsCard(
    rawText: String,
    language: ContentLanguage,
    isStreaming: Boolean = false,
    onCopyDescription: (VideoDescription) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == ContentLanguage.ENGLISH
    val parsed = remember(rawText) { parseVideoDescriptions(rawText) }
    var lastCopiedNumber by remember(rawText) { mutableStateOf<Int?>(null) }

    LaunchedEffect(lastCopiedNumber) {
        if (lastCopiedNumber != null) {
            delay(1800L)
            lastCopiedNumber = null
        }
    }

    if (parsed.descriptions.isEmpty()) {
        Surface(
            color = MidnightDeep,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (isStreaming) EmeraldSuccess.copy(alpha = 0.45f) else MidnightBorder
            ),
            modifier = modifier.fillMaxWidth()
        ) {
            Text(
                text = rawText,
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("descriptions_result_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isStreaming) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Ready to paste • Tap copy on any caption" else "Prêtes à publier • Copiez chaque version en 1 clic",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${parsed.descriptions.size} descriptions",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldSuccess,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("descriptions_total_count")
                    )
                }
            }
        }

        parsed.descriptions.forEach { item ->
            val isCopied = lastCopiedNumber == item.number
            val cardBorder by animateColorAsState(
                targetValue = if (isCopied) EmeraldSuccess else MidnightBorder,
                animationSpec = spring(),
                label = "description_card_border"
            )
            val badgeBg = if (item.number % 2 == 1) ElectricBlueContainer else PurpleContainer
            val badgeTint = if (item.number % 2 == 1) ElectricBlue else NeonPurple

            Surface(
                color = MidnightDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("description_card_${item.number}")
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header row: Number badge + Style pill + individual Copy button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.number.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = badgeTint
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        if (item.style.isNotBlank()) {
                            Surface(
                                color = PurpleContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = item.style,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonPurple,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        } else {
                            Text(
                                text = if (isEnglish) "Option ${item.number}" else "Version ${item.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                lastCopiedNumber = item.number
                                onCopyDescription(item)
                            },
                            modifier = Modifier.testTag("copy_description_button_${item.number}")
                        ) {
                            Icon(
                                imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = if (isEnglish) "Copy description ${item.number}" else "Copier la description ${item.number}",
                                tint = if (isCopied) EmeraldSuccess else ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Attractive opening sentence
                    if (item.opening.isNotBlank()) {
                        Text(
                            text = item.opening,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }

                    // Body description
                    if (item.body.isNotBlank()) {
                        Text(
                            text = item.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.86f),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }

                    // Call to Action pill
                    if (item.cta.isNotBlank()) {
                        Surface(
                            color = EmeraldContainer.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = EmeraldSuccess,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = item.cta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    // Relevant hashtags
                    if (item.hashtags.isNotBlank()) {
                        Text(
                            text = item.hashtags,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = ElectricBlue,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            }
        }

        if (parsed.footnote != null) {
            Surface(
                color = AmberContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AmberWarning,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = parsed.footnote,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                }
            }
        }
    }
}
