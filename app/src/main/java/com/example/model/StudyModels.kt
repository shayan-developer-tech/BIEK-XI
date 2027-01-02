package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Calendar
import java.util.TimeZone

enum class AcademicClass(
    val number: Int,
    val label: String,
    val partLabel: String,
    val boardName: String
) {
    CLASS_9(9, "Class 9", "SSC-I", "BSEK Karachi"),
    CLASS_10(10, "Class 10", "SSC-II", "BSEK Karachi"),
    CLASS_11(11, "Class 11", "HSC-I", "BIEK Karachi"),
    CLASS_12(12, "Class 12", "HSC-II", "BIEK Karachi");

    val fullTitle: String get() = "$boardName $label ($partLabel)"

    companion object {
        fun fromNumber(num: Int): AcademicClass =
            entries.firstOrNull { it.number == num } ?: CLASS_11
        fun fromRaw(raw: String?): AcademicClass =
            entries.firstOrNull { it.name == raw } ?: CLASS_11
    }
}

enum class ExamGroup(
    val label: String,
    val shortLabel: String,
    val classes: Set<AcademicClass>,
    val isHscGroup: Boolean
) {
    // SSC Groups (Class 9 & 10 — BSEK Karachi)
    SCIENCE_BIO("Science (Bio)", "Sci-Bio", setOf(AcademicClass.CLASS_9, AcademicClass.CLASS_10), false),
    SCIENCE_CS("Science (CS)", "Sci-CS", setOf(AcademicClass.CLASS_9, AcademicClass.CLASS_10), false),
    GENERAL_ARTS("General / Arts", "General", setOf(AcademicClass.CLASS_9, AcademicClass.CLASS_10), false),

    // HSC Groups (Class 11 & 12 — BIEK Karachi)
    PRE_ENGINEERING("Pre-Engineering", "Pre-Eng", setOf(AcademicClass.CLASS_11, AcademicClass.CLASS_12), true),
    PRE_MEDICAL("Pre-Medical", "Pre-Med", setOf(AcademicClass.CLASS_11, AcademicClass.CLASS_12), true),
    COMPUTER_SCIENCE("Science General (CS)", "CS", setOf(AcademicClass.CLASS_11, AcademicClass.CLASS_12), true),
    COMMERCE("Commerce", "Commerce", setOf(AcademicClass.CLASS_11, AcademicClass.CLASS_12), true),
    HUMANITIES("Humanities", "Humanities", setOf(AcademicClass.CLASS_11, AcademicClass.CLASS_12), true);

    companion object {
        fun fromRaw(raw: String?): ExamGroup =
            entries.firstOrNull { it.name == raw } ?: PRE_ENGINEERING

        fun groupsForClass(academicClass: AcademicClass): List<ExamGroup> =
            entries.filter { academicClass in it.classes }
    }
}

enum class ChapterStatus(val label: String, val defaultPercent: Int) {
    NOT_STARTED("Not Started", 0),
    IN_PROGRESS("In Progress", 45),
    REVISED("Revised", 80),
    MASTERED("Mastered", 100);

    companion object {
        fun fromRaw(raw: String?): ChapterStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_STARTED
    }
}

enum class GoalPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromRaw(raw: String?): GoalPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class AiPersona(val displayName: String, val tagline: String) {
    KITAB(
        displayName = "KITAB AI",
        tagline = "STBB Textbook Q&A, Past Papers & Concepts"
    ),
    JARVIS(
        displayName = "JARVIS",
        tagline = "STBB Textbook Mentor & Concept Architect"
    ),
    FRIDAY(
        displayName = "FRIDAY",
        tagline = "Formulas, Structured Notes & BIEK Exam Tips"
    );

    companion object {
        fun fromRaw(raw: String?): AiPersona =
            entries.firstOrNull { it.name == raw } ?: KITAB
    }
}

enum class ChatRole {
    USER,
    MODEL;

