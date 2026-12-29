package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

internal enum class ScriptSectionKind {
    TITLE,
    HOOK,
    MAIN_CONTENT,
    EDITING_TIPS,
    CALL_TO_ACTION,
    OTHER
}

internal data class ScriptSectionBlock(
    val kind: ScriptSectionKind,
    val header: String,
    val body: String
)

internal data class ParsedScript(
    val sections: List<ScriptSectionBlock>,
    val footnote: String? = null
)

private val HEADING_CLEAN_REGEX = Regex("""^[\p{So}\p{Sk}\p{P}\s*#_]+|[\s*#:]+$""")

private fun classifyHeader(rawLine: String): ScriptSectionKind? {
    val trimmed = rawLine.trim()
    if (trimmed.isEmpty() || trimmed.length > 56) return null
    val normalized = trimmed
        .replace(HEADING_CLEAN_REGEX, "")
        .replace("**", "")
        .replace("##", "")
        .trim()
        .uppercase()

    // Reject sentences ending in period/question/exclamation (not headers)
    if (normalized.endsWith(".") || normalized.endsWith("?") || normalized.endsWith("!")) return null
    if (normalized.length < 3) return null

    return when {
        normalized.startsWith("TITRE") || normalized.startsWith("CATCHY TITLE") || normalized == "TITLE" ->
            ScriptSectionKind.TITLE
        normalized.startsWith("HOOK") || normalized.startsWith("OPENING HOOK") || normalized.startsWith("ACCROCHE") ->
            ScriptSectionKind.HOOK
        normalized.startsWith("CONTENU PRINCIPAL") || normalized.startsWith("CORPS DU SCRIPT") ||
            normalized.startsWith("MAIN CONTENT") || normalized.startsWith("BODY") ->
            ScriptSectionKind.MAIN_CONTENT
        normalized.startsWith("CONSEILS DE MONTAGE") || normalized.startsWith("EDITING TIPS") ||
            normalized.startsWith("MONTAGE") ->
            ScriptSectionKind.EDITING_TIPS
        normalized.startsWith("CALL TO ACTION") || normalized.startsWith("CALL-TO-ACTION") ||
            normalized.startsWith("CTA") || normalized.startsWith("APPEL À L'ACTION") ->
            ScriptSectionKind.CALL_TO_ACTION
        else -> null
    }
}

internal fun parseScriptIntoSections(rawText: String): ParsedScript {
    val splitParts = rawText.split(Regex("""\n\s*—\s*\n"""), limit = 2)
    val mainText = splitParts.firstOrNull().orEmpty().trim()
    val footnote = splitParts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }

    val lines = mainText.lines()
    val sections = mutableListOf<ScriptSectionBlock>()
    var currentKind: ScriptSectionKind? = null
    var currentHeader = ""
    val bodyBuilder = StringBuilder()

    fun flushCurrent() {
        val body = bodyBuilder.toString().trim()
        if (currentKind != null && body.isNotEmpty()) {
            sections.add(ScriptSectionBlock(currentKind!!, currentHeader, body))
        }
        bodyBuilder.clear()
    }

    for (line in lines) {
        val detected = classifyHeader(line)
        if (detected != null) {
            flushCurrent()
            currentKind = detected
            currentHeader = line.trim()
                .replace("**", "")
                .replace(Regex("^#+\\s*"), "")
                .trim()
        } else if (currentKind != null) {
            if (bodyBuilder.isNotEmpty() || line.isNotBlank()) {
                bodyBuilder.appendLine(line)
            }
        } else if (line.isNotBlank()) {
            currentKind = ScriptSectionKind.OTHER
            currentHeader = ""
            bodyBuilder.appendLine(line)
        }
    }
    flushCurrent()

    return ParsedScript(sections = sections, footnote = footnote)
}

