package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BiekAiService
import com.example.data.BiekRepository
import com.example.data.SindhSyllabusCatalog
import com.example.model.AcademicClass
import com.example.model.AiPersona
import com.example.model.ChapterProgress
import com.example.model.ChapterStatus
import com.example.model.ChatMessageRecord
import com.example.model.ChatRole
import com.example.model.CustomChapter
import com.example.model.DataUiState
import com.example.model.EnglishWritingFeedback
import com.example.model.EnglishWritingType
import com.example.model.ExamDefaults
import com.example.model.ExamGroup
import com.example.model.FridayToolResult
import com.example.model.FridayToolType
import com.example.model.GeneratedDailyGoal
import com.example.model.GeneratedQuizQuestion
import com.example.model.GoalPriority
import com.example.model.QuizAttempt
import com.example.model.QuizDifficulty
import com.example.model.QuizReminder
import com.example.model.StudyGoal
import com.example.model.StudyNote
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "BiekViewModel"
private const val STOP_TIMEOUT_MS = 5000L

enum class AppTab(val route: String, val label: String, val compactLabel: String) {
    SYLLABUS("syllabus", "Syllabus", "Syllabus"),
    OMR("omr", "OMR / MCQs", "OMR"),
    PATTERN("pattern", "Paper Pattern", "Pattern"),
    WRITING("writing", "English Writing", "Writing"),
    FOCUS("focus", "Focus & Notes", "Focus"),
    AI_KITAB("ask_kitab", "Ask Kitab (AI)", "Kitab AI")
}

