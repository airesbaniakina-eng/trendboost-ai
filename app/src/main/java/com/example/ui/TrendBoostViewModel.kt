package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.AppTab
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.GeminiAiService
import com.example.data.GeneratedContent
import com.example.data.PlannedPost
import com.example.data.PlannerCalendarUtils
import com.example.data.PlannerLocalStore
import com.example.data.PlannerPlatform
import com.example.data.PlannerStrategyState
import com.example.data.PostStatus
import com.example.data.TrendBoostRepository
import com.example.data.UiState
import com.example.data.WeeklyStrategySuggestion
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "TrendBoostVM"
private const val STOP_TIMEOUT_MS = 5000L

data class PlannerPrefill(
    val title: String,
    val platform: PlannerPlatform,
    val notes: String
)

class TrendBoostViewModel(
    private val repository: TrendBoostRepository?,
    private val aiService: GeminiAiService?,
    private val currentUserId: String,
    val isDemoMode: Boolean = false,
    private val localStore: PlannerLocalStore? = null
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _historyFavoritesOnly = MutableStateFlow(false)
    val historyFavoritesOnly: StateFlow<Boolean> = _historyFavoritesOnly.asStateFlow()

    private val _reuseEventId = MutableStateFlow(0)
    val reuseEventId: StateFlow<Int> = _reuseEventId.asStateFlow()

    private val _activeTool = MutableStateFlow(AiToolType.SCRIPT)
    val activeTool: StateFlow<AiToolType> = _activeTool.asStateFlow()

    private val _aiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val aiState: StateFlow<AiGenerationState> = _aiState.asStateFlow()

    private val _plannerStrategyState = MutableStateFlow<PlannerStrategyState>(PlannerStrategyState.Idle)
    val plannerStrategyState: StateFlow<PlannerStrategyState> = _plannerStrategyState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _plannerPrefill = MutableStateFlow<PlannerPrefill?>(null)
    val plannerPrefill: StateFlow<PlannerPrefill?> = _plannerPrefill.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var generationJob: Job? = null
    private var strategyJob: Job? = null
    private val seenIdeaTitles = linkedSetOf<String>()

    // In-memory state used when isDemoMode == true (zero Firestore calls)
    private val _demoContents = MutableStateFlow(
        if (isDemoMode) DemoDataProvider.initialDemoContents() else emptyList()
    )
    private val _demoPosts = MutableStateFlow(
        if (isDemoMode && localStore == null) DemoDataProvider.initialDemoPlannedPosts() else emptyList()
    )

    init {
        if (localStore != null && isDemoMode) {
            viewModelScope.launch {
                localStore.seedIfFirstTime(currentUserId, DemoDataProvider.initialDemoPlannedPosts())
            }
        }
    }

    val contentsState: StateFlow<UiState<List<GeneratedContent>>> =
        if (isDemoMode || repository == null) {
            _demoContents
                .map<List<GeneratedContent>, UiState<List<GeneratedContent>>> { UiState.Success(it) }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Success(_demoContents.value)
                )
        } else {
            repository.observeContents(currentUserId)
                .map<List<GeneratedContent>, UiState<List<GeneratedContent>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing contents", rootError)
                    emit(UiState.Error(rootError.localizedMessage ?: "Impossible de charger l'historique."))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Loading
                )
        }

    val plannedPostsState: StateFlow<UiState<List<PlannedPost>>> =
        if (isDemoMode || repository == null) {
            if (localStore != null) {
                localStore.observePosts(currentUserId)
                    .map<List<PlannedPost>, UiState<List<PlannedPost>>> { list ->
                        UiState.Success(
                            list.sortedWith(
                                compareBy<PlannedPost> { it.scheduledDate }.thenBy { it.scheduledTime }
                            )
                        )
                    }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Error observing local plannedPosts", error)
                        emit(UiState.Error(error.localizedMessage ?: "Impossible de charger le calendrier local."))
                    }
                    .stateIn(
                        scope = viewModelScope,
                        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                        initialValue = UiState.Loading
                    )
            } else {
                _demoPosts
                    .map<List<PlannedPost>, UiState<List<PlannedPost>>> { list ->
                        UiState.Success(
                            list.sortedWith(
                                compareBy<PlannedPost> { it.scheduledDate }.thenBy { it.scheduledTime }
                            )
                        )
                    }
                    .stateIn(
                        scope = viewModelScope,
                        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                        initialValue = UiState.Success(
                            _demoPosts.value.sortedWith(
                                compareBy<PlannedPost> { it.scheduledDate }.thenBy { it.scheduledTime }
                            )
                        )
                    )
            }
        } else {
            repository.observePlannedPosts(currentUserId)
                .map<List<PlannedPost>, UiState<List<PlannedPost>>> { posts ->
                    localStore?.replaceUserPosts(currentUserId, posts)
                    UiState.Success(
                        posts.sortedWith(
                            compareBy<PlannedPost> { it.scheduledDate }.thenBy { it.scheduledTime }
                        )
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing plannedPosts", rootError)
                    val cached = localStore?.getPostsOnce(currentUserId).orEmpty()
                    if (cached.isNotEmpty()) {
                        emit(
                            UiState.Success(
                                cached.sortedWith(
                                    compareBy<PlannedPost> { it.scheduledDate }.thenBy { it.scheduledTime }
                                )
                            )
                        )
                    } else {
                        emit(UiState.Error(rootError.localizedMessage ?: "Impossible de charger le planning."))
                    }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                    initialValue = UiState.Loading
                )
        }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openTool(tool: AiToolType) {
        if (_activeTool.value != tool) {
            generationJob?.cancel()
            generationJob = null
            seenIdeaTitles.clear()
            _aiState.value = AiGenerationState.Idle
        }
        _activeTool.value = tool
        _selectedTab.value = AppTab.TOOLS
    }

    fun openHistory(favoritesOnly: Boolean = false) {
        _historyFavoritesOnly.value = favoritesOnly
        _selectedTab.value = AppTab.HISTORY
    }

    fun consumeHistoryFavoritesRequest() {
        _historyFavoritesOnly.value = false
    }

    fun reuseContent(content: GeneratedContent) {
        generationJob?.cancel()
        generationJob = null
        seenIdeaTitles.clear()
        val tool = AiToolType.fromRaw(content.toolType)
        val platform = ContentPlatform.fromRaw(content.platform)
        val inferredLanguage = if (
            content.output.contains("OPENING HOOK", ignoreCase = true) ||
            content.output.contains("CATCHY TITLE", ignoreCase = true) ||
            content.output.contains("POPULAR HASHTAGS", ignoreCase = true) ||
            content.output.contains("NICHE HASHTAGS", ignoreCase = true) ||
            content.output.contains("DESCRIPTIVE HASHTAGS", ignoreCase = true) ||
            content.output.contains("IDEA 1", ignoreCase = true) ||
            content.output.contains("OPENING:", ignoreCase = true) ||
            content.output.contains("BODY:", ignoreCase = true)
        ) {
            ContentLanguage.ENGLISH
        } else {
            ContentLanguage.FRENCH
        }
        _activeTool.value = tool
        _aiState.value = AiGenerationState.Success(
            text = content.output,
            toolType = tool,
            topic = content.topic,
            platform = platform,
            tone = content.tone.ifBlank { "Dynamique" },
            language = inferredLanguage,
            isDemoSample = isDemoMode || content.id.startsWith("demo_"),
            batchNumber = 1
        )
        _reuseEventId.value += 1
        _selectedTab.value = AppTab.TOOLS
        _events.tryEmit("Contenu chargé dans ${tool.shortName} !")
    }

    fun resetAiState() {
        generationJob?.cancel()
        generationJob = null
        seenIdeaTitles.clear()
        _aiState.value = AiGenerationState.Idle
    }

    fun consumePlannerPrefill() {
        _plannerPrefill.value = null
    }

    fun sendToPlanner(title: String, contentPlatform: ContentPlatform, notes: String) {
        val plannerPlatform = when (contentPlatform) {
            ContentPlatform.TIKTOK -> PlannerPlatform.TIKTOK
            ContentPlatform.YOUTUBE_SHORTS -> PlannerPlatform.YOUTUBE_SHORTS
            ContentPlatform.INSTAGRAM_REELS -> PlannerPlatform.INSTAGRAM_REELS
            ContentPlatform.BOTH -> PlannerPlatform.TIKTOK
        }
        _plannerPrefill.value = PlannerPrefill(
            title = title.take(140),
            platform = plannerPlatform,
            notes = notes.take(4000)
        )
        _selectedTab.value = AppTab.PLANNER
    }

    fun generateWithGemini(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        language: ContentLanguage = ContentLanguage.FRENCH,
        batchNumber: Int = 1,
        excludeTitles: List<String> = emptyList()
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.length < 3) {
            val message = when (language) {
                ContentLanguage.ENGLISH -> when (toolType) {
                    AiToolType.HASHTAGS -> "Please enter your video topic (at least 3 characters) to generate 20 relevant hashtags."
                    AiToolType.IDEAS -> "Please enter your content niche (at least 3 characters) to generate 10 original video ideas."
                    AiToolType.DESCRIPTION -> "Please describe your video (at least 3 characters) to generate 5 engaging descriptions."
                    AiToolType.SCRIPT -> "Please describe your video topic in at least 3 characters so Gemini can craft a strong script."
                }
                ContentLanguage.FRENCH -> when (toolType) {
                    AiToolType.HASHTAGS -> "Indiquez votre sujet vidéo (au moins 3 caractères) pour générer 20 hashtags pertinents."
                    AiToolType.IDEAS -> "Indiquez votre niche de contenu (au moins 3 caractères) pour générer 10 idées originales."
                    AiToolType.DESCRIPTION -> "Décrivez votre vidéo (au moins 3 caractères) pour générer 5 descriptions engageantes."
                    AiToolType.SCRIPT -> "Décrivez votre sujet en au moins 3 caractères pour obtenir un meilleur résultat."
                }
            }
            _aiState.value = AiGenerationState.Error(message)
            return
        }

        val effectiveExclusions = if (toolType == AiToolType.IDEAS || toolType == AiToolType.DESCRIPTION) {
            if (batchNumber <= 1) {
                seenIdeaTitles.clear()
            } else {
                excludeTitles.forEach { if (it.isNotBlank()) seenIdeaTitles.add(it.trim()) }
            }
            seenIdeaTitles.toList().takeLast(20)
        } else {
            excludeTitles
        }

        generationJob?.cancel()

        // If no live AI service is injected (e.g., Demo Mode or local unit tests), generate a local sample cleanly.
        if (aiService == null) {
            runDemoSampleStream(toolType, cleanTopic, platform, tone, durationLabel, language, batchNumber)
            return
        }

        generationJob = viewModelScope.launch {
            _aiState.value = AiGenerationState.Loading(language = language)
            try {
                val resultText = aiService.streamGeneration(
                    toolType = toolType,
                    topic = cleanTopic,
                    platform = platform,
                    tone = tone,
                    durationLabel = durationLabel,
                    language = language,
                    excludeTitles = effectiveExclusions,
                    onChunk = { partialText ->
                        if (partialText.isNotBlank()) {
                            _aiState.value = AiGenerationState.Streaming(
                                text = partialText,
                                language = language,
                                platform = platform,
                                isDemoSample = false
                            )
                        }
                    }
                )
                if (resultText.isNotBlank()) {
                    _aiState.value = AiGenerationState.Success(
                        text = resultText,
                        toolType = toolType,
                        topic = cleanTopic,
                        platform = platform,
                        tone = tone,
                        language = language,
                        isDemoSample = false,
                        batchNumber = batchNumber
                    )
                } else {
                    _aiState.value = AiGenerationState.Error(
                        if (language == ContentLanguage.ENGLISH) {
                            "Gemini returned an empty response. Please try again."
                        } else {
                            "Le modèle IA n'a renvoyé aucun texte. Veuillez réessayer."
                        }
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiState.value = AiGenerationState.Error(
                    GeminiAiService.friendlyErrorMessage(e, language, toolType)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val rootCause = e.cause?.let { "${it::class.simpleName}: ${it.message}" } ?: "none"
                Log.e(TAG, "Gemini generation failed (cause=$rootCause)", e)
                _aiState.value = AiGenerationState.Error(
                    GeminiAiService.friendlyErrorMessage(e, language, toolType)
                )
            }
        }
    }

    fun generateDemoSample(
        toolType: AiToolType,
        topic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        language: ContentLanguage = ContentLanguage.FRENCH,
        batchNumber: Int = 1
    ) {
        val cleanTopic = topic.trim().ifBlank {
            if (language == ContentLanguage.ENGLISH) {
                "3 editing mistakes beginners make"
            } else {
                "3 erreurs de montage débutant"
            }
        }
        generationJob?.cancel()
        runDemoSampleStream(toolType, cleanTopic, platform, tone, durationLabel, language, batchNumber)
    }

    private fun runDemoSampleStream(
        toolType: AiToolType,
        cleanTopic: String,
        platform: ContentPlatform,
        tone: String,
        durationLabel: String,
        language: ContentLanguage,
        batchNumber: Int = 1
    ) {
        generationJob = viewModelScope.launch {
            _aiState.value = AiGenerationState.Loading(language = language)
            val fullText = DemoDataProvider.generateDemoOutput(
                toolType = toolType,
                topic = cleanTopic,
                platform = platform,
                tone = tone,
                durationLabel = durationLabel,
                language = language,
                batchNumber = batchNumber
            )
            val chunks = fullText.chunked(48)
            val builder = StringBuilder()
            for (chunk in chunks) {
                delay(30L)
                builder.append(chunk)
                _aiState.value = AiGenerationState.Streaming(
                    text = builder.toString(),
                    language = language,
                    platform = platform,
                    isDemoSample = true
                )
            }
            _aiState.value = AiGenerationState.Success(
                text = fullText,
                toolType = toolType,
                topic = cleanTopic,
                platform = platform,
                tone = tone,
                language = language,
                isDemoSample = true,
                batchNumber = batchNumber
            )
        }
    }

    fun saveContentToHistory(
        toolType: AiToolType,
        platform: ContentPlatform,
        topic: String,
        output: String,
        tone: String
    ) {
        if (_isSaving.value) return
        val title = "${toolType.shortName} • ${topic.trim().take(90)}"

        if (isDemoMode || repository == null) {
            val now = Timestamp.now()
            val item = GeneratedContent(
                id = "demo_${UUID.randomUUID()}",
                userId = currentUserId,
                toolType = toolType.name,
                platform = platform.name,
                title = title,
                topic = topic.trim(),
                output = output.trim(),
                tone = tone.trim(),
                favorite = false,
                createdAt = now,
                updatedAt = now
            )
            _demoContents.value = listOf(item) + _demoContents.value
            _events.tryEmit("Enregistré dans l'historique (Mode Démo).")
            return
        }

        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveGeneratedContent(
                userId = currentUserId,
                toolType = toolType,
                platform = platform,
                title = title,
                topic = topic,
                output = output,
                tone = tone
            )
            _isSaving.value = false
            result.onSuccess {
                _events.tryEmit("Enregistré dans votre historique !")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Impossible d'enregistrer ce contenu.")
            }
        }
    }

    fun toggleFavorite(content: GeneratedContent) {
        if (isDemoMode || repository == null) {
            _demoContents.value = _demoContents.value.map { item ->
                if (item.id == content.id) item.copy(favorite = !item.favorite) else item
            }
            return
        }

        viewModelScope.launch {
            val result = repository.toggleFavoriteContent(
                userId = currentUserId,
                contentId = content.id,
                newFavorite = !content.favorite
            )
            result.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Impossible de modifier les favoris.")
            }
        }
    }

    fun deleteContent(contentId: String) {
        if (isDemoMode || repository == null) {
            _demoContents.value = _demoContents.value.filterNot { it.id == contentId }
            _events.tryEmit("Contenu supprimé (Mode Démo).")
            return
        }

        viewModelScope.launch {
            val result = repository.deleteContent(currentUserId, contentId)
            result.onSuccess {
                _events.tryEmit("Contenu supprimé de l'historique.")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Impossible de supprimer ce contenu.")
            }
        }
    }

    fun clearPlannerStrategy() {
        strategyJob?.cancel()
        strategyJob = null
        _plannerStrategyState.value = PlannerStrategyState.Idle
    }

    fun generateWeeklyStrategy(
        niche: String,
        weekStartIso: String,
        language: ContentLanguage = ContentLanguage.FRENCH
    ) {
        val cleanNiche = niche.trim()
        if (cleanNiche.length < 3) {
            _plannerStrategyState.value = PlannerStrategyState.Error(
                if (language == ContentLanguage.ENGLISH) {
                    "Please enter your niche (at least 3 characters) to generate a weekly strategy."
                } else {
                    "Indiquez votre niche (au moins 3 caractères) pour générer une stratégie hebdomadaire."
                }
            )
            return
        }

        val normalizedWeekStart = PlannerCalendarUtils.startOfWeekIso(weekStartIso)
        val existingTitles = (plannedPostsState.value as? UiState.Success)
            ?.data.orEmpty().map { it.title }

        strategyJob?.cancel()
        strategyJob = viewModelScope.launch {
            _plannerStrategyState.value = PlannerStrategyState.Loading(language)
            if (aiService == null) {
                delay(450L)
                val demoText = DemoDataProvider.generateDemoWeeklyStrategy(
                    niche = cleanNiche,
                    weekStartIso = normalizedWeekStart,
                    language = language
                )
                val suggestions = PlannerCalendarUtils.parseWeeklyStrategy(
                    rawText = demoText,
                    weekStartIso = normalizedWeekStart,
                    language = language
                )
                _plannerStrategyState.value = PlannerStrategyState.Success(
                    niche = cleanNiche,
                    language = language,
                    weekStartIso = normalizedWeekStart,
                    suggestions = suggestions,
                    isDemoSample = true
                )
                return@launch
            }

            try {
                val raw = aiService.generateWeeklyPlannerStrategy(
                    niche = cleanNiche,
                    weekStartIso = normalizedWeekStart,
                    language = language,
                    existingTitles = existingTitles
                )
                val suggestions = PlannerCalendarUtils.parseWeeklyStrategy(
                    rawText = raw,
                    weekStartIso = normalizedWeekStart,
                    language = language
                )
                if (suggestions.isEmpty()) {
                    _plannerStrategyState.value = PlannerStrategyState.Error(
                        if (language == ContentLanguage.ENGLISH) {
                            "Gemini returned an unexpected format. Please try again."
                        } else {
                            "Le format retourné par l'IA n'a pas pu être lu. Veuillez réessayer."
                        }
                    )
                } else {
                    _plannerStrategyState.value = PlannerStrategyState.Success(
                        niche = cleanNiche,
                        language = language,
                        weekStartIso = normalizedWeekStart,
                        suggestions = suggestions,
                        isDemoSample = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Weekly strategy generation timed out", e)
                _plannerStrategyState.value = PlannerStrategyState.Error(
                    GeminiAiService.friendlyErrorMessage(e, language, AiToolType.IDEAS)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weekly strategy generation failed", e)
                _plannerStrategyState.value = PlannerStrategyState.Error(
                    GeminiAiService.friendlyErrorMessage(e, language, AiToolType.IDEAS)
                )
            }
        }
    }

    fun addStrategySuggestionToCalendar(suggestion: WeeklyStrategySuggestion) {
        createPost(
            title = suggestion.title,
            platform = suggestion.platform,
            scheduledDate = suggestion.isoDate,
            scheduledTime = suggestion.time,
            status = PostStatus.IDEA,
            notes = suggestion.description
        )
    }

    fun addAllStrategySuggestionsToCalendar(suggestions: List<WeeklyStrategySuggestion>) {
        if (suggestions.isEmpty()) return
        val now = Timestamp.now()
        if (isDemoMode || repository == null) {
            val newPosts = suggestions.map { s ->
                PlannedPost(
                    id = "post_${UUID.randomUUID()}",
                    userId = currentUserId,
                    title = s.title.trim().take(140),
                    platform = s.platform.name,
                    scheduledDate = s.isoDate.trim(),
                    scheduledTime = s.time.trim(),
                    status = PostStatus.IDEA.name,
                    notes = s.description.trim().take(4000),
                    createdAt = now,
                    updatedAt = now
                )
            }
            if (localStore != null) {
                viewModelScope.launch {
                    localStore.savePosts(newPosts)
                    _events.tryEmit("${newPosts.size} publications ajoutées et sauvegardées localement !")
                }
            } else {
                _demoPosts.value = _demoPosts.value + newPosts
                _events.tryEmit("${newPosts.size} publications ajoutées au calendrier !")
            }
            return
        }

        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            var addedCount = 0
            var failedCount = 0
            suggestions.forEach { s ->
                val result = repository.createPlannedPost(
                    userId = currentUserId,
                    title = s.title,
                    platform = s.platform,
                    scheduledDate = s.isoDate,
                    scheduledTime = s.time,
                    status = PostStatus.IDEA,
                    notes = s.description
                )
                result.onSuccess { id ->
                    addedCount++
                    localStore?.savePost(
                        PlannedPost(
                            id = id,
                            userId = currentUserId,
                            title = s.title.trim().take(140),
                            platform = s.platform.name,
                            scheduledDate = s.isoDate.trim(),
                            scheduledTime = s.time.trim(),
                            status = PostStatus.IDEA.name,
                            notes = s.description.trim().take(4000),
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                }.onFailure {
                    failedCount++
                }
            }
            _isSaving.value = false
            if (failedCount == 0) {
                _events.tryEmit("$addedCount publications ajoutées au calendrier !")
            } else {
                _events.tryEmit("$addedCount ajoutée(s), $failedCount échec(s).")
            }
        }
    }

    fun createPost(
        title: String,
        platform: PlannerPlatform,
        scheduledDate: String,
        scheduledTime: String,
        status: PostStatus,
        notes: String
    ) {
        val canonicalStatus = status.canonical()
        if (isDemoMode || repository == null) {
            val now = Timestamp.now()
            val newPost = PlannedPost(
                id = "demo_post_${UUID.randomUUID()}",
                userId = currentUserId,
                title = title.trim().take(140),
                platform = platform.name,
                scheduledDate = scheduledDate.trim(),
                scheduledTime = scheduledTime.trim(),
                status = canonicalStatus.name,
                notes = notes.trim().take(4000),
                createdAt = now,
                updatedAt = now
            )
            if (localStore != null) {
                viewModelScope.launch {
                    localStore.savePost(newPost)
                    _events.tryEmit("Publication sauvegardée localement !")
                }
            } else {
                _demoPosts.value = _demoPosts.value + newPost
                _events.tryEmit("Publication ajoutée au planning (Mode Démo) !")
            }
            return
        }

        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.createPlannedPost(
                userId = currentUserId,
                title = title,
                platform = platform,
                scheduledDate = scheduledDate,
                scheduledTime = scheduledTime,
                status = canonicalStatus,
                notes = notes
            )
            _isSaving.value = false
            result.onSuccess { newId ->
                val now = Timestamp.now()
                localStore?.savePost(
                    PlannedPost(
                        id = newId,
                        userId = currentUserId,
                        title = title.trim().take(140),
                        platform = platform.name,
                        scheduledDate = scheduledDate.trim(),
                        scheduledTime = scheduledTime.trim(),
                        status = canonicalStatus.name,
                        notes = notes.trim().take(4000),
                        createdAt = now,
                        updatedAt = now
                    )
                )
                _events.tryEmit("Publication ajoutée au planning !")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Erreur lors de l'ajout au planning.")
            }
        }
    }

    fun updatePostStatus(post: PlannedPost, newStatus: PostStatus) {
        val canonicalStatus = newStatus.canonical()
        if (isDemoMode || repository == null) {
            if (localStore != null) {
                viewModelScope.launch {
                    localStore.updateStatus(post.id, canonicalStatus, System.currentTimeMillis())
                }
            } else {
                _demoPosts.value = _demoPosts.value.map { existing ->
                    if (existing.id == post.id) {
                        existing.copy(status = canonicalStatus.name, updatedAt = Timestamp.now())
                    } else existing
                }
            }
            return
        }

        viewModelScope.launch {
            val result = repository.updatePlannedPostStatus(currentUserId, post.id, canonicalStatus)
            result.onSuccess {
                localStore?.updateStatus(post.id, canonicalStatus, System.currentTimeMillis())
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Impossible de mettre à jour le statut.")
            }
        }
    }

    fun updatePost(
        postId: String,
        title: String,
        platform: PlannerPlatform,
        scheduledDate: String,
        scheduledTime: String,
        status: PostStatus,
        notes: String
    ) {
        val canonicalStatus = status.canonical()
        if (isDemoMode || repository == null) {
            if (localStore != null) {
                viewModelScope.launch {
                    val existing = localStore.getPostsOnce(currentUserId).firstOrNull { it.id == postId }
                    val updated = (existing ?: PlannedPost(id = postId, userId = currentUserId, createdAt = Timestamp.now())).copy(
                        title = title.trim().take(140),
                        platform = platform.name,
                        scheduledDate = scheduledDate.trim(),
                        scheduledTime = scheduledTime.trim(),
                        status = canonicalStatus.name,
                        notes = notes.trim().take(4000),
                        updatedAt = Timestamp.now()
                    )
                    localStore.savePost(updated)
                    _events.tryEmit("Publication mise à jour localement.")
                }
            } else {
                _demoPosts.value = _demoPosts.value.map { existing ->
                    if (existing.id == postId) {
                        existing.copy(
                            title = title.trim().take(140),
                            platform = platform.name,
                            scheduledDate = scheduledDate.trim(),
                            scheduledTime = scheduledTime.trim(),
                            status = canonicalStatus.name,
                            notes = notes.trim().take(4000),
                            updatedAt = Timestamp.now()
                        )
                    } else existing
                }
                _events.tryEmit("Publication mise à jour (Mode Démo).")
            }
            return
        }

        if (_isSaving.value) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updatePlannedPost(
                userId = currentUserId,
                postId = postId,
                title = title,
                platform = platform,
                scheduledDate = scheduledDate,
                scheduledTime = scheduledTime,
                status = canonicalStatus,
                notes = notes
            )
            _isSaving.value = false
            result.onSuccess {
                val existing = localStore?.getPostsOnce(currentUserId)?.firstOrNull { it.id == postId }
                localStore?.savePost(
                    (existing ?: PlannedPost(id = postId, userId = currentUserId, createdAt = Timestamp.now())).copy(
                        title = title.trim().take(140),
                        platform = platform.name,
                        scheduledDate = scheduledDate.trim(),
                        scheduledTime = scheduledTime.trim(),
                        status = canonicalStatus.name,
                        notes = notes.trim().take(4000),
                        updatedAt = Timestamp.now()
                    )
                )
                _events.tryEmit("Publication mise à jour.")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Impossible de modifier la publication.")
            }
        }
    }

    fun deletePost(postId: String) {
        if (isDemoMode || repository == null) {
            if (localStore != null) {
                viewModelScope.launch {
                    localStore.deletePost(postId)
                    _events.tryEmit("Publication supprimée.")
                }
            } else {
                _demoPosts.value = _demoPosts.value.filterNot { it.id == postId }
                _events.tryEmit("Publication supprimée (Mode Démo).")
            }
            return
        }

        viewModelScope.launch {
            val result = repository.deletePlannedPost(currentUserId, postId)
            result.onSuccess {
                localStore?.deletePost(postId)
                _events.tryEmit("Publication supprimée du planning.")
            }.onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "Impossible de supprimer la publication.")
            }
        }
    }
}
