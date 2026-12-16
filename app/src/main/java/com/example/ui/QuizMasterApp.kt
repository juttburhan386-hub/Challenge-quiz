package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AppSettings
import com.example.data.QuizRepository
import com.example.data.SeedCatalog
import com.example.data.SettingsRepository
import com.example.firebase.signOutUser
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.Quiz
import com.example.model.QuizPlayMode
import com.example.model.UserProfile
import com.example.ui.components.QuizLaunchSheet
import com.example.ui.components.QuizProLogoText
import com.example.ui.components.localizedStringsFor
import com.example.ui.screens.AdminStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CustomQuizStudioScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.QuizResultScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.QuizMasterProTheme
import com.example.ui.theme.RoyalGold
import com.example.viewmodel.AdminStudioViewModel
import com.example.viewmodel.MainAppViewModel
import com.example.viewmodel.QuizEngineState
import com.example.viewmodel.QuizEngineViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class MainTab {
    HOME, LEADERBOARD, REWARDS, SETTINGS
}

private enum class OverlayScreen {
    NONE, CATEGORIES, CUSTOM_STUDIO, PROFILE, QUIZ_PLAY, NOTIFICATIONS, ADMIN_STUDIO
}

@Composable
fun QuizMasterApp() {
    val context = LocalContext.current
    val settingsRepo = remember(context) { SettingsRepository(context.applicationContext) }
    val settings by settingsRepo.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    QuizMasterProTheme(themePreference = settings.themePreference) {
        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            })
        } else {
            key(user.uid) {
                AuthenticatedAppShell(
                    user = user,
                    settings = settings,
                    settingsRepository = settingsRepo
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    user: FirebaseUser,
    settings: AppSettings,
    settingsRepository: SettingsRepository
) {
    val uid = user.uid
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mainVm: MainAppViewModel = viewModel(
        key = "main_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MainAppViewModel(
                    quizRepository = QuizRepository(db),
                    settingsRepository = settingsRepository,
                    currentUserId = uid,
                    firebaseUser = user
                )
            }
        }
    )

    val quizEngineVm: QuizEngineViewModel = viewModel(
        key = "engine_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                QuizEngineViewModel(QuizRepository(db), uid)
            }
        }
    )

    val adminVm: AdminStudioViewModel = viewModel(
        key = "admin_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AdminStudioViewModel(QuizRepository(db), uid)
            }
        }
    )

    val isAdmin by mainVm.isAdmin.collectAsStateWithLifecycle()
    val profileState by mainVm.userProfile.collectAsStateWithLifecycle()
    val quizzesState by mainVm.quizzes.collectAsStateWithLifecycle()
    val filteredQuizzes by mainVm.filteredQuizzes.collectAsStateWithLifecycle()
    val leaderboardState by mainVm.leaderboard.collectAsStateWithLifecycle()
    val attemptsState by mainVm.quizAttempts.collectAsStateWithLifecycle()
    val notificationsState by mainVm.notifications.collectAsStateWithLifecycle()
    val announcements by mainVm.announcements.collectAsStateWithLifecycle()
    val searchQuery by mainVm.searchQuery.collectAsStateWithLifecycle()
    val selectedDifficulty by mainVm.selectedDifficulty.collectAsStateWithLifecycle()
    val selectedSort by mainVm.selectedSort.collectAsStateWithLifecycle()
    val actionBanner by mainVm.actionBanner.collectAsStateWithLifecycle()

    val engineState by quizEngineVm.state.collectAsStateWithLifecycle()
    val adminEditorState by adminVm.editorState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var activeOverlay by rememberSaveable { mutableStateOf(OverlayScreen.NONE) }
    var pendingCategoryJump by rememberSaveable { mutableStateOf<String?>(null) }
    var customStudioInitialTab by rememberSaveable { mutableIntStateOf(0) }

    var pendingLaunchQuiz by remember { mutableStateOf<Quiz?>(null) }
    var pendingLaunchCustomQuestions by remember { mutableStateOf<List<Question>?>(null) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionBanner) {
        actionBanner?.let {
            snackbarHostState.showSnackbar(it)
            mainVm.clearBanner()
        }
    }

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = uid,
        displayName = user.displayName ?: "Scholar",
        email = user.email ?: "",
        photoUrl = user.photoUrl?.toString()
    )
    val allQuizzes = (quizzesState as? UiState.Success)?.data ?: emptyList()
    val leaderboard = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val attempts = (attemptsState as? UiState.Success)?.data ?: emptyList()
    val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
    val unreadNotifs = notifications.count { !it.read }
    val strings = localizedStringsFor(settings.language)
    val availablePoints = (profile.totalPoints + settings.bonusPoints - settings.spentRewardPoints).coerceAtLeast(0L)

    val openQuizLaunchPicker: (Quiz, List<Question>?) -> Unit = { quiz, customQuestions ->
        pendingLaunchQuiz = quiz
        pendingLaunchCustomQuestions = customQuestions
    }

    val launchQuickRandomMix: () -> Unit = {
        val pool = SeedCatalog.queryBankQuestions().shuffled().take(30)
        val mixQuiz = Quiz(
            id = "quick_random_mix_${System.currentTimeMillis()}",
            title = "All-Subject Random Mix",
            description = "Curated mix drawn from all 15 knowledge categories.",
            category = "General Knowledge",
            difficulty = Difficulty.MEDIUM.name,
            questionCount = pool.size.toLong(),
            durationMinutes = 15L,
            totalMarks = pool.sumOf { it.marks },
            builtIn = true,
            published = true
        )
        openQuizLaunchPicker(mixQuiz, pool)
    }

    val performSignOut = {
        signOutUser(credentialManager, scope)
    }

    pendingLaunchQuiz?.let { quizToLaunch ->
        val customPool = pendingLaunchCustomQuestions
        QuizLaunchSheet(
            quiz = quizToLaunch,
            defaultQuestionCount = settings.preferredQuestionCount,
            onDismiss = {
                pendingLaunchQuiz = null
                pendingLaunchCustomQuestions = null
            },
            onLaunch = { chosenCount, playMode ->
                pendingLaunchQuiz = null
                pendingLaunchCustomQuestions = null
                mainVm.setPreferredQuestionCount(chosenCount)
                quizEngineVm.startQuiz(
                    quiz = quizToLaunch,
                    currentProfile = profile,
                    customQuestions = customPool,
                    questionLimit = chosenCount,
                    playMode = playMode
                )
                activeOverlay = OverlayScreen.QUIZ_PLAY
            }
        )
    }

    // Full-screen Overlay / Drill-down Routing
    when (activeOverlay) {
        OverlayScreen.QUIZ_PLAY -> {
            when (val eng = engineState) {
                is QuizEngineState.Completed -> {
                    QuizResultScreen(
                        result = eng.result,
                        bookmarkedIds = settings.bookmarkedQuestionIds,
                        onToggleBookmark = mainVm::toggleBookmarkQuestion,
                        onPracticeMistakes = { wrongQuestions ->
                            val drillQuiz = Quiz(
                                id = "mistake_drill_${System.currentTimeMillis()}",
                                title = "Mistake Practice: ${eng.result.quiz.title}",
                                description = "Focused review of missed questions with instant explanations.",
                                category = eng.result.quiz.category,
                                difficulty = Difficulty.MEDIUM.name,
                                questionCount = wrongQuestions.size.toLong(),
                                durationMinutes = 10L,
                                totalMarks = wrongQuestions.sumOf { it.marks },
                                builtIn = true,
                                published = true
                            )
                            quizEngineVm.startQuiz(
                                quiz = drillQuiz,
                                currentProfile = profile,
                                customQuestions = wrongQuestions,
                                questionLimit = wrongQuestions.size,
                                playMode = QuizPlayMode.PRACTICE
                            )
                        },
                        onTryAgain = { quizEngineVm.retryQuiz(profile) },
                        onBackHome = {
                            quizEngineVm.resetToIdle()
                            activeOverlay = OverlayScreen.NONE
                            currentTab = MainTab.HOME
                        }
                    )
                }
                else -> {
                    QuizPlayScreen(
                        engineState = eng,
                        soundEnabled = settings.soundEffectsEnabled,
                        bookmarkedIds = settings.bookmarkedQuestionIds,
                        onSelectOption = quizEngineVm::selectOption,
                        onCheckPracticeAnswer = quizEngineVm::checkCurrentPracticeAnswer,
                        onUseFiftyFifty = quizEngineVm::useFiftyFifty,
                        onUseHint = quizEngineVm::useHint,
                        onToggleBookmark = mainVm::toggleBookmarkQuestion,
                        onGoToQuestion = quizEngineVm::goToQuestion,
                        onNext = quizEngineVm::nextQuestion,
                        onPrevious = quizEngineVm::previousQuestion,
                        onTogglePause = quizEngineVm::togglePause,
                        onSubmitQuiz = quizEngineVm::submitQuiz,
                        onExitQuiz = {
                            quizEngineVm.resetToIdle()
                            activeOverlay = OverlayScreen.NONE
                        }
                    )
                }
            }
            return
        }

        OverlayScreen.CATEGORIES -> {
            Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
                CategoriesScreen(
                    allQuizzes = allQuizzes,
                    filteredQuizzes = filteredQuizzes,
                    searchQuery = searchQuery,
                    selectedDifficulty = selectedDifficulty,
                    selectedSort = selectedSort,
                    initialCategory = pendingCategoryJump,
                    onConsumeInitialCategory = { pendingCategoryJump = null },
                    onBack = { activeOverlay = OverlayScreen.NONE },
                    onSearchQueryChange = mainVm::updateSearchQuery,
                    onToggleDifficulty = mainVm::toggleDifficultyFilter,
                    onSelectSort = mainVm::setSortOption,
                    onStartQuiz = { quiz -> openQuizLaunchPicker(quiz, null) },
                    onStartCategoryCustom = { quiz, questions, count, mode ->
                        mainVm.setPreferredQuestionCount(count)
                        quizEngineVm.startQuiz(
                            quiz = quiz,
                            currentProfile = profile,
                            customQuestions = questions,
                            questionLimit = count,
                            playMode = mode
                        )
                        activeOverlay = OverlayScreen.QUIZ_PLAY
                    }
                )
            }
            return
        }

        OverlayScreen.CUSTOM_STUDIO -> {
            Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
                CustomQuizStudioScreen(
                    currentUserId = uid,
                    isAdmin = isAdmin,
                    allQuizzes = allQuizzes,
                    bookmarkedIds = settings.bookmarkedQuestionIds,
                    initialTab = customStudioInitialTab,
                    onLaunchCustomMix = { mixQuiz, questions, count, mode ->
                        mainVm.setPreferredQuestionCount(count)
                        quizEngineVm.startQuiz(
                            quiz = mixQuiz,
                            currentProfile = profile,
                            customQuestions = questions,
                            questionLimit = count,
                            playMode = mode
                        )
                        activeOverlay = OverlayScreen.QUIZ_PLAY
                    },
                    onToggleBookmark = mainVm::toggleBookmarkQuestion,
                    onStartQuiz = { quiz -> openQuizLaunchPicker(quiz, null) },
                    onOpenAdminStudio = {
                        if (isAdmin) activeOverlay = OverlayScreen.ADMIN_STUDIO
                    },
                    onBack = { activeOverlay = OverlayScreen.NONE }
                )
            }
            return
        }

        OverlayScreen.PROFILE -> {
            Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
                ProfileScreen(
                    profile = profile,
                    isAdmin = isAdmin,
                    attempts = attempts,
                    onUpdateProfile = mainVm::updateProfile,
                    onOpenSettings = {
                        activeOverlay = OverlayScreen.NONE
                        currentTab = MainTab.SETTINGS
                    },
                    onSignOut = performSignOut,
                    onBack = { activeOverlay = OverlayScreen.NONE }
                )
            }
            return
        }

        OverlayScreen.NOTIFICATIONS -> {
            NotificationsScreen(
                notifications = notifications,
                announcements = announcements,
                onMarkRead = mainVm::markNotificationRead,
                onMarkAllRead = mainVm::markAllNotificationsRead,
                onLaunchQuizById = { targetQuizId ->
                    val target = allQuizzes.find { it.id == targetQuizId }
                    if (target != null) {
                        openQuizLaunchPicker(target, null)
                    }
                },
                onBack = { activeOverlay = OverlayScreen.NONE }
            )
            return
        }

        OverlayScreen.ADMIN_STUDIO -> {
            AdminStudioScreen(
                isAdmin = isAdmin,
                allQuizzes = allQuizzes,
                editorState = adminEditorState,
                onStartNewQuiz = adminVm::startNewQuiz,
                onEditQuiz = adminVm::loadQuizForEditing,
                onUpdateQuizMeta = adminVm::updateQuizMetadata,
                onAddQuestion = adminVm::addQuestion,
                onUpdateQuestion = adminVm::updateQuestion,
                onRemoveQuestion = adminVm::removeQuestion,
                onSaveQuiz = { adminVm.saveQuiz(isAdmin) },
                onTogglePublished = adminVm::togglePublished,
                onToggleFeatured = adminVm::toggleFeatured,
                onDeleteQuiz = adminVm::deleteQuiz,
                onPublishAnnouncement = adminVm::publishAnnouncement,
                onSeedCatalog = adminVm::seedCuratedCatalog,
                onBack = { activeOverlay = OverlayScreen.NONE }
            )
            return
        }

        OverlayScreen.NONE -> Unit
    }

    val navItems = listOf(
        NavItemSpec(MainTab.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
        NavItemSpec(MainTab.LEADERBOARD, "Leaderboard", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
        NavItemSpec(MainTab.REWARDS, "Rewards", Icons.Rounded.CardGiftcard, Icons.Outlined.CardGiftcard),
        NavItemSpec(MainTab.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(20.dp)) {
                    QuizProLogoText(fontSizeSp = 24f)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${profile.displayName} • ${profile.totalPoints + settings.bonusPoints} pts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Home Dashboard") },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    selected = currentTab == MainTab.HOME && activeOverlay == OverlayScreen.NONE,
                    onClick = {
                        currentTab = MainTab.HOME
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("All 15 Categories (${SeedCatalog.totalCuratedQuestionsCount}+ Qs)") },
                    icon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pendingCategoryJump = null
                        activeOverlay = OverlayScreen.CATEGORIES
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Custom Quiz Builder") },
                    icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        customStudioInitialTab = 0
                        activeOverlay = OverlayScreen.CUSTOM_STUDIO
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Saved Bookmarks (${settings.bookmarkedQuestionIds.size})") },
                    icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        customStudioInitialTab = 1
                        activeOverlay = OverlayScreen.CUSTOM_STUDIO
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Leaderboard") },
                    icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null) },
                    selected = currentTab == MainTab.LEADERBOARD,
                    onClick = {
                        currentTab = MainTab.LEADERBOARD
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Rewards & Badges") },
                    icon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = null) },
                    selected = currentTab == MainTab.REWARDS,
                    onClick = {
                        currentTab = MainTab.REWARDS
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("My Profile & Progress Chart") },
                    icon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        activeOverlay = OverlayScreen.PROFILE
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Notifications ($unreadNotifs)") },
                    icon = { Icon(Icons.Rounded.Notifications, contentDescription = null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        activeOverlay = OverlayScreen.NOTIFICATIONS
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    selected = currentTab == MainTab.SETTINGS,
                    onClick = {
                        currentTab = MainTab.SETTINGS
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                if (isAdmin) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    NavigationDrawerItem(
                        label = { Text("Admin Quiz Studio", fontWeight = FontWeight.Bold, color = RoyalGold) },
                        icon = { Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = RoyalGold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            activeOverlay = OverlayScreen.ADMIN_STUDIO
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useSidebar = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useSidebar) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            navItems.forEach { item ->
                                val selected = currentTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = item.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    if (useSidebar) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(listOf(BrandPrimary, BrandSecondary)))
                                    ) {
                                        Text(
                                            text = "Q",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = item.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (quizzesState is UiState.Loading && allQuizzes.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            when (currentTab) {
                                MainTab.HOME -> {
                                    HomeDashboardScreen(
                                        profile = profile,
                                        quizzes = allQuizzes,
                                        attempts = attempts,
                                        announcements = announcements,
                                        unreadNotificationsCount = unreadNotifs,
                                        bookmarkedCount = settings.bookmarkedQuestionIds.size,
                                        lastDailyBonusDate = settings.lastDailyBonusDate,
                                        bonusPoints = settings.bonusPoints,
                                        searchQuery = searchQuery,
                                        strings = strings,
                                        onSearchQueryChange = mainVm::updateSearchQuery,
                                        onStartQuiz = { quiz -> openQuizLaunchPicker(quiz, null) },
                                        onStartQuickMix = launchQuickRandomMix,
                                        onClaimDailyBonus = mainVm::claimDailyBonus,
                                        onOpenMenu = { scope.launch { drawerState.open() } },
                                        onOpenNotifications = { activeOverlay = OverlayScreen.NOTIFICATIONS },
                                        onOpenCategories = {
                                            pendingCategoryJump = null
                                            activeOverlay = OverlayScreen.CATEGORIES
                                        },
                                        onOpenCategory = { catName ->
                                            pendingCategoryJump = catName
                                            activeOverlay = OverlayScreen.CATEGORIES
                                        },
                                        onOpenCustomQuizStudio = {
                                            customStudioInitialTab = 0
                                            activeOverlay = OverlayScreen.CUSTOM_STUDIO
                                        },
                                        onOpenBookmarks = {
                                            customStudioInitialTab = 1
                                            activeOverlay = OverlayScreen.CUSTOM_STUDIO
                                        },
                                        onOpenProfile = { activeOverlay = OverlayScreen.PROFILE }
                                    )
                                }

                                MainTab.LEADERBOARD -> {
                                    LeaderboardScreen(
                                        currentUserId = uid,
                                        profile = profile,
                                        entries = leaderboard,
                                        onBack = { currentTab = MainTab.HOME }
                                    )
                                }

                                MainTab.REWARDS -> {
                                    RewardsScreen(
                                        profile = profile,
                                        settings = settings,
                                        onRedeemReward = { id, cost, title ->
                                            mainVm.redeemReward(id, cost, title, availablePoints)
                                        },
                                        onBack = { currentTab = MainTab.HOME }
                                    )
                                }

                                MainTab.SETTINGS -> {
                                    SettingsScreen(
                                        profile = profile,
                                        isAdmin = isAdmin,
                                        settings = settings,
                                        onSelectTheme = mainVm::setTheme,
                                        onSelectLanguage = mainVm::setLanguage,
                                        onToggleSound = mainVm::setSoundEffects,
                                        onToggleDailyReminders = mainVm::setDailyReminders,
                                        onOpenProfile = { activeOverlay = OverlayScreen.PROFILE },
                                        onOpenAdminStudio = {
                                            if (isAdmin) activeOverlay = OverlayScreen.ADMIN_STUDIO
                                        },
                                        onSignOut = performSignOut,
                                        onBack = { currentTab = MainTab.HOME }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class NavItemSpec(
    val tab: MainTab,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)
