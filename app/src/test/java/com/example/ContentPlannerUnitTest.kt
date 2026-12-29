package com.example

import com.example.data.ContentLanguage
import com.example.data.DemoDataProvider
import com.example.data.PlannedPost
import com.example.data.PlannerCalendarUtils
import com.example.data.PlannerLocalStore
import com.example.data.PlannerPlatform
import com.example.data.PlannerStrategyState
import com.example.data.PostStatus
import com.example.data.UiState
import com.example.ui.TrendBoostViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContentPlannerUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class FakePlannerLocalStore : PlannerLocalStore {
        private val postsFlow = MutableStateFlow<List<PlannedPost>>(emptyList())
        private val seededUsers = mutableSetOf<String>()

        override fun observePosts(userId: String): Flow<List<PlannedPost>> =
            postsFlow.map { list -> list.filter { it.userId == userId } }

        override suspend fun getPostsOnce(userId: String): List<PlannedPost> =
            postsFlow.value.filter { it.userId == userId }

        override suspend fun seedIfFirstTime(userId: String, seedPosts: List<PlannedPost>) {
            if (userId !in seededUsers) {
                seededUsers.add(userId)
                if (postsFlow.value.none { it.userId == userId }) {
                    postsFlow.value = postsFlow.value + seedPosts.map { it.copy(userId = userId) }
                }
            }
        }

        override suspend fun savePost(post: PlannedPost) {
            postsFlow.value = postsFlow.value.filterNot { it.id == post.id } + post
        }

        override suspend fun savePosts(posts: List<PlannedPost>) {
            val ids = posts.map { it.id }.toSet()
            postsFlow.value = postsFlow.value.filterNot { it.id in ids } + posts
        }

        override suspend fun updateStatus(postId: String, status: PostStatus, updatedAtMillis: Long) {
            postsFlow.value = postsFlow.value.map {
                if (it.id == postId) it.copy(status = status.canonical().name) else it
            }
        }

        override suspend fun deletePost(postId: String) {
            postsFlow.value = postsFlow.value.filterNot { it.id == postId }
        }

        override suspend fun replaceUserPosts(userId: String, posts: List<PlannedPost>) {
            postsFlow.value = postsFlow.value.filterNot { it.userId == userId } + posts.map { it.copy(userId = userId) }
        }
    }

    @Test
    fun postStatus_mapsPlannedReadyPublishedAndLegacyAliases() {
        assertEquals(listOf(PostStatus.IDEA, PostStatus.SCRIPTED, PostStatus.PUBLISHED), PostStatus.plannerStatuses)
        assertEquals("Planifié", PostStatus.IDEA.displayName)
        assertEquals("Prêt", PostStatus.SCRIPTED.displayName)
        assertEquals("Publié", PostStatus.PUBLISHED.displayName)

        assertEquals(PostStatus.IDEA, PostStatus.fromRaw("PLANNED"))
        assertEquals(PostStatus.SCRIPTED, PostStatus.fromRaw("READY"))
        assertEquals(PostStatus.SCRIPTED, PostStatus.fromRaw("FILMING"))
        assertEquals(PostStatus.PUBLISHED, PostStatus.fromRaw("PUBLISHED"))

        assertEquals(PostStatus.SCRIPTED, PostStatus.IDEA.nextStatus())
        assertEquals(PostStatus.PUBLISHED, PostStatus.SCRIPTED.nextStatus())
        assertEquals(PostStatus.IDEA, PostStatus.PUBLISHED.nextStatus())
    }

    @Test
    fun calendarUtils_weekDaysAndMonthGridAreValidAndMondayAnchored() {
        val week = PlannerCalendarUtils.weekDaysFor("2026-12-30", todayIsoValue = "2026-12-28")
        assertEquals(7, week.size)
        assertEquals("2026-12-28", week.first().isoDate) // Monday
        assertEquals("2027-01-03", week.last().isoDate)  // Sunday
        assertTrue(week.first().isToday)

        val monthGrid = PlannerCalendarUtils.monthGridFor(2026, 11, todayIsoValue = "2026-12-28") // Dec 2026
        assertEquals(42, monthGrid.size)
        assertEquals(0, monthGrid.first().dayOfWeekIndex) // Starts on Monday
        assertEquals(6, monthGrid.last().dayOfWeekIndex)  // Ends on Sunday
        assertEquals(31, monthGrid.count { it.isCurrentMonth })
    }

    @Test
    fun calendarUtils_validationAndMonthRollover() {
        assertTrue(PlannerCalendarUtils.isValidIsoDate("2026-12-28"))
        assertFalse(PlannerCalendarUtils.isValidIsoDate("2026-02-31"))
        assertFalse(PlannerCalendarUtils.isValidIsoDate("28-12-2026"))

        assertTrue(PlannerCalendarUtils.isValidTime("09:05"))
        assertTrue(PlannerCalendarUtils.isValidTime("23:59"))
        assertFalse(PlannerCalendarUtils.isValidTime("24:00"))
        assertFalse(PlannerCalendarUtils.isValidTime("18:65"))

        val (nextYear, nextMonth) = PlannerCalendarUtils.offsetMonth(2026, 11, 1)
        assertEquals(2027, nextYear)
        assertEquals(0, nextMonth)

        val (prevYear, prevMonth) = PlannerCalendarUtils.offsetMonth(2026, 0, -1)
        assertEquals(2025, prevYear)
        assertEquals(11, prevMonth)
    }

    @Test
    fun parseWeeklyStrategy_parsesFrenchAndEnglishSevenDayPlans() {
        val frRaw = DemoDataProvider.generateDemoWeeklyStrategy("Cuisine rapide", "2026-12-28", ContentLanguage.FRENCH)
        val frSuggestions = PlannerCalendarUtils.parseWeeklyStrategy(frRaw, "2026-12-28", ContentLanguage.FRENCH)
        assertEquals(7, frSuggestions.size)
        assertEquals("2026-12-28", frSuggestions.first().isoDate)
        assertEquals("2027-01-03", frSuggestions.last().isoDate)
        assertTrue(frSuggestions.any { it.platform == PlannerPlatform.TIKTOK })
        assertTrue(frSuggestions.any { it.platform == PlannerPlatform.YOUTUBE_SHORTS })
        assertTrue(frSuggestions.any { it.platform == PlannerPlatform.INSTAGRAM_REELS })
        assertTrue(frSuggestions.all { it.title.isNotBlank() && it.hook.isNotBlank() && PlannerCalendarUtils.isValidTime(it.time) })

        val enRaw = DemoDataProvider.generateDemoWeeklyStrategy("Photography", "2026-12-28", ContentLanguage.ENGLISH)
        val enSuggestions = PlannerCalendarUtils.parseWeeklyStrategy(enRaw, "2026-12-28", ContentLanguage.ENGLISH)
        assertEquals(7, enSuggestions.size)
        assertEquals("Monday", enSuggestions.first().dayLabel)
        assertEquals("Sunday", enSuggestions.last().dayLabel)
    }

    @Test
    fun viewModel_localStoreSeedsOnceAndPersistsCrudAndStatusUpdates() = runTest {
        val store = FakePlannerLocalStore()
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true,
            localStore = store
        )
        advanceUntilIdle()

        val seeded = store.getPostsOnce("demo_local_session")
        assertEquals(6, seeded.size)

        // Create
        vm.createPost(
            title = "Nouveau Reel test",
            platform = PlannerPlatform.INSTAGRAM_REELS,
            scheduledDate = "2026-12-29",
            scheduledTime = "14:00",
            status = PostStatus.IDEA,
            notes = "Description de test"
        )
        advanceUntilIdle()
        val afterCreate = store.getPostsOnce("demo_local_session")
        assertEquals(7, afterCreate.size)
        val created = afterCreate.firstOrNull { it.title == "Nouveau Reel test" }
        assertNotNull(created)

        // Edit
        vm.updatePost(
            postId = created!!.id,
            title = "Reel modifié",
            platform = PlannerPlatform.YOUTUBE_SHORTS,
            scheduledDate = "2026-12-30",
            scheduledTime = "16:30",
            status = PostStatus.SCRIPTED,
            notes = "Mise à jour complète"
        )
        advanceUntilIdle()
        val updated = store.getPostsOnce("demo_local_session").first { it.id == created.id }
        assertEquals("Reel modifié", updated.title)
        assertEquals(PlannerPlatform.YOUTUBE_SHORTS.name, updated.platform)
        assertEquals(PostStatus.SCRIPTED.name, updated.status)

        // Status cycle -> Published
        vm.updatePostStatus(updated, PostStatus.PUBLISHED)
        advanceUntilIdle()
        val published = store.getPostsOnce("demo_local_session").first { it.id == created.id }
        assertEquals(PostStatus.PUBLISHED.name, published.status)

        // Delete
        vm.deletePost(created.id)
        advanceUntilIdle()
        assertEquals(6, store.getPostsOnce("demo_local_session").size)

        // Delete everything and re-init ViewModel: demo seed must NOT resurrect deleted posts
        store.getPostsOnce("demo_local_session").forEach { vm.deletePost(it.id) }
        advanceUntilIdle()
        assertTrue(store.getPostsOnce("demo_local_session").isEmpty())

        val vmReloaded = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true,
            localStore = store
        )
        advanceUntilIdle()
        val reloadedState = vmReloaded.plannedPostsState.first { it is UiState.Success } as UiState.Success
        assertTrue(reloadedState.data.isEmpty())
    }

    @Test
    fun viewModel_aiWeeklyStrategyValidatesGeneratesAndAddsPostsToLocalStore() = runTest {
        val store = FakePlannerLocalStore()
        val vm = TrendBoostViewModel(
            repository = null,
            aiService = null,
            currentUserId = "demo_local_session",
            isDemoMode = true,
            localStore = store
        )
        advanceUntilIdle()

        // Short niche validation error
        vm.generateWeeklyStrategy("ai", "2026-12-28", ContentLanguage.ENGLISH)
        val err = vm.plannerStrategyState.value as? PlannerStrategyState.Error
        assertNotNull(err)
        assertTrue(err!!.message.contains("niche", ignoreCase = true))

        // Valid demo generation
        vm.generateWeeklyStrategy("Fitness maison", "2026-12-28", ContentLanguage.FRENCH)
        advanceUntilIdle()
        val success = vm.plannerStrategyState.value as? PlannerStrategyState.Success
        assertNotNull(success)
        assertEquals(7, success!!.suggestions.size)
        assertTrue(success.isDemoSample)

        val countBefore = store.getPostsOnce("demo_local_session").size
        vm.addStrategySuggestionToCalendar(success.suggestions.first())
        advanceUntilIdle()
        assertEquals(countBefore + 1, store.getPostsOnce("demo_local_session").size)

        vm.addAllStrategySuggestionsToCalendar(success.suggestions.drop(1))
        advanceUntilIdle()
        assertEquals(countBefore + 7, store.getPostsOnce("demo_local_session").size)

        vm.clearPlannerStrategy()
        assertEquals(PlannerStrategyState.Idle, vm.plannerStrategyState.value)
    }
}