@Composable
internal fun ScriptLoadingCard(
    language: ContentLanguage,
    isDemoSample: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "script_loading_shimmer")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )

    val hookLabel = if (language == ContentLanguage.ENGLISH) "Opening Hook (0–3s)" else "Hook d'ouverture (0–3s)"
    val mainLabel = if (language == ContentLanguage.ENGLISH) "Main Content" else "Contenu principal"
    val ctaLabel = if (language == ContentLanguage.ENGLISH) "Call to Action" else "Call to Action"
    val loadingTitle = when {
        isDemoSample && language == ContentLanguage.ENGLISH -> "Preparing sample script…"
        isDemoSample -> "Préparation de l'exemple…"
        language == ContentLanguage.ENGLISH -> "Gemini AI is crafting your script…"
        else -> "Gemini IA rédige votre script…"
    }
    val loadingSubtitle = if (language == ContentLanguage.ENGLISH) {
        "Building an engaging hook, main beats, and call to action."
    } else {
        "Création du hook, du contenu principal et de l'appel à l'action."
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("script_loading_animation"),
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
                        text = loadingTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = loadingSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Animated shimmer placeholders mirroring Hook -> Main Content -> CTA
        SkeletonSectionBlock(label = hookLabel, accent = ElectricBlue, alpha = pulseAlpha, lines = 2)
        SkeletonSectionBlock(label = mainLabel, accent = NeonPurple, alpha = pulseAlpha * 0.92f, lines = 4)
        SkeletonSectionBlock(label = ctaLabel, accent = EmeraldSuccess, alpha = pulseAlpha * 0.85f, lines = 2)
    }
}

@Composable
private fun SkeletonSectionBlock(
    label: String,
    accent: Color,
    alpha: Float,
    lines: Int
) {
    Surface(
        color = MidnightDeep,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
            repeat(lines) { index ->
                val widthFraction = when {
                    index == lines - 1 && lines > 1 -> 0.62f
                    index % 2 == 1 -> 0.88f
                    else -> 0.96f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .height(11.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MidnightCardElevated.copy(alpha = alpha))
                )
            }
        }
    }
}

@Composable
internal fun FormattedScriptCard(
    rawText: String,
    isStreaming: Boolean = false,
    modifier: Modifier = Modifier
) {
    val parsed = remember(rawText) { parseScriptIntoSections(rawText) }
    val hasStructuredSections = parsed.sections.count { it.kind != ScriptSectionKind.OTHER } >= 2

    if (!hasStructuredSections) {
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
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite,
                modifier = Modifier.padding(16.dp)
            )
        }
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        parsed.sections.forEach { section ->
            val style = section.kind.visualStyle()
            Surface(
                color = MidnightDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, style.accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (section.header.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(style.container),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = style.icon,
                                    contentDescription = null,
                                    tint = style.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = section.header,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = style.accent
                            )
                        }
                    }
                    Text(
                        text = section.body,
                        style = if (section.kind == ScriptSectionKind.TITLE) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = PureWhite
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

private data class SectionStyle(
    val icon: ImageVector,
    val accent: Color,
    val container: Color
)

private fun ScriptSectionKind.visualStyle(): SectionStyle = when (this) {
    ScriptSectionKind.TITLE -> SectionStyle(Icons.Rounded.Title, ElectricBlue, ElectricBlueContainer)
    ScriptSectionKind.HOOK -> SectionStyle(Icons.Rounded.Bolt, ElectricBlue, ElectricBlueContainer)
    ScriptSectionKind.MAIN_CONTENT -> SectionStyle(Icons.Rounded.Description, NeonPurple, PurpleContainer)
    ScriptSectionKind.EDITING_TIPS -> SectionStyle(Icons.Rounded.Edit, AmberWarning, AmberContainer)
    ScriptSectionKind.CALL_TO_ACTION -> SectionStyle(Icons.Rounded.Campaign, EmeraldSuccess, EmeraldContainer)
    ScriptSectionKind.OTHER -> SectionStyle(Icons.Rounded.AutoAwesome, ElectricBlue, ElectricBlueContainer)
}
