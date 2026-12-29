package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiGenerationState
import com.example.data.AiToolType
import com.example.data.ContentLanguage
import com.example.data.ContentPlatform
import com.example.data.DemoDataProvider
import com.example.data.GeneratedContent
import com.example.data.PlannedPost
import com.example.data.PlannedPostEntity
import com.example.data.PlannerLocalDatabase
import com.example.data.PlannerPlatform
import com.example.data.PostStatus
import com.example.data.UiState
import com.example.ui.screens.AiToolsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.theme.TrendBoostTheme
import com.google.firebase.Timestamp
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QaAuditRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun roomDatabase_crudAndClearingScheduledTimeWorkReliably() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, PlannerLocalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.plannedPostDao()
            val now = System.currentTimeMillis()
            val post = PlannedPost(
                id = "qa_post_1",
                userId = "demo_local_session",
                title = "QA TikTok test",
                platform = PlannerPlatform.TIKTOK.name,
                scheduledDate = "2026-12-30",
                scheduledTime = "18:30",
                status = PostStatus.IDEA.name,
                notes = "Hook test",
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
            dao.upsert(PlannedPostEntity.fromDomain(post))
            val saved = dao.getPostsByUserOnce("demo_local_session")
            assertEquals(1, saved.size)
            assertEquals("18:30", saved.first().scheduledTime)

            dao.updateStatus("qa_post_1", PostStatus.SCRIPTED.name, now + 1000)
            assertEquals(PostStatus.SCRIPTED.name, dao.getPostsByUserOnce("demo_local_session").first().status)

            // Clear time & save
            dao.upsert(PlannedPostEntity.fromDomain(post.copy(scheduledTime = "", status = PostStatus.PUBLISHED.name)))
            val updated = dao.getPostsByUserOnce("demo_local_session").first()
            assertEquals("", updated.scheduledTime)
            assertEquals(PostStatus.PUBLISHED.name, updated.status)

            dao.deleteById("qa_post_1")
            assertTrue(dao.getPostsByUserOnce("demo_local_session").isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun aiToolsScreen_generateCopySaveAndPlanButtonsWork() {
        var generateCalled = false
        var savedCalled = false
        var plannedCalled = false
        var toastText: String? = null
        val sampleOutput = DemoDataProvider.generateDemoOutput(
            toolType = AiToolType.HASHTAGS,
            topic = "Cuisine rapide",
            platform = ContentPlatform.TIKTOK,
            tone = "Dynamique",
            durationLabel = "30 sec",
            language = ContentLanguage.FRENCH
        )

        composeTestRule.setContent {
            TrendBoostTheme {
                AiToolsScreen(
                    isWide = false,
                    activeTool = AiToolType.HASHTAGS,
                    aiState = AiGenerationState.Success(
                        text = sampleOutput,
                        toolType = AiToolType.HASHTAGS,
                        topic = "Cuisine rapide",
                        platform = ContentPlatform.TIKTOK,
                        tone = "Dynamique",
                        language = ContentLanguage.FRENCH,
                        isDemoSample = true
                    ),
                    isSaving = false,
                    onSelectTool = {},
                    onGenerate = { _, _, _, _, _, _ -> generateCalled = true },
                    onGenerateSample = { _, _, _, _, _, _ -> },
                    onSaveToHistory = { _, _, _, _, _ -> savedCalled = true },
                    onSendToPlanner = { _, _, _ -> plannedCalled = true },
                    onShowToast = { toastText = it },
                    onReset = {},
                    isDemoMode = true
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ai_topic_input").performScrollTo().performTextInput("Cuisine rapide")
        composeTestRule.onNodeWithTag("ai_generate_button").performScrollTo().performClick()
        assertTrue("Expected generate callback", generateCalled)

        composeTestRule.onNodeWithTag("hashtags_copy_all_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertNotNull("Expected copy toast feedback", toastText)

        composeTestRule.onNodeWithTag("ai_save_button").performScrollTo().performClick()
        assertTrue("Expected save callback", savedCalled)

        composeTestRule.onNodeWithTag("ai_plan_button").performScrollTo().performClick()
        assertTrue("Expected plan callback", plannedCalled)
    }

    @Test
    fun historyScreen_searchFavoriteReuseAndCopyWork() {
        val sampleItems = DemoDataProvider.initialDemoContents()
        var reusedItem: GeneratedContent? = null
        var toggledItem: GeneratedContent? = null
        var toastText: String? = null

        composeTestRule.setContent {
            TrendBoostTheme {
                HistoryScreen(
                    isWide = false,
                    contentsState = UiState.Success(sampleItems),
                    onToggleFavorite = { toggledItem = it },
                    onReuse = { reusedItem = it },
                    onDelete = {},
                    onSendToPlanner = { _, _, _ -> },
                    onOpenTools = {},
                    onShowToast = { toastText = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        val first = sampleItems.first()
        composeTestRule.onNodeWithTag("history_fav_${first.id}").performClick()
        assertEquals(first.id, toggledItem?.id)

        composeTestRule.onNodeWithTag("history_reuse_${first.id}").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(first.id, reusedItem?.id)

        composeTestRule.onNodeWithTag("history_copy_${first.id}").performScrollTo().performClick()
        assertNotNull(toastText)

        composeTestRule.onNodeWithTag("history_search_input").performTextInput("xyzzynotfound")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_reset_filters_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_reuse_${first.id}").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pricingScreen_billingToggleAndGetStartedWork() {
        var started = false
        composeTestRule.setContent {
            TrendBoostTheme {
                PricingScreen(
                    isWide = true,
                    userEmail = null,
                    userDisplayName = "Invité",
                    onSignOut = {},
                    isDemoMode = true,
                    onGetStarted = { started = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pricing_billing_annual").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("7 €").assertIsDisplayed()
        composeTestRule.onNodeWithText("19 €").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pricing_tier_free_button").performScrollTo().performClick()
        assertTrue("Expected Free tier CTA to invoke onGetStarted", started)
    }

    @Test
    fun dashboardScreen_displaysAllFiveToolsIncludingPlannerShortcut() {
        var plannerOpened = false
        composeTestRule.setContent {
            TrendBoostTheme {
                DashboardScreen(
                    isWide = true,
                    userDisplayName = "Invité",
                    contentsState = UiState.Success(DemoDataProvider.initialDemoContents()),
                    plannedPostsState = UiState.Success(DemoDataProvider.initialDemoPlannedPosts()),
                    onOpenTool = {},
                    onOpenHistory = {},
                    onOpenFavorites = {},
                    onOpenPlanner = { plannerOpened = true },
                    onOpenPricing = {},
                    isDemoMode = true
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quick_tool_script").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tool_hashtags").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tool_ideas").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tool_description").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("quick_tool_planner").performScrollTo().performClick()
        assertTrue("Expected planner shortcut to open planner", plannerOpened)
        assertFalse(DemoDataProvider.initialDemoContents().isEmpty())
    }
}
