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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

internal enum class HashtagCategoryKind {
    POPULAR,
    NICHE,
    DESCRIPTIVE
}

internal data class HashtagGroup(
    val kind: HashtagCategoryKind,
    val title: String,
    val hashtags: List<String>
)

internal data class ParsedHashtags(
    val groups: List<HashtagGroup>,
    val tip: String? = null,
    val footnote: String? = null
) {
    val allHashtags: List<String>
        get() = groups.flatMap { it.hashtags }
}

private val HASHTAG_TOKEN_REGEX = Regex("""#[\p{L}\p{N}_]+""")
private val HASHTAG_HEADER_CLEAN_REGEX = Regex("""^[\p{So}\p{Sk}\p{P}\s*#_]+|[\s*#:]+$""")

private enum class HashtagSectionMarker {
    POPULAR,
    NICHE,
    DESCRIPTIVE,
    COPY_LINE,
    TIP
}

private fun classifyHashtagHeader(rawLine: String): HashtagSectionMarker? {
    val trimmed = rawLine.trim()
    if (trimmed.isEmpty() || trimmed.length > 72) return null

    // Ignore actual hashtag rows (e.g. "#PourToi #Viral #NicheTips"), while allowing markdown "## Header"
    if (trimmed.matches(Regex("^#[\\p{L}\\p{N}_].*"))) return null
    val candidate = trimmed
        .replace(Regex("^#{1,6}\\s+"), "")
        .substringBefore(':')
        .replace(HASHTAG_HEADER_CLEAN_REGEX, "")
        .replace("**", "")
        .trim()
    if (candidate.length < 3 || HASHTAG_TOKEN_REGEX.containsMatchIn(candidate)) return null

    val normalized = candidate.uppercase()

    return when {
        normalized.contains("POPULAIRE") || normalized.contains("POPULAR") ||
            normalized.contains("VIRAUX") || normalized.contains("VIRAL") ->
            HashtagSectionMarker.POPULAR
        normalized.contains("NICHE") ->
            HashtagSectionMarker.NICHE
        normalized.contains("DESCRIPTIF") || normalized.contains("DESCRIPTIVE") ||
            normalized.contains("COMMUNAUT") || normalized.contains("COMMUNITY") ->
            HashtagSectionMarker.DESCRIPTIVE
        normalized.contains("SÉLECTION PRÊTE") || normalized.contains("SELECTION PRETE") ||
            normalized.contains("COPY-READY") ->
            HashtagSectionMarker.COPY_LINE
        normalized.contains("ASTUCE ALGORITHME") || normalized.contains("ALGORITHM TIP") ||
            normalized.startsWith("ASTUCE") || normalized.startsWith("TIP") ->
            HashtagSectionMarker.TIP
        else -> null
    }
}

