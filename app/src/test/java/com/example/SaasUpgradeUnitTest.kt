package com.example

import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.AppTab
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.UiState
import com.example.ui.TrendBoostViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SaasUpgradeUnitTest {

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
    fun dashboardBreakdownCounts_coverAllFourAiToolsAndFavorites() {
        val contents = DemoDataProvider.initialDemoContents()
        assertEquals(1, contents.count { it.toolType == AiToolType.SCRIPT.name })
        assertEquals(1, contents.count { it.toolType == AiToolType.HASHTAGS.name })
        assertEquals(1, contents.count { it.toolType == AiToolType.IDEAS.name })
        assertEquals(1, contents.count { it.toolType == AiToolType.DESCRIPTION.name })
        assertTrue(contents.any { it.favorite })
    }

    @Test
    fun viewModel_openFavoritesSetsFlagAndConsumesCleanly() {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )
        assertFalse(vm.historyFavoritesOnly.value)

        vm.openHistory(favoritesOnly = true)
        assertEquals(AppTab.HISTORY, vm.selectedTab.value)
        assertTrue(vm.historyFavoritesOnly.value)

        vm.consumeHistoryFavoritesRequest()
        assertFalse(vm.historyFavoritesOnly.value)
    }

    @Test
    fun viewModel_reuseContentLoadsExactToolAndOutputIntoStudio() {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )
        val contents = (vm.contentsState.value as UiState.Success).data
        val hashtagsItem = contents.first { it.toolType == AiToolType.HASHTAGS.name }

        vm.reuseContent(hashtagsItem)
        assertEquals(AppTab.TOOLS, vm.selectedTab.value)
        assertEquals(AiToolType.HASHTAGS, vm.activeTool.value)
        assertEquals(1, vm.reuseEventId.value)
        val loaded = vm.aiState.value as AiGenerationState.Success
        assertEquals(hashtagsItem.output, loaded.text)
        assertEquals(hashtagsItem.topic, loaded.topic)
        assertEquals(ContentPlatform.fromRaw(hashtagsItem.platform), loaded.platform)

        // English output language inference check
        val englishScript = hashtagsItem.copy(
            toolType = AiToolType.SCRIPT.name,
            output = "CATCHY TITLE\nGrow Faster\nBODY: Simple steps"
        )
        vm.reuseContent(englishScript)
        assertEquals(2, vm.reuseEventId.value)
        assertEquals(ContentLanguage.ENGLISH, (vm.aiState.value as AiGenerationState.Success).language)
    }
}