    companion object {
        fun fromRaw(raw: String?): ChatRole =
            entries.firstOrNull { it.name == raw } ?: MODEL
    }
}

enum class QuizDifficulty(val label: String) {
    BOARD_STANDARD("Board Standard"),
    CONCEPTUAL("Conceptual"),
    NUMERICAL_HARD("Hard / Numerical")
}

// --- Static STBB Curriculum Catalog Models ---
data class PaperSectionDetail(
    val sectionName: String,
    val marks: Int,
    val durationMinutes: Int,
    val attemptRule: String,
    val description: String
)

data class SubjectInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val totalMarks: Int,
    val practicalMarks: Int = 0,
    val durationMinutes: Int = 180,
    val mcqCount: Int,
    val passingPercent: Int = 33,
    val paperPattern: String,
    val sections: List<PaperSectionDetail> = emptyList(),
    val examTip: String = "",
    val groups: Set<ExamGroup>,
    val academicClass: AcademicClass = AcademicClass.CLASS_11
)

data class SyllabusChapter(
    val id: String,
    val subjectId: String,
    val number: Int,
    val title: String,
    val keyTopics: String,
    val weightageTag: String,
    val subtopics: List<String> = emptyList()
) {
    val allSubtopics: List<String>
        get() = if (subtopics.isNotEmpty()) {
            subtopics
        } else {
            keyTopics.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
}

// --- English Writing Studio Models ---
enum class EnglishWritingType(
    val label: String,
    val maxMarks: Int,
    val targetWords: String,
    val structureGuide: List<String>,
    val samplePrompts: List<String>
) {
    ESSAY(
        label = "Essay",
        maxMarks = 15,
        targetWords = "250–300 words",
        structureGuide = listOf(
            "Title + engaging hook & clear thesis statement",
            "3 focused body paragraphs with examples from Pakistan/daily life",
            "Strong conclusion summarizing your main argument"
        ),
        samplePrompts = listOf(
            "Role of Artificial Intelligence in Education",
            "Impact of Social Media on Youth in Karachi",
            "Energy Crisis in Pakistan: Causes and Solutions"
        )
    ),
    FORMAL_LETTER(
        label = "Letter / App",
        maxMarks = 10,
        targetWords = "150–200 words",
        structureGuide = listOf(
            "Sender address / Examination Hall, City A.B.C. & date",
            "Receiver designation & Subject line (crisp & bold)",
            "Polite opening, core request/issue, closing ('Yours faithfully')"
        ),
        samplePrompts = listOf(
            "Letter to the Editor about poor drainage in your area",
            "Application to Principal for fee concession / scholarship",
            "Letter to friend advising better study habits for HSC-I"
        )
    ),
    STORY(
        label = "Story",
        maxMarks = 10,
        targetWords = "180–220 words",
        structureGuide = listOf(
            "Clear title & setting introduction",
            "Rising conflict / turning point with realistic dialogue",
            "Resolution + memorable moral line at the end"
        ),
        samplePrompts = listOf(
            "Where there is a will, there is a way",
            "A friend in need is a friend indeed",
            "Honesty is the best policy"
        )
    ),
    PRECIS(
        label = "Precis / Summary",
        maxMarks = 10,
        targetWords = "1/3 of original",
        structureGuide = listOf(
            "Read passage twice and underline central ideas only",
            "Write in your own words in past/third person (no examples)",
            "Give an apt short title (2–5 words) at the top"
        ),
        samplePrompts = listOf(
            "Summarize a passage on Quaid-e-Azam's vision for youth",
            "Precis on climate change challenges in coastal cities",
            "Summary of the theme in 'The Necklace'"
        )
    ),
    CHARACTER_SKETCH(
        label = "Character / Poem",
        maxMarks = 10,
        targetWords = "150–200 words",
        structureGuide = listOf(
            "Introduction naming the author/poet and literary work",
            "3 key traits or poetic themes with textual references",
            "Brief conclusion noting the lesson or central idea"
        ),
        samplePrompts = listOf(
            "Character sketch of Kreton (A Visit to a Small Planet)",
            "Central idea of 'The Character of a Happy Life'",
            "Character analysis of Mathilde Loisel (The Necklace)"
        )
    ),
    DIALOGUE(
        label = "Dialogue / Report",
        maxMarks = 10,
        targetWords = "160–220 words",
        structureGuide = listOf(
            "Set the context (2 lines) or report headline + byline",
            "Balanced, natural exchanges with clear speaker tags",
            "Logical wrap-up or clear recommendations"
        ),
        samplePrompts = listOf(
            "Dialogue between two students preparing for BIEK 2027",
            "Report on Annual Science Exhibition at your college",
            "Dialogue between doctor and patient on healthy routine"
        )
    )
}

data class EnglishWritingFeedback(
    val score: Int,
    val maxMarks: Int,
    val gradeLabel: String,
    val grammarScore: Int,
    val structureScore: Int,
    val vocabularyScore: Int,
    val strengths: List<String>,
    val improvements: List<String>,
    val upgradedOpening: String,
    val examinerNote: String
)

// --- Quiz Runtime Models ---
data class GeneratedQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val chapterRef: String,
    val explanation: String
)