internal fun parseHashtagsIntoCategories(rawText: String): ParsedHashtags {
    val splitParts = rawText.split(Regex("""\n\s*—\s*\n"""), limit = 2)
    val mainText = splitParts.firstOrNull().orEmpty().trim()
    val footnote = splitParts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

    val seen = linkedSetOf<String>()
    val popularTags = mutableListOf<String>()
    val nicheTags = mutableListOf<String>()
    val descriptiveTags = mutableListOf<String>()
    val tipBuilder = StringBuilder()

    var currentMarker: HashtagSectionMarker? = null
    val uncategorizedTags = mutableListOf<String>()

    fun addUnique(target: MutableList<String>, token: String) {
        val cleaned = token.trim().trimEnd('.', ',', ';', ':', ')', ']', '!')
        if (cleaned.length < 2 || !cleaned.startsWith("#")) return
        val key = cleaned.lowercase()
        if (seen.add(key)) {
            target.add(cleaned)
        }
    }

    for (line in mainText.lines()) {
        val marker = classifyHashtagHeader(line)
        if (marker != null) {
            currentMarker = marker
            // Extract inline hashtags if a model placed tags on the same line after a colon
            val afterColon = line.substringAfter(':', missingDelimiterValue = "")
            if (afterColon.isNotBlank() && marker != HashtagSectionMarker.TIP && marker != HashtagSectionMarker.COPY_LINE) {
                val target = when (marker) {
                    HashtagSectionMarker.POPULAR -> popularTags
                    HashtagSectionMarker.NICHE -> nicheTags
                    HashtagSectionMarker.DESCRIPTIVE -> descriptiveTags
                    else -> uncategorizedTags
                }
                HASHTAG_TOKEN_REGEX.findAll(afterColon).forEach { addUnique(target, it.value) }
            }
            continue
        }

        when (currentMarker) {
            HashtagSectionMarker.POPULAR ->
                HASHTAG_TOKEN_REGEX.findAll(line).forEach { addUnique(popularTags, it.value) }
            HashtagSectionMarker.NICHE ->
                HASHTAG_TOKEN_REGEX.findAll(line).forEach { addUnique(nicheTags, it.value) }
            HashtagSectionMarker.DESCRIPTIVE ->
                HASHTAG_TOKEN_REGEX.findAll(line).forEach { addUnique(descriptiveTags, it.value) }
            HashtagSectionMarker.COPY_LINE -> {
                // Skip duplicate copy-ready summary line when present in legacy history records
            }
            HashtagSectionMarker.TIP -> {
                if (line.isNotBlank()) {
                    if (tipBuilder.isNotEmpty()) tipBuilder.append(' ')
                    tipBuilder.append(line.trim())
                }
            }
            null ->
                HASHTAG_TOKEN_REGEX.findAll(line).forEach { addUnique(uncategorizedTags, it.value) }
        }
    }

    // Fallback: if the model omitted section headers and just emitted hashtags, distribute cleanly into 3 buckets
    if (popularTags.isEmpty() && nicheTags.isEmpty() && descriptiveTags.isEmpty() && uncategorizedTags.isNotEmpty()) {
        uncategorizedTags.forEachIndexed { index, tag ->
            when {
                index < 7 -> popularTags.add(tag)
                index < 14 -> nicheTags.add(tag)
                else -> descriptiveTags.add(tag)
            }
        }
    } else if (uncategorizedTags.isNotEmpty()) {
        descriptiveTags.addAll(uncategorizedTags)
    }

    val groups = buildList {
        if (popularTags.isNotEmpty()) {
            add(HashtagGroup(HashtagCategoryKind.POPULAR, "", popularTags))
        }
        if (nicheTags.isNotEmpty()) {
            add(HashtagGroup(HashtagCategoryKind.NICHE, "", nicheTags))
        }
        if (descriptiveTags.isNotEmpty()) {
            add(HashtagGroup(HashtagCategoryKind.DESCRIPTIVE, "", descriptiveTags))
        }
    }

    return ParsedHashtags(
        groups = groups,
        tip = tipBuilder.toString().trim().takeIf { it.isNotEmpty() },
        footnote = footnote
    )
}

