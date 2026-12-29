package com.example

import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.AppTab
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.GeminiAiService
import com.example.data.PlannerPlatform
import com.example.ui.TrendBoostViewModel
import com.example.ui.screens.ScriptSectionKind
import com.example.ui.screens.parseScriptIntoSections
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
class ScriptGeneratorUnitTest {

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
    fun scriptPlatforms_containsTikTokShortsAndReels() {
        assertEquals(
            listOf(
                ContentPlatform.TIKTOK,
                ContentPlatform.YOUTUBE_SHORTS,
                ContentPlatform.INSTAGRAM_REELS
            ),
            ContentPlatform.scriptPlatforms
        )
    }

    @Test
    fun englishDemoScript_includesHookMainContentCallToActionAndPlatform() {
        val output = DemoDataProvider.generateDemoOutput(
            toolType = AiToolType.SCRIPT,
            topic = "Morning productivity routine",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        assertTrue(output.contains("OPENING HOOK"))
        assertTrue(output.contains("MAIN CONTENT"))
        assertTrue(output.contains("CALL TO ACTION"))
        assertTrue(output.contains("Instagram Reels"))
        assertTrue(output.contains("Morning productivity routine"))

        val parsed = parseScriptIntoSections(output)
        val kinds = parsed.sections.map { it.kind }.toSet()
        assertTrue(ScriptSectionKind.TITLE in kinds)
        assertTrue(ScriptSectionKind.HOOK in kinds)
        assertTrue(ScriptSectionKind.MAIN_CONTENT in kinds)
        assertTrue(ScriptSectionKind.CALL_TO_ACTION in kinds)
        assertNotNull(parsed.footnote)
    }

    @Test
    fun frenchDemoScript_parsesAllStructuredSectionsCleanly() {
        val output = DemoDataProvider.generateDemoOutput(
            toolType = AiToolType.SCRIPT,
            topic = "Recette express 5 minutes",
            platform = ContentPlatform.TIKTOK,
            tone = "Dynamique",
            durationLabel = "30 sec",
            language = ContentLanguage.FRENCH
        )
        val parsed = parseScriptIntoSections(output)
        val kinds = parsed.sections.map { it.kind }.toSet()
        assertTrue(ScriptSectionKind.TITLE in kinds)
        assertTrue(ScriptSectionKind.HOOK in kinds)
        assertTrue(ScriptSectionKind.MAIN_CONTENT in kinds)
        assertTrue(ScriptSectionKind.EDITING_TIPS in kinds)
        assertTrue(ScriptSectionKind.CALL_TO_ACTION in kinds)
        assertNotNull(parsed.footnote)
    }

    @Test
    fun parseScriptIntoSections_handlesMarkdownHeadersAndEmojis() {
        val geminiLikeOutput = """
            **🎬 TITRE ACCROCHEUR**
            3 astuces pour mieux filmer

            ## ⚡ HOOK (0–3s)
            Arrête de filmer en contre-plongée !

            **CONTENU PRINCIPAL**
            03–15s : Place la caméra à hauteur des yeux.

            **CALL TO ACTION**
            Abonne-toi pour plus de conseils !
        """.trimIndent()

        val parsed = parseScriptIntoSections(geminiLikeOutput)
        val kinds = parsed.sections.map { it.kind }
        assertEquals(
            listOf(
                ScriptSectionKind.TITLE,
                ScriptSectionKind.HOOK,
                ScriptSectionKind.MAIN_CONTENT,
                ScriptSectionKind.CALL_TO_ACTION
            ),
            kinds
        )
    }

    @Test
    fun friendlyErrorMessage_returnsClearLocalizedMessages() {
        val frTimeout = GeminiAiService.friendlyErrorMessage(RuntimeException("deadline exceeded"), ContentLanguage.FRENCH)
        val enTimeout = GeminiAiService.friendlyErrorMessage(RuntimeException("timeout"), ContentLanguage.ENGLISH)
        val frQuota = GeminiAiService.friendlyErrorMessage(RuntimeException("429 quota exceeded"), ContentLanguage.FRENCH)
        val enNetwork = GeminiAiService.friendlyErrorMessage(RuntimeException("Unable to resolve host"), ContentLanguage.ENGLISH)
        val frAppCheck = GeminiAiService.friendlyErrorMessage(RuntimeException("403 App Check token invalid"), ContentLanguage.FRENCH)
        val frIam = GeminiAiService.friendlyErrorMessage(
            RuntimeException("Caller does not have required permission to use project 996189079329. roles/serviceusage.serviceUsageConsumer"),
            ContentLanguage.FRENCH
        )
        val enIam = GeminiAiService.friendlyErrorMessage(
            RuntimeException("Caller does not have required permission to use project 996189079329. serviceusage.services.use"),
            ContentLanguage.ENGLISH
        )

        assertTrue(frTimeout.contains("temps"))
        assertTrue(enTimeout.contains("too long"))
        assertTrue(frQuota.contains("limite"))
        assertTrue(enNetwork.contains("internet"))
        assertTrue(frAppCheck.contains("App Check"))
        assertTrue(frIam.contains("serviceUsageConsumer"))
        assertTrue(!frIam.contains("App Check"))
        assertTrue(enIam.contains("serviceUsageConsumer"))
        assertTrue(!enIam.contains("App Check"))
    }

    @Test
    fun viewModel_mapsInstagramReelsToPlannerAndValidatesShortEnglishTopic() = runTest(testDispatcher) {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )

        // Short English topic produces friendly English error
        vm.generateWithGemini(
            toolType = AiToolType.SCRIPT,
            topic = "hi",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Dynamic",
            durationLabel = "30 sec",
            language = ContentLanguage.ENGLISH
        )
        val error = vm.aiState.value
        assertTrue(error is AiGenerationState.Error)
        assertTrue((error as AiGenerationState.Error).message.contains("at least 3 characters"))

        // Demo sample runs with Reels + English
        vm.generateDemoSample(
            toolType = AiToolType.SCRIPT,
            topic = "Desk setup upgrade",
            platform = ContentPlatform.INSTAGRAM_REELS,
            tone = "Inspiring",
            durationLabel = "45 sec",
            language = ContentLanguage.ENGLISH
        )
        advanceUntilIdle()

        val success = vm.aiState.value as AiGenerationState.Success
        assertEquals(ContentPlatform.INSTAGRAM_REELS, success.platform)
        assertEquals(ContentLanguage.ENGLISH, success.language)
        assertTrue(success.isDemoSample)

        // Send to planner preserves Instagram Reels
        vm.sendToPlanner("Script • Desk setup upgrade", success.platform, success.text)
        assertEquals(AppTab.PLANNER, vm.selectedTab.value)
        assertEquals(PlannerPlatform.INSTAGRAM_REELS, vm.plannerPrefill.value?.platform)
    }
}