data class GeneratedDailyGoal(
    val title: String,
    val subjectId: String,
    val chapterTitle: String,
    val targetMinutes: Int,
    val priority: GoalPriority
)

// --- FRIDAY Specialized Toolkit Models ---
enum class FridayToolType(val label: String) {
    FORMULAS("Formula Sheet"),
    NOTES("Study Notes"),
    EXAM_TIPS("Exam Tips")
}

data class FormulaEntry(
    val name: String,
    val equation: String,
    val siUnit: String,
    val whenToUse: String
)

data class FormulaSheetResult(
    val title: String,
    val chapterRef: String,
    val formulas: List<FormulaEntry>,
    val quickTip: String
) {
    fun toNoteContent(): String = buildString {
        appendLine("**Reference:** $chapterRef")
        appendLine()
        formulas.forEach { f ->
            appendLine("### ${f.name}")
            appendLine("```")
            appendLine("${f.equation}   [Unit: ${f.siUnit}]")
            appendLine("```")
            appendLine("- **Use when:** ${f.whenToUse}")
            appendLine()
        }
        if (quickTip.isNotBlank()) {
            appendLine("**FRIDAY Tip:** $quickTip")
        }
    }.trim().take(6000)
}

data class StructuredStudyNoteResult(
    val title: String,
    val chapterRef: String,
    val keyDefinitions: List<String>,
    val coreConcepts: List<String>,
    val sectionBHints: List<String>,
    val sectionCHints: List<String>,
    val commonTraps: List<String>
) {
    fun toNoteContent(): String = buildString {
        appendLine("**Reference:** $chapterRef")
        if (keyDefinitions.isNotEmpty()) {
            appendLine("\n## Key Definitions")
            keyDefinitions.forEach { appendLine("- $it") }
        }
        if (coreConcepts.isNotEmpty()) {
            appendLine("\n## Core Takeaways")
            coreConcepts.forEach { appendLine("- $it") }
        }
        if (sectionBHints.isNotEmpty()) {
            appendLine("\n## Section B (Short Qs)")
            sectionBHints.forEach { appendLine("- $it") }
        }
        if (sectionCHints.isNotEmpty()) {
            appendLine("\n## Section C (Detailed Qs)")
            sectionCHints.forEach { appendLine("- $it") }
        }
        if (commonTraps.isNotEmpty()) {
            appendLine("\n## Common Exam Traps")
            commonTraps.forEach { appendLine("- $it") }
        }
    }.trim().take(6000)
}