@Composable
internal fun HashtagLoadingCard(
    language: ContentLanguage,
    isDemoSample: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == ContentLanguage.ENGLISH
    val infiniteTransition = rememberInfiniteTransition(label = "hashtag_loading_shimmer")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 820, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hashtag_skeleton_alpha"
    )

    val title = when {
        isDemoSample && isEnglish -> "Preparing 20 sample hashtags…"
        isDemoSample -> "Préparation de 20 hashtags d'exemple…"
        isEnglish -> "Gemini AI is finding 20 hashtags…"
        else -> "Gemini IA sélectionne 20 hashtags…"
    }
    val subtitle = if (isEnglish) {
        "Sorting tags into Popular, Niche, and Descriptive groups."
    } else {
        "Classement en catégories Populaires, De niche et Descriptifs."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hashtag_loading_animation"),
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
                        .background(ElectricBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = ElectricBlue,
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

        HashtagSkeletonCategory(
            label = if (isEnglish) "Popular" else "Populaires",
            accent = ElectricBlue,
            alpha = pulseAlpha,
            chipWidths = listOf(78, 108, 92, 66, 98, 114, 80)
        )
        HashtagSkeletonCategory(
            label = if (isEnglish) "Niche" else "De niche",
            accent = NeonPurple,
            alpha = pulseAlpha * 0.92f,
            chipWidths = listOf(102, 120, 86, 112, 94, 78, 106)
        )
        HashtagSkeletonCategory(
            label = if (isEnglish) "Descriptive" else "Descriptifs",
            accent = EmeraldSuccess,
            alpha = pulseAlpha * 0.85f,
            chipWidths = listOf(110, 92, 126, 84, 98, 104)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HashtagSkeletonCategory(
    label: String,
    accent: Color,
    alpha: Float,
    chipWidths: List<Int>
) {
    Surface(
        color = MidnightDeep,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = alpha.coerceIn(0.35f, 1f)))
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent.copy(alpha = 0.85f)
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chipWidths.forEach { widthDp ->
                    Box(
                        modifier = Modifier
                            .width(widthDp.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightCardElevated.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FormattedHashtagCard(
    rawText: String,
    language: ContentLanguage,
    isStreaming: Boolean = false,
    onCopySingle: (String) -> Unit,
    onCopyCategory: (String, List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = language == ContentLanguage.ENGLISH
    val parsed = remember(rawText) { parseHashtagsIntoCategories(rawText) }
    var lastCopiedTag by remember(rawText) { mutableStateOf<String?>(null) }

    LaunchedEffect(lastCopiedTag) {
        if (lastCopiedTag != null) {
            delay(1800L)
            lastCopiedTag = null
        }
    }

    if (parsed.groups.isEmpty()) {
        Surface(
            color = MidnightDeep,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (isStreaming) ElectricBluePrimary.copy(alpha = 0.45f) else MidnightBorder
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
            .testTag("hashtag_result_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!isStreaming) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEnglish) "Tap any hashtag to copy it individually" else "Touchez un hashtag pour le copier",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = ElectricBlueContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${parsed.allHashtags.size} hashtags",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ElectricBlue,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("hashtag_total_count")
                    )
                }
            }
        }

        parsed.groups.forEach { group ->
            val style = group.kind.visualStyle(isEnglish)
            Surface(
                color = MidnightDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, style.accent.copy(alpha = 0.38f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hashtag_category_${group.kind.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(style.container),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = style.icon,
                                    contentDescription = null,
                                    tint = style.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = style.accent
                                )
                                Text(
                                    text = "${group.hashtags.size} ${if (isEnglish) "tags" else "hashtags"} • ${style.hint}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onCopyCategory(style.label, group.hashtags) },
                            modifier = Modifier.testTag("copy_category_${group.kind.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = if (isEnglish) "Copy ${style.label} hashtags" else "Copier les hashtags ${style.label}",
                                tint = style.accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        group.hashtags.forEach { tag ->
                            val isCopied = lastCopiedTag == tag
                            val chipBg by animateColorAsState(
                                targetValue = if (isCopied) EmeraldContainer else style.container.copy(alpha = 0.55f),
                                animationSpec = spring(),
                                label = "hashtag_chip_bg"
                            )
                            val chipBorder by animateColorAsState(
                                targetValue = if (isCopied) EmeraldSuccess else style.accent.copy(alpha = 0.4f),
                                animationSpec = spring(),
                                label = "hashtag_chip_border"
                            )
                            val chipText by animateColorAsState(
                                targetValue = if (isCopied) EmeraldSuccess else PureWhite,
                                animationSpec = spring(),
                                label = "hashtag_chip_text"
                            )
                            Surface(
                                color = chipBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, chipBorder),
                                onClick = {
                                    lastCopiedTag = tag
                                    onCopySingle(tag)
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .semantics {
                                        contentDescription = if (isEnglish) {
                                            "Copy hashtag $tag"
                                        } else {
                                            "Copier le hashtag $tag"
                                        }
                                    }
                                    .testTag("hashtag_chip_${tag.removePrefix("#").lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = chipText
                                    )
                                    Icon(
                                        imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        tint = if (isCopied) EmeraldSuccess else style.accent.copy(alpha = 0.8f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (parsed.tip != null) {
            Surface(
                color = MidnightDeep,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = AmberWarning,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = parsed.tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.9f)
                    )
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

private data class HashtagCategoryStyle(
    val label: String,
    val hint: String,
    val icon: ImageVector,
    val accent: Color,
    val container: Color
)

private fun HashtagCategoryKind.visualStyle(isEnglish: Boolean): HashtagCategoryStyle = when (this) {
    HashtagCategoryKind.POPULAR -> HashtagCategoryStyle(
        label = if (isEnglish) "Popular" else "Populaires",
        hint = if (isEnglish) "broad reach" else "large portée",
        icon = Icons.Rounded.TrendingUp,
        accent = ElectricBlue,
        container = ElectricBlueContainer
    )
    HashtagCategoryKind.NICHE -> HashtagCategoryStyle(
        label = if (isEnglish) "Niche" else "De niche",
        hint = if (isEnglish) "targeted audience" else "audience ciblée",
        icon = Icons.Rounded.TrackChanges,
        accent = NeonPurple,
        container = PurpleContainer
    )
    HashtagCategoryKind.DESCRIPTIVE -> HashtagCategoryStyle(
        label = if (isEnglish) "Descriptive" else "Descriptifs",
        hint = if (isEnglish) "topic & context" else "sujet & contexte",
        icon = Icons.Rounded.Tag,
        accent = EmeraldSuccess,
        container = EmeraldContainer
    )
}
