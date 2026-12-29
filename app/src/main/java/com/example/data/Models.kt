package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppTab(val label: String) {
    DASHBOARD("Accueil"),
    TOOLS("Outils IA"),
    PLANNER("Planning"),
    HISTORY("Historique"),
    PRICING("Tarifs")
}

enum class AiToolType(
    val displayName: String,
    val shortName: String,
    val description: String,
    val placeholder: String,
    val beginnerTip: String
) {
    SCRIPT(
        displayName = "Script TikTok, Shorts & Reels",
        shortName = "Script",
        description = "Générez un script original avec hook percutant (0–3s), contenu principal et appel à l'action.",
        placeholder = "Ex : 3 erreurs que font tous les débutants en montage vidéo",
        beginnerTip = "Précisez votre sujet et votre public cible pour obtenir un hook irrésistible."
    ),
    HASHTAGS(
        displayName = "Générateur de Hashtags",
        shortName = "Hashtags",
        description = "Générez 20 hashtags pertinents classés en Populaires, De niche et Descriptifs.",
        placeholder = "Ex : Recette healthy rapide pour étudiants pressés",
        beginnerTip = "Touchez un hashtag pour le copier seul, ou utilisez « Copier tout » pour coller les 20 tags."
    ),
    IDEAS(
        displayName = "Idées de Vidéos Virales",
        shortName = "Idées",
        description = "Obtenez 10 idées originales avec titre, description, hook d'ouverture et format recommandé.",
        placeholder = "Ex : Finance personnelle pour jeunes actifs en France",
        beginnerTip = "Indiquez une niche précise pour des idées prêtes à filmer avec un fort potentiel de vues."
    ),
    DESCRIPTION(
        displayName = "Descriptions SEO & Légendes",
        shortName = "Description",
        description = "Générez 5 descriptions différentes avec accroche, corps du texte, call to action et hashtags.",
        placeholder = "Ex : Tutoriel rapide pour améliorer l'éclairage avec un smartphone",
        beginnerTip = "Décrivez ce qui se passe dans la vidéo et le bénéfice clé pour obtenir des légendes prêtes à publier."
    );

    companion object {
        fun fromRaw(raw: String): AiToolType =
            entries.firstOrNull { it.name == raw } ?: SCRIPT
    }
}

enum class ContentPlatform(val displayName: String) {
    TIKTOK("TikTok"),
    YOUTUBE_SHORTS("YouTube Shorts"),
    INSTAGRAM_REELS("Instagram Reels"),
    BOTH("Multi-plateformes");

    val hashtagDisplayName: String
        get() = when (this) {
            TIKTOK -> "TikTok"
            YOUTUBE_SHORTS -> "YouTube"
            INSTAGRAM_REELS -> "Instagram"
            BOTH -> "Multi-plateformes"
        }

    val descriptionDisplayName: String
        get() = when (this) {
            TIKTOK -> "TikTok"
            YOUTUBE_SHORTS -> "YouTube Shorts"
            INSTAGRAM_REELS -> "Instagram"
            BOTH -> "Multi-plateformes"
        }

    companion object {
        val scriptPlatforms: List<ContentPlatform> = listOf(TIKTOK, YOUTUBE_SHORTS, INSTAGRAM_REELS)
        val hashtagPlatforms: List<ContentPlatform> = listOf(TIKTOK, YOUTUBE_SHORTS, INSTAGRAM_REELS)
        val ideasPlatforms: List<ContentPlatform> = listOf(TIKTOK, YOUTUBE_SHORTS, INSTAGRAM_REELS)
        val descriptionPlatforms: List<ContentPlatform> = listOf(TIKTOK, YOUTUBE_SHORTS, INSTAGRAM_REELS)

        fun fromRaw(raw: String): ContentPlatform =
            entries.firstOrNull { it.name == raw } ?: TIKTOK
    }
}