data class ExamTipsResult(
    val title: String,
    val chapterRef: String,
    val timeAllocation: String,
    val highYieldTopics: List<String>,
    val examinerTraps: List<String>,
    val memoryTricks: List<String>,
    val presentationTips: List<String>
) {
    fun toNoteContent(): String = buildString {
        appendLine("**Reference:** $chapterRef")
        appendLine("**Time Strategy:** $timeAllocation")
        if (highYieldTopics.isNotEmpty()) {
            appendLine("\n## High-Yield Topics")
            highYieldTopics.forEach { appendLine("- $it") }
        }
        if (examinerTraps.isNotEmpty()) {
            appendLine("\n## Examiner Traps to Avoid")
            examinerTraps.forEach { appendLine("- $it") }
        }
        if (memoryTricks.isNotEmpty()) {
            appendLine("\n## Memory Tricks & Mnemonics")
            memoryTricks.forEach { appendLine("- $it") }
        }
        if (presentationTips.isNotEmpty()) {
            appendLine("\n## Full-Marks Presentation Tips")
            presentationTips.forEach { appendLine("- $it") }
        }
    }.trim().take(6000)
}

sealed interface FridayToolResult {
    data class Formulas(val data: FormulaSheetResult) : FridayToolResult
    data class Notes(val data: StructuredStudyNoteResult) : FridayToolResult
    data class Tips(val data: ExamTipsResult) : FridayToolResult
}

// --- Firestore Models (All defaults, @Keep, @IgnoreExtraProperties, @DocumentId, no `is`-prefix Booleans) ---
object ExamDefaults {
    fun defaultExamDateMillis2027(): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi")).apply {
            set(2027, Calendar.MAY, 15, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val examGroup: String = ExamGroup.PRE_ENGINEERING.name,
    val examTargetDateMillis: Long = ExamDefaults.defaultExamDateMillis2027(),
    val dailyTargetMinutes: Long = 180L,
    val studyStreak: Long = 0L,
    val lastActiveDay: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun groupEnum(): ExamGroup = ExamGroup.fromRaw(examGroup)
}

@Keep
@IgnoreExtraProperties
data class ChapterProgress(
    @DocumentId val id: String = "",
    val chapterId: String = "",
    val subjectId: String = "",
    val status: String = ChapterStatus.NOT_STARTED.name,
    val progressPercent: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): ChapterStatus = ChapterStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class StudyGoal(
    @DocumentId val id: String = "",
    val title: String = "",
    val subjectId: String = "physics",
    val chapterTitle: String = "",
    val targetMinutes: Long = 45L,
    val priority: String = GoalPriority.MEDIUM.name,
    val completed: Boolean = false,
    val targetDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun priorityEnum(): GoalPriority = GoalPriority.fromRaw(priority)
}

@Keep
@IgnoreExtraProperties
data class QuizReminder(
    @DocumentId val id: String = "",
    val title: String = "",
    val subjectId: String = "physics",
    val hour: Long = 19L,
    val minute: Long = 0L,
    val enabled: Boolean = true,
    val repeatDaily: Boolean = true,
    val requestCode: Long = 1001L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val subjectId: String = "physics",
    val chapterTitle: String = "",
    val difficulty: String = QuizDifficulty.BOARD_STANDARD.label,
    val score: Long = 0L,
    val totalQuestions: Long = 5L,
    val assistantUsed: String = AiPersona.JARVIS.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun assistantEnum(): AiPersona = AiPersona.fromRaw(assistantUsed)
}

@Keep
@IgnoreExtraProperties
data class ChatMessageRecord(
    @DocumentId val id: String = "",
    val persona: String = AiPersona.JARVIS.name,
    val role: String = ChatRole.USER.name,
    val text: String = "",
    val subjectId: String = "",
    val chapterTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun personaEnum(): AiPersona = AiPersona.fromRaw(persona)
    fun roleEnum(): ChatRole = ChatRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val title: String = "",
    val content: String = "",
    val subjectId: String = "physics",
    val sourcePersona: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomChapter(
    @DocumentId val id: String = "",
    val subjectId: String = "physics",
    val title: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}
