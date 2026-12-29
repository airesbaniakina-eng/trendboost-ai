package com.example

import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.GeminiAiService
import com.example.ui.TrendBoostViewModel
import com.example.ui.screens.HashtagCategoryKind
import com.example.ui.screens.parseHashtagsIntoCategories
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HashtagGeneratorUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun hashtagPlatforms_displayTikTokYouTubeAndInstagram() {
        assertEquals(
            listOf("TikTok", "YouTube", "Instagram"),
            ContentPlatform.hashtagPlatforms.map { it.hashtagDisplayName }
        )
    }

    @Test
    fun frenchDemoHashtags_produceExactly20UniqueTagsInThreeCategories() {
        ContentPlatform.hashtagPlatforms.forEach { platform ->
            val output = DemoDataProvider.generateDemoOutput(
                toolType = AiToolType.HASHTAGS,
                topic = "Fitness maison débutant",
                platform = platform,
                tone = "Dynamique",
                durationLabel = "30 sec",
                language = ContentLanguage.FRENCH
            )
            val parsed = parseHashtagsIntoCategories(output)
            assertEquals("Expected 3 categories for $platform", 3, parsed.groups.size)
            assertEquals(
                listOf(
                    HashtagCategoryKind.POPULAR,
                    HashtagCategoryKind.NICHE,
                    HashtagCategoryKind.DESCRIPTIVE
                ),
                parsed.groups.map { it.kind }
            )
            assertEquals("Expected 20 unique hashtags for $platform", 20, parsed.allHashtags.size)
            assertEquals(20, parsed.allHashtags.map { it.lowercase() }.toSet().size)
            parsed.allHashtags.forEach { tag ->
                assertTrue("Expected tag to start with #: $tag", tag.startsWith("#"))
            }
            assertNotNull(parsed.tip)
            assertNotNull(parsed.footnote)
        }
    }

    @Test
    fun englishDemoHashtags_produceExactly20UniqueTagsEvenForReservedTopicWord() {
        val output = DemoDataProvider.generateDemoOutput(
            toolType = AiToolType.HASHTAGS,
            topic = "Viral",
            platform = ContentPlatform.YOUTUBE_SHORTS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        val parsed = parseHashtagsIntoCategories(output)
        assertEquals(3, parsed.groups.size)
        assertEquals(7, parsed.groups[0].hashtags.size)
        assertEquals(7, parsed.groups[1].hashtags.size)
        assertEquals(6, parsed.groups[2].hashtags.size)
        assertEquals(20, parsed.allHashtags.size)
        assertEquals(20, parsed.allHashtags.map { it.lowercase() }.toSet().size)
        assertNotNull(parsed.tip)
    }

    @Test
    fun parseHashtagsIntoCategories_handlesMarkdownDeduplicatesAndLegacyHeaders() {
        val messyGeminiOutput = """
            **🔥 HASHTAGS POPULAIRES (7 hashtags)**
            #PourToi #Fitness #Workout #Gym #Motivation #Viral #Fitness

            ## 🎯 HASHTAGS DE NICHE (7 hashtags)
            #SportMaison #CoachSportif #DebutantSport #Musculation #Cardio #Abdos #Sante

            **DESCRIPTIVE HASHTAGS (6)**
            #SeanceRapide #SansMateriel #RoutineMatin #ExercicesSimples #TutoSport #BienEtre

            💡 ASTUCE ALGORITHME
            Mélangez les 3 catégories pour mieux cibler votre audience.
        """.trimIndent()

        val parsed = parseHashtagsIntoCategories(messyGeminiOutput)
        assertEquals(3, parsed.groups.size)
        assertEquals(6, parsed.groups[0].hashtags.size) // duplicate #Fitness removed
        assertEquals(7, parsed.groups[1].hashtags.size)
        assertEquals(6, parsed.groups[2].hashtags.size)
        assertEquals(19, parsed.allHashtags.size)
        assertTrue(parsed.tip?.contains("Mélangez") == true)
    }

    @Test
    fun parseHashtagsIntoCategories_distributesUncategorizedHashtagsFallback() {
        val plainTags = (1..20).joinToString(" ") { "#Tag$it" }
        val parsed = parseHashtagsIntoCategories(plainTags)
        assertEquals(3, parsed.groups.size)
        assertEquals(7, parsed.groups[0].hashtags.size)
        assertEquals(7, parsed.groups[1].hashtags.size)
        assertEquals(6, parsed.groups[2].hashtags.size)
        assertEquals(20, parsed.allHashtags.size)
    }

    @Test
    fun initialDemoHashtagHistory_has20UniqueTagsInThreeCategories() {
        val hashtagSample = DemoDataProvider.initialDemoContents()
            .first { it.toolType == AiToolType.HASHTAGS.name }
        val parsed = parseHashtagsIntoCategories(hashtagSample.output)
        assertEquals(3, parsed.groups.size)
        assertEquals(20, parsed.allHashtags.size)
    }

    @Test
    fun friendlyErrorMessage_usesHashtagsLabelInFrenchAndEnglish() {
        val fr = GeminiAiService.friendlyErrorMessage(
            RuntimeException("unknown boom"),
            ContentLanguage.FRENCH,
            AiToolType.HASHTAGS
        )
        val en = GeminiAiService.friendlyErrorMessage(
            RuntimeException("unknown boom"),
            ContentLanguage.ENGLISH,
            AiToolType.HASHTAGS
        )
        assertTrue(fr.contains("hashtags"))
        assertTrue(en.contains("hashtags"))
    }

    @Test
    fun viewModel_hashtagValidationGenerationAndToolSwitchClearsStaleOutput() = runTest(testDispatcher) {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )

        // Switch to Hashtags tool
        vm.openTool(AiToolType.HASHTAGS)
        assertEquals(AiToolType.HASHTAGS, vm.activeTool.value)
        assertTrue(vm.aiState.value is AiGenerationState.Idle)

        // Too-short topic surfaces friendly localized error
        vm.generateWithGemini(
            toolType = AiToolType.HASHTAGS,
            topic = "ab",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        val error = vm.aiState.value as AiGenerationState.Error
        assertTrue(error.message.contains("20 relevant hashtags"))

        // Valid generation succeeds with 20 categorized demo hashtags
        vm.generateWithGemini(
            toolType = AiToolType.HASHTAGS,
            topic = "Budget travel Europe",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Inspiring",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        advanceUntilIdle()

        val success = vm.aiState.value as AiGenerationState.Success
        assertEquals(AiToolType.HASHTAGS, success.toolType)
        assertEquals(ContentPlatform.INSTAGRAM_REELS, success.platform)
        assertEquals(20, parseHashtagsIntoCategories(success.text).allHashtags.size)

        // Switching back to Script Generator resets stale hashtag output
        vm.openTool(AiToolType.SCRIPT)
        assertEquals(AiToolType.SCRIPT, vm.activeTool.value)
        assertTrue(vm.aiState.value is AiGenerationState.Idle)
    }
}
