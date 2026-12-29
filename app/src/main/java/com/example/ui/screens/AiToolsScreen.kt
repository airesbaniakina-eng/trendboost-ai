package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColor
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.ElectricBluePrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleContainer
import kotlinx.coroutines.delay

private val TONE_OPTIONS_FR = listOf("Dynamique", "Éducatif", "Humoristique", "Inspirant", "Storytelling")
private val TONE_OPTIONS_EN = listOf("Dynamic", "Educational", "Funny", "Inspiring", "Storytelling")
private val DURATION_OPTIONS = listOf("15 sec", "30 sec", "45 sec", "60 sec")

private val EXAMPLE_PROMPTS_FR = mapOf(
    AiToolType.SCRIPT to listOf("Astuce productivité matin", "Recette 5 min étudiant", "Erreur montage débutant"),
    AiToolType.HASHTAGS to listOf("Fitness maison débutant", "Tech & outils IA", "Voyage petit budget"),
    AiToolType.IDEAS to listOf("Finance jeunes actifs", "Cuisine rapide française", "Décoration minimaliste"),
    AiToolType.DESCRIPTION to listOf("Tutoriel éclairage smartphone", "Routine sport 10 minutes", "Top 3 applis gratuites")
)

private val EXAMPLE_PROMPTS_EN = mapOf(
    AiToolType.SCRIPT to listOf("Morning productivity hack", "5-minute student meal", "Beginner editing mistakes"),
    AiToolType.HASHTAGS to listOf("Home workout beginner", "AI creator tools", "Budget solo travel"),
    AiToolType.IDEAS to listOf("Personal finance tips", "Quick healthy dinners", "Minimalist desk setup"),
    AiToolType.DESCRIPTION to listOf("Smartphone lighting tip", "10-minute core routine", "Top 3 free apps")
)

