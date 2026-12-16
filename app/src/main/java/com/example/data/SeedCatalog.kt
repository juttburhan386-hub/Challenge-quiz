package com.example.data

import com.example.data.questions.BankQuestionEntry
import com.example.data.questions.QuestionsChemBioEnglish
import com.example.data.questions.QuestionsGeneralHistoryGeo
import com.example.data.questions.QuestionsIslamicSportsCurrent
import com.example.data.questions.QuestionsScienceMathPhysics
import com.example.data.questions.QuestionsTechCsProg
import com.example.model.Difficulty
import com.example.model.Question
import com.example.model.QuestionType
import com.example.model.Quiz

object SeedCatalog {

    data class CuratedBundle(
        val quiz: Quiz,
        val entries: List<BankQuestionEntry>
    ) {
        val questions: List<Question> get() = entries.map { it.question }
    }

    private fun buildQuiz(
        id: String,
        title: String,
        description: String,
        category: String,
        difficulty: Difficulty,
        entries: List<BankQuestionEntry>,
        featured: Boolean = false,
        dailyChallenge: Boolean = false,
        playCount: Long = 800L,
        ratingAvg: Double = 4.8,
        ratingCount: Long = 160L
    ): CuratedBundle {
        val count = entries.size
        val duration = ((count * 45) / 60).coerceIn(8, 25).toLong()
        return CuratedBundle(
            quiz = Quiz(
                id = id,
                creatorId = "quizmaster_system",
                creatorName = "QuizMaster Editorial",
                title = title,
                description = description,
                category = category,
                difficulty = difficulty.name,
                durationMinutes = duration,
                totalMarks = count * 10L,
                questionCount = count.toLong(),
                published = true,
                featured = featured,
                dailyChallenge = dailyChallenge,
                aiGenerated = false,
                playCount = playCount,
                ratingAvg = ratingAvg,
                ratingCount = ratingCount,
                builtIn = true
            ),
            entries = entries
        )
    }

    val curatedBundles: List<CuratedBundle> by lazy {
        listOf(
            buildQuiz(
                id = "curated_gk_world",
                title = "Global Mastery Challenge",
                description = "World landmarks, discoveries, Nobel facts, culture, and everyday wonders.",
                category = "General Knowledge",
                difficulty = Difficulty.MEDIUM,
                entries = QuestionsGeneralHistoryGeo.generalKnowledge,
                featured = true,
                dailyChallenge = true,
                playCount = 1580,
                ratingAvg = 4.9,
                ratingCount = 340
            ),
            buildQuiz(
                id = "curated_science_essentials",
                title = "Frontiers of Modern Science",
                description = "Astronomy, space telescopes, atmospheric physics, and Earth breakthroughs.",
                category = "Science",
                difficulty = Difficulty.EASY,
                entries = QuestionsScienceMathPhysics.science,
                featured = true,
                playCount = 1240,
                ratingAvg = 4.8,
                ratingCount = 260
            ),
            buildQuiz(
                id = "curated_math_olympiad",
                title = "Applied Algebra & Number Puzzles",
                description = "Primes, sequences, calculus, geometry, matrices, and probability.",
                category = "Mathematics",
                difficulty = Difficulty.MEDIUM,
                entries = QuestionsScienceMathPhysics.mathematics,
                playCount = 1090,
                ratingAvg = 4.8,
                ratingCount = 215
            ),
            buildQuiz(
                id = "curated_physics_laws",
                title = "Classical & Quantum Mechanics",
                description = "Newton's laws, relativity, electromagnetism, optics, and thermodynamics.",
                category = "Physics",
                difficulty = Difficulty.HARD,
                entries = QuestionsScienceMathPhysics.physics,
                featured = true,
                playCount = 980,
                ratingAvg = 4.9,
                ratingCount = 205
            ),
            buildQuiz(
                id = "curated_chemistry_atoms",
                title = "Periodic Table & Molecular Bonds",
                description = "Atomic theory, stoichiometry, organic chemistry, redox, and pH scales.",
                category = "Chemistry",
                difficulty = Difficulty.MEDIUM,
                entries = QuestionsChemBioEnglish.chemistry,
                playCount = 870,
                ratingAvg = 4.7,
                ratingCount = 178
            ),
            buildQuiz(
                id = "curated_biology_life",
                title = "Genetics & Cellular Biology",
                description = "DNA, mitochondria, photosynthesis, CRISPR, and human physiology.",
                category = "Biology",
                difficulty = Difficulty.EASY,
                entries = QuestionsChemBioEnglish.biology,
                playCount = 960,
                ratingAvg = 4.8,
                ratingCount = 192
            ),
            buildQuiz(
                id = "curated_cs_algorithms",
                title = "Algorithms & Systems Architecture",
                description = "Big-O complexity, trees, OS scheduling, ACID databases, and networking.",
                category = "Computer Science",
                difficulty = Difficulty.HARD,
                entries = QuestionsTechCsProg.computerScience,
                featured = true,
                playCount = 1320,
                ratingAvg = 4.9,
                ratingCount = 280
            ),
            buildQuiz(
                id = "curated_english_grammar",
                title = "Precision English & Rhetoric",
                description = "Clauses, modifiers, idioms, punctuation mastery, and advanced vocabulary.",
                category = "English Grammar",
                difficulty = Difficulty.EASY,
                entries = QuestionsChemBioEnglish.englishGrammar,
                playCount = 830,
                ratingAvg = 4.7,
                ratingCount = 154
            ),
            buildQuiz(
                id = "curated_history_civilizations",
                title = "Turning Points in World History",
                description = "Ancient Mesopotamia, Golden Age scholarship, empires, and space milestones.",
                category = "History",
                difficulty = Difficulty.MEDIUM,
                entries = QuestionsGeneralHistoryGeo.history,
                playCount = 910,
                ratingAvg = 4.8,
                ratingCount = 185
            ),
            buildQuiz(
                id = "curated_geography_atlas",
                title = "World Atlas & Earth Landforms",
                description = "Capitals, straits, plateaus, tectonic arcs, oceans, and borders.",
                category = "Geography",
                difficulty = Difficulty.EASY,
                entries = QuestionsGeneralHistoryGeo.geography,
                playCount = 790,
                ratingAvg = 4.7,
                ratingCount = 148
            ),
            buildQuiz(
                id = "curated_islamic_studies",
                title = "Pillars, Seerah & Islamic Heritage",
                description = "Five Pillars, Quranic history, classical scholars, and Islamic heritage.",
                category = "Islamic Studies",
                difficulty = Difficulty.EASY,
                entries = QuestionsIslamicSportsCurrent.islamicStudies,
                featured = true,
                playCount = 1190,
                ratingAvg = 4.9,
                ratingCount = 270
            ),
            buildQuiz(
                id = "curated_tech_cloud_ai",
                title = "Cloud, Security & Modern Tech",
                description = "TLS encryption, Kubernetes, mobile sandboxing, hashing, and networking.",
                category = "Technology",
                difficulty = Difficulty.MEDIUM,
                entries = QuestionsTechCsProg.technology,
                playCount = 1060,
                ratingAvg = 4.8,
                ratingCount = 210
            ),
            buildQuiz(
                id = "curated_sports_champions",
                title = "Olympic & World Sports Trivia",
                description = "World Cups, cricket records, tennis Grand Slams, athletics, and rules.",
                category = "Sports",
                difficulty = Difficulty.EASY,
                entries = QuestionsIslamicSportsCurrent.sports,
                playCount = 880,
                ratingAvg = 4.7,
                ratingCount = 175
            ),
            buildQuiz(
                id = "curated_programming_kotlin",
                title = "Kotlin, Compose & Clean Code",
                description = "Coroutines, Jetpack Compose state, SQL, SOLID principles, and patterns.",
                category = "Programming",
                difficulty = Difficulty.HARD,
                entries = QuestionsTechCsProg.programming,
                featured = true,
                playCount = 1280,
                ratingAvg = 4.9,
                ratingCount = 265
            ),
            buildQuiz(
                id = "curated_current_affairs",
                title = "Global Affairs & Sustainability",
                description = "Global institutions, SDGs, net-zero climate policy, and economics.",
                category = "Current Affairs",
                difficulty = Difficulty.MEDIUM,
                entries = QuestionsIslamicSportsCurrent.currentAffairs,
                playCount = 850,
                ratingAvg = 4.8,
                ratingCount = 162
            )
        )
    }

