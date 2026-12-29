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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Videocam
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

internal data class VideoIdea(
    val number: Int,
    val title: String,
    val description: String,
    val hook: String,
    val format: String
) {
    fun toClipboardText(language: ContentLanguage): String =
        if (language == ContentLanguage.ENGLISH) {
            buildString {
                appendLine("$number. $title")
                if (description.isNotBlank()) appendLine("Description: $description")
                if (hook.isNotBlank()) appendLine("Opening Hook: $hook")
                if (format.isNotBlank()) append("Recommended Format: $format")
            }.trim()
        } else {
            buildString {
                appendLine("$number. $title")
                if (description.isNotBlank()) appendLine("Description : $description")
                if (hook.isNotBlank()) appendLine("Hook d'ouverture : $hook")
                if (format.isNotBlank()) append("Format recommandé : $format")
            }.trim()
        }
}

internal data class ParsedIdeas(
    val ideas: List<VideoIdea>,
    val footnote: String? = null
)

private val IDEA_HEADER_REGEX = Regex("""^(?:\*{0,2}#{0,3}\s*)(?:ID[EÉ]E|IDEA)\s+(\d+)\b.*$""", RegexOption.IGNORE_CASE)
private val IDEA_FIELD_REGEX = Regex("""^(?:[•\-*]\s*)?(?:\*\*)?([A-Za-zÀ-ÿ\s'()-]+?)(?:\*\*)?\s*:\s*(.+)$""")

internal fun parseViralIdeas(rawText: String): ParsedIdeas {
    val splitParts = rawText.split(Regex("""\n\s*—\s*\n"""), limit = 2)
    val mainText = splitParts.firstOrNull().orEmpty().trim()
    val footnote = splitParts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

    val ideas = mutableListOf<VideoIdea>()
    var currentNumber: Int? = null
    var title = ""
    var description = ""
    var hook = ""
    var format = ""
    var lastField = ""

    fun flushCurrent() {
        val cleanTitle = title.trim().trim('*')
        if (currentNumber != null && cleanTitle.isNotEmpty()) {
            ideas.add(
                VideoIdea(
                    number = currentNumber!!,
                    title = cleanTitle,
                    description = description.trim(),
                    hook = hook.trim(),
                    format = format.trim()
                )
            )
        }
        title = ""
        description = ""
        hook = ""
        format = ""
        lastField = ""
    }

    for (rawLine in mainText.lines()) {
        val line = rawLine.trim()
        if (line.isEmpty()) continue

        val headerMatch = IDEA_HEADER_REGEX.matchEntire(line)
        if (headerMatch != null) {
            flushCurrent()
            currentNumber = headerMatch.groupValues[1].toIntOrNull() ?: (ideas.size + 1)
            continue
        }

        // Also gracefully handle compact numbered headers like "1. Title here" if Gemini skips "IDEA 1"
        val numberedMatch = Regex("""^(\d{1,2})\.\s+(.+)$""").matchEntire(line)
        if (numberedMatch != null && !line.contains(":")) {
            flushCurrent()
            currentNumber = numberedMatch.groupValues[1].toIntOrNull() ?: (ideas.size + 1)
            title = numberedMatch.groupValues[2].trim().trim('"', '«', '»', '*')
            lastField = "TITLE"
            continue
        }

        val fieldMatch = IDEA_FIELD_REGEX.matchEntire(line)
        if (fieldMatch != null && currentNumber != null) {
            val label = fieldMatch.groupValues[1].trim().uppercase()
            val value = fieldMatch.groupValues[2].trim().removeSuffix("**").trim()
            when {
                label.startsWith("TITRE") || label.startsWith("TITLE") -> {
                    title = value.trim('"', '«', '»')
                    lastField = "TITLE"
                }
                label.startsWith("DESCRIPTION") || label.startsWith("ANGLE") || label.startsWith("CONCEPT") -> {
                    description = value
                    lastField = "DESCRIPTION"
                }
                label.startsWith("HOOK") || label.startsWith("ACCROCHE") || label.startsWith("OPENING HOOK") -> {
                    hook = value
                    lastField = "HOOK"
                }
                label.startsWith("FORMAT") || label.startsWith("RECOMMENDED FORMAT") -> {
                    format = value
                    lastField = "FORMAT"
                }
            }
            continue
        }

        // Append wrapped continuation lines to the most recent field
        if (currentNumber != null) {
            when (lastField) {
                "DESCRIPTION" -> description = "$description $line".trim()
                "HOOK" -> hook = "$hook $line".trim()
                "FORMAT" -> format = "$format $line".trim()
                "TITLE" -> title = "$title $line".trim()
            }
        }
    }
    flushCurrent()

    return ParsedIdeas(ideas = ideas, footnote = footnote)
}

