package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiQuizRepository
import com.example.data.QuizRepository
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.Quiz
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AiGeneratorState {
    data object Idle : AiGeneratorState
    data class Generating(val charsReceived: Int) : AiGeneratorState
    data class ReviewDraft(
        val quiz: Quiz,
        val questions: List<Question>,
        val isSaving: Boolean = false,
        val savedMessage: String? = null
    ) : AiGeneratorState

    data class Error(val message: String) : AiGeneratorState
}

class AiGeneratorViewModel(
    private val aiRepository: AiQuizRepository,
    private val quizRepository: QuizRepository,
    private val currentUserId: String,
    private val creatorName: String,
    private val isAdmin: Boolean
) : ViewModel() {

    companion object {
        private const val TAG = "AiGeneratorVM"
    }

    private val _state = MutableStateFlow<AiGeneratorState>(AiGeneratorState.Idle)
    val state: StateFlow<AiGeneratorState> = _state.asStateFlow()

    fun generateQuiz(
        topic: String,
        category: String,
        difficulty: Difficulty,
        questionCount: Int,
        questionMode: String
    ) {
        if (topic.trim().length < 2) {
            _state.value = AiGeneratorState.Error("Please enter a topic of at least 2 characters.")
            return
        }
        viewModelScope.launch {
            _state.value = AiGeneratorState.Generating(0)
            try {
                val draft = aiRepository.generateQuiz(
                    topic = topic,
                    category = category,
                    difficulty = difficulty,
                    questionCount = questionCount,
                    questionMode = questionMode,
                    creatorId = currentUserId,
                    creatorName = creatorName,
                    onStreamProgress = { chars ->
                        _state.value = AiGeneratorState.Generating(chars)
                    }
                )
                _state.value = AiGeneratorState.ReviewDraft(
                    quiz = draft.quiz,
                    questions = draft.questions
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI quiz generation timed out after fallback", e)
                _state.value = AiGeneratorState.Error("AI generation timed out. Please try fewer questions or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI quiz generation failed", e)
                _state.value = AiGeneratorState.Error(
                    e.localizedMessage ?: "Failed to generate quiz. Please check your connection and try again."
                )
            }
        }
    }

    fun updateDraftTitle(newTitle: String) {
        val current = _state.value as? AiGeneratorState.ReviewDraft ?: return
        _state.value = current.copy(quiz = current.quiz.copy(title = newTitle))
    }

    fun removeDraftQuestion(index: Int) {
        val current = _state.value as? AiGeneratorState.ReviewDraft ?: return
        if (current.questions.size <= 1) return
        val updated = current.questions.filterIndexed { i, _ -> i != index }
            .mapIndexed { i, q -> q.copy(orderIndex = i.toLong()) }
        _state.value = current.copy(
            quiz = current.quiz.copy(
                questionCount = updated.size.toLong(),
                totalMarks = updated.sumOf { it.marks }
            ),
            questions = updated
        )
    }

    fun updateDraftQuestion(index: Int, updatedQuestion: Question) {
        val current = _state.value as? AiGeneratorState.ReviewDraft ?: return
        val updatedList = current.questions.mapIndexed { i, q ->
            if (i == index) updatedQuestion else q
        }
        _state.value = current.copy(questions = updatedList)
    }

    fun saveAndPublishDraft(publishPublicly: Boolean, onSaved: (Quiz, List<Question>) -> Unit = { _, _ -> }) {
        val current = _state.value as? AiGeneratorState.ReviewDraft ?: return
        if (current.quiz.title.trim().length < 3) {
            _state.value = current.copy(savedMessage = "Quiz title must be at least 3 characters.")
            return
        }
        viewModelScope.launch {
            _state.value = current.copy(isSaving = true, savedMessage = null)
            val quizToSave = current.quiz.copy(published = publishPublicly)
            val res = quizRepository.saveQuizWithQuestions(
                quiz = quizToSave,
                questions = current.questions,
                isAdmin = isAdmin
            )
            res.onSuccess { savedId ->
                val savedQuiz = quizToSave.copy(id = savedId)
                _state.value = current.copy(
                    quiz = savedQuiz,
                    isSaving = false,
                    savedMessage = if (publishPublicly) "Published to QuizMaster catalog!" else "Saved to My Quizzes!"
                )
                onSaved(savedQuiz, current.questions)
            }.onFailure { err ->
                _state.value = current.copy(
                    isSaving = false,
                    savedMessage = err.localizedMessage ?: "Failed to save quiz."
                )
            }
        }
    }

    fun reset() {
        _state.value = AiGeneratorState.Idle
    }
}
