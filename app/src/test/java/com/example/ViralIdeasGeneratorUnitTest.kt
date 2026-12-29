package com.example

import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.GeminiAiService
import com.example.ui.TrendBoostViewModel
import com.example.ui.screens.parseViralIdeas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViralIdeasGeneratorUnitTest {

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
    fun ideasPlatforms_containsTikTokShortsAndReels() {
        assertEquals(
            listOf(
                ContentPlatform.TIKTOK,
                ContentPlatform.YOUTUBE_SHORTS,
                ContentPlatform.INSTAGRAM_REELS
            ),
            ContentPlatform.ideasPlatforms
        )
    }

    @Test
    fun frenchAndEnglishDemoIdeas_produce10StructuredIdeasWithAllRequiredFields() {
        listOf(ContentLanguage.FRENCH, ContentLanguage.ENGLISH).forEach { language ->
            ContentPlatform.ideasPlatforms.forEach { platform ->
                val output = DemoDataProvider.generateDemoOutput(
                    toolType = AiToolType.IDEAS,
                    topic = "Fitness maison",
                    platform = platform,
                    tone = "Dynamique",
                    durationLabel = "30 sec",
                    language = language,
                    batchNumber = 1
                )
                val parsed = parseViralIdeas(output)
                assertEquals("Expected 10 ideas for $language / $platform", 10, parsed.ideas.size)
                assertNotNull(parsed.footnote)
                parsed.ideas.forEachIndexed { idx, idea ->
                    assertEquals(idx + 1, idea.number)
                    assertTrue("Missing title", idea.title.isNotBlank())
                    assertTrue("Missing description", idea.description.isNotBlank())
                    assertTrue("Missing hook", idea.hook.isNotBlank())
                    assertTrue("Missing format", idea.format.isNotBlank())
                }
            }
        }
    }

    @Test
    fun generateMoreIdeasBatchTwo_returnsFreshDifferentTitles() {
        val batch1 = parseViralIdeas(
            DemoDataProvider.generateDemoOutput(
                toolType = AiToolType.IDEAS,
                topic = "Minimalist productivity",
                platform = ContentPlatform.YOUTUBE_SHORTS,
                tone = "Dynamic",
                durationLabel = "30 sec",
                language = ContentLanguage.ENGLISH,
                batchNumber = 1
            )
        )
        val batch2 = parseViralIdeas(
            DemoDataProvider.generateDemoOutput(
                toolType = AiToolType.IDEAS,
                topic = "Minimalist productivity",
                platform = ContentPlatform.YOUTUBE_SHORTS,
                tone = "Dynamic",
                durationLabel = "30 sec",
                language = ContentLanguage.ENGLISH,
                batchNumber = 2
            )
        )
        assertEquals(10, batch1.ideas.size)
        assertEquals(10, batch2.ideas.size)
        assertNotEquals(batch1.ideas.first().title, batch2.ideas.first().title)
        val overlap = batch1.ideas.map { it.title }.intersect(batch2.ideas.map { it.title }.toSet())
        assertTrue("Expected zero duplicate titles between batch 1 and 2, got $overlap", overlap.isEmpty())
    }

    @Test
    fun parseViralIdeas_handlesMarkdownHeadersAndCopyFormatting() {
        val geminiLikeOutput = """
            **IDÉE 1**
            **TITRE** : "3 astuces photo smartphone"
            **DESCRIPTION** : Des réglages gratuits pour transformer vos clichés en 2 minutes.
            **HOOK** : Arrête d'utiliser le flash avant de voir ça !
            **FORMAT** : Tutoriel face caméra (30s)

            ## IDEA 2
            TITLE: 5-minute morning reset
            DESCRIPTION: Simple steps to start the day focused without checking your phone.
            HOOK: This habit cut my screen time in half.
            FORMAT: Fast-paced POV montage (40s)
        """.trimIndent()

        val parsed = parseViralIdeas(geminiLikeOutput)
        assertEquals(2, parsed.ideas.size)
        assertEquals("3 astuces photo smartphone", parsed.ideas[0].title)
        assertTrue(parsed.ideas[0].toClipboardText(ContentLanguage.FRENCH).contains("Hook d'ouverture"))
        assertTrue(parsed.ideas[1].toClipboardText(ContentLanguage.ENGLISH).contains("Recommended Format"))
    }

    @Test
    fun initialDemoIdeasHistory_has10StructuredIdeas() {
        val ideasSample = DemoDataProvider.initialDemoContents()
            .first { it.toolType == AiToolType.IDEAS.name }
        val parsed = parseViralIdeas(ideasSample.output)
        assertEquals(10, parsed.ideas.size)
    }

    @Test
    fun friendlyErrorMessage_usesIdeasCopyInFrenchAndEnglish() {
        val fr = GeminiAiService.friendlyErrorMessage(
            RuntimeException("boom"),
            ContentLanguage.FRENCH,
            AiToolType.IDEAS
        )
        val en = GeminiAiService.friendlyErrorMessage(
            RuntimeException("boom"),
            ContentLanguage.ENGLISH,
            AiToolType.IDEAS
        )
        assertTrue(fr.contains("idées"))
        assertTrue(en.contains("ideas"))
    }

    @Test
    fun viewModel_ideasValidationGenerationAndGenerateMoreFlow() = runTest(testDispatcher) {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )

        vm.openTool(AiToolType.IDEAS)
        assertEquals(AiToolType.IDEAS, vm.activeTool.value)

        // Short niche surfaces friendly localized error
        vm.generateWithGemini(
            toolType = AiToolType.IDEAS,
            topic = "x",
            platform = ContentPlatform.TIKTOK,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        val error = vm.aiState.value as AiGenerationState.Error
        assertTrue(error.message.contains("content niche"))

        // Batch 1 succeeds with 10 ideas
        vm.generateWithGemini(
            toolType = AiToolType.IDEAS,
            topic = "Home cooking",
            platform = ContentPlatform.TIKTOK,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH,
            batchNumber = 1
        )
        advanceUntilIdle()
        val firstBatch = vm.aiState.value as AiGenerationState.Success
        assertEquals(1, firstBatch.batchNumber)
        val firstTitles = parseViralIdeas(firstBatch.text).ideas.map { it.title }
        assertEquals(10, firstTitles.size)

        // Batch 2 ("Generate More Ideas") succeeds with 10 fresh titles
        vm.generateWithGemini(
            toolType = AiToolType.IDEAS,
            topic = "Home cooking",
            platform = ContentPlatform.TIKTOK,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH,
            batchNumber = firstBatch.batchNumber + 1,
            excludeTitles = firstTitles
        )
        advanceUntilIdle()
        val secondBatch = vm.aiState.value as AiGenerationState.Success
        assertEquals(2, secondBatch.batchNumber)
        val secondTitles = parseViralIdeas(secondBatch.text).ideas.map { it.title }
        assertEquals(10, secondTitles.size)
        assertTrue(firstTitles.intersect(secondTitles.toSet()).isEmpty())
    }
}
