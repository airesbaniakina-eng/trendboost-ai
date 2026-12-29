package com.example

import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.GeminiAiService
import com.example.ui.TrendBoostViewModel
import com.example.ui.screens.parseVideoDescriptions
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
class DescriptionGeneratorUnitTest {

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
    fun descriptionPlatforms_displayTikTokYouTubeShortsAndInstagram() {
        assertEquals(
            listOf("TikTok", "YouTube Shorts", "Instagram"),
            ContentPlatform.descriptionPlatforms.map { it.descriptionDisplayName }
        )
    }

    @Test
    fun frenchAndEnglishDemoDescriptions_produce5StructuredItemsWithAllFields() {
        listOf(ContentLanguage.FRENCH, ContentLanguage.ENGLISH).forEach { language ->
            ContentPlatform.descriptionPlatforms.forEach { platform ->
                val output = DemoDataProvider.generateDemoOutput(
                    toolType = AiToolType.DESCRIPTION,
                    topic = "Tutoriel éclairage smartphone",
                    platform = platform,
                    tone = "Éducatif",
                    durationLabel = "30 sec",
                    language = language,
                    batchNumber = 1
                )
                val parsed = parseVideoDescriptions(output)
                assertEquals("Expected 5 descriptions for $language / $platform", 5, parsed.descriptions.size)
                assertNotNull(parsed.footnote)
                parsed.descriptions.forEachIndexed { index, desc ->
                    assertEquals(index + 1, desc.number)
                    assertTrue("Missing opening sentence", desc.opening.isNotBlank())
                    assertTrue("Missing body", desc.body.isNotBlank())
                    assertTrue("Missing CTA", desc.cta.isNotBlank())
                    assertTrue("Missing hashtags", desc.hashtags.contains("#"))
                    val clipboard = desc.toClipboardText()
                    assertTrue(clipboard.contains(desc.opening))
                    assertTrue(clipboard.contains(desc.cta))
                    assertTrue(clipboard.contains(desc.hashtags))
                }
            }
        }
    }

    @Test
    fun regenerateDescriptionsBatchTwo_returnsDifferentOpenings() {
        val batch1 = parseVideoDescriptions(
            DemoDataProvider.generateDemoOutput(
                toolType = AiToolType.DESCRIPTION,
                topic = "Morning desk setup",
                platform = ContentPlatform.INSTAGRAM_REELS,
                tone = "Dynamic",
                durationLabel = "30 sec",
                language = ContentLanguage.ENGLISH,
                batchNumber = 1
            )
        )
        val batch2 = parseVideoDescriptions(
            DemoDataProvider.generateDemoOutput(
                toolType = AiToolType.DESCRIPTION,
                topic = "Morning desk setup",
                platform = ContentPlatform.INSTAGRAM_REELS,
                tone = "Dynamic",
                durationLabel = "30 sec",
                language = ContentLanguage.ENGLISH,
                batchNumber = 2
            )
        )
        assertEquals(5, batch1.descriptions.size)
        assertEquals(5, batch2.descriptions.size)
        assertNotEquals(batch1.descriptions.first().opening, batch2.descriptions.first().opening)
        val overlap = batch1.descriptions.map { it.opening }
            .intersect(batch2.descriptions.map { it.opening }.toSet())
        assertTrue("Expected distinct regenerated openings, got $overlap", overlap.isEmpty())
    }

    @Test
    fun parseVideoDescriptions_handlesMarkdownHeadersAndFields() {
        val raw = """
            **DESCRIPTION 1**
            **STYLE** : Courte & punchy
            **ACCROCHE** : Regarde cette astuce simple !
            **CORPS** : Améliore le son de tes vidéos en 10 secondes sans micro cher.
            **CTA** : Dis-moi ce que tu en penses en commentaire !
            **HASHTAGS** : #SonVideo #TikTokFrance #AstuceAudio

            ## DESCRIPTION 2
            STYLE: Educational
            OPENING: Clean audio changes everything.
            BODY: Move closer to the mic and turn off background fans before hitting record.
            CTA: Save this for your next shoot!
            HASHTAGS: #CreatorTips #CleanAudio #YouTubeShorts
        """.trimIndent()

        val parsed = parseVideoDescriptions(raw)
        assertEquals(2, parsed.descriptions.size)
        assertEquals("Courte & punchy", parsed.descriptions[0].style)
        assertEquals("Clean audio changes everything.", parsed.descriptions[1].opening)
        assertTrue(parsed.descriptions[1].hashtags.contains("#CleanAudio"))
    }

    @Test
    fun initialDemoDescriptionHistory_has5StructuredDescriptions() {
        val item = DemoDataProvider.initialDemoContents()
            .first { it.toolType == AiToolType.DESCRIPTION.name }
        val parsed = parseVideoDescriptions(item.output)
        assertEquals(5, parsed.descriptions.size)
    }

    @Test
    fun friendlyErrorMessage_usesDescriptionCopyInFrenchAndEnglish() {
        val fr = GeminiAiService.friendlyErrorMessage(
            RuntimeException("boom"),
            ContentLanguage.FRENCH,
            AiToolType.DESCRIPTION
        )
        val en = GeminiAiService.friendlyErrorMessage(
            RuntimeException("boom"),
            ContentLanguage.ENGLISH,
            AiToolType.DESCRIPTION
        )
        assertTrue(fr.contains("description"))
        assertTrue(en.contains("description"))
    }

    @Test
    fun viewModel_descriptionValidationGenerationAndRegenerateFlow() = runTest(testDispatcher) {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )

        vm.openTool(AiToolType.DESCRIPTION)
        assertEquals(AiToolType.DESCRIPTION, vm.activeTool.value)

        // Short input surfaces friendly localized error
        vm.generateWithGemini(
            toolType = AiToolType.DESCRIPTION,
            topic = "hi",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        val error = vm.aiState.value as AiGenerationState.Error
        assertTrue(error.message.contains("5 engaging descriptions"))

        // Batch 1 succeeds with 5 descriptions
        vm.generateWithGemini(
            toolType = AiToolType.DESCRIPTION,
            topic = "Quick pasta recipe",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH,
            batchNumber = 1
        )
        advanceUntilIdle()
        val firstBatch = vm.aiState.value as AiGenerationState.Success
        val firstOpenings = parseVideoDescriptions(firstBatch.text).descriptions.map { it.opening }
        assertEquals(5, firstOpenings.size)

        // Regenerate returns 5 fresh descriptions
        vm.generateWithGemini(
            toolType = AiToolType.DESCRIPTION,
            topic = "Quick pasta recipe",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH,
            batchNumber = firstBatch.batchNumber + 1,
            excludeTitles = firstOpenings
        )
        advanceUntilIdle()
        val secondBatch = vm.aiState.value as AiGenerationState.Success
        assertEquals(2, secondBatch.batchNumber)
        val secondOpenings = parseVideoDescriptions(secondBatch.text).descriptions.map { it.opening }
        assertEquals(5, secondOpenings.size)
        assertTrue(firstOpenings.intersect(secondOpenings.toSet()).isEmpty())
    }
}