    val curatedQuizzes: List<Quiz> by lazy { curatedBundles.map { it.quiz } }

    val allEntriesById: Map<String, BankQuestionEntry> by lazy {
        curatedBundles.flatMap { it.entries }.associateBy { it.question.id }
    }

    val totalCuratedQuestionsCount: Int by lazy {
        curatedBundles.sumOf { it.entries.size }
    }

    fun questionsFor(quizId: String): List<Question>? =
        curatedBundles.firstOrNull { it.quiz.id == quizId }?.questions

    fun questionCountForCategory(category: String): Int =
        curatedBundles.filter { it.quiz.category.equals(category, ignoreCase = true) }
            .sumOf { it.entries.size }

    fun queryBankQuestions(
        categories: Set<String> = emptySet(),
        difficulty: Difficulty? = null,
        questionType: QuestionType? = null
    ): List<Question> {
        return curatedBundles
            .filter { categories.isEmpty() || categories.any { c -> c.equals(it.quiz.category, ignoreCase = true) } }
            .flatMap { it.entries }
            .filter { entry ->
                val matchesDiff = difficulty == null || entry.difficulty == difficulty
                val matchesType = questionType == null || entry.question.typeEnum() == questionType
                matchesDiff && matchesType
            }
            .map { it.question }
    }

    fun questionsByIds(ids: Set<String>): List<Question> =
        ids.mapNotNull { allEntriesById[it]?.question }

    fun hintFor(question: Question): String {
        val qType = question.typeEnum()
        if (qType == QuestionType.MULTI_SELECT) {
            return "Select ${question.correctIndices.size} correct option(s). Eliminate obviously unrelated choices first."
        }
        val firstSentence = question.explanation.substringBefore('.').trim()
        val keywords = firstSentence.split(' ')
            .filter { it.length > 4 && it[0].isUpperCase() }
            .distinct()
            .take(2)
        return when {
            qType == QuestionType.TRUE_FALSE ->
                "Think carefully about standard scientific or historical definitions rather than common myths."
            keywords.isNotEmpty() ->
                "Key clue involves concept/term starting with '${keywords.first().take(2)}...'."
            else ->
                "Look closely at the exact unit, condition, or definition named in the question."
        }
    }
}