@Composable
fun AiToolsScreen(
    isWide: Boolean,
    activeTool: AiToolType,
    aiState: AiGenerationState,
    isSaving: Boolean,
    onSelectTool: (AiToolType) -> Unit,
    onGenerate: (AiToolType, String, ContentPlatform, String, String, ContentLanguage) -> Unit,
    onGenerateSample: (AiToolType, String, ContentPlatform, String, String, ContentLanguage) -> Unit,
    onSaveToHistory: (AiToolType, ContentPlatform, String, String, String) -> Unit,
    onSendToPlanner: (String, ContentPlatform, String) -> Unit,
    onShowToast: (String) -> Unit,
    onReset: () -> Unit,
    isDemoMode: Boolean = false,
    reuseEventId: Int = 0,
    onGenerateMoreIdeas: (AiGenerationState.Success, List<String>) -> Unit = { _, _ -> },
    onRegenerateDescriptions: (AiGenerationState.Success, List<String>) -> Unit = { _, _ -> }
) {
    val clipboardManager = LocalClipboardManager.current
    var topic by rememberSaveable(activeTool) { mutableStateOf("") }
    var selectedPlatform by rememberSaveable { mutableStateOf(ContentPlatform.TIKTOK) }
    var selectedLanguage by rememberSaveable { mutableStateOf(ContentLanguage.FRENCH) }
    var selectedTone by rememberSaveable { mutableStateOf(TONE_OPTIONS_FR.first()) }
    var selectedDuration by rememberSaveable { mutableStateOf(DURATION_OPTIONS[1]) }

    // Ensure all 4 generators highlight one of their 3 target platforms
    val availablePlatforms = when (activeTool) {
        AiToolType.SCRIPT -> ContentPlatform.scriptPlatforms
        AiToolType.HASHTAGS -> ContentPlatform.hashtagPlatforms
        AiToolType.IDEAS -> ContentPlatform.ideasPlatforms
        AiToolType.DESCRIPTION -> ContentPlatform.descriptionPlatforms
    }
    LaunchedEffect(activeTool) {
        if (selectedPlatform !in ContentPlatform.scriptPlatforms) {
            selectedPlatform = ContentPlatform.TIKTOK
        }
    }

    // Keep tone label aligned when user toggles French/English
    val toneOptions = if (selectedLanguage == ContentLanguage.ENGLISH) TONE_OPTIONS_EN else TONE_OPTIONS_FR
    LaunchedEffect(selectedLanguage) {
        val currentIndex = (TONE_OPTIONS_FR.indexOf(selectedTone).takeIf { it >= 0 }
            ?: TONE_OPTIONS_EN.indexOf(selectedTone).takeIf { it >= 0 }
            ?: 0)
        selectedTone = toneOptions[currentIndex]
    }

    // Sync input fields cleanly when user clicks "Réutiliser" in History
    LaunchedEffect(reuseEventId) {
        if (reuseEventId > 0 && aiState is AiGenerationState.Success) {
            topic = aiState.topic.take(300)
            selectedPlatform = if (aiState.platform in ContentPlatform.scriptPlatforms) {
                aiState.platform
            } else {
                ContentPlatform.TIKTOK
            }
            selectedLanguage = aiState.language
        }
    }

    val scrollState = rememberScrollState()
    val isGenerating = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming
    val isEnglish = selectedLanguage == ContentLanguage.ENGLISH

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isEnglish) "AI Studio" else "Outils IA",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Text(
                    text = when {
                        isDemoMode && isEnglish -> "Demo Mode • Local samples (live AI requires Firebase)"
                        isDemoMode -> "Mode Démo • Exemples locaux (IA en direct avec Firebase)"
                        isEnglish -> "Powered by Gemini AI • Ready-to-post content in English & French"
                        else -> "Propulsé par Gemini IA • Contenus en français et en anglais"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isDemoMode) {
                StatusPill(
                    text = "MODE DÉMO",
                    containerColor = AmberContainer,
                    contentColor = AmberWarning,
                    modifier = Modifier.testTag("tools_demo_badge")
                )
            }
        }

        // Tool Switcher Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AiToolType.entries.forEach { tool ->
                val isSelected = tool == activeTool
                val accent = tool.accentColor()
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tool_tab_${tool.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) tool.containerColor() else MidnightCard,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) accent else MidnightBorder
                    ),
                    onClick = { onSelectTool(tool) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = tool.icon(),
                            contentDescription = null,
                            tint = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tool.shortName,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        val triggerGenerate = {
            onGenerate(activeTool, topic, selectedPlatform, selectedTone, selectedDuration, selectedLanguage)
        }
        val triggerSample = {
            onGenerateSample(activeTool, topic, selectedPlatform, selectedTone, selectedDuration, selectedLanguage)
        }
        val copyFeedbackText = when {
            activeTool == AiToolType.HASHTAGS && isEnglish -> "All hashtags copied to clipboard!"
            activeTool == AiToolType.HASHTAGS -> "Tous les hashtags ont été copiés !"
            activeTool == AiToolType.IDEAS && isEnglish -> "All 10 video ideas copied!"
            activeTool == AiToolType.IDEAS -> "Les 10 idées ont été copiées !"
            activeTool == AiToolType.DESCRIPTION && isEnglish -> "All 5 descriptions copied!"
            activeTool == AiToolType.DESCRIPTION -> "Les 5 descriptions ont été copiées !"
            activeTool == AiToolType.SCRIPT && isEnglish -> "Script copied to clipboard!"
            activeTool == AiToolType.SCRIPT -> "Script copié dans le presse-papiers !"
            isEnglish -> "Copied to clipboard!"
            else -> "Copié dans le presse-papiers !"
        }

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Top
            ) {
                ToolInputCard(
                    activeTool = activeTool,
                    topic = topic,
                    onTopicChange = { topic = it.take(300) },
                    availablePlatforms = availablePlatforms,
                    selectedPlatform = selectedPlatform,
                    onPlatformChange = { selectedPlatform = it },
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = { selectedLanguage = it },
                    toneOptions = toneOptions,
                    selectedTone = selectedTone,
                    onToneChange = { selectedTone = it },
                    selectedDuration = selectedDuration,
                    onDurationChange = { selectedDuration = it },
                    isGenerating = isGenerating,
                    isDemoMode = isDemoMode,
                    onGenerate = triggerGenerate,
                    onGenerateSample = triggerSample,
                    modifier = Modifier.weight(1f)
                )
                AiOutputPanel(
                    activeTool = activeTool,
                    aiState = aiState,
                    selectedLanguage = selectedLanguage,
                    isSaving = isSaving,
                    isDemoMode = isDemoMode,
                    onCopy = { text ->
                        clipboardManager.setText(AnnotatedString(text))
                        onShowToast(copyFeedbackText)
                    },
                    onCopySingle = { tag ->
                        clipboardManager.setText(AnnotatedString(tag))
                        onShowToast(if (isEnglish) "$tag copied!" else "$tag copié !")
                    },
                    onCopyCategory = { categoryLabel, tags ->
                        clipboardManager.setText(AnnotatedString(tags.joinToString(" ")))
                        onShowToast(
                            if (isEnglish) {
                                "${tags.size} $categoryLabel hashtags copied!"
                            } else {
                                "${tags.size} hashtags $categoryLabel copiés !"
                            }
                        )
                    },
                    onCopyIdea = { idea ->
                        clipboardManager.setText(AnnotatedString(idea.toClipboardText(selectedLanguage)))
                        onShowToast(
                            if (isEnglish) {
                                "Idea #${idea.number} copied!"
                            } else {
                                "Idée n°${idea.number} copiée !"
                            }
                        )
                    },
                    onGenerateMoreIdeas = onGenerateMoreIdeas,
                    onCopyDescription = { item ->
                        clipboardManager.setText(AnnotatedString(item.toClipboardText()))
                        onShowToast(
                            if (isEnglish) {
                                "Description #${item.number} copied!"
                            } else {
                                "Description n°${item.number} copiée !"
                            }
                        )
                    },
                    onRegenerateDescriptions = onRegenerateDescriptions,
                    onSave = { success ->
                        onSaveToHistory(success.toolType, success.platform, success.topic, success.text, success.tone)
                    },
                    onPlan = { success ->
                        onSendToPlanner(
                            "${success.toolType.shortName} • ${success.topic.take(80)}",
                            success.platform,
                            success.text
                        )
                    },
                    onRetry = triggerGenerate,
                    onGenerateSample = triggerSample,
                    onReset = onReset,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            ToolInputCard(
                activeTool = activeTool,
                topic = topic,
                onTopicChange = { topic = it.take(300) },
                availablePlatforms = availablePlatforms,
                selectedPlatform = selectedPlatform,
                onPlatformChange = { selectedPlatform = it },
                selectedLanguage = selectedLanguage,
                onLanguageChange = { selectedLanguage = it },
                toneOptions = toneOptions,
                selectedTone = selectedTone,
                onToneChange = { selectedTone = it },
                selectedDuration = selectedDuration,
                onDurationChange = { selectedDuration = it },
                isGenerating = isGenerating,
                isDemoMode = isDemoMode,
                onGenerate = triggerGenerate,
                onGenerateSample = triggerSample
            )
            AiOutputPanel(
                activeTool = activeTool,
                aiState = aiState,
                selectedLanguage = selectedLanguage,
                isSaving = isSaving,
                isDemoMode = isDemoMode,
                onCopy = { text ->
                    clipboardManager.setText(AnnotatedString(text))
                    onShowToast(copyFeedbackText)
                },
                onCopySingle = { tag ->
                    clipboardManager.setText(AnnotatedString(tag))
                    onShowToast(if (isEnglish) "$tag copied!" else "$tag copié !")
                },
                onCopyCategory = { categoryLabel, tags ->
                    clipboardManager.setText(AnnotatedString(tags.joinToString(" ")))
                    onShowToast(
                        if (isEnglish) {
                            "${tags.size} $categoryLabel hashtags copied!"
                        } else {
                            "${tags.size} hashtags $categoryLabel copiés !"
                        }
                    )
                },
                onCopyIdea = { idea ->
                    clipboardManager.setText(AnnotatedString(idea.toClipboardText(selectedLanguage)))
                    onShowToast(
                        if (isEnglish) {
                            "Idea #${idea.number} copied!"
                        } else {
                            "Idée n°${idea.number} copiée !"
                        }
                    )
                },
                onGenerateMoreIdeas = onGenerateMoreIdeas,
                onCopyDescription = { item ->
                    clipboardManager.setText(AnnotatedString(item.toClipboardText()))
                    onShowToast(
                        if (isEnglish) {
                            "Description #${item.number} copied!"
                        } else {
                            "Description n°${item.number} copiée !"
                        }
                    )
                },
                onRegenerateDescriptions = onRegenerateDescriptions,
                onSave = { success ->
                    onSaveToHistory(success.toolType, success.platform, success.topic, success.text, success.tone)
                },
                onPlan = { success ->
                    onSendToPlanner(
                        "${success.toolType.shortName} • ${success.topic.take(80)}",
                        success.platform,
                        success.text
                    )
                },
                onRetry = triggerGenerate,
                onGenerateSample = triggerSample,
                onReset = onReset
            )
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun ToolInputCard(
    activeTool: AiToolType,
    topic: String,
    onTopicChange: (String) -> Unit,
    availablePlatforms: List<ContentPlatform>,
    selectedPlatform: ContentPlatform,
    onPlatformChange: (ContentPlatform) -> Unit,
    selectedLanguage: ContentLanguage,
    onLanguageChange: (ContentLanguage) -> Unit,
    toneOptions: List<String>,
    selectedTone: String,
    onToneChange: (String) -> Unit,
    selectedDuration: String,
    onDurationChange: (String) -> Unit,
    isGenerating: Boolean,
    isDemoMode: Boolean,
    onGenerate: () -> Unit,
    onGenerateSample: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEnglish = selectedLanguage == ContentLanguage.ENGLISH
    val isScriptTool = activeTool == AiToolType.SCRIPT
    val isHashtagTool = activeTool == AiToolType.HASHTAGS
    val isIdeasTool = activeTool == AiToolType.IDEAS
    val isDescriptionTool = activeTool == AiToolType.DESCRIPTION

    GlassCard(
        modifier = modifier,
        borderColor = activeTool.accentColor().copy(alpha = 0.4f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(activeTool.containerColor()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = activeTool.icon(),
                    contentDescription = null,
                    tint = activeTool.accentColor()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        isScriptTool && isEnglish -> "AI Video Script Generator"
                        isHashtagTool && isEnglish -> "AI Hashtag Generator"
                        isIdeasTool && isEnglish -> "Viral Video Ideas Generator"
                        isDescriptionTool && isEnglish -> "AI Description Generator"
                        else -> activeTool.displayName
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
                Text(
                    text = when {
                        isScriptTool && isEnglish -> "Generate an original script with a strong hook, main content, and call to action."
                        isHashtagTool && isEnglish -> "Generate 20 relevant hashtags organized into Popular, Niche, and Descriptive categories."
                        isIdeasTool && isEnglish -> "Generate 10 original video ideas with title, description, opening hook, and recommended format."
                        isDescriptionTool && isEnglish -> "Generate 5 engaging descriptions with opening line, body, call to action, and hashtags."
                        else -> activeTool.description
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Topic / Content Niche / Video Description Text Field
        Text(
            text = when {
                isDescriptionTool && isEnglish -> "Describe your video"
                isDescriptionTool -> "Décrivez votre vidéo"
                isIdeasTool && isEnglish -> "Content niche"
                isIdeasTool -> "Votre niche de contenu"
                (isScriptTool || isHashtagTool) && isEnglish -> "Video topic"
                isScriptTool || isHashtagTool -> "Sujet de votre vidéo"
                isEnglish -> "Topic or idea"
                else -> "Votre sujet ou idée"
            },
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = topic,
            onValueChange = onTopicChange,
            placeholder = {
                Text(
                    text = when {
                        isScriptTool && isEnglish -> "E.g. 3 editing mistakes every beginner makes"
                        isHashtagTool && isEnglish -> "E.g. Quick healthy recipes for busy students"
                        isIdeasTool && isEnglish -> "E.g. Personal finance tips for young professionals"
                        isDescriptionTool && isEnglish -> "E.g. Quick tutorial showing how to get cinematic lighting with a phone"
                        else -> activeTool.placeholder
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_topic_input"),
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MidnightBorder,
                focusedContainerColor = MidnightDeep,
                unfocusedContainerColor = MidnightDeep,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite
            ),
            supportingText = {
                Text(
                    text = if (isEnglish) "${topic.length}/300 characters" else "${topic.length}/300 caractères",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        )

        // Quick example chips for beginners
        val examples = (if (isEnglish) EXAMPLE_PROMPTS_EN[activeTool] else EXAMPLE_PROMPTS_FR[activeTool]).orEmpty()
        if (examples.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isEnglish) "Quick ideas:" else "Exemples rapides :",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                examples.forEach { sample ->
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MidnightBorder),
                        onClick = { onTopicChange(sample) }
                    ) {
                        Text(
                            text = sample,
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Platform Selector (TikTok, YouTube Shorts, Instagram Reels)
        Text(
            text = if (isEnglish) "Platform" else "Plateforme cible",
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availablePlatforms.forEach { platform ->
                FilterChip(
                    selected = selectedPlatform == platform,
                    onClick = { onPlatformChange(platform) },
                    label = {
                        Text(
                            when {
                                isHashtagTool -> platform.hashtagDisplayName
                                isDescriptionTool -> platform.descriptionDisplayName
                                else -> platform.displayName
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlueContainer,
                        selectedLabelColor = ElectricBlue,
                        containerColor = MidnightSurface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedPlatform == platform,
                        borderColor = MidnightBorder,
                        selectedBorderColor = ElectricBlue
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("platform_chip_${platform.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Language Selector (French / English)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = NeonPurple,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = when {
                    isDescriptionTool && isEnglish -> "Description language"
                    isDescriptionTool -> "Langue des descriptions"
                    isIdeasTool && isEnglish -> "Ideas language"
                    isIdeasTool -> "Langue des idées"
                    isHashtagTool && isEnglish -> "Hashtag language"
                    isHashtagTool -> "Langue des hashtags"
                    isScriptTool && isEnglish -> "Script language"
                    isScriptTool -> "Langue du script"
                    isEnglish -> "Language"
                    else -> "Langue"
                },
                style = MaterialTheme.typography.labelLarge,
                color = PureWhite
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ContentLanguage.entries.forEach { language ->
                val isSelected = selectedLanguage == language
                FilterChip(
                    selected = isSelected,
                    onClick = { onLanguageChange(language) },
                    label = { Text("${language.shortBadge} • ${language.displayName}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurpleContainer,
                        selectedLabelColor = NeonPurple,
                        containerColor = MidnightSurface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = MidnightBorder,
                        selectedBorderColor = NeonPurple
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("language_chip_${language.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Tone Selector
        Text(
            text = if (isEnglish) "Tone" else "Ton éditorial",
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            toneOptions.forEach { tone ->
                FilterChip(
                    selected = selectedTone == tone,
                    onClick = { onToneChange(tone) },
                    label = { Text(tone) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PurpleContainer,
                        selectedLabelColor = NeonPurple,
                        containerColor = MidnightSurface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTone == tone,
                        borderColor = MidnightBorder,
                        selectedBorderColor = NeonPurple
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        AnimatedVisibility(visible = isScriptTool) {
            Column {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (isEnglish) "Target duration" else "Durée cible",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DURATION_OPTIONS.forEach { duration ->
                        FilterChip(
                            selected = selectedDuration == duration,
                            onClick = { onDurationChange(duration) },
                            label = { Text(duration) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlueContainer,
                                selectedLabelColor = ElectricBlue,
                                containerColor = MidnightSurface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Beginner tip
        Surface(
            color = MidnightDeep,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MidnightBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when {
                        isScriptTool && isEnglish -> "Share your topic + target audience for a stronger opening hook."
                        isHashtagTool && isEnglish -> "Tap any hashtag chip to copy it alone, or use Copy All for all 20 tags."
                        isIdeasTool && isEnglish -> "Enter a specific niche to get 10 ready-to-film viral concepts."
                        isDescriptionTool && isEnglish -> "Briefly describe your video and main takeaway for ready-to-post captions."
                        else -> activeTool.beginnerTip
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        GradientPrimaryButton(
            text = when {
                isGenerating && isDescriptionTool && isEnglish -> "Generating 5 descriptions…"
                isGenerating && isDescriptionTool -> "Génération de 5 descriptions…"
                isGenerating && isHashtagTool && isEnglish -> "Generating 20 hashtags…"
                isGenerating && isHashtagTool -> "Génération de 20 hashtags…"
                isGenerating && isIdeasTool && isEnglish -> "Generating 10 ideas…"
                isGenerating && isIdeasTool -> "Génération de 10 idées…"
                isGenerating && isEnglish -> "Generating…"
                isGenerating -> "Génération en cours…"
                isDescriptionTool && isDemoMode && isEnglish -> "Generate 5 Descriptions (Demo)"
                isDescriptionTool && isDemoMode -> "Générer 5 descriptions (Démo)"
                isDescriptionTool && isEnglish -> "Generate 5 Descriptions"
                isDescriptionTool -> "Générer 5 descriptions"
                isIdeasTool && isDemoMode && isEnglish -> "Generate 10 Ideas (Demo)"
                isIdeasTool && isDemoMode -> "Générer 10 idées (Démo)"
                isIdeasTool && isEnglish -> "Generate 10 Ideas"
                isIdeasTool -> "Générer 10 idées"
                isHashtagTool && isDemoMode && isEnglish -> "Generate 20 Hashtags (Demo)"
                isHashtagTool && isDemoMode -> "Générer 20 hashtags (Démo)"
                isHashtagTool && isEnglish -> "Generate 20 Hashtags"
                isHashtagTool -> "Générer 20 hashtags"
                isScriptTool && isDemoMode && isEnglish -> "Generate Script (Demo)"
                isScriptTool && isDemoMode -> "Générer le script (Démo)"
                isScriptTool && isEnglish -> "Generate Script"
                isScriptTool -> "Générer le script"
                isDemoMode && isEnglish -> "Generate (Demo)"
                isDemoMode -> "Générer (Démo)"
                isEnglish -> "Generate with AI"
                else -> "Générer avec l'IA"
            },
            onClick = onGenerate,
            isLoading = isGenerating,
            enabled = !isGenerating,
            modifier = Modifier.fillMaxWidth(),
            testTag = "ai_generate_button"
        )
    }
}

@Composable
private fun AiOutputPanel(
    activeTool: AiToolType,
    aiState: AiGenerationState,
    selectedLanguage: ContentLanguage,
    isSaving: Boolean,
    isDemoMode: Boolean,
    onCopy: (String) -> Unit,
    onCopySingle: (String) -> Unit,
    onCopyCategory: (String, List<String>) -> Unit,
    onCopyIdea: (VideoIdea) -> Unit,
    onGenerateMoreIdeas: (AiGenerationState.Success, List<String>) -> Unit,
    onCopyDescription: (VideoDescription) -> Unit,
    onRegenerateDescriptions: (AiGenerationState.Success, List<String>) -> Unit,
    onSave: (AiGenerationState.Success) -> Unit,
    onPlan: (AiGenerationState.Success) -> Unit,
    onRetry: () -> Unit,
    onGenerateSample: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isScriptTool = activeTool == AiToolType.SCRIPT
    val isHashtagTool = activeTool == AiToolType.HASHTAGS
    val isIdeasTool = activeTool == AiToolType.IDEAS
    val isDescriptionTool = activeTool == AiToolType.DESCRIPTION
    val isEnglish = selectedLanguage == ContentLanguage.ENGLISH

    var copiedRecently by remember(aiState) { mutableStateOf(false) }
    LaunchedEffect(copiedRecently) {
        if (copiedRecently) {
            delay(2200L)
            copiedRecently = false
        }
    }

    GlassCard(
        modifier = modifier,
        borderColor = when (aiState) {
            is AiGenerationState.Success -> EmeraldSuccess.copy(alpha = 0.5f)
            is AiGenerationState.Streaming -> ElectricBlue.copy(alpha = 0.5f)
            is AiGenerationState.Loading -> ElectricBluePrimary.copy(alpha = 0.45f)
            else -> MidnightBorder
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = when {
                    isScriptTool && isEnglish -> "Generated Script"
                    isScriptTool -> "Votre script généré"
                    isHashtagTool && isEnglish -> "Generated Hashtags"
                    isHashtagTool -> "Vos 20 hashtags"
                    isIdeasTool && isEnglish -> "10 Viral Video Ideas"
                    isIdeasTool -> "Vos 10 idées virales"
                    isDescriptionTool && isEnglish -> "5 Engaging Descriptions"
                    isDescriptionTool -> "Vos 5 descriptions"
                    isEnglish -> "Gemini AI Result"
                    else -> "Résultat Gemini IA"
                },
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                modifier = Modifier.weight(1f)
            )
            when (aiState) {
                is AiGenerationState.Streaming -> StatusPill(
                    text = if (aiState.isDemoSample) "DÉMO" else if (isEnglish) "LIVE" else "EN DIRECT",
                    containerColor = if (aiState.isDemoSample) AmberContainer else ElectricBlueContainer,
                    contentColor = if (aiState.isDemoSample) AmberWarning else ElectricBlue
                )
                is AiGenerationState.Success -> StatusPill(
                    text = if (aiState.isDemoSample) "DÉMO" else "${aiState.language.shortBadge} • PRÊT",
                    containerColor = if (aiState.isDemoSample) AmberContainer else EmeraldContainer,
                    contentColor = if (aiState.isDemoSample) AmberWarning else EmeraldSuccess
                )
                is AiGenerationState.Loading -> StatusPill(
                    text = if (isEnglish) "WRITING…" else "RÉDACTION…",
                    containerColor = PurpleContainer,
                    contentColor = NeonPurple
                )
                else -> if (isDemoMode) {
                    StatusPill("DÉMO", AmberContainer, AmberWarning)
                }
            }
        }

        // Metadata pills when script is ready
        if (aiState is AiGenerationState.Success) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = when {
                        isHashtagTool -> aiState.platform.hashtagDisplayName
                        isDescriptionTool -> aiState.platform.descriptionDisplayName
                        else -> aiState.platform.displayName
                    },
                    containerColor = ElectricBlueContainer,
                    contentColor = ElectricBlue
                )
                StatusPill(
                    text = aiState.language.displayName,
                    containerColor = PurpleContainer,
                    contentColor = NeonPurple
                )
                StatusPill(
                    text = if (aiState.isDemoSample) "Exemple Démo" else "Gemini IA",
                    containerColor = if (aiState.isDemoSample) AmberContainer else EmeraldContainer,
                    contentColor = if (aiState.isDemoSample) AmberWarning else EmeraldSuccess
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        when (aiState) {
            is AiGenerationState.Idle -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ElectricBlueContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = when {
                            isDescriptionTool && isEnglish -> "Your 5 descriptions will appear here"
                            isDescriptionTool -> "Vos 5 descriptions apparaîtront ici"
                            isIdeasTool && isEnglish -> "Your 10 viral ideas will appear here"
                            isIdeasTool -> "Vos 10 idées virales apparaîtront ici"
                            isHashtagTool && isEnglish -> "Your 20 hashtags will appear here"
                            isHashtagTool -> "Vos 20 hashtags apparaîtront ici"
                            isScriptTool && isEnglish -> "Your script will appear here"
                            isScriptTool -> "Votre script apparaîtra ici"
                            isEnglish -> "Your result will appear here"
                            else -> "Votre contenu apparaîtra ici"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Text(
                        text = when {
                            isDescriptionTool && isEnglish -> "Describe your video, pick TikTok, YouTube Shorts or Instagram, choose a language, then tap Generate 5 Descriptions."
                            isDescriptionTool -> "Décrivez votre vidéo, choisissez TikTok, YouTube Shorts ou Instagram et la langue, puis appuyez sur « Générer 5 descriptions »."
                            isIdeasTool && isEnglish -> "Enter your content niche, pick TikTok, YouTube Shorts or Instagram Reels, choose a language, then tap Generate 10 Ideas."
                            isIdeasTool -> "Indiquez votre niche, choisissez TikTok, YouTube Shorts ou Instagram Reels et la langue, puis appuyez sur « Générer 10 idées »."
                            isHashtagTool && isEnglish -> "Enter your topic, pick TikTok, YouTube or Instagram, choose a language, then tap Generate 20 Hashtags."
                            isHashtagTool -> "Saisissez un sujet, choisissez TikTok, YouTube ou Instagram et la langue, puis appuyez sur « Générer 20 hashtags »."
                            isEnglish -> "Enter your topic, pick a platform & language, then tap Generate Script."
                            else -> "Saisissez un sujet, choisissez la plateforme et la langue, puis appuyez sur « Générer le script »."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is AiGenerationState.Loading -> {
                when {
                    isDescriptionTool -> DescriptionsLoadingCard(
                        language = aiState.language,
                        isDemoSample = isDemoMode
                    )
                    isIdeasTool -> IdeasLoadingCard(
                        language = aiState.language,
                        isDemoSample = isDemoMode
                    )
                    isHashtagTool -> HashtagLoadingCard(
                        language = aiState.language,
                        isDemoSample = isDemoMode
                    )
                    else -> ScriptLoadingCard(
                        language = aiState.language,
                        isDemoSample = isDemoMode
                    )
                }
            }

            is AiGenerationState.Streaming -> {
                when {
                    isDescriptionTool -> FormattedDescriptionsCard(
                        rawText = aiState.text,
                        language = aiState.language,
                        isStreaming = true,
                        onCopyDescription = onCopyDescription
                    )
                    isIdeasTool -> FormattedIdeasCard(
                        rawText = aiState.text,
                        language = aiState.language,
                        isStreaming = true,
                        onCopyIdea = onCopyIdea
                    )
                    isHashtagTool -> FormattedHashtagCard(
                        rawText = aiState.text,
                        language = aiState.language,
                        isStreaming = true,
                        onCopySingle = onCopySingle,
                        onCopyCategory = onCopyCategory
                    )
                    else -> FormattedScriptCard(
                        rawText = aiState.text,
                        isStreaming = true
                    )
                }
            }

            is AiGenerationState.Success -> {
                val parsedHashtags = remember(isHashtagTool, aiState.text) {
                    if (isHashtagTool) parseHashtagsIntoCategories(aiState.text) else null
                }
                val parsedIdeas = remember(isIdeasTool, aiState.text) {
                    if (isIdeasTool) parseViralIdeas(aiState.text) else null
                }
                val parsedDescriptions = remember(isDescriptionTool, aiState.text) {
                    if (isDescriptionTool) parseVideoDescriptions(aiState.text) else null
                }
                val copyAllPayload = when {
                    parsedHashtags != null && parsedHashtags.allHashtags.isNotEmpty() ->
                        parsedHashtags.allHashtags.joinToString(" ")
                    parsedIdeas != null && parsedIdeas.ideas.isNotEmpty() ->
                        parsedIdeas.ideas.joinToString("\n\n") { it.toClipboardText(aiState.language) }
                    parsedDescriptions != null && parsedDescriptions.descriptions.isNotEmpty() ->
                        parsedDescriptions.descriptions.joinToString("\n\n---\n\n") { it.toClipboardText() }
                    else -> aiState.text
                }
                val copyCountLabel = parsedHashtags?.allHashtags?.size?.takeIf { it > 0 }?.let { " ($it)" }.orEmpty()

                when {
                    isDescriptionTool -> FormattedDescriptionsCard(
                        rawText = aiState.text,
                        language = aiState.language,
                        isStreaming = false,
                        onCopyDescription = onCopyDescription
                    )
                    isIdeasTool -> FormattedIdeasCard(
                        rawText = aiState.text,
                        language = aiState.language,
                        isStreaming = false,
                        onCopyIdea = onCopyIdea
                    )
                    isHashtagTool -> FormattedHashtagCard(
                        rawText = aiState.text,
                        language = aiState.language,
                        isStreaming = false,
                        onCopySingle = onCopySingle,
                        onCopyCategory = onCopyCategory
                    )
                    else -> FormattedScriptCard(
                        rawText = aiState.text,
                        isStreaming = false,
                        modifier = Modifier.testTag("script_result_card")
                    )
                }

                Spacer(Modifier.height(14.dp))

                when {
                    isIdeasTool -> {
                        GradientPrimaryButton(
                            text = when {
                                isDemoMode && isEnglish -> "Generate 10 More Ideas (Demo)"
                                isDemoMode -> "Générer 10 autres idées (Démo)"
                                isEnglish -> "Generate 10 More Ideas"
                                else -> "Générer 10 autres idées"
                            },
                            onClick = {
                                val titles = parsedIdeas?.ideas?.map { it.title }.orEmpty()
                                onGenerateMoreIdeas(aiState, titles)
                            },
                            icon = Icons.Rounded.AutoAwesome,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ideas_generate_more_button"
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                onCopy(copyAllPayload)
                                copiedRecently = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ideas_copy_all_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (copiedRecently) EmeraldSuccess else ElectricBlue.copy(alpha = 0.6f)
                            )
                        ) {
                            Icon(
                                imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = if (copiedRecently) EmeraldSuccess else ElectricBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    copiedRecently && isEnglish -> "All Ideas Copied!"
                                    copiedRecently -> "Toutes les idées copiées !"
                                    isEnglish -> "Copy All Ideas"
                                    else -> "Copier toutes les idées"
                                },
                                color = if (copiedRecently) EmeraldSuccess else PureWhite
                            )
                        }
                    }

                    isDescriptionTool -> {
                        GradientPrimaryButton(
                            text = when {
                                isDemoMode && isEnglish -> "Regenerate 5 Descriptions (Demo)"
                                isDemoMode -> "Régénérer 5 descriptions (Démo)"
                                isEnglish -> "Regenerate 5 Descriptions"
                                else -> "Régénérer 5 descriptions"
                            },
                            onClick = {
                                val openings = parsedDescriptions?.descriptions?.map { it.opening }.orEmpty()
                                onRegenerateDescriptions(aiState, openings)
                            },
                            icon = Icons.Rounded.Refresh,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "descriptions_regenerate_button"
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                onCopy(copyAllPayload)
                                copiedRecently = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("descriptions_copy_all_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (copiedRecently) EmeraldSuccess else ElectricBlue.copy(alpha = 0.6f)
                            )
                        ) {
                            Icon(
                                imageVector = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = if (copiedRecently) EmeraldSuccess else ElectricBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    copiedRecently && isEnglish -> "All Descriptions Copied!"
                                    copiedRecently -> "Toutes les descriptions copiées !"
                                    isEnglish -> "Copy All Descriptions"
                                    else -> "Copier les 5 descriptions"
                                },
                                color = if (copiedRecently) EmeraldSuccess else PureWhite
                            )
                        }
                    }

                    else -> {
                        // Prominent Copy Button (Copy All for Hashtags / Copy Script for Script)
                        GradientPrimaryButton(
                            text = when {
                                copiedRecently && isHashtagTool && isEnglish -> "All Hashtags Copied!"
                                copiedRecently && isHashtagTool -> "Tous les hashtags copiés !"
                                copiedRecently && isEnglish -> "Script Copied!"
                                copiedRecently -> "Script copié !"
                                isHashtagTool && isEnglish -> "Copy All$copyCountLabel"
                                isHashtagTool -> "Copier tout$copyCountLabel"
                                isScriptTool && isEnglish -> "Copy Script"
                                isScriptTool -> "Copier le script"
                                isEnglish -> "Copy Text"
                                else -> "Copier"
                            },
                            onClick = {
                                onCopy(copyAllPayload)
                                copiedRecently = true
                            },
                            icon = if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = if (isHashtagTool) "hashtags_copy_all_button" else "ai_copy_button"
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSave(aiState) },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("ai_save_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = NeonPurple
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSaving) "…" else if (isEnglish) "Save" else "Sauver",
                            color = PureWhite
                        )
                    }
                    OutlinedButton(
                        onClick = { onPlan(aiState) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("ai_plan_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = ElectricBlue
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isEnglish) "Schedule" else "Planifier",
                            color = PureWhite
                        )
                    }
                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("ai_reset_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MidnightBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = if (isEnglish) "New" else "Nouveau",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is AiGenerationState.Error -> {
                ErrorBanner(message = aiState.message)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_retry_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricBlue)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ElectricBlue)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEnglish) "Try again" else "Réessayer", color = ElectricBlue)
                }
                if (isDemoMode) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onGenerateSample,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_error_demo_sample_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Rounded.Science, contentDescription = null, tint = AmberWarning)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isEnglish) "Preview offline sample" else "Voir un exemple Démo",
                            color = AmberWarning
                        )
                    }
                }
            }
        }
    }
}