class BiekViewModel(
    private val repository: BiekRepository,
    private val aiService: BiekAiService,
    val currentUserId: String,
    private val initialDisplayName: String,
    initialClass: AcademicClass = AcademicClass.CLASS_11,
    initialGroup: ExamGroup = ExamGroup.PRE_ENGINEERING,
    private val onSelectionChanged: (AcademicClass, ExamGroup) -> Unit = { _, _ -> }
) : ViewModel() {

    private fun <T> Flow<T>.toDataUiState(label: String): StateFlow<DataUiState<T>> =
        map<T, DataUiState<T>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(DataUiState.Error(rootError.message ?: "Unable to sync $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = DataUiState.Loading
            )

    val profileState: StateFlow<DataUiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toDataUiState("profile")

    val chapterProgressState: StateFlow<DataUiState<List<ChapterProgress>>> =
        repository.observeChapterProgress(currentUserId).toDataUiState("chapters")

    val customChaptersState: StateFlow<DataUiState<List<CustomChapter>>> =
        repository.observeCustomChapters(currentUserId).toDataUiState("custom chapters")

    val studyGoalsState: StateFlow<DataUiState<List<StudyGoal>>> =
        repository.observeStudyGoals(currentUserId).toDataUiState("study goals")

    val remindersState: StateFlow<DataUiState<List<QuizReminder>>> =
        repository.observeQuizReminders(currentUserId).toDataUiState("quiz reminders")

    val quizAttemptsState: StateFlow<DataUiState<List<QuizAttempt>>> =
        repository.observeQuizAttempts(currentUserId).toDataUiState("quiz history")

    val chatMessagesState: StateFlow<DataUiState<List<ChatMessageRecord>>> =
        repository.observeChatMessages(currentUserId).toDataUiState("AI chat history")

    val studyNotesState: StateFlow<DataUiState<List<StudyNote>>> =
        repository.observeStudyNotes(currentUserId).toDataUiState("study notes")

    // Navigation Tab (default Syllabus matching the BIEK Study Portal)
    private val _selectedTab = MutableStateFlow(AppTab.SYLLABUS)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    // Toast / Snackbar events
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // Active Academic Class (9-12) & Group (SSC / HSC)
    private val safeInitialGroup: ExamGroup = if (initialClass in initialGroup.classes) {
        initialGroup
    } else {
        ExamGroup.groupsForClass(initialClass).first()
    }
    private val _selectedClass = MutableStateFlow(initialClass)
    val selectedClass: StateFlow<AcademicClass> = _selectedClass.asStateFlow()

    private val _selectedGroup = MutableStateFlow(safeInitialGroup)
    val selectedGroup: StateFlow<ExamGroup> = _selectedGroup.asStateFlow()

    private val defaultSubjectId = SindhSyllabusCatalog.subjectsFor(initialClass, safeInitialGroup)
        .firstOrNull()?.id ?: "physics"

    // AI Chat state (KITAB AI, JARVIS, FRIDAY)
    private val _activePersona = MutableStateFlow(AiPersona.KITAB)
    val activePersona: StateFlow<AiPersona> = _activePersona.asStateFlow()

    private val _chatSubjectId = MutableStateFlow(defaultSubjectId)
    val chatSubjectId: StateFlow<String> = _chatSubjectId.asStateFlow()

    private val _chatChapterTitle = MutableStateFlow("")
    val chatChapterTitle: StateFlow<String> = _chatChapterTitle.asStateFlow()

    private val _streamingReply = MutableStateFlow("")
    val streamingReply: StateFlow<String> = _streamingReply.asStateFlow()

    private val _isAiStreaming = MutableStateFlow(false)
    val isAiStreaming: StateFlow<Boolean> = _isAiStreaming.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    // FRIDAY Specialized Toolkit state
    private val _activeFridayTool = MutableStateFlow<FridayToolType?>(null)
    val activeFridayTool: StateFlow<FridayToolType?> = _activeFridayTool.asStateFlow()

    private val _fridayToolResult = MutableStateFlow<FridayToolResult?>(null)
    val fridayToolResult: StateFlow<FridayToolResult?> = _fridayToolResult.asStateFlow()

    private val _isRunningFridayTool = MutableStateFlow(false)
    val isRunningFridayTool: StateFlow<Boolean> = _isRunningFridayTool.asStateFlow()

    private val _fridayToolError = MutableStateFlow<String?>(null)
    val fridayToolError: StateFlow<String?> = _fridayToolError.asStateFlow()

    // AI Planner state
    private val _generatedPlan = MutableStateFlow<List<GeneratedDailyGoal>>(emptyList())
    val generatedPlan: StateFlow<List<GeneratedDailyGoal>> = _generatedPlan.asStateFlow()

    private val _isGeneratingPlan = MutableStateFlow(false)
    val isGeneratingPlan: StateFlow<Boolean> = _isGeneratingPlan.asStateFlow()

    private val _planError = MutableStateFlow<String?>(null)
    val planError: StateFlow<String?> = _planError.asStateFlow()

    // Quiz / OMR Arena state
    private val _quizSubjectId = MutableStateFlow(defaultSubjectId)
    val quizSubjectId: StateFlow<String> = _quizSubjectId.asStateFlow()

    private val _quizChapterTitle = MutableStateFlow("All Chapters (Mixed)")
    val quizChapterTitle: StateFlow<String> = _quizChapterTitle.asStateFlow()

    private val _quizDifficulty = MutableStateFlow(QuizDifficulty.BOARD_STANDARD)
    val quizDifficulty: StateFlow<QuizDifficulty> = _quizDifficulty.asStateFlow()

    private val _quizPersona = MutableStateFlow(AiPersona.KITAB)
    val quizPersona: StateFlow<AiPersona> = _quizPersona.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<GeneratedQuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<GeneratedQuizQuestion>> = _quizQuestions.asStateFlow()

    private val _quizAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val quizAnswers: StateFlow<Map<Int, Int>> = _quizAnswers.asStateFlow()

    private val _quizCurrentIndex = MutableStateFlow(0)
    val quizCurrentIndex: StateFlow<Int> = _quizCurrentIndex.asStateFlow()

    private val _quizSubmitted = MutableStateFlow(false)
    val quizSubmitted: StateFlow<Boolean> = _quizSubmitted.asStateFlow()

    private val _isGeneratingQuiz = MutableStateFlow(false)
    val isGeneratingQuiz: StateFlow<Boolean> = _isGeneratingQuiz.asStateFlow()

    private val _quizError = MutableStateFlow<String?>(null)
    val quizError: StateFlow<String?> = _quizError.asStateFlow()

    // English Writing Studio AI state
    private val _writingFeedback = MutableStateFlow<EnglishWritingFeedback?>(null)
    val writingFeedback: StateFlow<EnglishWritingFeedback?> = _writingFeedback.asStateFlow()

    private val _isEvaluatingWriting = MutableStateFlow(false)
    val isEvaluatingWriting: StateFlow<Boolean> = _isEvaluatingWriting.asStateFlow()

    private val _writingError = MutableStateFlow<String?>(null)
    val writingError: StateFlow<String?> = _writingError.asStateFlow()

    // Focus Pomodoro Timer state (survives tab switches)
    private val _focusPresetMinutes = MutableStateFlow(25)
    val focusPresetMinutes: StateFlow<Int> = _focusPresetMinutes.asStateFlow()

    private val _focusSecondsLeft = MutableStateFlow(25 * 60)
    val focusSecondsLeft: StateFlow<Int> = _focusSecondsLeft.asStateFlow()

    private val _focusRunning = MutableStateFlow(false)
    val focusRunning: StateFlow<Boolean> = _focusRunning.asStateFlow()

    private val _focusSubjectId = MutableStateFlow(defaultSubjectId)
    val focusSubjectId: StateFlow<String> = _focusSubjectId.asStateFlow()

    private val _focusSessionsToday = MutableStateFlow(0)
    val focusSessionsToday: StateFlow<Int> = _focusSessionsToday.asStateFlow()

    private val _focusMinutesToday = MutableStateFlow(0)
    val focusMinutesToday: StateFlow<Int> = _focusMinutesToday.asStateFlow()

    private var focusTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Profile sync issue.") }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectPersona(persona: AiPersona) {
        _activePersona.value = persona
        _aiError.value = null
    }

    fun updateChatContext(subjectId: String, chapterTitle: String) {
        _chatSubjectId.value = subjectId
        _chatChapterTitle.value = chapterTitle
    }

    fun launchAiWithPrompt(
        persona: AiPersona,
        subjectId: String,
        chapterTitle: String,
        prompt: String
    ) {
        _activePersona.value = persona
        _chatSubjectId.value = subjectId
        _chatChapterTitle.value = chapterTitle
        _selectedTab.value = AppTab.AI_KITAB
        sendAiMessage(prompt)
    }

    fun launchQuickQuizForChapter(
        subjectId: String,
        chapterTitle: String,
        persona: AiPersona = AiPersona.KITAB
    ) {
        _quizSubjectId.value = subjectId
        _quizChapterTitle.value = chapterTitle
        _quizPersona.value = persona
        _selectedTab.value = AppTab.OMR
        startAiQuiz(questionCount = 5)
    }

    private fun syncDefaultSubjects(academicClass: AcademicClass, group: ExamGroup) {
        val validSubjects = SindhSyllabusCatalog.subjectsFor(academicClass, group)
        val validIds = validSubjects.map { it.id }.toSet()
        val fallbackId = validSubjects.firstOrNull()?.id ?: "physics"
        if (_chatSubjectId.value !in validIds) {
            _chatSubjectId.value = fallbackId
            _chatChapterTitle.value = ""
        }
        if (_quizSubjectId.value !in validIds) {
            _quizSubjectId.value = fallbackId
            _quizChapterTitle.value = "All Chapters (Mixed)"
        }
        if (_focusSubjectId.value !in validIds) {
            _focusSubjectId.value = fallbackId
        }
    }

    // --- Class & Group Selection ---
    fun selectClass(academicClass: AcademicClass) {
        if (_selectedClass.value == academicClass) return
        _selectedClass.value = academicClass
        val currentGroup = _selectedGroup.value
        val nextGroup = if (academicClass in currentGroup.classes) {
            currentGroup
        } else {
            ExamGroup.groupsForClass(academicClass).first()
        }
        _selectedGroup.value = nextGroup
        syncDefaultSubjects(academicClass, nextGroup)
        onSelectionChanged(academicClass, nextGroup)
        _events.tryEmit("Switched to ${academicClass.label} (${nextGroup.label})")
        if (nextGroup.isHscGroup && nextGroup != currentGroup) {
            viewModelScope.launch {
                repository.updateProfilePreferences(currentUserId, examGroup = nextGroup)
            }
        }
    }

    // --- Profile ---
    fun updateExamGroup(group: ExamGroup) {
        val currentClass = _selectedClass.value
        _selectedGroup.value = group
        syncDefaultSubjects(currentClass, group)
        onSelectionChanged(currentClass, group)
        if (group.isHscGroup) {
            viewModelScope.launch {
                repository.updateProfilePreferences(currentUserId, examGroup = group)
                    .onSuccess { _events.tryEmit("Switched to ${currentClass.label} · ${group.label}") }
                    .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update group") }
            }
        } else {
            _events.tryEmit("Switched to ${currentClass.label} · ${group.label}")
        }
    }

    fun updateExamTargetDate(dateMillis: Long) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, examTargetDateMillis = dateMillis)
                .onSuccess { _events.tryEmit("2027 countdown date updated") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update date") }
        }
    }

    fun updateDailyTargetMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, dailyTargetMinutes = minutes)
                .onSuccess { _events.tryEmit("Daily goal set to $minutes min") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to update target") }
        }
    }

    // --- Syllabus Chapters & Custom Topics ---
    fun saveChapterProgress(
        chapterId: String,
        subjectId: String,
        status: ChapterStatus,
        progressPercent: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.saveChapterProgress(
                userId = currentUserId,
                chapterId = chapterId,
                subjectId = subjectId,
                status = status,
                progressPercent = progressPercent,
                notes = notes
            ).onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save chapter progress")
            }
        }
    }

    fun toggleChapterDone(chapterId: String, subjectId: String, currentlyDone: Boolean, existingNotes: String) {
        val nextDone = !currentlyDone
        saveChapterProgress(
            chapterId = chapterId,
            subjectId = subjectId,
            status = if (nextDone) ChapterStatus.MASTERED else ChapterStatus.NOT_STARTED,
            progressPercent = if (nextDone) 100 else 0,
            notes = existingNotes
        )
    }

    fun resetSubject(subjectId: String, subjectName: String) {
        viewModelScope.launch {
            repository.resetSubjectProgress(currentUserId, subjectId)
                .onSuccess { _events.tryEmit("Reset $subjectName progress") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not reset subject") }
        }
    }

    fun addCustomChapter(subjectId: String, title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addCustomChapter(currentUserId, subjectId, trimmed)
                .onSuccess { _events.tryEmit("Added custom topic") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not add custom topic") }
        }
    }

    fun toggleCustomChapter(chapterId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleCustomChapter(currentUserId, chapterId, completed)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not update topic") }
        }
    }

    fun deleteCustomChapter(chapterId: String) {
        viewModelScope.launch {
            repository.deleteCustomChapter(currentUserId, chapterId)
                .onSuccess { _events.tryEmit("Removed custom topic") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not remove topic") }
        }
    }

    // --- Study Goals ---
    fun addStudyGoal(
        title: String,
        subjectId: String,
        chapterTitle: String,
        targetMinutes: Int,
        priority: GoalPriority
    ) {
        viewModelScope.launch {
            repository.addStudyGoal(
                userId = currentUserId,
                title = title,
                subjectId = subjectId,
                chapterTitle = chapterTitle,
                targetMinutes = targetMinutes,
                priority = priority
            ).onSuccess {
                _events.tryEmit("Study goal added")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not add goal")
            }
        }
    }

    fun toggleGoalCompleted(goalId: String, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleGoalCompleted(currentUserId, goalId, completed)
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not update goal") }
        }
    }

    fun deleteStudyGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteStudyGoal(currentUserId, goalId)
                .onSuccess { _events.tryEmit("Goal removed") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not delete goal") }
        }
    }

    fun generateAiStudyPlan() {
        if (_isGeneratingPlan.value) return
        val profile = (profileState.value as? DataUiState.Success)?.data
        val academicClass = _selectedClass.value
        val group = _selectedGroup.value
        val allowedSubjects = SindhSyllabusCatalog.subjectsFor(academicClass, group)
        val progressMap = ((chapterProgressState.value as? DataUiState.Success)?.data ?: emptyList())
            .associateBy { it.chapterId }

        val weakChapters = allowedSubjects.flatMap { SindhSyllabusCatalog.chaptersForSubject(it.id) }
            .filter { (progressMap[it.id]?.progressPercent ?: 0L) < 70L }
            .take(10)
            .joinToString("; ") { "${SindhSyllabusCatalog.subjectById(it.subjectId).shortName} Ch.${it.number}: ${it.title}" }
            .ifBlank { "Full ${academicClass.label} high-yield revision across core chapters" }

        val targetMillis = profile?.examTargetDateMillis ?: ExamDefaults.defaultExamDateMillis2027()
        val daysLeft = ((targetMillis - System.currentTimeMillis()) / (1000L * 60L * 60L * 24L)).coerceAtLeast(1L)
        val budget = (profile?.dailyTargetMinutes ?: 180L).toInt()

        viewModelScope.launch {
            _isGeneratingPlan.value = true
            _planError.value = null
            try {
                val goals = aiService.generateDailyStudyPlan(
                    groupLabel = group.label,
                    daysRemaining = daysLeft,
                    dailyMinutesBudget = budget,
                    allowedSubjectIds = allowedSubjects.map { it.id },
                    weakChaptersSummary = weakChapters,
                    academicClass = academicClass
                )
                _generatedPlan.value = goals
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI study plan timed out", e)
                _planError.value = "Plan generation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI study plan failed", e)
                _planError.value = e.localizedMessage ?: "Could not generate study plan."
            } finally {
                _isGeneratingPlan.value = false
            }
        }
    }

    fun applyGeneratedPlan() {
        val goals = _generatedPlan.value
        if (goals.isEmpty()) return
        viewModelScope.launch {
            var added = 0
            for (goal in goals) {
                val result = repository.addStudyGoal(
                    userId = currentUserId,
                    title = goal.title,
                    subjectId = goal.subjectId,
                    chapterTitle = goal.chapterTitle,
                    targetMinutes = goal.targetMinutes,
                    priority = goal.priority
                )
                if (result.isSuccess) added++
            }
            _generatedPlan.value = emptyList()
            _events.tryEmit("Added $added AI-planned revision goals!")
        }
    }

    fun dismissGeneratedPlan() {
        _generatedPlan.value = emptyList()
        _planError.value = null
    }

    // --- Quiz Reminders ---
    fun addReminder(
        title: String,
        subjectId: String,
        hour: Int,
        minute: Int,
        repeatDaily: Boolean,
        requestCode: Int,
        onScheduled: (Int) -> Unit
    ) {
        viewModelScope.launch {
            repository.addQuizReminder(
                userId = currentUserId,
                title = title,
                subjectId = subjectId,
                hour = hour,
                minute = minute,
                repeatDaily = repeatDaily,
                requestCode = requestCode
            ).onSuccess {
                onScheduled(requestCode)
                _events.tryEmit("Quiz reminder saved")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save reminder")
            }
        }
    }

    fun toggleReminder(reminderId: String, enabled: Boolean, onUpdated: () -> Unit) {
        viewModelScope.launch {
            repository.setReminderEnabled(currentUserId, reminderId, enabled)
                .onSuccess { onUpdated() }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not toggle reminder") }
        }
    }

    fun deleteReminder(reminderId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteQuizReminder(currentUserId, reminderId)
                .onSuccess {
                    onDeleted()
                    _events.tryEmit("Reminder removed")
                }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not delete reminder") }
        }
    }

    // --- AI Chat (KITAB AI, JARVIS & FRIDAY) ---
    fun sendAiMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isAiStreaming.value) return

        val persona = _activePersona.value
        val subjectId = _chatSubjectId.value
        val subjectName = SindhSyllabusCatalog.subjectById(subjectId).name
        val chapterTitle = _chatChapterTitle.value
        val historySnapshot = (chatMessagesState.value as? DataUiState.Success)?.data ?: emptyList()

        viewModelScope.launch {
            _isAiStreaming.value = true
            _aiError.value = null
            _streamingReply.value = ""

            repository.saveChatMessage(
                userId = currentUserId,
                persona = persona,
                role = ChatRole.USER,
                text = trimmed,
                subjectId = subjectId,
                chapterTitle = chapterTitle
            )

            try {
                val reply = aiService.streamChatReply(
                    persona = persona,
                    history = historySnapshot,
                    userPrompt = trimmed,
                    subjectName = subjectName,
                    chapterTitle = chapterTitle.ifBlank { null },
                    academicClass = _selectedClass.value,
                    onDelta = { partial -> _streamingReply.value = partial }
                )
                if (reply.isNotBlank()) {
                    repository.saveChatMessage(
                        userId = currentUserId,
                        persona = persona,
                        role = ChatRole.MODEL,
                        text = reply,
                        subjectId = subjectId,
                        chapterTitle = chapterTitle
                    )
                } else {
                    _aiError.value = "${persona.displayName} returned an empty response. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                _aiError.value = "Connection timed out. Please retry your question."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                _aiError.value = e.localizedMessage ?: "${persona.displayName} encountered an error."
            } finally {
                _streamingReply.value = ""
                _isAiStreaming.value = false
            }
        }
    }

    fun clearActivePersonaChat() {
        val persona = _activePersona.value
        viewModelScope.launch {
            repository.clearChatHistoryForPersona(currentUserId, persona)
                .onSuccess { _events.tryEmit("Cleared ${persona.displayName} thread") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Failed to clear chat") }
        }
    }

    fun saveMessageAsNote(title: String, content: String, subjectId: String, personaName: String) {
        viewModelScope.launch {
            repository.saveStudyNote(
                userId = currentUserId,
                title = title,
                content = content,
                subjectId = subjectId,
                sourcePersona = personaName
            ).onSuccess {
                _events.tryEmit("Saved to Focus & Notes")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not save note")
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteStudyNote(currentUserId, noteId)
                .onSuccess { _events.tryEmit("Note deleted") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not delete note") }
        }
    }

    // --- FRIDAY Tactical Toolkit ---
    fun launchFridayToolForChapter(
        subjectId: String,
        chapterTitle: String,
        toolType: FridayToolType
    ) {
        _activePersona.value = AiPersona.FRIDAY
        _chatSubjectId.value = subjectId
        _chatChapterTitle.value = chapterTitle
        _selectedTab.value = AppTab.AI_KITAB
        runFridayTool(toolType)
    }

    fun runFridayTool(toolType: FridayToolType) {
        if (_isRunningFridayTool.value) return
        val subjectInfo = SindhSyllabusCatalog.subjectById(_chatSubjectId.value)
        val chapterFocus = _chatChapterTitle.value

        viewModelScope.launch {
            _activeFridayTool.value = toolType
            _fridayToolResult.value = null
            _fridayToolError.value = null
            _isRunningFridayTool.value = true
            try {
                val activeClass = _selectedClass.value
                val result = when (toolType) {
                    FridayToolType.FORMULAS -> FridayToolResult.Formulas(
                        aiService.generateFormulaSheet(subjectInfo.name, chapterFocus, activeClass)
                    )
                    FridayToolType.NOTES -> FridayToolResult.Notes(
                        aiService.generateStructuredNotes(subjectInfo.name, chapterFocus, activeClass)
                    )
                    FridayToolType.EXAM_TIPS -> FridayToolResult.Tips(
                        aiService.generateExamTips(subjectInfo.name, chapterFocus, activeClass)
                    )
                }
                _fridayToolResult.value = result
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "FRIDAY tool timed out", e)
                _fridayToolError.value = "FRIDAY timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "FRIDAY tool failed", e)
                _fridayToolError.value = e.localizedMessage ?: "Could not generate ${toolType.label}."
            } finally {
                _isRunningFridayTool.value = false
            }
        }
    }

    fun dismissFridayTool() {
        _activeFridayTool.value = null
        _fridayToolResult.value = null
        _fridayToolError.value = null
    }

    fun saveFridayResultToNotes(result: FridayToolResult) {
        val (title, content) = when (result) {
            is FridayToolResult.Formulas -> result.data.title to result.data.toNoteContent()
            is FridayToolResult.Notes -> result.data.title to result.data.toNoteContent()
            is FridayToolResult.Tips -> result.data.title to result.data.toNoteContent()
        }
        saveMessageAsNote(
            title = title,
            content = content,
            subjectId = _chatSubjectId.value,
            personaName = AiPersona.FRIDAY.displayName
        )
    }

    // --- English Writing Studio ---
    fun evaluateEnglishWriting(type: EnglishWritingType, promptTitle: String, draft: String) {
        if (_isEvaluatingWriting.value) return
        if (draft.trim().length < 25) {
            _writingError.value = "Write at least a short paragraph before requesting AI evaluation."
            return
        }
        viewModelScope.launch {
            _isEvaluatingWriting.value = true
            _writingError.value = null
            _writingFeedback.value = null
            try {
                val feedback = aiService.evaluateEnglishWriting(type, promptTitle, draft, _selectedClass.value)
                _writingFeedback.value = feedback
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Writing eval timed out", e)
                _writingError.value = "Evaluation timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Writing eval failed", e)
                _writingError.value = e.localizedMessage ?: "Could not evaluate draft."
            } finally {
                _isEvaluatingWriting.value = false
            }
        }
    }

    fun clearWritingFeedback() {
        _writingFeedback.value = null
        _writingError.value = null
    }

    // --- Focus Pomodoro Timer ---
    fun setFocusPreset(minutes: Int) {
        focusTimerJob?.cancel()
        _focusRunning.value = false
        _focusPresetMinutes.value = minutes
        _focusSecondsLeft.value = minutes * 60
    }

    fun setFocusSubject(subjectId: String) {
        _focusSubjectId.value = subjectId
    }

    fun toggleFocusTimer() {
        if (_focusRunning.value) {
            focusTimerJob?.cancel()
            _focusRunning.value = false
        } else {
            if (_focusSecondsLeft.value <= 0) {
                _focusSecondsLeft.value = _focusPresetMinutes.value * 60
            }
            _focusRunning.value = true
            focusTimerJob = viewModelScope.launch {
                while (_focusSecondsLeft.value > 0 && _focusRunning.value) {
                    delay(1000L)
                    _focusSecondsLeft.value = (_focusSecondsLeft.value - 1).coerceAtLeast(0)
                }
                if (_focusSecondsLeft.value == 0) {
                    _focusRunning.value = false
                    val completedMinutes = _focusPresetMinutes.value
                    if (completedMinutes >= 15) {
                        _focusSessionsToday.value += 1
                        _focusMinutesToday.value += completedMinutes
                    }
                    val subName = SindhSyllabusCatalog.subjectById(_focusSubjectId.value).name
                    _events.tryEmit("Focus session complete! ($completedMinutes min · $subName)")
                }
            }
        }
    }

    fun resetFocusTimer() {
        focusTimerJob?.cancel()
        _focusRunning.value = false
        _focusSecondsLeft.value = _focusPresetMinutes.value * 60
    }

    // --- Quiz / OMR Arena ---
    fun setQuizSubject(subjectId: String) {
        _quizSubjectId.value = subjectId
        _quizChapterTitle.value = "All Chapters (Mixed)"
    }

    fun setQuizChapter(chapterTitle: String) {
        _quizChapterTitle.value = chapterTitle
    }

    fun setQuizDifficulty(difficulty: QuizDifficulty) {
        _quizDifficulty.value = difficulty
    }

    fun setQuizPersona(persona: AiPersona) {
        _quizPersona.value = persona
    }

    fun startAiQuiz(questionCount: Int = 5) {
        if (_isGeneratingQuiz.value) return
        val subjectInfo = SindhSyllabusCatalog.subjectById(_quizSubjectId.value)
        val chapterTitle = _quizChapterTitle.value
        val difficulty = _quizDifficulty.value
        val persona = _quizPersona.value

        viewModelScope.launch {
            _isGeneratingQuiz.value = true
            _quizError.value = null
            _quizQuestions.value = emptyList()
            _quizAnswers.value = emptyMap()
            _quizCurrentIndex.value = 0
            _quizSubmitted.value = false

            try {
                val questions = aiService.generateQuiz(
                    subjectName = subjectInfo.name,
                    chapterTitle = chapterTitle,
                    difficulty = difficulty,
                    questionCount = questionCount,
                    persona = persona,
                    academicClass = _selectedClass.value
                )
                if (questions.isEmpty()) {
                    _quizError.value = "No MCQs were generated. Please try again."
                } else {
                    _quizQuestions.value = questions
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizError.value = "Quiz generation timed out. Please retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _quizError.value = e.localizedMessage ?: "Failed to generate MCQs."
            } finally {
                _isGeneratingQuiz.value = false
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        if (_quizSubmitted.value) return
        _quizAnswers.value = _quizAnswers.value + (questionIndex to optionIndex)
    }

    fun moveQuizQuestion(delta: Int) {
        val total = _quizQuestions.value.size
        if (total == 0) return
        _quizCurrentIndex.value = (_quizCurrentIndex.value + delta).coerceIn(0, total - 1)
    }

    fun submitQuiz() {
        val questions = _quizQuestions.value
        if (questions.isEmpty() || _quizSubmitted.value) return
        val answers = _quizAnswers.value
        val score = questions.indices.count { answers[it] == questions[it].correctIndex }
        _quizSubmitted.value = true

        viewModelScope.launch {
            repository.recordQuizAttempt(
                userId = currentUserId,
                subjectId = _quizSubjectId.value,
                chapterTitle = _quizChapterTitle.value,
                difficulty = _quizDifficulty.value.label,
                score = score,
                totalQuestions = questions.size,
                assistantUsed = _quizPersona.value
            ).onSuccess {
                _events.tryEmit("OMR Score saved: $score / ${questions.size}")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Score could not be synced")
            }
        }
    }

    fun saveBlankOmrResult(subjectId: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizAttempt(
                userId = currentUserId,
                subjectId = subjectId,
                chapterTitle = "Self-Check OMR Sheet",
                difficulty = "Board Pattern",
                score = score,
                totalQuestions = total,
                assistantUsed = AiPersona.KITAB
            ).onSuccess {
                _events.tryEmit("OMR score saved: $score / $total")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Score could not be saved")
            }
        }
    }

    fun resetQuiz() {
        _quizQuestions.value = emptyList()
        _quizAnswers.value = emptyMap()
        _quizCurrentIndex.value = 0
        _quizSubmitted.value = false
        _quizError.value = null
    }

    override fun onCleared() {
        focusTimerJob?.cancel()
        super.onCleared()
    }
}
