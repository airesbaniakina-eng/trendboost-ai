package com.example

import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.AppTab
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.PlannerPlatform
import com.example.data.PostStatus
import com.example.data.UiState
import com.example.ui.TrendBoostViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DemoModeUnitTest {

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
    fun demoContents_coverAllFourGeneratorToolsWithFrenchSamples() {
        val contents = DemoDataProvider.initialDemoContents()
        assertEquals(4, contents.size)
        val coveredTools = contents.map { AiToolType.fromRaw(it.toolType) }.toSet()
        assertEquals(AiToolType.entries.toSet(), coveredTools)
        contents.forEach { item ->
            assertTrue("Expected non-blank title", item.title.isNotBlank())
            assertTrue("Expected non-blank output", item.output.isNotBlank())
            assertEquals("demo_local_session", item.userId)
        }
    }

    @Test
    fun demoPlannedPosts_haveValidIsoDatesAndTimes() {
        val posts = DemoDataProvider.initialDemoPlannedPosts()
        assertEquals(6, posts.size)
        val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        val timeRegex = Regex("""^\d{2}:\d{2}$""")
        posts.forEach { post ->
            assertTrue("Invalid date: ${post.scheduledDate}", dateRegex.matches(post.scheduledDate))
            assertTrue("Invalid time: ${post.scheduledTime}", timeRegex.matches(post.scheduledTime))
            assertTrue(post.title.isNotBlank())
            assertEquals("demo_local_session", post.userId)
        }
    }

    @Test
    fun generateDemoOutput_includesTopicAndDemoLabelForEveryTool() {
        AiToolType.entries.forEach { tool ->
            val output = DemoDataProvider.generateDemoOutput(
                toolType = tool,
                topic = "Recette rapide étudiant",
                platform = ContentPlatform.TIKTOK,
                tone = "Dynamique",
                durationLabel = "30 sec"
            )
            assertTrue("Output for $tool should mention topic", output.contains("Recette rapide étudiant"))
            assertTrue("Output for $tool should clearly label Mode Démo", output.contains("Mode Démo"))
        }
    }

    @Test
    fun viewModelDemoMode_navigatesAcrossAllFiveToolsAndTabs() {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )
        assertTrue(vm.isDemoMode)
        assertEquals(AppTab.DASHBOARD, vm.selectedTab.value)

        AiToolType.entries.forEach { tool ->
            vm.openTool(tool)
            assertEquals(AppTab.TOOLS, vm.selectedTab.value)
            assertEquals(tool, vm.activeTool.value)
        }

        vm.selectTab(AppTab.PLANNER)
        assertEquals(AppTab.PLANNER, vm.selectedTab.value)

        vm.selectTab(AppTab.HISTORY)
        assertEquals(AppTab.HISTORY, vm.selectedTab.value)

        vm.selectTab(AppTab.PRICING)
        assertEquals(AppTab.PRICING, vm.selectedTab.value)

        vm.selectTab(AppTab.DASHBOARD)
        assertEquals(AppTab.DASHBOARD, vm.selectedTab.value)
    }

    @Test
    fun viewModelDemoMode_generatesSavesFavoritesAndDeletesContentInMemory() = runTest(testDispatcher) {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.contentsState.collect {}
        }

        // Short topic shows clear French error
        vm.generateWithGemini(AiToolType.SCRIPT, "ab", ContentPlatform.TIKTOK, "Dynamique", "30 sec")
        assertTrue(vm.aiState.value is AiGenerationState.Error)

        // Valid topic streams and finishes with Success containing Mode Démo label
        vm.generateWithGemini(
            toolType = AiToolType.SCRIPT,
            topic = "Montage rapide sur mobile",
            platform = ContentPlatform.YOUTUBE_SHORTS,
            tone = "Éducatif",
            durationLabel = "45 sec"
        )
        advanceUntilIdle()

        val result = vm.aiState.value
        assertTrue("Expected Success state but got $result", result is AiGenerationState.Success)
        val success = result as AiGenerationState.Success
        assertTrue(success.text.contains("Montage rapide sur mobile"))
        assertTrue(success.text.contains("Mode Démo"))

        // Save to history
        val initialCount = (vm.contentsState.value as UiState.Success).data.size
        vm.saveContentToHistory(success.toolType, success.platform, success.topic, success.text, success.tone)
        advanceUntilIdle()
        val afterSave = (vm.contentsState.value as UiState.Success).data
        assertEquals(initialCount + 1, afterSave.size)

        val savedItem = afterSave.first()
        assertFalse(savedItem.favorite)

        // Toggle favorite
        vm.toggleFavorite(savedItem)
        advanceUntilIdle()
        val afterFav = (vm.contentsState.value as UiState.Success).data.first { it.id == savedItem.id }
        assertTrue(afterFav.favorite)

        // Delete item
        vm.deleteContent(savedItem.id)
        advanceUntilIdle()
        val afterDelete = (vm.contentsState.value as UiState.Success).data
        assertEquals(initialCount, afterDelete.size)
    }

    @Test
    fun viewModelDemoMode_sendToPlannerAndPlannerCrudWorkInMemory() = runTest(testDispatcher) {
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.plannedPostsState.collect {}
        }

        vm.sendToPlanner("Script démo", ContentPlatform.YOUTUBE_SHORTS, "Notes de test")
        assertEquals(AppTab.PLANNER, vm.selectedTab.value)
        val prefill = vm.plannerPrefill.value
        assertNotNull(prefill)
        assertEquals(PlannerPlatform.YOUTUBE_SHORTS, prefill?.platform)

        vm.consumePlannerPrefill()
        assertNull(vm.plannerPrefill.value)

        val initialCount = (vm.plannedPostsState.value as UiState.Success).data.size
        vm.createPost(
            title = "Nouvelle vidéo démo",
            platform = PlannerPlatform.TIKTOK,
            scheduledDate = "2026-12-30",
            scheduledTime = "18:00",
            status = PostStatus.IDEA,
            notes = "Tester hook 3 secondes"
        )
        advanceUntilIdle()

        val afterCreate = (vm.plannedPostsState.value as UiState.Success).data
        assertEquals(initialCount + 1, afterCreate.size)
        val created = afterCreate.first { it.title == "Nouvelle vidéo démo" }

        vm.updatePostStatus(created, PostStatus.SCRIPTED)
        advanceUntilIdle()
        val afterStatus = (vm.plannedPostsState.value as UiState.Success).data.first { it.id == created.id }
        assertEquals(PostStatus.SCRIPTED.name, afterStatus.status)

        vm.updatePost(
            postId = created.id,
            title = "Vidéo démo modifiée",
            platform = PlannerPlatform.INSTAGRAM_REELS,
            scheduledDate = "2026-12-31",
            scheduledTime = "19:30",
            status = PostStatus.FILMING,
            notes = "Prêt à tourner"
        )
        advanceUntilIdle()
        val afterEdit = (vm.plannedPostsState.value as UiState.Success).data.first { it.id == created.id }
        assertEquals("Vidéo démo modifiée", afterEdit.title)
        assertEquals(PlannerPlatform.INSTAGRAM_REELS.name, afterEdit.platform)

        vm.deletePost(created.id)
        advanceUntilIdle()
        val afterDelete = (vm.plannedPostsState.value as UiState.Success).data
        assertEquals(initialCount, afterDelete.size)
    }
}
