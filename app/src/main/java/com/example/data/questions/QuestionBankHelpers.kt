package com.example.data.questions

import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType

data class BankQuestionEntry(
    val question: Question,
    val difficulty: Difficulty = Difficulty.MEDIUM
)

internal fun qb(
    quizId: String,
    idx: Int,
    prompt: String,
    type: QuestionType,
    options: List<String>,
    correct: List<Int>,
    explanation: String,
    difficulty: Difficulty = Difficulty.MEDIUM,
    marks: Long = 10L
): BankQuestionEntry = BankQuestionEntry(
    question = Question(
        id = "${quizId}_q$idx",
        quizId = quizId,
        creatorId = "quizmaster_system",
        published = true,
        prompt = prompt,
        type = type.name,
        options = options,
        correctIndices = correct.map { it.toLong() },
        explanation = explanation,
        marks = marks,
        orderIndex = idx.toLong()
    ),
    difficulty = difficulty
)
