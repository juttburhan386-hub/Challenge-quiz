package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AchievementDef
import com.example.model.AchievementsCatalog
import com.example.model.Announcement
import com.example.model.AppNotification
import com.example.model.LeaderboardEntry
import com.example.model.NotificationType
import com.example.model.Question
import com.example.model.Quiz
import com.example.model.QuizAttempt
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class QuizRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val TAG = "QuizRepository"
        private const val BOOTSTRAPPED_ADMIN_EMAIL = "juttburhan386@gmail.com"
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun todayDateString(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.isEmailVerified && user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Admin lookup failed (normal for standard users): ${e.message}")
            false
        }
    }

    suspend fun ensureUserProfileInitialized(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val displayName = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: "Scholar"
            val photoUrl = user.photoUrl?.toString()?.take(590)

            if (!snap.exists()) {
                val userMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName.take(80),
                    "totalPoints" to 0L,
                    "quizzesAttempted" to 0L,
                    "quizzesCompleted" to 0L,
                    "bestScore" to 0L,
                    "averageScore" to 0.0,
                    "currentStreak" to 0L,
                    "longestStreak" to 0L,
                    "completedCategories" to emptyList<String>(),
                    "unlockedAchievements" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                user.email?.takeIf { it.isNotBlank() }?.let { userMap["email"] = it.take(160) }
                photoUrl?.let { userMap["photoUrl"] = it }
                userRef.set(userMap).await()

                val lbRef = db.collection("leaderboard").document(uid)
                val lbMap = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "username" to displayName.take(80),
                    "totalPoints" to 0L,
                    "quizzesCompleted" to 0L,
                    "currentStreak" to 0L,
                    "bestScore" to 0L,
                    "badgesCount" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                photoUrl?.let { lbMap["avatarUrl"] = it }
                lbRef.set(lbMap).await()

                createWelcomeNotifications(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    private suspend fun createWelcomeNotifications(uid: String) {
        try {
            val welcomeId = "welcome_${uid.take(16)}"
            val dailyId = "daily_${todayDateString()}"
            val batch = db.batch()
            val notifCol = db.collection("users").document(uid).collection("notifications")

            batch.set(
                notifCol.document(welcomeId),
                mapOf(
                    "userId" to uid,
                    "title" to "Welcome to QuizMaster Pro!",
                    "message" to "Explore 15 subjects with 330+ curated questions, pick how many questions to play, and climb the global leaderboard!",
                    "type" to NotificationType.NEW_QUIZ.name,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notifCol.document(dailyId),
                mapOf(
                    "userId" to uid,
                    "title" to "Today's Daily Quiz Challenge",
                    "message" to "Play 'Global Mastery Challenge' to start or extend your learning streak!",
                    "type" to NotificationType.DAILY_CHALLENGE.name,
                    "read" to false,
                    "actionQuizId" to "curated_gk_world",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Welcome notifications skipped: ${e.message}")
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserProfile(
        uid: String,
        displayName: String,
        bio: String,
        photoUrl: String?
    ): Result<Unit> {
        val cleanName = displayName.trim().take(80)
        val cleanBio = bio.trim().take(300)
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty."))
        }
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val userUpdate = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "bio" to cleanBio,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!photoUrl.isNullOrBlank()) {
                userUpdate["photoUrl"] = photoUrl.take(590)
            }
            db.collection("users").document(uid).update(userUpdate).await()

            val lbUpdate = mutableMapOf<String, Any>(
                "username" to cleanName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!photoUrl.isNullOrBlank()) {
                lbUpdate["avatarUrl"] = photoUrl.take(590)
            }
            db.collection("leaderboard").document(uid).update(lbUpdate).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeQuizzes(uid: String, isAdmin: Boolean): Flow<List<Quiz>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        if (isAdmin) {
            emitAll(
                db.collection("quizzes")
                    .snapshots()
                    .map { snap ->
                        val remote = snap.toObjects(Quiz::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        mergeWithCuratedQuizzes(remote)
                    }
                    .catch { error -> handleStreamError(error, uid, "quizzes") }
            )
        } else {
            val publishedFlow = db.collection("quizzes")
                .whereEqualTo("published", true)
                .snapshots()
                .map { it.toObjects(Quiz::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> handleStreamError(error, uid, "quizzes[published=true]") }

            val ownFlow = db.collection("quizzes")
                .whereEqualTo("creatorId", uid)
                .snapshots()
                .map { it.toObjects(Quiz::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> handleStreamError(error, uid, "quizzes[creatorId=$uid]") }

            emitAll(
                combine(publishedFlow, ownFlow) { pub, own ->
                    val combined = (own + pub).distinctBy { it.id }
                    mergeWithCuratedQuizzes(combined)
                }
            )
        }
    }

    private fun mergeWithCuratedQuizzes(remote: List<Quiz>): List<Quiz> {
        val byId = remote.associateBy { it.id }.toMutableMap()
        SeedCatalog.curatedQuizzes.forEach { curated ->
            val existing = byId[curated.id]
            if (existing == null) {
                byId[curated.id] = curated
            } else if (curated.questionCount > existing.questionCount) {
                byId[curated.id] = existing.copy(
                    questionCount = curated.questionCount,
                    totalMarks = curated.totalMarks,
                    durationMinutes = curated.durationMinutes
                )
            }
        }
        return byId.values.sortedWith(
            compareByDescending<Quiz> { it.dailyChallenge }
                .thenByDescending { it.featured }
                .thenByDescending { it.playCount }
        )
    }

    suspend fun getQuestionsForQuiz(quizId: String): Result<List<Question>> {
        val path = "quizzes/$quizId/questions"
        val curated = SeedCatalog.questionsFor(quizId).orEmpty()
        return try {
            requireUserId()
            val snap = db.collection("quizzes").document(quizId)
                .collection("questions")
                .orderBy("orderIndex", Query.Direction.ASCENDING)
                .get()
                .await()
            val remoteQuestions = snap.toObjects(Question::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val merged = if (remoteQuestions.isNotEmpty() && curated.isNotEmpty()) {
                (remoteQuestions + curated).distinctBy { it.id }
            } else if (remoteQuestions.isNotEmpty()) {
                remoteQuestions
            } else {
                curated
            }
            Result.success(merged)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (curated.isNotEmpty()) {
                Result.success(curated)
            } else {
                handleFirestoreError(e, OperationType.LIST, path)
                Result.failure(e)
            }
        }
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereGreaterThanOrEqualTo("totalPoints", 0L)
                .orderBy("totalPoints", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    fun observeQuizAttempts(uid: String): Flow<List<QuizAttempt>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid/quizAttempts"
        emitAll(
            db.collection("users").document(uid).collection("quizAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error -> handleStreamError(error, uid, path) }
        )
    }

    suspend fun markNotificationRead(uid: String, notificationId: String): Result<Unit> {
        val path = "users/$uid/notifications/$notificationId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            db.document(path).update(
                mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(uid: String, notifications: List<AppNotification>): Result<Unit> {
        val path = "users/$uid/notifications"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val unread = notifications.filter { !it.read && it.id.isNotBlank() }
            if (unread.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            unread.forEach { n ->
                val ref = db.collection("users").document(uid).collection("notifications").document(n.id)
                batch.update(ref, mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuizSubmission(
        uid: String,
        attemptId: String,
        quiz: Quiz,
        score: Int,
        totalMarks: Int,
        correctCount: Int,
        incorrectCount: Int,
        unansweredCount: Int,
        totalQuestions: Int,
        percentage: Int,
        timeTakenSeconds: Int,
        performanceLevel: String,
        currentProfile: UserProfile?
    ): Result<Pair<Int, List<AchievementDef>>> {
        val attemptPath = "users/$uid/quizAttempts/$attemptId"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid)
            val safeAttemptId = attemptId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val safeQuizId = quiz.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)

            // Points formula: base percentage points + speed/difficulty bonus (capped <= 5000 per rules)
            val difficultyMultiplier = when (quiz.difficulty) {
                "HARD" -> 1.5
                "MEDIUM" -> 1.25
                else -> 1.0
            }
            val streakBonus = ((currentProfile?.currentStreak ?: 0L).coerceAtMost(10L) * 5).toInt()
            val earnedPoints = ((percentage * difficultyMultiplier).toInt() + streakBonus)
                .coerceIn(10, 500)

            val attemptPayload = mapOf(
                "userId" to uid,
                "quizId" to safeQuizId,
                "quizTitle" to quiz.title.take(120),
                "category" to quiz.category.take(60),
                "difficulty" to quiz.difficulty,
                "score" to score.toLong(),
                "totalMarks" to totalMarks.coerceAtLeast(1).toLong(),
                "correctCount" to correctCount.toLong(),
                "incorrectCount" to incorrectCount.toLong(),
                "unansweredCount" to unansweredCount.toLong(),
                "totalQuestions" to totalQuestions.coerceAtLeast(1).toLong(),
                "percentage" to percentage.coerceIn(0, 100).toLong(),
                "timeTakenSeconds" to timeTakenSeconds.coerceAtLeast(0).toLong(),
                "performanceLevel" to performanceLevel.take(60),
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("quizAttempts").document(safeAttemptId)
                .set(attemptPayload)
                .await()

            // Compute updated user profile metrics
            val profile = currentProfile ?: UserProfile(
                userId = uid,
                displayName = auth.currentUser?.displayName ?: "Scholar"
            )
            val prevCompleted = profile.quizzesCompleted
            val newAttempted = profile.quizzesAttempted + 1L
            val newCompleted = prevCompleted + 1L
            val newTotalPoints = profile.totalPoints + earnedPoints.toLong()
            val newBestScore = maxOf(profile.bestScore, percentage.toLong())
            val newAverage = if (newCompleted > 0L) {
                ((profile.averageScore * prevCompleted) + percentage.toDouble()) / newCompleted.toDouble()
            } else percentage.toDouble()

            val today = todayDateString()
            val yesterday = yesterdayDateString()
            val newStreak = when (profile.lastQuizDate) {
                today -> profile.currentStreak.coerceAtLeast(1L)
                yesterday -> profile.currentStreak + 1L
                else -> 1L
            }
            val newLongestStreak = maxOf(profile.longestStreak, newStreak)

            val updatedCategories = (profile.completedCategories + quiz.category)
                .distinct()
                .take(30)

            val existingBadges = profile.unlockedAchievements.toSet()
            val newlyUnlockedIds = mutableListOf<String>()

            if ("first_quiz" !in existingBadges && newCompleted >= 1L) {
                newlyUnlockedIds.add("first_quiz")
            }
            if ("quiz_master" !in existingBadges && newTotalPoints >= 1000L) {
                newlyUnlockedIds.add("quiz_master")
            }
            if ("perfect_score" !in existingBadges && percentage == 100) {
                newlyUnlockedIds.add("perfect_score")
            }
            if ("ten_quizzes" !in existingBadges && newCompleted >= 10L) {
                newlyUnlockedIds.add("ten_quizzes")
            }
            if ("seven_day_streak" !in existingBadges && newStreak >= 7L) {
                newlyUnlockedIds.add("seven_day_streak")
            }
            val scienceCats = setOf("Science", "Physics", "Chemistry", "Biology")
            if ("science_expert" !in existingBadges && quiz.category in scienceCats && percentage >= 80) {
                newlyUnlockedIds.add("science_expert")
            }

            val allUnlocked = (profile.unlockedAchievements + newlyUnlockedIds).distinct().take(30)

            db.collection("users").document(uid).update(
                mapOf(
                    "totalPoints" to newTotalPoints,
                    "quizzesAttempted" to newAttempted,
                    "quizzesCompleted" to newCompleted,
                    "bestScore" to newBestScore,
                    "averageScore" to newAverage,
                    "currentStreak" to newStreak,
                    "longestStreak" to newLongestStreak,
                    "lastQuizDate" to today,
                    "completedCategories" to updatedCategories,
                    "unlockedAchievements" to allUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val lbPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "username" to profile.displayName.ifBlank { "Scholar" }.take(80),
                "totalPoints" to newTotalPoints,
                "quizzesCompleted" to newCompleted,
                "currentStreak" to newStreak,
                "bestScore" to newBestScore,
                "badgesCount" to allUnlocked.size.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profile.photoUrl?.takeIf { it.isNotBlank() }?.let { lbPayload["avatarUrl"] = it.take(590) }
            db.collection("leaderboard").document(uid).set(lbPayload).await()

            // Emit achievement notifications if newly unlocked
            val unlockedDefs = AchievementsCatalog.ALL.filter { it.id in newlyUnlockedIds }
            unlockedDefs.forEach { badge ->
                val notifId = "ach_${badge.id}_${System.currentTimeMillis()}"
                db.collection("users").document(uid)
                    .collection("notifications").document(notifId)
                    .set(
                        mapOf(
                            "userId" to uid,
                            "title" to "Achievement Unlocked: ${badge.title}",
                            "message" to badge.description,
                            "type" to NotificationType.ACHIEVEMENT.name,
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }

            // Increment remote quiz playCount if stored in Firestore
            if (!quiz.builtIn && quiz.id.isNotBlank()) {
                try {
                    db.collection("quizzes").document(quiz.id).update(
                        mapOf(
                            "playCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } catch (e: Exception) {
                    Log.w(TAG, "Skipped remote playCount increment: ${e.message}")
                }
            }

            Result.success(earnedPoints to unlockedDefs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, attemptPath)
            Result.failure(e)
        }
    }

    suspend fun saveQuizWithQuestions(
        quiz: Quiz,
        questions: List<Question>,
        isAdmin: Boolean
    ): Result<String> {
        val uid = requireUserId()
        val quizId = quiz.id.ifBlank { "quiz_${UUID.randomUUID().toString().take(12)}" }
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val path = "quizzes/$quizId"
        return try {
            val creatorName = auth.currentUser?.displayName?.ifBlank { "Creator" } ?: "Creator"
            val totalMarks = questions.sumOf { it.marks }.coerceAtLeast(1L)
            val safeFeatured = if (isAdmin) quiz.featured else false
            val safeDaily = if (isAdmin) quiz.dailyChallenge else false

            val existingDoc = db.collection("quizzes").document(quizId).get().await()
            val batch = db.batch()
            val quizRef = db.collection("quizzes").document(quizId)

            if (!existingDoc.exists()) {
                val quizPayload = mutableMapOf<String, Any>(
                    "creatorId" to uid,
                    "creatorName" to creatorName.take(80),
                    "title" to quiz.title.trim().take(120),
                    "description" to quiz.description.trim().take(600),
                    "category" to quiz.category.take(60),
                    "difficulty" to quiz.difficulty,
                    "durationMinutes" to quiz.durationMinutes.coerceIn(1L, 180L),
                    "totalMarks" to totalMarks.coerceIn(1L, 1000L),
                    "questionCount" to questions.size.toLong(),
                    "published" to quiz.published,
                    "featured" to safeFeatured,
                    "dailyChallenge" to safeDaily,
                    "aiGenerated" to quiz.aiGenerated,
                    "playCount" to 0L,
                    "ratingAvg" to 5.0,
                    "ratingCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                quiz.thumbnailUrl?.takeIf { it.isNotBlank() }?.let { quizPayload["thumbnailUrl"] = it.take(590) }
                batch.set(quizRef, quizPayload)
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "title" to quiz.title.trim().take(120),
                    "description" to quiz.description.trim().take(600),
                    "category" to quiz.category.take(60),
                    "difficulty" to quiz.difficulty,
                    "durationMinutes" to quiz.durationMinutes.coerceIn(1L, 180L),
                    "totalMarks" to totalMarks.coerceIn(1L, 1000L),
                    "questionCount" to questions.size.toLong(),
                    "published" to quiz.published,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (isAdmin) {
                    updatePayload["featured"] = safeFeatured
                    updatePayload["dailyChallenge"] = safeDaily
                }
                quiz.thumbnailUrl?.takeIf { it.isNotBlank() }?.let { updatePayload["thumbnailUrl"] = it.take(590) }
                batch.update(quizRef, updatePayload)

                // Delete removed questions
                val oldQuestions = quizRef.collection("questions").get().await()
                val newIds = questions.map { it.id }.toSet()
                oldQuestions.documents.forEach { oldDoc ->
                    if (oldDoc.id !in newIds) {
                        batch.delete(oldDoc.reference)
                    }
                }
            }

            // Upsert questions
            val existingQuestionSnap = quizRef.collection("questions").get().await()
            val existingQIds = existingQuestionSnap.documents.map { it.id }.toSet()

            questions.forEachIndexed { index, question ->
                val qId = question.id.ifBlank { "${quizId}_q${index}_${UUID.randomUUID().toString().take(6)}" }
                    .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                val qRef = quizRef.collection("questions").document(qId)
                val cleanOptions = question.options.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
                val cleanCorrect = question.correctIndices.filter { it in 0 until cleanOptions.size }.ifEmpty { listOf(0L) }

                if (qId !in existingQIds) {
                    batch.set(
                        qRef,
                        mapOf(
                            "quizId" to quizId,
                            "creatorId" to uid,
                            "published" to quiz.published,
                            "prompt" to question.prompt.trim().take(800),
                            "type" to question.type,
                            "options" to cleanOptions,
                            "correctIndices" to cleanCorrect,
                            "explanation" to question.explanation.trim().take(1200),
                            "marks" to question.marks.coerceIn(1L, 100L),
                            "orderIndex" to index.toLong(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.update(
                        qRef,
                        mapOf(
                            "published" to quiz.published,
                            "prompt" to question.prompt.trim().take(800),
                            "type" to question.type,
                            "options" to cleanOptions,
                            "correctIndices" to cleanCorrect,
                            "explanation" to question.explanation.trim().take(1200),
                            "marks" to question.marks.coerceIn(1L, 100L),
                            "orderIndex" to index.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }

            batch.commit().await()
            Result.success(quizId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleQuizPublished(quizId: String, published: Boolean): Result<Unit> {
        val path = "quizzes/$quizId"
        return try {
            requireUserId()
            val batch = db.batch()
            val quizRef = db.collection("quizzes").document(quizId)
            batch.update(quizRef, mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp()))
            val qDocs = quizRef.collection("questions").get().await()
            qDocs.documents.forEach { qDoc ->
                batch.update(qDoc.reference, mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleQuizFeatured(quizId: String, featured: Boolean): Result<Unit> {
        val path = "quizzes/$quizId"
        return try {
            requireUserId()
            db.collection("quizzes").document(quizId)
                .update(mapOf("featured" to featured, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuiz(quizId: String): Result<Unit> {
        val path = "quizzes/$quizId"
        return try {
            requireUserId()
            val quizRef = db.collection("quizzes").document(quizId)
            val qDocs = quizRef.collection("questions").get().await()
            val batch = db.batch()
            qDocs.documents.forEach { batch.delete(it.reference) }
            batch.delete(quizRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishAnnouncement(title: String, body: String): Result<Unit> {
        val uid = requireUserId()
        val id = "ann_${UUID.randomUUID().toString().take(10)}"
        val path = "announcements/$id"
        return try {
            db.collection("announcements").document(id).set(
                mapOf(
                    "title" to title.trim().take(120),
                    "body" to body.trim().take(1000),
                    "authorId" to uid,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedCuratedCatalogToFirestore(): Result<Int> {
        val uid = requireUserId()
        return try {
            var count = 0
            SeedCatalog.curatedBundles.forEach { bundle ->
                val quizRef = db.collection("quizzes").document(bundle.quiz.id)
                val existing = quizRef.get().await()
                if (!existing.exists()) {
                    val batch = db.batch()
                    batch.set(
                        quizRef,
                        mapOf(
                            "creatorId" to uid,
                            "creatorName" to bundle.quiz.creatorName,
                            "title" to bundle.quiz.title,
                            "description" to bundle.quiz.description,
                            "category" to bundle.quiz.category,
                            "difficulty" to bundle.quiz.difficulty,
                            "durationMinutes" to bundle.quiz.durationMinutes,
                            "totalMarks" to bundle.quiz.totalMarks,
                            "questionCount" to bundle.questions.size.toLong(),
                            "published" to bundle.quiz.published,
                            "featured" to bundle.quiz.featured,
                            "dailyChallenge" to bundle.quiz.dailyChallenge,
                            "aiGenerated" to false,
                            "playCount" to 0L,
                            "ratingAvg" to bundle.quiz.ratingAvg,
                            "ratingCount" to 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    bundle.questions.forEach { question ->
                        batch.set(
                            quizRef.collection("questions").document(question.id),
                            mapOf(
                                "quizId" to bundle.quiz.id,
                                "creatorId" to uid,
                                "published" to bundle.quiz.published,
                                "prompt" to question.prompt,
                                "type" to question.type,
                                "options" to question.options,
                                "correctIndices" to question.correctIndices,
                                "explanation" to question.explanation,
                                "marks" to question.marks,
                                "orderIndex" to question.orderIndex,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.commit().await()
                    count++
                }
            }
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "quizzes")
            Result.failure(e)
        }
    }

    private fun handleStreamError(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path)
        }
        throw error
    }
}