@Composable
internal fun IdeasLoadingCard(
    language: ContentLanguage,
    isDemoSample: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == ContentLanguage.ENGLISH
    val infiniteTransition = rememberInfiniteTransition(label = "ideas_loading_shimmer")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ideas_skeleton_alpha"
    )

    val title = when {
        isDemoSample && isEnglish -> "Preparing 10 sample video ideas…"
        isDemoSample -> "Préparation de 10 idées d'exemple…"
        isEnglish -> "Gemini AI is brainstorming 10 ideas…"
        else -> "Gemini IA génère 10 idées virales…"
    }
    val subtitle = if (isEnglish) {
        "Crafting titles, descriptions, hooks, and recommended formats."
    } else {
        "Création des titres, descriptions, hooks et formats conseillés."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ideas_loading_animation"),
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
                        .background(PurpleContainer),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = NeonPurple,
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
                    if (index % 2 == 0) NeonPurple.copy(alpha = 0.25f) else ElectricBlue.copy(alpha = 0.25f)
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
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MidnightCardElevated.copy(alpha = cardAlpha))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MidnightCardElevated.copy(alpha = cardAlpha))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MidnightCardElevated.copy(alpha = cardAlpha * 0.9f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricBlueContainer.copy(alpha = cardAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .width(136.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(PurpleContainer.copy(alpha = cardAlpha))
                    )
                }
            }
        }
    }
}

@Composable
internal fun FormattedIdeasCard(
    rawText: String,
    language: ContentLanguage,
    isStreaming: Boolean = false,
    onCopyIdea: (VideoIdea) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == ContentLanguage.ENGLISH
    val parsed = remember(rawText) { parseViralIdeas(rawText) }
    var lastCopiedNumber by remember(rawText) { mutableStateOf<Int?>(null) }

    LaunchedEffect(lastCopiedNumber) {
        if (lastCopiedNumber != null) {
            delay(1800L)
            lastCopiedNumber = null
        }
    }

    if (parsed.ideas.isEmpty()) {
        Surface(
            color = MidnightDeep,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (isStreaming) NeonPurple.copy(alpha = 0.45f) else MidnightBorder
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
            .testTag("ideas_result_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isStreaming) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Ready to film • Tap copy on any idea" else "Prêtes à filmer • Copiez chaque idée en 1 clic",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = PurpleContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${parsed.ideas.size} ${if (isEnglish) "ideas" else "idées"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = NeonPurple,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("ideas_total_count")
                    )
                }
            }
        }

        parsed.ideas.forEach { idea ->
            val isCopied = lastCopiedNumber == idea.number
            val cardBorder by animateColorAsState(
                targetValue = if (isCopied) EmeraldSuccess else MidnightBorder,
                animationSpec = spring(),
                label = "idea_card_border"
            )
            val badgeContainer = if (idea.number % 2 == 1) ElectricBlueContainer else PurpleContainer
            val badgeContent = if (idea.number % 2 == 1) ElectricBlue else NeonPurple

            Surface(
                color = MidnightDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("idea_card_${idea.number}")
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header row: Number badge + Title + Copy button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(badgeContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = idea.number.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = badgeContent
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = idea.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 6.dp)
                        )
                        IconButton(
                            onClick = {
                                lastCopiedNumber = idea.number
                                onCopyIdea(idea)
                            },
                            modifier = Modifier.testTag("copy_idea_button_${idea.number}")
                        ) {
                            Icon(
                                imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = if (isEnglish) "Copy idea ${idea.number}" else "Copier l'idée ${idea.number}",
                                tint = if (isCopied) EmeraldSuccess else ElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Description
                    if (idea.description.isNotBlank()) {
                        Text(
                            text = idea.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.86f),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }

                    // Opening Hook callout
                    if (idea.hook.isNotBlank()) {
                        Surface(
                            color = ElectricBlueContainer.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.28f)),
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
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(16.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = if (isEnglish) "Opening Hook" else "Hook d'ouverture",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricBlue
                                    )
                                    Text(
                                        text = idea.hook,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureWhite
                                    )
                                }
                            }
                        }
                    }

                    // Recommended Format pill
                    if (idea.format.isNotBlank()) {
                        Surface(
                            color = if (isCopied) EmeraldContainer.copy(alpha = 0.55f) else PurpleContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isCopied) EmeraldSuccess.copy(alpha = 0.4f) else NeonPurple.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = null,
                                    tint = if (isCopied) EmeraldSuccess else NeonPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = idea.format,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                        }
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
