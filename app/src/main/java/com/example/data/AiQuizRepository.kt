package com.example.data

import android.util.Log
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Quiz
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

class AiQuizRepository {

    companion object {
        private const val TAG = "AiQuizRepository"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "quizTitle" to Schema.string(description = "A concise, engaging educational quiz title"),
            "quizDescription" to Schema.string(description = "A 1-2 sentence summary of what the quiz tests"),
            "questions" to Schema.array(
                description = "List of quiz questions",
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear, unambiguous question text"),
                        "type" to Schema.enumeration(
                            values = listOf("MCQ", "TRUE_FALSE"),
                            description = "Question format: MCQ (4 options) or TRUE_FALSE (2 options: True, False)"
                        ),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Answer options (4 options for MCQ, or ['True', 'False'] for TRUE_FALSE)"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index of the single correct option"),
                        "explanation" to Schema.string(description = "Concise educational explanation of why the answer is correct")
                    )
                )
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are an expert educational assessment designer for QuizMaster Pro. " +
                "Generate accurate, clear, unambiguous questions with well-written distractors and factual explanations. " +
                "For MCQ questions, always provide exactly 4 distinct options and a valid zero-based correctIndex (0..3). " +
                "For TRUE_FALSE questions, always provide exactly 2 options: [\"True\", \"False\"] and correctIndex 0 or 1."
        )
    }

    private fun quizConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = quizConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = quizConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    data class GeneratedQuizDraft(
        val quiz: Quiz,
        val questions: List<Question>
    )

    suspend fun generateQuiz(
        topic: String,
        category: String,
        difficulty: Difficulty,
        questionCount: Int,
        questionMode: String,
        creatorId: String,
        creatorName: String,
        onStreamProgress: (Int) -> Unit = {}
    ): GeneratedQuizDraft {
        val cleanTopic = topic.trim()
        require(cleanTopic.length >= 2) { "Please enter a topic of at least 2 characters." }
        val clampedCount = questionCount.coerceIn(3, 15)

        val formatInstruction = when (questionMode) {
            "MCQ" -> "Generate strictly MCQ questions with 4 options each."
            "TRUE_FALSE" -> "Generate strictly TRUE_FALSE questions with options ['True', 'False']."
            else -> "Generate a balanced mix of MCQ (4 options) and TRUE_FALSE (2 options) questions."
        }

        val prompt = """
            Create an educational quiz on the topic: "$cleanTopic".
            Subject category: $category.
            Difficulty level: ${difficulty.label}.
            Number of questions: $clampedCount.
            $formatInstruction
            Ensure every question has a verified correct answer, distinct options, and a helpful explanation.
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamProgress(buffer.length)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }

        val root = JSONObject(jsonString)
        val quizTitle = root.optString("quizTitle", "$cleanTopic Quiz").trim().ifBlank { "$cleanTopic Quiz" }.take(120)
        val quizDesc = root.optString("quizDescription", "AI-generated $category quiz on $cleanTopic.")
            .trim()
            .ifBlank { "AI-generated $category quiz on $cleanTopic." }
            .take(580)

        val rawArray = root.optJSONArray("questions")
            ?: throw IllegalStateException("AI response did not include any questions.")

        val draftQuizId = "ai_${UUID.randomUUID().toString().take(10)}"
        val validatedQuestions = mutableListOf<Question>()

        for (i in 0 until rawArray.length()) {
            val obj = rawArray.optJSONObject(i) ?: continue
            val qPrompt = obj.optString("prompt", "").trim()
            val qTypeRaw = obj.optString("type", "MCQ").trim().uppercase()
            val qType = if (qTypeRaw == "TRUE_FALSE") QuestionType.TRUE_FALSE else QuestionType.MCQ
            val optionsJson = obj.optJSONArray("options")
            val rawOptions = if (optionsJson != null) {
                (0 until optionsJson.length()).mapNotNull { idx ->
                    optionsJson.optString(idx, "").trim().takeIf { it.isNotEmpty() }
                }
            } else {
                emptyList()
            }

            val finalOptions = when (qType) {
                QuestionType.TRUE_FALSE -> listOf("True", "False")
                else -> rawOptions.distinct().take(4)
            }

            if (qPrompt.length < 3 || finalOptions.size < 2) continue
            if (qType == QuestionType.MCQ && finalOptions.size < 4) continue

            val rawCorrectIdx = obj.optInt("correctIndex", 0)
            if (rawCorrectIdx !in finalOptions.indices) continue

            val explanation = obj.optString("explanation", "").trim()
                .ifBlank { "Correct answer: ${finalOptions[rawCorrectIdx]}" }

            validatedQuestions.add(
                Question(
                    id = "${draftQuizId}_q${validatedQuestions.size}",
                    quizId = draftQuizId,
                    creatorId = creatorId,
                    published = true,
                    prompt = qPrompt.take(780),
                    type = qType.name,
                    options = finalOptions,
                    correctIndices = listOf(rawCorrectIdx.toLong()),
                    explanation = explanation.take(1180),
                    marks = 10L,
                    orderIndex = validatedQuestions.size.toLong()
                )
            )
        }

        if (validatedQuestions.isEmpty()) {
            throw IllegalStateException("Generated questions did not pass quality validation. Please try a clearer topic.")
        }

        val durationMinutes = ((validatedQuestions.size * 60) / 60).coerceAtLeast(3).toLong()
        val draftQuiz = Quiz(
            id = draftQuizId,
            creatorId = creatorId,
            creatorName = creatorName.ifBlank { "AI Studio" },
            title = quizTitle,
            description = quizDesc,
            category = category,
            difficulty = difficulty.name,
            durationMinutes = durationMinutes,
            totalMarks = validatedQuestions.sumOf { it.marks },
            questionCount = validatedQuestions.size.toLong(),
            published = true,
            featured = false,
            dailyChallenge = false,
            aiGenerated = true
        )

        return GeneratedQuizDraft(quiz = draftQuiz, questions = validatedQuestions)
    }
}
