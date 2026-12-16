package com.example.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        fun fromRaw(raw: String?): Difficulty =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

enum class QuestionType(val label: String) {
    MCQ("Multiple Choice"),
    TRUE_FALSE("True / False"),
    MULTI_SELECT("Multiple Select");

    companion object {
        fun fromRaw(raw: String?): QuestionType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MCQ
    }
}

enum class NotificationType {
    DAILY_CHALLENGE,
    NEW_QUIZ,
    ACHIEVEMENT,
    LEADERBOARD,
    STREAK;

    companion object {
        fun fromRaw(raw: String?): NotificationType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NEW_QUIZ
    }
}

enum class SortOption(val label: String) {
    MOST_POPULAR("Most Popular"),
    RECENTLY_ADDED("Recently Added"),
    HIGHEST_RATED("Highest Rated")
}

enum class QuizPlayMode(val label: String) {
    TIMED("Timed Challenge"),
    PRACTICE("Practice Mode")
}

data class QuizCategoryMeta(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color,
    val secondaryColor: Color
)

object QuizCategories {
    val ALL: List<QuizCategoryMeta> = listOf(
        QuizCategoryMeta(
            name = "General Knowledge",
            description = "World facts, trivia, culture, and everyday wonders.",
            icon = Icons.Rounded.Public,
            accentColor = Color(0xFF635BFF),
            secondaryColor = Color(0xFF8B5CF6)
        ),
        QuizCategoryMeta(
            name = "Science",
            description = "Scientific method, discoveries, space, and earth systems.",
            icon = Icons.Rounded.Science,
            accentColor = Color(0xFF06B6D4),
            secondaryColor = Color(0xFF3B82F6)
        ),
        QuizCategoryMeta(
            name = "Mathematics",
            description = "Algebra, geometry, probability, calculus, and number theory.",
            icon = Icons.Rounded.Calculate,
            accentColor = Color(0xFF8B5CF6),
            secondaryColor = Color(0xFFEC4899)
        ),
        QuizCategoryMeta(
            name = "Physics",
            description = "Mechanics, electromagnetism, thermodynamics, and quantum laws.",
            icon = Icons.Rounded.Bolt,
            accentColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFEF4444)
        ),
        QuizCategoryMeta(
            name = "Chemistry",
            description = "Periodic elements, molecular bonds, acids, and reactions.",
            icon = Icons.Rounded.AutoAwesome,
            accentColor = Color(0xFF10B981),
            secondaryColor = Color(0xFF06B6D4)
        ),
        QuizCategoryMeta(
            name = "Biology",
            description = "Genetics, cellular biology, ecology, and human anatomy.",
            icon = Icons.Rounded.Biotech,
            accentColor = Color(0xFF22C55E),
            secondaryColor = Color(0xFF14B8A6)
        ),
        QuizCategoryMeta(
            name = "Computer Science",
            description = "Algorithms, data structures, operating systems, and networks.",
            icon = Icons.Rounded.Computer,
            accentColor = Color(0xFF3B82F6),
            secondaryColor = Color(0xFF635BFF)
        ),
        QuizCategoryMeta(
            name = "English Grammar",
            description = "Syntax, punctuation, vocabulary, idioms, and comprehension.",
            icon = Icons.Rounded.Spellcheck,
            accentColor = Color(0xFFEC4899),
            secondaryColor = Color(0xFF8B5CF6)
        ),
        QuizCategoryMeta(
            name = "History",
            description = "Ancient civilizations, revolutions, empires, and modern milestones.",
            icon = Icons.Rounded.AccountBalance,
            accentColor = Color(0xFFD97706),
            secondaryColor = Color(0xFFB45309)
        ),
        QuizCategoryMeta(
            name = "Geography",
            description = "Capitals, continents, oceans, climate zones, and landforms.",
            icon = Icons.Rounded.Terrain,
            accentColor = Color(0xFF0D9488),
            secondaryColor = Color(0xFF22C55E)
        ),
        QuizCategoryMeta(
            name = "Islamic Studies",
            description = "Seerah, Islamic history, jurisprudence basics, and heritage.",
            icon = Icons.Rounded.WorkspacePremium,
            accentColor = Color(0xFF059669),
            secondaryColor = Color(0xFF10B981)
        ),
        QuizCategoryMeta(
            name = "Technology",
            description = "AI, cloud computing, hardware, cybersecurity, and innovation.",
            icon = Icons.Rounded.Memory,
            accentColor = Color(0xFF0EA5E9),
            secondaryColor = Color(0xFF635BFF)
        ),
        QuizCategoryMeta(
            name = "Sports",
            description = "Olympics, football, cricket, athletics, and championship records.",
            icon = Icons.Rounded.SportsSoccer,
            accentColor = Color(0xFFEF4444),
            secondaryColor = Color(0xFFF97316)
        ),
        QuizCategoryMeta(
            name = "Programming",
            description = "Kotlin, Python, TypeScript, OOP, SQL, and software patterns.",
            icon = Icons.Rounded.Code,
            accentColor = Color(0xFF7C3AED),
            secondaryColor = Color(0xFF06B6D4)
        ),
        QuizCategoryMeta(
            name = "Current Affairs",
            description = "Global diplomacy, economics, climate initiatives, and world events.",
            icon = Icons.Rounded.Newspaper,
            accentColor = Color(0xFF4F46E5),
            secondaryColor = Color(0xFF06B6D4)
        )
    )

    fun metaFor(categoryName: String): QuizCategoryMeta =
        ALL.firstOrNull { it.name.equals(categoryName, ignoreCase = true) } ?: ALL.first()
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val targetProgress: Int
)

