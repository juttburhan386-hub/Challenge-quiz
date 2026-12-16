package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuizRepository
import com.example.data.SeedCatalog
import com.example.model.Question
import com.example.model.QuestionReviewItem
import com.example.model.QuestionType
import com.example.model.Quiz
import com.example.model.QuizPlayMode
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
        val playMode: QuizPlayMode,
        val questions: List<ShuffledQuestion>,
        val currentIndex: Int,
        val selections: Map<Int, Set<Int>>,
        val checkedInPractice: Set<Int>,
        val eliminatedOptions: Map<Int, Set<Int>>,
        val revealedHints: Map<Int, String>,
        val fiftyFiftyRemaining: Int,
        val hintsRemaining: Int,
        val currentCombo: Int,
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val elapsedSeconds: Int,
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
    private var lastQuestionLimit: Int? = null
    private var lastPlayMode: QuizPlayMode = QuizPlayMode.TIMED

    fun startQuiz(
        quiz: Quiz,
        currentProfile: UserProfile?,
        customQuestions: List<Question>? = null,
        questionLimit: Int? = null,
        playMode: QuizPlayMode = QuizPlayMode.TIMED
    ) {
        timerJob?.cancel()
        cachedProfile = currentProfile
        lastLoadedQuiz = quiz
        preloadedQuestions = customQuestions
        lastQuestionLimit = questionLimit
        lastPlayMode = playMode
        activeAttemptId = "att_${UUID.randomUUID().toString().take(12)}"
        hasSubmittedCurrentSession = false

        if (customQuestions != null) {
            if (customQuestions.isEmpty()) {
                _state.value = QuizEngineState.Error("No matching questions found for your selection.")
            } else {
                beginActiveSession(quiz, customQuestions, questionLimit, playMode)
            }
            return
        }

        _state.value = QuizEngineState.Loading
        viewModelScope.launch {
            val res = quizRepository.getQuestionsForQuiz(quiz.id)
            res.onSuccess { questions ->
                if (questions.isEmpty()) {
                    _state.value = QuizEngineState.Error("This quiz has no questions yet.")
                } else {
                    beginActiveSession(quiz, questions, questionLimit, playMode)
                }
            }.onFailure { err ->
                _state.value = QuizEngineState.Error(err.localizedMessage ?: "Failed to load quiz questions.")
            }
        }
    }

    private fun beginActiveSession(
        quiz: Quiz,
        rawQuestions: List<Question>,
        questionLimit: Int?,
        playMode: QuizPlayMode
    ) {
        val shuffledPool = rawQuestions.shuffled()
        val selectedPool = if (questionLimit != null && questionLimit > 0) {
            shuffledPool.take(questionLimit.coerceAtMost(shuffledPool.size))
        } else {
            shuffledPool
        }

        val randomized = selectedPool.map { q ->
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

        val scaledTotalSecs = (randomized.size * 45).coerceIn(90, 3600)
        val lifelinesPerQuiz = if (randomized.size >= 15) 3 else 2

        _state.value = QuizEngineState.Active(
            quiz = quiz.copy(
                questionCount = randomized.size.toLong(),
                totalMarks = randomized.sumOf { it.original.marks }.coerceAtLeast(10L)
            ),
            playMode = playMode,
            questions = randomized,
            currentIndex = 0,
            selections = emptyMap(),
            checkedInPractice = emptySet(),
            eliminatedOptions = emptyMap(),
            revealedHints = emptyMap(),
            fiftyFiftyRemaining = lifelinesPerQuiz,
            hintsRemaining = lifelinesPerQuiz,
            currentCombo = 0,
            remainingSeconds = scaledTotalSecs,
            totalSeconds = scaledTotalSecs,
            elapsedSeconds = 0,
            isPaused = false,
            isSubmitting = false
        )
        startClock()
    }

    private fun startClock() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _state.value as? QuizEngineState.Active ?: break
                if (current.isPaused || current.isSubmitting) continue
                val nextElapsed = current.elapsedSeconds + 1
                if (current.playMode == QuizPlayMode.PRACTICE) {
                    _state.value = current.copy(elapsedSeconds = nextElapsed)
                } else {
                    val next = current.remainingSeconds - 1
                    if (next <= 0) {
                        _state.value = current.copy(remainingSeconds = 0, elapsedSeconds = nextElapsed)
                        submitQuiz()
                        break
                    } else {
                        _state.value = current.copy(remainingSeconds = next, elapsedSeconds = nextElapsed)
                    }
                }
            }
        }
    }

    fun selectOption(optionIndex: Int) {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (current.isPaused || current.isSubmitting) return
        val qIdx = current.currentIndex
        val q = current.questions.getOrNull(qIdx) ?: return
        val eliminated = current.eliminatedOptions[qIdx].orEmpty()
        if (optionIndex in eliminated) return

        // In Practice Mode, once checked for single-answer questions, lock answer so learning feedback stays crisp
        if (current.playMode == QuizPlayMode.PRACTICE && qIdx in current.checkedInPractice) {
            return
        }

        val existing = current.selections[qIdx] ?: emptySet()
        val updatedSet = when (q.original.typeEnum()) {
            QuestionType.MULTI_SELECT -> {
                if (optionIndex in existing) existing - optionIndex else existing + optionIndex
            }
            QuestionType.MCQ, QuestionType.TRUE_FALSE -> setOf(optionIndex)
        }

        val newMap = current.selections.toMutableMap()
        if (updatedSet.isEmpty()) {
            newMap.remove(qIdx)
        } else {
            newMap[qIdx] = updatedSet
        }

        // Auto-check immediately in Practice mode for single-choice questions
        if (current.playMode == QuizPlayMode.PRACTICE && q.original.typeEnum() != QuestionType.MULTI_SELECT) {
            val isCorrect = updatedSet == q.shuffledCorrectIndices
            val nextCombo = if (isCorrect) current.currentCombo + 1 else 0
            _state.value = current.copy(
                selections = newMap,
                checkedInPractice = current.checkedInPractice + qIdx,
                currentCombo = nextCombo
            )
        } else {
            _state.value = current.copy(selections = newMap)
        }
    }

    fun checkCurrentPracticeAnswer() {
        val current = _state.value as? QuizEngineState.Active ?: return
        if (current.playMode != QuizPlayMode.PRACTICE) return
        val qIdx = current.currentIndex
        if (qIdx in current.checkedInPractice) return
        val q = current.questions.getOrNull(qIdx) ?: return
        val chosen = current.selections[qIdx] ?: emptySet()
        if (chosen.isEmpty()) return
        val isCorrect = chosen == q.shuffledCorrectIndices
        val nextCombo = if (isCorrect) current.currentCombo + 1 else 0
        _state.value = current.copy(
            checkedInPractice = current.checkedInPractice + qIdx,
            currentCombo = nextCombo
        )
    }

    fun useFiftyFifty(): Boolean {
        val current = _state.value as? QuizEngineState.Active ?: return false
        if (current.isPaused || current.isSubmitting || current.fiftyFiftyRemaining <= 0) return false
        val qIdx = current.currentIndex
        if (current.playMode == QuizPlayMode.PRACTICE && qIdx in current.checkedInPractice) return false
        if (!current.eliminatedOptions[qIdx].isNullOrEmpty()) return false

        val q = current.questions.getOrNull(qIdx) ?: return false
        if (q.original.typeEnum() == QuestionType.TRUE_FALSE || q.shuffledOptions.size < 4) return false

        val wrongIndices = q.shuffledOptions.indices
            .filter { it !in q.shuffledCorrectIndices }
            .shuffled()
        val toEliminate = wrongIndices.take((q.shuffledOptions.size - q.shuffledCorrectIndices.size).coerceAtMost(2)).toSet()
        if (toEliminate.isEmpty()) return false

        val updatedEliminated = current.eliminatedOptions.toMutableMap()
        updatedEliminated[qIdx] = toEliminate

        val updatedSelections = current.selections.toMutableMap()
        val existingSel = updatedSelections[qIdx]
        if (existingSel != null) {
            val cleaned = existingSel - toEliminate
            if (cleaned.isEmpty()) updatedSelections.remove(qIdx) else updatedSelections[qIdx] = cleaned
        }

        _state.value = current.copy(
            eliminatedOptions = updatedEliminated,
            selections = updatedSelections,
            fiftyFiftyRemaining = current.fiftyFiftyRemaining - 1
        )
        return true
    }

    fun useHint(): Boolean {
        val current = _state.value as? QuizEngineState.Active ?: return false
        if (current.isPaused || current.isSubmitting || current.hintsRemaining <= 0) return false
        val qIdx = current.currentIndex
        if (current.revealedHints.containsKey(qIdx)) return false
        val q = current.questions.getOrNull(qIdx) ?: return false

        val hintText = SeedCatalog.hintFor(q.original)
        val updatedHints = current.revealedHints.toMutableMap()
        updatedHints[qIdx] = hintText

        _state.value = current.copy(
            revealedHints = updatedHints,
            hintsRemaining = current.hintsRemaining - 1
        )
        return true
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
        val timeTaken = current.elapsedSeconds.coerceAtLeast(1)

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
        startQuiz(
            quiz = quiz,
            currentProfile = latestProfile ?: cachedProfile,
            customQuestions = preloadedQuestions,
            questionLimit = lastQuestionLimit,
            playMode = lastPlayMode
        )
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