enum class ContentLanguage(
    val displayName: String,
    val shortBadge: String,
    val code: String
) {
    FRENCH("Français", "FR", "fr"),
    ENGLISH("English", "EN", "en");

    companion object {
        fun fromRaw(raw: String): ContentLanguage =
            entries.firstOrNull { it.name == raw } ?: FRENCH
    }
}

enum class PlannerPlatform(val displayName: String) {
    TIKTOK("TikTok"),
    YOUTUBE_SHORTS("YouTube Shorts"),
    INSTAGRAM_REELS("Instagram Reels");

    companion object {
        fun fromRaw(raw: String): PlannerPlatform =
            entries.firstOrNull { it.name == raw } ?: TIKTOK
    }
}

enum class PostStatus(val displayName: String) {
    IDEA("Planifié"),
    SCRIPTED("Prêt"),
    FILMING("Prêt"), // Legacy Firestore compatibility alias mapped to Ready
    PUBLISHED("Publié");

    fun canonical(): PostStatus = if (this == FILMING) SCRIPTED else this

    fun nextStatus(): PostStatus = when (canonical()) {
        IDEA -> SCRIPTED
        SCRIPTED, FILMING -> PUBLISHED
        PUBLISHED -> IDEA
    }

    companion object {
        val plannerStatuses: List<PostStatus> = listOf(IDEA, SCRIPTED, PUBLISHED)

        fun fromRaw(raw: String): PostStatus = when (raw.trim().uppercase()) {
            "IDEA", "PLANNED", "PLANIFIE", "PLANIFIÉ" -> IDEA
            "SCRIPTED", "FILMING", "READY", "PRET", "PRÊT" -> SCRIPTED
            "PUBLISHED", "PUBLIE", "PUBLIÉ" -> PUBLISHED
            else -> entries.firstOrNull { it.name == raw }?.canonical() ?: IDEA
        }
    }
}

enum class CalendarViewMode(val displayName: String) {
    WEEK("Semaine"),
    MONTH("Mois")
}

data class WeeklyStrategySuggestion(
    val id: String,
    val dayIndex: Int,
    val dayLabel: String,
    val isoDate: String,
    val time: String,
    val platform: PlannerPlatform,
    val title: String,
    val description: String,
    val hook: String
)

sealed interface PlannerStrategyState {
    data object Idle : PlannerStrategyState
    data class Loading(val language: ContentLanguage = ContentLanguage.FRENCH) : PlannerStrategyState
    data class Success(
        val niche: String,
        val language: ContentLanguage,
        val weekStartIso: String,
        val suggestions: List<WeeklyStrategySuggestion>,
        val isDemoSample: Boolean
    ) : PlannerStrategyState
    data class Error(val message: String) : PlannerStrategyState
}

@Keep
@IgnoreExtraProperties
data class GeneratedContent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val toolType: String = AiToolType.SCRIPT.name,
    val platform: String = ContentPlatform.TIKTOK.name,
    val title: String = "",
    val topic: String = "",
    val output: String = "",
    val tone: String = "Dynamique",
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlannedPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val platform: String = PlannerPlatform.TIKTOK.name,
    val scheduledDate: String = "",
    val scheduledTime: String = "",
    val status: String = PostStatus.IDEA.name,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data class Loading(val language: ContentLanguage = ContentLanguage.FRENCH) : AiGenerationState
    data class Streaming(
        val text: String,
        val language: ContentLanguage = ContentLanguage.FRENCH,
        val platform: ContentPlatform = ContentPlatform.TIKTOK,
        val isDemoSample: Boolean = false
    ) : AiGenerationState
    data class Success(
        val text: String,
        val toolType: AiToolType,
        val topic: String,
        val platform: ContentPlatform,
        val tone: String,
        val language: ContentLanguage = ContentLanguage.FRENCH,
        val isDemoSample: Boolean = false,
        val batchNumber: Int = 1
    ) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}
