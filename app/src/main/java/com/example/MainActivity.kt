package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppTab
import com.example.data.GeminiAiService
import com.example.data.RoomPlannerLocalStore
import com.example.data.TrendBoostRepository
import com.example.data.configureAppCheck
import com.example.data.onGoogleSignInClicked
import com.example.data.signOut
import com.example.ui.TrendBoostViewModel
import com.example.ui.components.StatusPill
import com.example.ui.components.TrendBoostLogoMark
import com.example.ui.screens.AiToolsScreen
import com.example.ui.screens.AuthLandingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBorderSubtle
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TrendBoostGradients
import com.example.ui.theme.TrendBoostTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before Compose UI or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Dark edge-to-edge system bars matching midnight blue palette
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(MidnightSurface.toArgb())
        )

        setContent {
            TrendBoostTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MidnightDeep
                ) {
                    TrendBoostAppRoot()
                }
            }
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private const val DEMO_USER_ID = "demo_local_session"

@Composable
private fun TrendBoostAppRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    var isDemoMode by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(user) {
        if (user != null && isDemoMode) {
            isDemoMode = false
        }
    }

    when {
        user != null -> {
            key(user.uid) {
                AuthenticatedWorkspace(
                    currentUserId = user.uid,
                    userEmail = user.email,
                    userDisplayName = user.displayName,
                    isDemoMode = false,
                    onExitDemo = {}
                )
            }
        }
        isDemoMode -> {
            key(DEMO_USER_ID) {
                AuthenticatedWorkspace(
                    currentUserId = DEMO_USER_ID,
                    userEmail = null,
                    userDisplayName = "Invité",
                    isDemoMode = true,
                    onExitDemo = { isDemoMode = false }
                )
            }
        }
        else -> {
            AuthLandingScreen(
                onAuthSuccess = { isDemoMode = false },
                onEnterDemoMode = { isDemoMode = true }
            )
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(AppTab.DASHBOARD, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(AppTab.TOOLS, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestination(AppTab.PLANNER, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestination(AppTab.HISTORY, Icons.Rounded.History, Icons.Outlined.History),
    NavDestination(AppTab.PRICING, Icons.Rounded.WorkspacePremium, Icons.Outlined.WorkspacePremium)
)

@Composable
private fun AuthenticatedWorkspace(
    currentUserId: String,
    userEmail: String?,
    userDisplayName: String?,
    isDemoMode: Boolean = false,
    onExitDemo: () -> Unit = {}
) {
    val viewModelKey = "${if (isDemoMode) "demo" else "auth"}_$currentUserId"
    val viewModel: TrendBoostViewModel = viewModel(
        key = viewModelKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val localStore = RoomPlannerLocalStore(app)
                if (isDemoMode) {
                    TrendBoostViewModel(
                        repository = null,
                        aiService = null,
                        currentUserId = currentUserId,
                        isDemoMode = true,
                        localStore = localStore
                    )
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    TrendBoostViewModel(
                        repository = TrendBoostRepository(db),
                        aiService = GeminiAiService(),
                        currentUserId = currentUserId,
                        isDemoMode = false,
                        localStore = localStore
                    )
                }
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeTool by viewModel.activeTool.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val plannerPrefill by viewModel.plannerPrefill.collectAsStateWithLifecycle()
    val contentsState by viewModel.contentsState.collectAsStateWithLifecycle()
    val plannedPostsState by viewModel.plannedPostsState.collectAsStateWithLifecycle()
    val plannerStrategyState by viewModel.plannerStrategyState.collectAsStateWithLifecycle()
    val historyFavoritesOnly by viewModel.historyFavoritesOnly.collectAsStateWithLifecycle()
    val reuseEventId by viewModel.reuseEventId.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (selectedTab != AppTab.DASHBOARD) {
        BackHandler {
            viewModel.selectTab(AppTab.DASHBOARD)
        }
    }

    val handleSignOut: () -> Unit = {
        signOut(credentialManager = credentialManager, scope = scope)
    }

    val handleConnectGoogle: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                scope.launch {
                    snackbarHostState.showSnackbar("Connecté avec Google !")
                }
            },
            onAuthError = { msg ->
                scope.launch {
                    snackbarHostState.showSnackbar(msg)
                }
            },
            scope = scope,
            onAuthCancelled = {}
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(TrendBoostGradients.AmbientBackground)
    ) {
        val isWide = maxWidth >= 840.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = MidnightSurface,
                    contentColor = PureWhite,
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            TrendBoostLogoMark(size = 38.dp)
                            if (isDemoMode) {
                                StatusPill(
                                    text = "DÉMO",
                                    containerColor = AmberContainer,
                                    contentColor = AmberWarning,
                                    modifier = Modifier.testTag("rail_demo_badge")
                                )
                            } else {
                                StatusPill(
                                    text = "FREE",
                                    containerColor = EmeraldContainer,
                                    contentColor = EmeraldSuccess,
                                    modifier = Modifier.testTag("rail_plan_badge")
                                )
                            }
                        }
                    }
                ) {
                    Spacer(Modifier.height(8.dp))
                    NAV_DESTINATIONS.forEach { dest ->
                        val selected = selectedTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.tab.label
                                )
                            },
                            label = { Text(dest.tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ElectricBlue,
                                selectedTextColor = ElectricBlue,
                                indicatorColor = ElectricBlueContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("rail_tab_${dest.tab.name.lowercase()}")
                        )
                    }
                }
                VerticalDivider(color = MidnightBorderSubtle, thickness = 1.dp)

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = MidnightCard,
                                contentColor = PureWhite
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    WorkspaceContent(
                        isWide = true,
                        isDemoMode = isDemoMode,
                        selectedTab = selectedTab,
                        userEmail = userEmail,
                        userDisplayName = userDisplayName,
                        activeTool = activeTool,
                        aiState = aiState,
                        isSaving = isSaving,
                        plannerPrefill = plannerPrefill,
                        contentsState = contentsState,
                        plannedPostsState = plannedPostsState,
                        plannerStrategyState = plannerStrategyState,
                        historyFavoritesOnly = historyFavoritesOnly,
                        reuseEventId = reuseEventId,
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        onSignOut = handleSignOut,
                        onExitDemo = onExitDemo,
                        onConnectGoogle = handleConnectGoogle,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = MidnightCard,
                            contentColor = PureWhite
                        )
                    }
                },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = MidnightBorderSubtle, thickness = 1.dp)
                        NavigationBar(
                            containerColor = MidnightSurface,
                            contentColor = PureWhite,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlue,
                                    selectedTextColor = ElectricBlue,
                                    indicatorColor = ElectricBlueContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("bottom_tab_${dest.tab.name.lowercase()}")
                            )
                        }
                        }
                    }
                }
            ) { innerPadding ->
                WorkspaceContent(
                    isWide = false,
                    isDemoMode = isDemoMode,
                    selectedTab = selectedTab,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    activeTool = activeTool,
                    aiState = aiState,
                    isSaving = isSaving,
                    plannerPrefill = plannerPrefill,
                    contentsState = contentsState,
                    plannedPostsState = plannedPostsState,
                    plannerStrategyState = plannerStrategyState,
                    historyFavoritesOnly = historyFavoritesOnly,
                    reuseEventId = reuseEventId,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onSignOut = handleSignOut,
                    onExitDemo = onExitDemo,
                    onConnectGoogle = handleConnectGoogle,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun WorkspaceContent(
    isWide: Boolean,
    isDemoMode: Boolean,
    selectedTab: AppTab,
    userEmail: String?,
    userDisplayName: String?,
    activeTool: com.example.data.AiToolType,
    aiState: com.example.data.AiGenerationState,
    isSaving: Boolean,
    plannerPrefill: com.example.ui.PlannerPrefill?,
    contentsState: com.example.data.UiState<List<com.example.data.GeneratedContent>>,
    plannedPostsState: com.example.data.UiState<List<com.example.data.PlannedPost>>,
    plannerStrategyState: com.example.data.PlannerStrategyState,
    historyFavoritesOnly: Boolean,
    reuseEventId: Int,
    viewModel: TrendBoostViewModel,
    snackbarHostState: SnackbarHostState,
    onSignOut: () -> Unit,
    onExitDemo: () -> Unit,
    onConnectGoogle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val notify: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (isDemoMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AmberContainer.copy(alpha = 0.45f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("demo_mode_top_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                StatusPill(
                    text = "MODE DÉMO",
                    containerColor = AmberContainer,
                    contentColor = AmberWarning
                )
                Text(
                    text = "  •  Données d'exemple locales (sans compte)",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Crossfade(
            targetState = selectedTab,
            label = "tab_crossfade",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { tab ->
            when (tab) {
                AppTab.DASHBOARD -> DashboardScreen(
                    isWide = isWide,
                    userDisplayName = userDisplayName,
                    contentsState = contentsState,
                    plannedPostsState = plannedPostsState,
                    onOpenTool = { viewModel.openTool(it) },
                    onOpenHistory = { viewModel.openHistory(favoritesOnly = false) },
                    onOpenFavorites = { viewModel.openHistory(favoritesOnly = true) },
                    onOpenPlanner = { viewModel.selectTab(AppTab.PLANNER) },
                    onOpenPricing = { viewModel.selectTab(AppTab.PRICING) },
                    isDemoMode = isDemoMode
                )

                AppTab.TOOLS -> AiToolsScreen(
                    isWide = isWide,
                    activeTool = activeTool,
                    aiState = aiState,
                    isSaving = isSaving,
                    onSelectTool = { viewModel.openTool(it) },
                    onGenerate = { tool, topic, platform, tone, duration, language ->
                        viewModel.generateWithGemini(tool, topic, platform, tone, duration, language)
                    },
                    onGenerateSample = { tool, topic, platform, tone, duration, language ->
                        viewModel.generateDemoSample(tool, topic, platform, tone, duration, language)
                    },
                    onGenerateMoreIdeas = { success, existingTitles ->
                        viewModel.generateWithGemini(
                            toolType = com.example.data.AiToolType.IDEAS,
                            topic = success.topic,
                            platform = success.platform,
                            tone = success.tone,
                            durationLabel = "30 sec",
                            language = success.language,
                            batchNumber = success.batchNumber + 1,
                            excludeTitles = existingTitles
                        )
                    },
                    onRegenerateDescriptions = { success, existingOpenings ->
                        viewModel.generateWithGemini(
                            toolType = com.example.data.AiToolType.DESCRIPTION,
                            topic = success.topic,
                            platform = success.platform,
                            tone = success.tone,
                            durationLabel = "30 sec",
                            language = success.language,
                            batchNumber = success.batchNumber + 1,
                            excludeTitles = existingOpenings
                        )
                    },
                    onSaveToHistory = { tool, platform, topic, output, tone ->
                        viewModel.saveContentToHistory(tool, platform, topic, output, tone)
                    },
                    onSendToPlanner = { title, platform, notes ->
                        viewModel.sendToPlanner(title, platform, notes)
                    },
                    onShowToast = notify,
                    onReset = { viewModel.resetAiState() },
                    isDemoMode = isDemoMode,
                    reuseEventId = reuseEventId
                )

                AppTab.PLANNER -> PlannerScreen(
                    isWide = isWide,
                    isDemoMode = isDemoMode,
                    postsState = plannedPostsState,
                    strategyState = plannerStrategyState,
                    prefill = plannerPrefill,
                    onConsumePrefill = { viewModel.consumePlannerPrefill() },
                    onCreatePost = { title, platform, date, time, status, notes ->
                        viewModel.createPost(title, platform, date, time, status, notes)
                    },
                    onUpdatePost = { id, title, platform, date, time, status, notes ->
                        viewModel.updatePost(id, title, platform, date, time, status, notes)
                    },
                    onUpdateStatus = { post, status ->
                        viewModel.updatePostStatus(post, status)
                    },
                    onDeletePost = { id ->
                        viewModel.deletePost(id)
                    },
                    onGenerateWeeklyStrategy = { niche, weekStartIso, language ->
                        viewModel.generateWeeklyStrategy(niche, weekStartIso, language)
                    },
                    onAddStrategySuggestion = { suggestion ->
                        viewModel.addStrategySuggestionToCalendar(suggestion)
                    },
                    onAddAllStrategySuggestions = { suggestions ->
                        viewModel.addAllStrategySuggestionsToCalendar(suggestions)
                    },
                    onClearStrategy = {
                        viewModel.clearPlannerStrategy()
                    }
                )

                AppTab.HISTORY -> HistoryScreen(
                    isWide = isWide,
                    contentsState = contentsState,
                    initialFavoritesOnly = historyFavoritesOnly,
                    onConsumeFavoritesRequest = { viewModel.consumeHistoryFavoritesRequest() },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onReuse = { viewModel.reuseContent(it) },
                    onDelete = { viewModel.deleteContent(it) },
                    onSendToPlanner = { title, platform, notes ->
                        viewModel.sendToPlanner(title, platform, notes)
                    },
                    onOpenTools = { viewModel.selectTab(AppTab.TOOLS) },
                    onShowToast = notify
                )

                AppTab.PRICING -> PricingScreen(
                    isWide = isWide,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    onSignOut = onSignOut,
                    isDemoMode = isDemoMode,
                    onExitDemo = onExitDemo,
                    onConnectGoogle = onConnectGoogle,
                    onGetStarted = { viewModel.selectTab(AppTab.TOOLS) }
                )
            }
        }
    }
}
