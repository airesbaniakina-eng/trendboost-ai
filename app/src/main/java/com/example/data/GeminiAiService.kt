package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiAiService {

    private val systemPrompt = content {
        text(
            """
            You are TrendBoost AI, an expert short-form video strategist specializing in TikTok, YouTube Shorts, and Instagram Reels.
            Always respond strictly in the language requested in the user prompt (French or English).
            Write original, natural, modern, high-retention creator content that is effortless for beginners to film and understand.
            Structure your output cleanly using the exact short uppercase section headers requested, separated by blank lines.
            Never invent misleading statistics and never include technical code or meta commentary.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL throws HTTP 400)
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    suspend fun streamGeneration(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        language: ContentLanguage = ContentLanguage.FRENCH,
        excludeTitles: List<String> = emptyList(),
        onChunk: (String) -> Unit
    ): String {
        val prompt = buildPrompt(toolType, topic, platform, tone, durationLabel, language, excludeTitles)
        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateWeeklyPlannerStrategy(
        niche: String,
        weekStartIso: String,
        language: ContentLanguage = ContentLanguage.FRENCH,
        existingTitles: List<String> = emptyList()
    ): String {
        val prompt = buildWeeklyStrategyPrompt(niche, weekStartIso, language, existingTitles)
        return runWithFallback { model ->
            val response = model.generateContent(prompt)
            response.text.orEmpty()
        }
    }

    private fun buildWeeklyStrategyPrompt(
        niche: String,
        weekStartIso: String,
        language: ContentLanguage,
        existingTitles: List<String>
    ): String {
        val existingBlock = if (existingTitles.isNotEmpty()) {
            val header = if (language == ContentLanguage.ENGLISH) {
                "\nAvoid repeating these already scheduled titles:\n"
            } else {
                "\nÉvite de répéter ces titres déjà planifiés :\n"
            }
            header + existingTitles.take(12).joinToString("\n") { "- $it" } + "\n"
        } else ""

        return if (language == ContentLanguage.ENGLISH) {
            """
            Required response language: ENGLISH.
            Create a balanced 7-day weekly short-form content strategy starting on Monday $weekStartIso for a creator in this niche: $niche.
            Mix TikTok, YouTube Shorts, and Instagram Reels strategically across the week with realistic optimal posting times (HH:mm).
            $existingBlock
            Follow this EXACT format for every day from DAY 1 to DAY 7, separated by a blank line:

            DAY 1
            TITLE: (Catchy video title)
            PLATFORM: (TikTok, YouTube Shorts, or Instagram Reels)
            TIME: (HH:mm in 24-hour format, e.g. 18:30)
            DESCRIPTION: (1–2 clear sentences explaining the video angle and goal)
            HOOK: (Exact spoken opening line for the first 3 seconds)

            Continue identically up to DAY 7. No intro or outro text.
            """.trimIndent()
        } else {
            """
            Langue de réponse obligatoire : FRANÇAIS.
            Crée une stratégie éditoriale hebdomadaire équilibrée sur 7 jours (à partir du lundi $weekStartIso) pour un créateur dans cette niche : $niche.
            Alterne intelligemment entre TikTok, YouTube Shorts et Instagram Reels avec des horaires optimaux réalistes (HH:mm).
            $existingBlock
            Respecte EXACTEMENT ce format de JOUR 1 à JOUR 7, séparés par une ligne vide :

            JOUR 1
            TITRE : (Titre accrocheur et concis)
            PLATEFORME : (TikTok, YouTube Shorts ou Instagram Reels)
            HEURE : (HH:mm sur 24h, ex: 18:30)
            DESCRIPTION : (1 à 2 phrases claires sur l'angle de la vidéo et l'objectif)
            HOOK : (Phrase d'accroche exacte pour les 3 premières secondes)

            Continue exactement jusqu'à JOUR 7. Aucun texte d'introduction ni de conclusion.
            """.trimIndent()
        }
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun buildPrompt(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        language: ContentLanguage,
        excludeTitles: List<String> = emptyList()
    ): String = when (language) {
        ContentLanguage.ENGLISH -> buildEnglishPrompt(toolType, topic, platform, tone, durationLabel, excludeTitles)
        ContentLanguage.FRENCH -> buildFrenchPrompt(toolType, topic, platform, tone, durationLabel, excludeTitles)
    }

    private fun buildFrenchPrompt(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        excludeTitles: List<String> = emptyList()
    ): String = when (toolType) {
        AiToolType.SCRIPT -> """
            Langue de réponse obligatoire : FRANÇAIS.
            Écris un script vidéo original, captivant et prêt à tourner pour ${platform.displayName}.
            Sujet de la vidéo : $topic
            Ton éditorial : $tone
            Durée cible : $durationLabel

            Adapte le rythme, le style d'accroche et les codes visuels spécifiquement à ${platform.displayName}.
            Respecte exactement cette structure avec ces titres en majuscules :

            TITRE ACCROCHEUR
            (Une seule phrase courte et percutante)

            HOOK (0–3s)
            (Action visuelle + phrase choc mot pour mot qui stoppe le scroll)

            CONTENU PRINCIPAL
            (Découpé en scènes courtes avec timing approximatif et paroles exactes à dire face caméra)

            CONSEILS DE MONTAGE
            (3 astuces courtes de rythme, sous-titres ou cadrage)

            CALL TO ACTION
            (Une phrase finale naturelle et engageante incitant à commenter, enregistrer ou s'abonner)
            """.trimIndent()

        AiToolType.HASHTAGS -> """
            Langue de réponse obligatoire : FRANÇAIS.
            Génère EXACTEMENT 20 hashtags uniques, pertinents et prêts à publier pour ${platform.hashtagDisplayName}.
            Sujet de la vidéo : $topic
            Ton / Style : $tone

            Respecte EXACTEMENT cette structure avec ces titres en majuscules et le nombre exact de hashtags (7 + 7 + 6 = 20 hashtags au total, sans doublons, séparés par des espaces, chacun commençant par # sans espace ni ponctuation dans le tag) :

            HASHTAGS POPULAIRES (7 hashtags)
            (#tag1 #tag2 #tag3 #tag4 #tag5 #tag6 #tag7)

            HASHTAGS DE NICHE (7 hashtags)
            (#tag8 #tag9 #tag10 #tag11 #tag12 #tag13 #tag14)

            HASHTAGS DESCRIPTIFS (6 hashtags)
            (#tag15 #tag16 #tag17 #tag18 #tag19 #tag20)

            ASTUCE ALGORITHME
            (Une seule phrase claire et pratique pour optimiser la portée sur ${platform.hashtagDisplayName})
            """.trimIndent()

        AiToolType.IDEAS -> {
            val exclusionNote = if (excludeTitles.isNotEmpty()) {
                "\nPropose uniquement de NOUVELLES idées originales différentes de ces titres déjà proposés :\n" +
                    excludeTitles.take(20).joinToString("\n") { "- $it" } + "\n"
            } else ""
            """
            Langue de réponse obligatoire : FRANÇAIS.
            Propose EXACTEMENT 10 idées de vidéos originales et à fort potentiel viral pour ${platform.displayName}.
            Niche de contenu : $topic
            Ton souhaité : $tone
            $exclusionNote
            Respecte EXACTEMENT ce format pour chaque idée de 1 à 10, séparées par une ligne vide :

            IDÉE 1
            TITRE : (Un titre accrocheur et concis qui donne envie de cliquer)
            DESCRIPTION : (1 à 2 phrases claires expliquant l'angle et la valeur de la vidéo)
            HOOK : (La phrase d'ouverture exacte mot pour mot pour stopper le scroll en 3 secondes)
            FORMAT : (Format vidéo recommandé, durée idéale et style de tournage)

            Continue exactement de la même manière jusqu'à IDÉE 10. Aucun texte d'introduction ni de conclusion.
            """.trimIndent()
        }

        AiToolType.DESCRIPTION -> {
            val variationNote = if (excludeTitles.isNotEmpty()) {
                "\nPropose 5 NOUVELLES descriptions avec des angles et phrases d'accroche différents de :\n" +
                    excludeTitles.take(10).joinToString("\n") { "- $it" } + "\n"
            } else ""
            """
            Langue de réponse obligatoire : FRANÇAIS.
            Rédige EXACTEMENT 5 descriptions différentes, engageantes et prêtes à publier pour ${platform.descriptionDisplayName}.
            Description de la vidéo : $topic
            Ton souhaité : $tone
            Varie les styles (1 : Courte & punchy, 2 : Éducative & SEO, 3 : Storytelling, 4 : Question & curiosité, 5 : Directe & action).
            $variationNote
            Respecte EXACTEMENT ce format pour chaque description de 1 à 5, séparées par une ligne vide :

            DESCRIPTION 1
            STYLE : (Nom court du style)
            ACCROCHE : (Une phrase d'ouverture accrocheuse)
            CORPS : (2 à 3 phrases claires décrivant la valeur de la vidéo avec mots-clés naturels)
            CTA : (Un appel à l'action naturel incitant à commenter, enregistrer ou s'abonner)
            HASHTAGS : (5 à 7 hashtags pertinents séparés par des espaces)

            Continue exactement jusqu'à DESCRIPTION 5. Aucun texte d'introduction ni de conclusion.
            """.trimIndent()
        }
    }

    private fun buildEnglishPrompt(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        excludeTitles: List<String> = emptyList()
    ): String = when (toolType) {
        AiToolType.SCRIPT -> """
            Required response language: ENGLISH.
            Write an original, engaging, ready-to-film video script tailored for ${platform.displayName}.
            Video topic: $topic
            Tone: $tone
            Target duration: $durationLabel

            Match the pacing, hook energy, and visual style specific to ${platform.displayName}.
            Follow this exact structure using these uppercase section titles:

            CATCHY TITLE
            (One short, scroll-stopping title)

            OPENING HOOK (0–3s)
            (Visual cue + exact spoken hook line that stops viewers from scrolling)

            MAIN CONTENT
            (Broken into short timed beats with exact spoken lines ready to read aloud)

            EDITING TIPS
            (3 concise tips covering cuts, captions, or camera energy)

            CALL TO ACTION
            (One natural, high-converting closing line encouraging saves, comments, or follows)
            """.trimIndent()

        AiToolType.HASHTAGS -> """
            Required response language: ENGLISH.
            Generate EXACTLY 20 unique, relevant, ready-to-post hashtags tailored for ${platform.hashtagDisplayName}.
            Video topic: $topic
            Tone / Style: $tone

            Follow this EXACT structure using these uppercase headers and exact counts (7 + 7 + 6 = 20 total hashtags, zero duplicates, space-separated, each starting with # with no spaces or punctuation inside the tag):

            POPULAR HASHTAGS (7 hashtags)
            (#tag1 #tag2 #tag3 #tag4 #tag5 #tag6 #tag7)

            NICHE HASHTAGS (7 hashtags)
            (#tag8 #tag9 #tag10 #tag11 #tag12 #tag13 #tag14)

            DESCRIPTIVE HASHTAGS (6 hashtags)
            (#tag15 #tag16 #tag17 #tag18 #tag19 #tag20)

            ALGORITHM TIP
            (One clear, beginner-friendly sentence to boost reach on ${platform.hashtagDisplayName})
            """.trimIndent()

        AiToolType.IDEAS -> {
            val exclusionNote = if (excludeTitles.isNotEmpty()) {
                "\nGenerate ONLY fresh, original ideas different from these already-suggested titles:\n" +
                    excludeTitles.take(20).joinToString("\n") { "- $it" } + "\n"
            } else ""
            """
            Required response language: ENGLISH.
            Suggest EXACTLY 10 original, high-potential viral video ideas tailored for ${platform.displayName}.
            Content niche: $topic
            Desired tone: $tone
            $exclusionNote
            Follow this EXACT format for every idea from 1 to 10, separated by a blank line:

            IDEA 1
            TITLE: (Short, scroll-stopping video title)
            DESCRIPTION: (1–2 clear sentences explaining the angle and viewer takeaway)
            HOOK: (Exact spoken opening line to stop scrolling in the first 3 seconds)
            FORMAT: (Recommended video format, ideal length, and filming style)

            Continue identically up to IDEA 10. No intro or outro text.
            """.trimIndent()
        }

        AiToolType.DESCRIPTION -> {
            val variationNote = if (excludeTitles.isNotEmpty()) {
                "\nWrite 5 FRESH descriptions with different opening hooks and angles than:\n" +
                    excludeTitles.take(10).joinToString("\n") { "- $it" } + "\n"
            } else ""
            """
            Required response language: ENGLISH.
            Write EXACTLY 5 different, engaging, ready-to-post descriptions tailored for ${platform.descriptionDisplayName}.
            Video description: $topic
            Desired tone: $tone
            Vary the angles (1: Short & punchy, 2: Educational & SEO, 3: Storytelling, 4: Curiosity & question, 5: Bold & actionable).
            $variationNote
            Follow this EXACT format for every description from 1 to 5, separated by a blank line:

            DESCRIPTION 1
            STYLE: (Short angle name)
            OPENING: (One scroll-stopping opening sentence)
            BODY: (2–3 clear sentences describing the video with natural keywords)
            CTA: (One natural call to action encouraging comments, saves, or follows)
            HASHTAGS: (5–7 relevant space-separated hashtags)

            Continue identically up to DESCRIPTION 5. No intro or outro text.
            """.trimIndent()
        }
    }

    companion object {
        fun friendlyErrorMessage(
            error: Throwable,
            language: ContentLanguage = ContentLanguage.FRENCH,
            toolType: AiToolType = AiToolType.SCRIPT
        ): String {
            val chain = generateSequence(error) { it.cause }.toList()
            val raw = chain.joinToString(" | ") { it.message.orEmpty() }.lowercase()
            val isTimeout = chain.any { it is TimeoutCancellationException || it is RequestTimeoutException } ||
                "timeout" in raw || "deadline exceeded" in raw
            val isQuota = chain.any { it is QuotaExceededException } ||
                "quota" in raw || "429" in raw || "resource exhausted" in raw || "rate limit" in raw
            val isNetwork = "unable to resolve host" in raw || "network" in raw ||
                "connection" in raw || "offline" in raw || "no address" in raw || "socket" in raw
            val isProjectIamPermission = "serviceusage" in raw ||
                "caller does not have required permission" in raw
            val isAppCheck = !isProjectIamPermission &&
                ("app check" in raw || "403" in raw || "permission" in raw || "unauthenticated" in raw)
            val isOverloaded = "503" in raw || "504" in raw || "unavailable" in raw || "overloaded" in raw || "high demand" in raw
            val itemFr = when (toolType) {
                AiToolType.SCRIPT -> "votre script"
                AiToolType.HASHTAGS -> "vos hashtags"
                AiToolType.IDEAS -> "vos idées"
                AiToolType.DESCRIPTION -> "votre description"
            }
            val itemEn = when (toolType) {
                AiToolType.SCRIPT -> "your script"
                AiToolType.HASHTAGS -> "your hashtags"
                AiToolType.IDEAS -> "your video ideas"
                AiToolType.DESCRIPTION -> "your description"
            }

            return if (language == ContentLanguage.ENGLISH) {
                when {
                    isTimeout -> "Gemini took a little too long to respond. Please check your connection and try again."
                    isQuota -> "AI usage limit reached for now. Please wait a moment and try again."
                    isNetwork -> "No internet connection detected. Check your network and try again."
                    isProjectIamPermission -> "The Google Cloud project is missing the required AI permission (Service Usage Consumer). Please grant roles/serviceusage.serviceUsageConsumer or retry after setup finishes propagating."
                    isAppCheck -> "AI security verification failed (App Check). Please restart the app and try again."
                    isOverloaded -> "Gemini is busy right now. Please try again in a few seconds."
                    else -> "We couldn't generate $itemEn right now. Please try again in a moment."
                }
            } else {
                when {
                    isTimeout -> "La génération a pris un peu trop de temps. Vérifiez votre connexion et réessayez."
                    isQuota -> "La limite temporaire de l'IA est atteinte. Patientez quelques instants puis réessayez."
                    isNetwork -> "Connexion internet indisponible. Vérifiez votre réseau et réessayez."
                    isProjectIamPermission -> "Le projet Google Cloud ne dispose pas encore de l'autorisation IA requise (Service Usage Consumer). Accordez le rôle roles/serviceusage.serviceUsageConsumer puis réessayez."
                    isAppCheck -> "La vérification de sécurité IA (App Check) a échoué. Relancez l'application puis réessayez."
                    isOverloaded -> "Le service Gemini est très sollicité pour le moment. Réessayez dans quelques secondes."
                    else -> "Impossible de générer $itemFr pour le moment. Veuillez réessayer dans quelques instants."
                }
            }
        }
    }
}