object AchievementsCatalog {
    val ALL = listOf(
        AchievementDef("first_quiz", "First Quiz", "Complete your very first quiz", 1),
        AchievementDef("quiz_master", "Quiz Master", "Accumulate 1,000+ total points", 1000),
        AchievementDef("perfect_score", "Perfect Score", "Score 100% on any quiz", 100),
        AchievementDef("ten_quizzes", "10 Quizzes Completed", "Finish 10 quizzes across any topics", 10),
        AchievementDef("seven_day_streak", "7-Day Learning Streak", "Study for 7 days in a row", 7),
        AchievementDef("science_expert", "Science Expert", "Score 80%+ in Science, Physics, Chemistry, or Biology", 80)
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val bio: String = "",
    val photoUrl: String? = null,
    val totalPoints: Long = 0L,
    val quizzesAttempted: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val bestScore: Long = 0L,
    val averageScore: Double = 0.0,
    val currentStreak: Long = 0L,
    val longestStreak: Long = 0L,
    val lastQuizDate: String? = null,
    val completedCategories: List<String> = emptyList(),
    val unlockedAchievements: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val avatarUrl: String? = null,
    val totalPoints: Long = 0L,
    val quizzesCompleted: Long = 0L,
    val currentStreak: Long = 0L,
    val bestScore: Long = 0L,
    val badgesCount: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Quiz(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "General Knowledge",
    val difficulty: String = Difficulty.MEDIUM.name,
    val durationMinutes: Long = 5L,
    val totalMarks: Long = 50L,
    val questionCount: Long = 0L,
    val published: Boolean = true,
    val featured: Boolean = false,
    val dailyChallenge: Boolean = false,
    val aiGenerated: Boolean = false,
    val playCount: Long = 0L,
    val ratingAvg: Double = 4.8,
    val ratingCount: Long = 0L,
    val thumbnailUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val builtIn: Boolean = false
) {
    fun difficultyEnum(): Difficulty = Difficulty.fromRaw(difficulty)
}

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val quizId: String = "",
    val creatorId: String = "",
    val published: Boolean = true,
    val prompt: String = "",
    val type: String = QuestionType.MCQ.name,
    val options: List<String> = emptyList(),
    val correctIndices: List<Long> = emptyList(),
    val explanation: String = "",
    val marks: Long = 10L,
    val orderIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun typeEnum(): QuestionType = QuestionType.fromRaw(type)
    fun correctIndexSet(): Set<Int> = correctIndices.map { it.toInt() }.toSet()
}

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val category: String = "",
    val difficulty: String = Difficulty.MEDIUM.name,
    val score: Long = 0L,
    val totalMarks: Long = 100L,
    val correctCount: Long = 0L,
    val incorrectCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val totalQuestions: Long = 0L,
    val percentage: Long = 0L,
    val timeTakenSeconds: Long = 0L,
    val performanceLevel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.NEW_QUIZ.name,
    val read: Boolean = false,
    val actionQuizId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun typeEnum(): NotificationType = NotificationType.fromRaw(type)
}

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val authorId: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class QuestionReviewItem(
    val question: Question,
    val selectedIndices: Set<Int>,
    val correctIndices: Set<Int>,
    val isCorrect: Boolean,
    val isUnanswered: Boolean
)

data class QuizSessionResult(
    val quiz: Quiz,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val unansweredCount: Int,
    val score: Int,
    val totalMarks: Int,
    val percentage: Int,
    val pointsAwarded: Int,
    val timeTakenSeconds: Int,
    val performanceLevel: String,
    val newlyUnlockedAchievements: List<AchievementDef>,
    val reviewItems: List<QuestionReviewItem>
)

fun performanceLevelFor(percentage: Int): String = when {
    percentage >= 90 -> "Excellent!"
    percentage >= 75 -> "Very Good!"
    percentage >= 50 -> "Good!"
    else -> "Keep Practicing!"
}
