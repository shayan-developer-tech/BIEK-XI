package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AiPersona
import com.example.model.ChapterProgress
import com.example.model.ChapterStatus
import com.example.model.ChatMessageRecord
import com.example.model.ChatRole
import com.example.model.CustomChapter
import com.example.model.ExamDefaults
import com.example.model.ExamGroup
import com.example.model.GoalPriority
import com.example.model.QuizAttempt
import com.example.model.QuizReminder
import com.example.model.StudyGoal
import com.example.model.StudyNote
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BiekRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireMatchingUid(expectedUid: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your BIEK XI data.")
        check(uid == expectedUid) { "Active account changed; refusing cross-user operation." }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(userId: String, operation: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == userId) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- User Profile ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.GET, "users/$userId")

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        preferredGroup: ExamGroup = ExamGroup.PRE_ENGINEERING
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Student" }.take(80)
                val today = todayIsoDate()
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "examGroup" to preferredGroup.name,
                    "examTargetDateMillis" to ExamDefaults.defaultExamDateMillis2027(),
                    "dailyTargetMinutes" to 180L,
                    "studyStreak" to 1L,
                    "lastActiveDay" to today,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        examGroup: ExamGroup? = null,
        examTargetDateMillis: Long? = null,
        dailyTargetMinutes: Int? = null,
        studyStreak: Int? = null,
        lastActiveDay: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUid(userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            examGroup?.let { updates["examGroup"] = it.name }
            examTargetDateMillis?.let {
                require(it in 1700000000001L..4102444799999L) { "Invalid exam date." }
                updates["examTargetDateMillis"] = it
            }
            dailyTargetMinutes?.let {
                updates["dailyTargetMinutes"] = it.coerceIn(15, 720).toLong()
            }
            studyStreak?.let {
                updates["studyStreak"] = it.coerceIn(0, 3650).toLong()
            }
            lastActiveDay?.let { updates["lastActiveDay"] = it.take(20) }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Chapter Progress ---
    fun observeChapterProgress(userId: String): Flow<List<ChapterProgress>> =
        db.collection("users").document(userId).collection("chapterProgress")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ChapterProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/chapterProgress")

    suspend fun saveChapterProgress(
        userId: String,
        chapterId: String,
        subjectId: String,
        status: ChapterStatus,
        progressPercent: Int,
        notes: String
    ): Result<Unit> {
        val path = "users/$userId/chapterProgress/$chapterId"
        return try {
            val uid = requireMatchingUid(userId)
            val safeNotes = notes.trim().take(2000)
            val safePct = progressPercent.coerceIn(0, 100).toLong()
            val docRef = db.collection("users").document(uid)
                .collection("chapterProgress").document(chapterId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "status" to status.name,
                        "progressPercent" to safePct,
                        "notes" to safeNotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "chapterId" to chapterId,
                        "subjectId" to subjectId,
                        "status" to status.name,
                        "progressPercent" to safePct,
                        "notes" to safeNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetSubjectProgress(userId: String, subjectId: String): Result<Unit> {
        val path = "users/$userId/chapterProgress"
        return try {
            val uid = requireMatchingUid(userId)
            val progressSnap = db.collection("users").document(uid)
                .collection("chapterProgress")
                .whereEqualTo("subjectId", subjectId)
                .get()
                .await()
            val customSnap = db.collection("users").document(uid)
                .collection("customChapters")
                .whereEqualTo("subjectId", subjectId)
                .get()
                .await()
            val batch = db.batch()
            progressSnap.documents.forEach { batch.delete(it.reference) }
            customSnap.documents.forEach {
                batch.update(
                    it.reference,
                    mapOf(
                        "completed" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Custom Chapters / Topics ---
    fun observeCustomChapters(userId: String): Flow<List<CustomChapter>> =
        db.collection("users").document(userId).collection("customChapters")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(CustomChapter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt ?: Timestamp(0, 0) }
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/customChapters")

    suspend fun addCustomChapter(userId: String, subjectId: String, title: String): Result<Unit> {
        val path = "users/$userId/customChapters"
        return try {
            val uid = requireMatchingUid(userId)
            val safeTitle = title.trim().take(160)
            require(safeTitle.isNotEmpty()) { "Chapter or topic cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("customChapters").document()
            docRef.set(
                mapOf(
                    "subjectId" to subjectId.take(40),
                    "title" to safeTitle,
                    "completed" to false,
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

    suspend fun toggleCustomChapter(userId: String, chapterId: String, completed: Boolean): Result<Unit> {
        val path = "users/$userId/customChapters/$chapterId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("customChapters").document(chapterId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomChapter(userId: String, chapterId: String): Result<Unit> {
        val path = "users/$userId/customChapters/$chapterId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("customChapters").document(chapterId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Study Goals ---
    fun observeStudyGoals(userId: String): Flow<List<StudyGoal>> =
        db.collection("users").document(userId).collection("studyGoals")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StudyGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(
                        compareBy<StudyGoal> { it.completed }
                            .thenByDescending { it.priorityEnum().ordinal }
                            .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                    )
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/studyGoals")

    suspend fun addStudyGoal(
        userId: String,
        title: String,
        subjectId: String,
        chapterTitle: String = "",
        targetMinutes: Int,
        priority: GoalPriority,
        targetDate: String = todayIsoDate()
    ): Result<Unit> {
        val path = "users/$userId/studyGoals"
        return try {
            val uid = requireMatchingUid(userId)
            val safeTitle = title.trim().take(140)
            require(safeTitle.isNotEmpty()) { "Goal title cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("studyGoals").document()
            val payload = mutableMapOf<String, Any?>(
                "title" to safeTitle,
                "subjectId" to subjectId.take(40),
                "targetMinutes" to targetMinutes.coerceIn(5, 480).toLong(),
                "priority" to priority.name,
                "completed" to false,
                "targetDate" to targetDate.take(16),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val trimmedChapter = chapterTitle.trim().take(120)
            if (trimmedChapter.isNotEmpty()) {
                payload["chapterTitle"] = trimmedChapter
            }
            @Suppress("UNCHECKED_CAST")
            docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleGoalCompleted(userId: String, goalId: String, completed: Boolean): Result<Unit> {
        val path = "users/$userId/studyGoals/$goalId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("studyGoals").document(goalId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyGoal(userId: String, goalId: String): Result<Unit> {
        val path = "users/$userId/studyGoals/$goalId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("studyGoals").document(goalId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Quiz Reminders ---
    fun observeQuizReminders(userId: String): Flow<List<QuizReminder>> =
        db.collection("users").document(userId).collection("quizReminders")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(QuizReminder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<QuizReminder> { it.hour }.thenBy { it.minute })
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/quizReminders")

    suspend fun addQuizReminder(
        userId: String,
        title: String,
        subjectId: String,
        hour: Int,
        minute: Int,
        repeatDaily: Boolean,
        requestCode: Int
    ): Result<String> {
        val path = "users/$userId/quizReminders"
        return try {
            val uid = requireMatchingUid(userId)
            val safeTitle = title.trim().take(120)
            require(safeTitle.isNotEmpty()) { "Reminder title cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("quizReminders").document()
            docRef.set(
                mapOf(
                    "title" to safeTitle,
                    "subjectId" to subjectId.take(40),
                    "hour" to hour.coerceIn(0, 23).toLong(),
                    "minute" to minute.coerceIn(0, 59).toLong(),
                    "enabled" to true,
                    "repeatDaily" to repeatDaily,
                    "requestCode" to requestCode.coerceIn(1, 999999).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setReminderEnabled(userId: String, reminderId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId/quizReminders/$reminderId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("quizReminders").document(reminderId)
                .update(
                    mapOf(
                        "enabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuizReminder(userId: String, reminderId: String): Result<Unit> {
        val path = "users/$userId/quizReminders/$reminderId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("quizReminders").document(reminderId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Quiz Attempts ---
    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> =
        db.collection("users").document(userId).collection("quizAttempts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/quizAttempts")

    suspend fun recordQuizAttempt(
        userId: String,
        subjectId: String,
        chapterTitle: String,
        difficulty: String,
        score: Int,
        totalQuestions: Int,
        assistantUsed: AiPersona
    ): Result<Unit> {
        val path = "users/$userId/quizAttempts"
        return try {
            val uid = requireMatchingUid(userId)
            val safeTotal = totalQuestions.coerceIn(1, 50)
            val safeScore = score.coerceIn(0, safeTotal)
            val docRef = db.collection("users").document(uid).collection("quizAttempts").document()
            docRef.set(
                mapOf(
                    "subjectId" to subjectId.take(40),
                    "chapterTitle" to chapterTitle.trim().ifBlank { "General Syllabus" }.take(120),
                    "difficulty" to difficulty.trim().ifBlank { "Board Standard" }.take(30),
                    "score" to safeScore.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "assistantUsed" to assistantUsed.name,
                    "createdAt" to FieldValue.serverTimestamp()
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

    // --- AI Chat Messages ---
    fun observeChatMessages(userId: String): Flow<List<ChatMessageRecord>> =
        db.collection("users").document(userId).collection("chatMessages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ChatMessageRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/chatMessages")

    suspend fun saveChatMessage(
        userId: String,
        persona: AiPersona,
        role: ChatRole,
        text: String,
        subjectId: String = "",
        chapterTitle: String = ""
    ): Result<Unit> {
        val path = "users/$userId/chatMessages"
        return try {
            val uid = requireMatchingUid(userId)
            val safeText = text.trim().take(12000)
            if (safeText.isEmpty()) return Result.success(Unit)
            val docRef = db.collection("users").document(uid).collection("chatMessages").document()
            val payload = mutableMapOf<String, Any?>(
                "persona" to persona.name,
                "role" to role.name,
                "text" to safeText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (subjectId.isNotBlank()) payload["subjectId"] = subjectId.take(40)
            if (chapterTitle.isNotBlank()) payload["chapterTitle"] = chapterTitle.take(120)
            @Suppress("UNCHECKED_CAST")
            docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistoryForPersona(userId: String, persona: AiPersona): Result<Unit> {
        val path = "users/$userId/chatMessages"
        return try {
            val uid = requireMatchingUid(userId)
            val snap = db.collection("users").document(uid).collection("chatMessages")
                .whereEqualTo("persona", persona.name)
                .get()
                .await()
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Saved Study Notes ---
    fun observeStudyNotes(userId: String): Flow<List<StudyNote>> =
        db.collection("users").document(userId).collection("studyNotes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .flowOn(Dispatchers.Default)
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/studyNotes")

    suspend fun saveStudyNote(
        userId: String,
        title: String,
        content: String,
        subjectId: String,
        sourcePersona: String = ""
    ): Result<Unit> {
        val path = "users/$userId/studyNotes"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = db.collection("users").document(uid).collection("studyNotes").document()
            val payload = mutableMapOf<String, Any?>(
                "title" to title.trim().ifBlank { "Revision Note" }.take(140),
                "content" to content.trim().take(6000),
                "subjectId" to subjectId.ifBlank { "physics" }.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (sourcePersona.isNotBlank()) payload["sourcePersona"] = sourcePersona.take(20)
            @Suppress("UNCHECKED_CAST")
            docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/studyNotes/$noteId"
        return try {
            val uid = requireMatchingUid(userId)
            db.collection("users").document(uid).collection("studyNotes").document(noteId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun todayIsoDate(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
