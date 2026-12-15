package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuizRepository
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Quiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminEditorState(
    val editingQuiz: Quiz = Quiz(),
    val questions: List<Question> = emptyList(),
    val isLoadingQuestions: Boolean = false,
    val isSaving: Boolean = false,
    val statusMessage: String? = null,
    val isError: Boolean = false
)

class AdminStudioViewModel(
    private val quizRepository: QuizRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _editorState = MutableStateFlow(AdminEditorState())
    val editorState: StateFlow<AdminEditorState> = _editorState.asStateFlow()

    fun startNewQuiz() {
        _editorState.value = AdminEditorState(
            editingQuiz = Quiz(
                id = "",
                creatorId = currentUserId,
                title = "",
                description = "",
                category = "General Knowledge",
                difficulty = Difficulty.MEDIUM.name,
                durationMinutes = 5,
                published = true,
                featured = false,
                dailyChallenge = false
            ),
            questions = listOf(
                Question(
                    id = "draft_q0",
                    prompt = "",
                    type = QuestionType.MCQ.name,
                    options = listOf("", "", "", ""),
                    correctIndices = listOf(0L),
                    explanation = "",
                    marks = 10L,
                    orderIndex = 0L
                )
            )
        )
    }

    fun loadQuizForEditing(quiz: Quiz) {
        _editorState.value = AdminEditorState(
            editingQuiz = quiz,
            isLoadingQuestions = true
        )
        viewModelScope.launch {
            val res = quizRepository.getQuestionsForQuiz(quiz.id)
            res.onSuccess { list ->
                _editorState.value = _editorState.value.copy(
                    questions = list.ifEmpty {
                        listOf(
                            Question(
                                id = "draft_q0",
                                type = QuestionType.MCQ.name,
                                options = listOf("", "", "", ""),
                                correctIndices = listOf(0L),
                                marks = 10L
                            )
                        )
                    },
                    isLoadingQuestions = false
                )
            }.onFailure { err ->
                _editorState.value = _editorState.value.copy(
                    isLoadingQuestions = false,
                    statusMessage = err.localizedMessage ?: "Could not load questions.",
                    isError = true
                )
            }
        }
    }

    fun updateQuizMetadata(transform: (Quiz) -> Quiz) {
        _editorState.value = _editorState.value.copy(
            editingQuiz = transform(_editorState.value.editingQuiz),
            statusMessage = null
        )
    }

    fun addQuestion(type: QuestionType = QuestionType.MCQ) {
        val current = _editorState.value.questions
        val newOptions = if (type == QuestionType.TRUE_FALSE) {
            listOf("True", "False")
        } else {
            listOf("", "", "", "")
        }
        val newQ = Question(
            id = "draft_q_${System.currentTimeMillis()}",
            type = type.name,
            options = newOptions,
            correctIndices = listOf(0L),
            marks = 10L,
            orderIndex = current.size.toLong()
        )
        _editorState.value = _editorState.value.copy(questions = current + newQ)
    }

    fun updateQuestion(index: Int, updated: Question) {
        val updatedList = _editorState.value.questions.mapIndexed { idx, q ->
            if (idx == index) updated else q
        }
        _editorState.value = _editorState.value.copy(questions = updatedList)
    }

    fun removeQuestion(index: Int) {
        val current = _editorState.value.questions
        if (current.size <= 1) return
        val updated = current.filterIndexed { i, _ -> i != index }
            .mapIndexed { i, q -> q.copy(orderIndex = i.toLong()) }
        _editorState.value = _editorState.value.copy(questions = updated)
    }

    fun saveQuiz(isAdmin: Boolean, onSuccess: () -> Unit = {}) {
        val state = _editorState.value
        val quiz = state.editingQuiz
        if (quiz.title.trim().length < 3) {
            _editorState.value = state.copy(statusMessage = "Title must be at least 3 characters.", isError = true)
            return
        }
        val validQuestions = state.questions.filter { q ->
            q.prompt.trim().length >= 3 && q.options.count { it.isNotBlank() } >= 2
        }
        if (validQuestions.isEmpty()) {
            _editorState.value = state.copy(
                statusMessage = "Add at least one complete question with valid options.",
                isError = true
            )
            return
        }

        viewModelScope.launch {
            _editorState.value = state.copy(isSaving = true, statusMessage = null, isError = false)
            val res = quizRepository.saveQuizWithQuestions(quiz, validQuestions, isAdmin)
            res.onSuccess {
                _editorState.value = _editorState.value.copy(
                    isSaving = false,
                    statusMessage = "Quiz saved and synced to Firestore!",
                    isError = false
                )
                onSuccess()
            }.onFailure { err ->
                _editorState.value = _editorState.value.copy(
                    isSaving = false,
                    statusMessage = err.localizedMessage ?: "Failed to save quiz.",
                    isError = true
                )
            }
        }
    }

    fun togglePublished(quiz: Quiz) {
        viewModelScope.launch {
            val res = quizRepository.toggleQuizPublished(quiz.id, !quiz.published)
            if (res.isFailure) {
                _editorState.value = _editorState.value.copy(
                    statusMessage = res.exceptionOrNull()?.localizedMessage ?: "Failed to update publish state.",
                    isError = true
                )
            }
        }
    }

    fun toggleFeatured(quiz: Quiz) {
        viewModelScope.launch {
            quizRepository.toggleQuizFeatured(quiz.id, !quiz.featured)
        }
    }

    fun deleteQuiz(quizId: String) {
        viewModelScope.launch {
            val res = quizRepository.deleteQuiz(quizId)
            _editorState.value = _editorState.value.copy(
                statusMessage = if (res.isSuccess) "Quiz deleted." else res.exceptionOrNull()?.localizedMessage,
                isError = res.isFailure
            )
        }
    }

    fun publishAnnouncement(title: String, body: String) {
        if (title.trim().length < 2 || body.trim().length < 2) {
            _editorState.value = _editorState.value.copy(
                statusMessage = "Announcement title and body are required.",
                isError = true
            )
            return
        }
        viewModelScope.launch {
            val res = quizRepository.publishAnnouncement(title, body)
            _editorState.value = _editorState.value.copy(
                statusMessage = if (res.isSuccess) "Announcement published!" else res.exceptionOrNull()?.localizedMessage,
                isError = res.isFailure
            )
        }
    }

    fun seedCuratedCatalog() {
        viewModelScope.launch {
            _editorState.value = _editorState.value.copy(isSaving = true)
            val res = quizRepository.seedCuratedCatalogToFirestore()
            res.onSuccess { added ->
                _editorState.value = _editorState.value.copy(
                    isSaving = false,
                    statusMessage = if (added > 0) "Synced $added curated quizzes to Firestore!" else "Catalog already up to date in Firestore.",
                    isError = false
                )
            }.onFailure { err ->
                _editorState.value = _editorState.value.copy(
                    isSaving = false,
                    statusMessage = err.localizedMessage ?: "Failed to seed catalog.",
                    isError = true
                )
            }
        }
    }
}
