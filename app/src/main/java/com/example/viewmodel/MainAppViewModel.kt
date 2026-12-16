package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.QuizRepository
import com.example.data.SettingsRepository
import com.example.model.Announcement
import com.example.model.AppNotification
import com.example.model.Difficulty
import com.example.model.LeaderboardEntry
import com.example.model.Quiz
import com.example.model.QuizAttempt
import com.example.model.SortOption
import com.example.model.UserProfile
import com.example.ui.theme.ThemePreference
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainAppViewModel(
    private val quizRepository: QuizRepository,
    private val settingsRepository: SettingsRepository,
    private val currentUserId: String,
    private val firebaseUser: FirebaseUser?
) : ViewModel() {

    companion object {
        private const val TAG = "MainAppVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    val selectedDifficulty: StateFlow<Difficulty?> = _selectedDifficulty.asStateFlow()

    private val _selectedSort = MutableStateFlow(SortOption.MOST_POPULAR)
    val selectedSort: StateFlow<SortOption> = _selectedSort.asStateFlow()

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppSettings())

    val userProfile: StateFlow<UiState<UserProfile>> = quizRepository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                UiState.Success(profile)
            } else {
                UiState.Success(
                    UserProfile(
                        userId = currentUserId,
                        displayName = firebaseUser?.displayName ?: "Scholar",
                        email = firebaseUser?.email ?: "",
                        photoUrl = firebaseUser?.photoUrl?.toString()
                    )
                )
            }
        }
        .catch { error -> emitStreamError(error, "Failed to load profile") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val quizzes: StateFlow<UiState<List<Quiz>>> = _isAdmin
        .flatMapLatest { adminFlag ->
            quizRepository.observeQuizzes(currentUserId, adminFlag)
        }
        .map<List<Quiz>, UiState<List<Quiz>>> { UiState.Success(it) }
        .catch { error -> emitStreamError(error, "Failed to load quizzes") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val filteredQuizzes: StateFlow<List<Quiz>> = combine(
        quizzes,
        _searchQuery,
        _selectedDifficulty,
        _selectedSort
    ) { state, query, difficulty, sort ->
        val list = (state as? UiState.Success)?.data ?: emptyList()
        val q = query.trim().lowercase()
        val filtered = list.filter { quiz ->
            val matchesQuery = q.isEmpty() ||
                quiz.title.lowercase().contains(q) ||
                quiz.category.lowercase().contains(q) ||
                quiz.description.lowercase().contains(q) ||
                quiz.difficultyEnum().label.lowercase().contains(q)
            val matchesDiff = difficulty == null || quiz.difficultyEnum() == difficulty
            matchesQuery && matchesDiff && (quiz.published || quiz.creatorId == currentUserId || _isAdmin.value)
        }
        when (sort) {
            SortOption.MOST_POPULAR -> filtered.sortedByDescending { it.playCount }
            SortOption.RECENTLY_ADDED -> filtered.sortedByDescending { it.createdAt?.seconds ?: 0L }
            SortOption.HIGHEST_RATED -> filtered.sortedByDescending { it.ratingAvg }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val leaderboard: StateFlow<UiState<List<LeaderboardEntry>>> = quizRepository.observeLeaderboard()
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error -> emitStreamError(error, "Failed to load leaderboard") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val quizAttempts: StateFlow<UiState<List<QuizAttempt>>> = quizRepository.observeQuizAttempts(currentUserId)
        .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
        .catch { error -> emitStreamError(error, "Failed to load quiz history") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val notifications: StateFlow<UiState<List<AppNotification>>> = quizRepository.observeNotifications(currentUserId)
        .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
        .catch { error -> emitStreamError(error, "Failed to load notifications") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val announcements: StateFlow<List<Announcement>> = quizRepository.observeAnnouncements()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Failed to load announcements", error)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    init {
        viewModelScope.launch {
            firebaseUser?.let { user ->
                quizRepository.ensureUserProfileInitialized(user)
                _isAdmin.value = quizRepository.checkIsAdmin(user)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleDifficultyFilter(difficulty: Difficulty?) {
        _selectedDifficulty.value = if (_selectedDifficulty.value == difficulty) null else difficulty
    }

    fun setSortOption(sort: SortOption) {
        _selectedSort.value = sort
    }

    fun clearBanner() {
        _actionBanner.value = null
    }

    fun updateProfile(displayName: String, bio: String, photoUrl: String?) {
        viewModelScope.launch {
            val res = quizRepository.updateUserProfile(currentUserId, displayName, bio, photoUrl)
            _actionBanner.value = if (res.isSuccess) {
                "Profile updated successfully."
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Failed to update profile."
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            quizRepository.markNotificationRead(currentUserId, notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val current = (notifications.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            quizRepository.markAllNotificationsRead(currentUserId, current)
        }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { settingsRepository.setThemePreference(theme) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }

    fun setSoundEffects(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEffectsEnabled(enabled) }
    }

    fun setDailyReminders(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDailyRemindersEnabled(enabled) }
    }

    fun setAchievementAlerts(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAchievementAlertsEnabled(enabled) }
    }

    fun redeemReward(rewardId: String, costPoints: Long, title: String, availablePoints: Long) {
        if (availablePoints < costPoints) {
            _actionBanner.value = "Earn ${costPoints - availablePoints} more points to unlock $title."
            return
        }
        viewModelScope.launch {
            settingsRepository.redeemReward(rewardId, costPoints)
            _actionBanner.value = "Unlocked $title!"
        }
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val claimed = settingsRepository.claimDailyBonus(today, 50L)
            _actionBanner.value = if (claimed) {
                "Daily Chest claimed! +50 Bonus Coins added to Rewards."
            } else {
                "You already claimed today's bonus chest. Come back tomorrow!"
            }
        }
    }

    fun toggleBookmarkQuestion(questionId: String) {
        viewModelScope.launch {
            val added = settingsRepository.toggleBookmarkQuestion(questionId)
            _actionBanner.value = if (added) "Question saved to Bookmarks" else "Removed from Bookmarks"
        }
    }

    fun setPreferredQuestionCount(count: Int) {
        viewModelScope.launch {
            settingsRepository.setPreferredQuestionCount(count)
        }
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<UiState<T>>.emitStreamError(
        error: Throwable,
        fallback: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallback, rootError)
        emit(UiState.Error(rootError.localizedMessage ?: fallback))
    }
}
