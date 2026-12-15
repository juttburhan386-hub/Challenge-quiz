package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuizRepository
import com.example.model.Question
import com.example.model.QuestionReviewItem
import com.example.model.QuestionType
import com.example.model.Quiz
import com.example.model.QuizSessionResult
import com.example.model.UserProfile
import com.example.model.performanceLevelFor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class ShuffledQuestion(
    val original: Question,
    val shuffledOptions: List<String>,
    val shuffledCorrectIndices: Set<Int>
)

sealed interface QuizEngineState {
    data object Idle : QuizEngineState
    data object Loading : QuizEngineState
    data class Active(
        val quiz: Quiz,
        val questions: List<ShuffledQuestion>,
        val currentIndex: Int,
        val selections: Map<Int, Set<Int>>,
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val isPaused: Boolean,
        val isSubmitting: Boolean
    ) : QuizEngineState

    data class Completed(val result: QuizSessionResult) : QuizEngineState
    data class Error(val message: String) : QuizEngineState
}

class QuizEngineViewModel(
    private val quizRepository: QuizRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _state = MutableStateFlow<QuizEngineState>(QuizEngineState.Idle)
    val state: StateFlow<QuizEngineState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var activeAttemptId: String = ""
    private var hasSubmittedCurrentSession: Boolean = false
    private var cachedProfile: UserProfile? = null
    private var lastLoadedQuiz: Quiz? = null
    private var preloadedQuestions: List<Question>? = null

    fun startQuiz(quiz: Quiz, currentProfile: UserProfile?, customQuestions: List<Question>? = null) {
        timerJob?.cancel()
        cachedProfile = currentProfile
        lastLoadedQuiz = quiz
        preloadedQuestions = customQuestions
        activeAttemptId = "att_${UUID.randomUUID().toString().take(12)}"
        hasSubmittedCurrentSession = false

        if (customQuestions != null) {
            beginActiveSession(quiz, customQuestions)
            return
        }

        _state.value = QuizEngineState.Loading
        viewModelScope.launch {
            val res = quizRepository.getQuestionsForQuiz(quiz.id)
            res.onSuccess { questions ->
                if (questions.isEmpty()) {
                    _state.value = QuizEngineState.Error("This quiz has no questions yet.")
                } else {
                    beginActiveSession(quiz, questions)
                }
            }.onFailure { err ->
                _state.value = QuizEngineState.Error(err.localizedMessage ?: "Failed to load quiz questions.")
            }
        }
    }

    private fun beginActiveSession(quiz: Quiz, rawQuestions: List<Question>) {
        // Randomize question order AND randomize answer options for MCQ/MULTI_SELECT while keeping True/False ordered
        val randomized = rawQuestions.shuffled().map { q ->
            if (q.typeEnum() == QuestionType.TRUE_FALSE || q.options.size <= 2) {
                ShuffledQuestion(
                    original = q,
                    shuffledOptions = q.options,
                    shuffledCorrectIndices = q.correctIndexSet()
                )
            } else {
                val indexed = q.options.mapIndexed { idx, text -> idx to text }.shuffled()
                val oldToNew = indexed.mapIndexed { newIdx, pair -> pair.first to newIdx }.toMap()
                val mappedCorrect = q.correctIndexSet().mapNotNull { oldToNew[it] }.toSet()
                ShuffledQuestion(
                    original = q,
                    shuffledOptions = indexed.map { it.second },
                    shuffledCorrectIndices = mappedCorrect.ifEmpty { setOf(0) }
                )
            }
        }

        val totalSecs = (quiz.durationMinutes.toInt().coerceAtLeast(1)) * 60
        _state.value = QuizEngineState.Active(
            quiz = quiz,
            questions = randomized,
            currentIndex = 0,
            selections = emptyMap(),
            remainingSeconds = totalSecs,
            totalSeconds = totalSecs,
            isPaused = false,
            isSubmitting = false
        )
        startCountdown()
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _state.value as? QuizEngineState.Active ?: break
                if (current.isPaused || current.isSubmitting) continue
                val next = current.remainingSeconds - 1
                if (next <= 0) {
                    _state.value = current.copy(remainingSeconds = 0)
                    submitQuiz()
                    break
                } else {
                    _state.value = current.copy(remainingSeconds = next)
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (current.isPaused || current.isSubmitting) return
        val q = current.questions.getOrNull(current.currentIndex) ?: return
        val existing = current.selections[current.currentIndex] ?: emptySet()

        val updatedSet = when (q.original.typeEnum()) {
            QuestionType.MULTI_SELECT -> {
                if (optionIndex in existing) existing - optionIndex else existing + optionIndex
            }
            QuestionType.MCQ, QuestionType.TRUE_FALSE -> setOf(optionIndex)
        }

        val newMap = current.selections.toMutableMap()
        if (updatedSet.isEmpty()) {
            newMap.remove(current.currentIndex)
        } else {
            newMap[current.currentIndex] = updatedSet
        }
        _state.value = current.copy(selections = newMap)
    }

    fun goToQuestion(index: Int) {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (index in current.questions.indices) {
            _state.value = current.copy(currentIndex = index)
        }
    }

    fun nextQuestion() {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (current.currentIndex < current.questions.lastIndex) {
            _state.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun previousQuestion() {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (current.currentIndex > 0) {
            _state.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun togglePause() {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (!current.isSubmitting) {
            _state.value = current.copy(isPaused = !current.isPaused)
        }
    }

    fun submitQuiz() {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (hasSubmittedCurrentSession || current.isSubmitting) return
        hasSubmittedCurrentSession = true
        timerJob?.cancel()
        _state.value = current.copy(isSubmitting = true, isPaused = false)

        val reviewItems = mutableListOf<QuestionReviewItem>()
        var correctCount = 0
        var incorrectCount = 0
        var unansweredCount = 0
        var earnedMarks = 0
        var totalMarks = 0

        current.questions.forEachIndexed { idx, sq ->
            val qMarks = sq.original.marks.toInt().coerceAtLeast(1)
            totalMarks += qMarks
            val chosen = current.selections[idx] ?: emptySet()
            val isUnanswered = chosen.isEmpty()
            val isCorrect = !isUnanswered && chosen == sq.shuffledCorrectIndices

            if (isUnanswered) {
                unansweredCount++
            } else if (isCorrect) {
                correctCount++
                earnedMarks += qMarks
            } else {
                incorrectCount++
            }

            // Build review item with shuffled options so user sees exact option labels they picked
            val displayQuestion = sq.original.copy(
                options = sq.shuffledOptions,
                correctIndices = sq.shuffledCorrectIndices.map { it.toLong() }
            )
            reviewItems.add(
                QuestionReviewItem(
                    question = displayQuestion,
                    selectedIndices = chosen,
                    correctIndices = sq.shuffledCorrectIndices,
                    isCorrect = isCorrect,
                    isUnanswered = isUnanswered
                )
            )
        }

        val percentage = if (totalMarks > 0) ((earnedMarks * 100.0) / totalMarks).toInt().coerceIn(0, 100) else 0
        val perfLevel = performanceLevelFor(percentage)
        val timeTaken = (current.totalSeconds - current.remainingSeconds).coerceAtLeast(1)

        viewModelScope.launch {
            val saveRes = quizRepository.recordQuizSubmission(
                uid = currentUserId,
                attemptId = activeAttemptId,
                quiz = current.quiz,
                score = earnedMarks,
                totalMarks = totalMarks,
                correctCount = correctCount,
                incorrectCount = incorrectCount,
                unansweredCount = unansweredCount,
                totalQuestions = current.questions.size,
                percentage = percentage,
                timeTakenSeconds = timeTaken,
                performanceLevel = perfLevel,
                currentProfile = cachedProfile
            )

            val (pointsAwarded, unlockedBadges) = saveRes.getOrElse { 0 to emptyList() }
            _state.value = QuizEngineState.Completed(
                QuizSessionResult(
                    quiz = current.quiz,
                    totalQuestions = current.questions.size,
                    correctCount = correctCount,
                    incorrectCount = incorrectCount,
                    unansweredCount = unansweredCount,
                    score = earnedMarks,
                    totalMarks = totalMarks,
                    percentage = percentage,
                    pointsAwarded = pointsAwarded,
                    timeTakenSeconds = timeTaken,
                    performanceLevel = perfLevel,
                    newlyUnlockedAchievements = unlockedBadges,
                    reviewItems = reviewItems
                )
            )
        }
    }

    fun retryQuiz(latestProfile: UserProfile?) {
        val quiz = lastLoadedQuiz ?: return
        startQuiz(quiz, latestProfile ?: cachedProfile, preloadedQuestions)
    }

    fun resetToIdle() {
        timerJob?.cancel()
        hasSubmittedCurrentSession = false
        _state.value = QuizEngineState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
