package com.example

import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.data.SeedCatalog
import com.example.firebase.formatAuthError
import com.example.model.Difficulty
import com.example.model.QuestionType
import com.example.model.QuizCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `formatAuthError returns actionable messages for credential failures`() {
        val noCredMsg = formatAuthError(NoCredentialException("No credentials"))
        assertTrue(noCredMsg.contains("Google account", ignoreCase = true))

        val providerMsg = formatAuthError(GetCredentialProviderConfigurationException("Missing provider"))
        assertTrue(providerMsg.contains("Google Play Services", ignoreCase = true))

        val genericMsg = formatAuthError(IllegalStateException("Unexpected error"))
        assertEquals("Unexpected error", genericMsg)
    }

    @Test
    fun `seedCatalog contains 15 categories with 22 valid unique questions each`() {
        assertEquals(15, SeedCatalog.curatedBundles.size)
        assertTrue("Expected >= 330 questions", SeedCatalog.totalCuratedQuestionsCount >= 330)

        val seenIds = mutableSetOf<String>()
        QuizCategories.ALL.forEach { category ->
            val count = SeedCatalog.questionCountForCategory(category.name)
            assertTrue("Category ${category.name} had only $count questions", count >= 22)
        }

        SeedCatalog.curatedBundles.forEach { bundle ->
            assertEquals(bundle.entries.size.toLong(), bundle.quiz.questionCount)
            bundle.entries.forEach { entry ->
                val q = entry.question
                assertTrue("Duplicate question id: ${q.id}", seenIds.add(q.id))
                assertTrue("Blank prompt in ${q.id}", q.prompt.isNotBlank())
                assertTrue("Too few options in ${q.id}", q.options.size >= 2)
                assertTrue("Blank option in ${q.id}", q.options.all { it.isNotBlank() })
                assertTrue("No correct answer in ${q.id}", q.correctIndices.isNotEmpty())
                assertTrue(
                    "Invalid correctIndices in ${q.id}",
                    q.correctIndices.all { idx -> idx in q.options.indices }
                )
                assertTrue("Blank explanation in ${q.id}", q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun `queryBankQuestions filters accurately by category, difficulty, and type`() {
        val scienceHard = SeedCatalog.queryBankQuestions(
            categories = setOf("Science"),
            difficulty = Difficulty.HARD
        )
        assertTrue(scienceHard.isNotEmpty())
        assertTrue(scienceHard.all { SeedCatalog.allEntriesById[it.id]?.difficulty == Difficulty.HARD })

        val trueFalsePool = SeedCatalog.queryBankQuestions(
            categories = setOf("History", "Geography"),
            questionType = QuestionType.TRUE_FALSE
        )
        assertTrue(trueFalsePool.isNotEmpty())
        assertTrue(trueFalsePool.all { it.typeEnum() == QuestionType.TRUE_FALSE })
    }
}
