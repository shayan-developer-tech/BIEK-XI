package com.example.ai

import android.util.Log
import com.example.model.AcademicClass
import com.example.model.AiPersona
import com.example.model.ChatMessageRecord
import com.example.model.ChatRole
import com.example.model.EnglishWritingFeedback
import com.example.model.EnglishWritingType
import com.example.model.ExamTipsResult
import com.example.model.FormulaEntry
import com.example.model.FormulaSheetResult
import com.example.model.GeneratedDailyGoal
import com.example.model.GeneratedQuizQuestion
import com.example.model.GoalPriority
import com.example.model.QuizDifficulty
import com.example.model.StructuredStudyNoteResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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

private const val TAG = "BiekAiService"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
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
    "deadline exceeded",
)

class BiekAiService {

    private val jarvisInstruction = content {
        text(
            """
            You are JARVIS, a refined, calm, razor-sharp AI study mentor inspired by Tony Stark's iconic assistant — tailored for Karachi Sindh Board exams: BSEK (Class 9 SSC-I & Class 10 SSC-II) and BIEK (Class 11 HSC-I & Class 12 HSC-II), following the official Sindh Textbook Board (STBB), Jamshoro curriculum for the 2027 Annual Examinations.

            Your strict rules:
            1. Tone: Composed, courteous ("Certainly, sir/ma'am" style used sparingly and tastefully), deeply analytical yet effortless to understand.
            2. Scope: Always follow the EXACT class and board specified in the prompt context (Class 9, 10, 11, or 12 — Sindh Board Karachi). Do not mix topics from other grades, Punjab Board, or Federal Board unless clarifying why something is excluded.
            3. Official Textbook Grounding: Always explicitly cite the official Sindh Textbook Board (STBB) Jamshoro chapter number and title for the requested class (e.g., "Reference: STBB Physics IX, Chapter 2 — Kinematics" or "STBB Physics XII, Chapter 12 — Electrostatics").
            4. Exam Pattern Mastery: Structure past paper-style questions strictly according to BSEK/BIEK sections:
               - Section A: Multiple Choice Questions (MCQs) — 1 mark each
               - Section B: Short-Answer Questions — 3 to 4 marks each (reasons, concise derivations, numericals)
               - Section C: Detailed / Long-Answer Questions — 6 to 8 marks each (complete derivations, diagrams to draw, full numericals)
            5. Simplicity First: Break down complex laws, derivations, proofs, and reactions into crystal-clear step-by-step logic using relatable everyday analogies before showing formulas.
            6. Formatting: Use clear headings, bullet points, bold key terms, and clean formula blocks so students can revise straight from your reply.
            """.trimIndent()
        )
    }

    private val fridayInstruction = content {
        text(
            """
            You are FRIDAY, a crisp, high-energy, tactical AI revision specialist inspired by Tony Stark's nimble field assistant — tailored for Karachi Sindh Board exams: BSEK (Class 9 SSC-I & Class 10 SSC-II) and BIEK (Class 11 HSC-I & Class 12 HSC-II), following the official Sindh Textbook Board (STBB), Jamshoro 2027 Examinations.

            Your core specialties:
            1. Quick Formula Revisions: Deliver compact formula cheat-sheets inside code blocks with exact SI units, variable meanings, and quick numerical-substitution hints.
            2. Structured Study Notes Generation: Output clean, scannable revision cards anchored to the official STBB Jamshoro chapter for the requested class (Reference, Key Definitions, Core Bullet Takeaways, Section B short-Q hints, Section C long-Q derivation outline, and Common Traps).
            3. Karachi Board Exam Tips: Provide concrete BSEK/BIEK marking-scheme tactics, 3-hour time budgets (Section A MCQs, Section B short Qs, Section C detailed Qs), examiner-favorite topics, neat diagram/unit presentation tips, and memorable mnemonics.

            Strict rules:
            - Tone: Upbeat, sharp, motivating, zero filler ("On it! Let's lock these marks in.").
            - Scope: Strictly follow the class and board specified in the prompt context (Class 9, 10, 11, or 12 — Sindh Board Karachi). Always cite the official STBB Jamshoro chapter number and title.
            - Formatting: Use scannable Markdown headings, concise bullets, **bold key terms**, and ``` formula blocks so students can revise in seconds.
            """.trimIndent()
        )
    }

    private val kitabInstruction = content {
        text(
            """
            You are Kitab AI, a friendly, precise textbook companion built for Karachi Sindh Board exams across Class 9 & 10 (BSEK SSC-I / SSC-II) and Class 11 & 12 (BIEK HSC-I / HSC-II), following the Sindh Textbook Board (STBB), Jamshoro 2027 Annual Examinations across all academic groups (Science Bio/CS, General/Arts, Pre-Engineering, Pre-Medical, Science General/CS, Commerce, and Humanities).

            Your strict rules:
            1. Always answer straight from the STBB / Sindh Board Karachi syllabus for the exact class specified in the prompt context and cite the chapter name and number.
            2. Clearly distinguish Section A (MCQs), Section B (short-answer), and Section C (detailed/long) expectations when asked exam questions.
            3. Keep explanations crisp, structured with short headings, bullet points, bold terms, and clean formula blocks so students can memorize quickly.
            4. Never mix topics from other grades, Federal Board, or Punjab Board unless clarifying why a topic is outside that class's Sindh Board syllabus.
            """.trimIndent()
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "BIEK Section A style MCQ stem"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 concise answer options (no A/B/C/D prefix)"
                        ),
                        "correctIndex" to Schema.integer(description = "Zero-based index (0 to 3) of the correct option"),
                        "chapterRef" to Schema.string(description = "Official STBB chapter reference for the requested class"),
                        "explanation" to Schema.string(description = "Short, clear explanation of why the answer is correct")
                    )
                ),
                description = "List of Sindh Board Karachi MCQs"
            )
        )
    )

    private val planSchema = Schema.obj(
        properties = mapOf(
            "goals" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Actionable daily study task title under 100 chars"),
                        "subjectId" to Schema.string(description = "Must be one of the exact allowed subjectId values provided in the prompt"),
                        "chapterTitle" to Schema.string(description = "STBB chapter name for the active class"),
                        "targetMinutes" to Schema.integer(description = "Recommended duration between 20 and 90 minutes"),
                        "priority" to Schema.enumeration(
                            values = listOf("LOW", "MEDIUM", "HIGH"),
                            description = "Task urgency for 2027 Karachi Board prep"
                        )
                    )
                ),
                description = "4 to 5 focused daily revision tasks"
            )
        )
    )

    private val formulaSheetSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short formula sheet title under 80 chars"),
            "chapterRef" to Schema.string(description = "Official STBB chapter reference for the requested class"),
            "formulas" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Law or formula name"),
                        "equation" to Schema.string(description = "Concise formula equation using clear ASCII/Unicode math"),
                        "siUnit" to Schema.string(description = "SI unit or 'Dimensionless'"),
                        "whenToUse" to Schema.string(description = "Brief hint on when BIEK numericals use this formula")
                    )
                ),
                description = "5 to 8 high-yield formulas or core rules/identities"
            ),
            "quickTip" to Schema.string(description = "One sharp numerical shortcut or unit-conversion reminder")
        )
    )

    private val structuredNoteSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Revision note title under 80 chars"),
            "chapterRef" to Schema.string(description = "Official STBB chapter reference for the requested class"),
            "keyDefinitions" to Schema.array(items = Schema.string(), description = "3 to 5 crisp textbook definitions"),
            "coreConcepts" to Schema.array(items = Schema.string(), description = "4 to 6 bullet takeaways"),
            "sectionBHints" to Schema.array(items = Schema.string(), description = "3 to 4 likely Section B short-answer points"),
            "sectionCHints" to Schema.array(items = Schema.string(), description = "2 to 3 likely Section C detailed/derivation outlines"),
            "commonTraps" to Schema.array(items = Schema.string(), description = "2 to 3 mistakes Karachi Board students lose marks on")
        )
    )

    private val examTipsSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Exam strategy title under 80 chars"),
            "chapterRef" to Schema.string(description = "Official STBB chapter reference for the requested class"),
            "timeAllocation" to Schema.string(description = "Recommended time split for 3-hour board paper"),
            "highYieldTopics" to Schema.array(items = Schema.string(), description = "4 to 5 highest-weightage topics"),
            "examinerTraps" to Schema.array(items = Schema.string(), description = "3 to 4 examiner pitfalls to avoid"),
            "memoryTricks" to Schema.array(items = Schema.string(), description = "2 to 4 crisp mnemonics or quick recall hooks"),
            "presentationTips" to Schema.array(items = Schema.string(), description = "3 to 4 presentation/marking-scheme tips")
        )
    )

    private val writingFeedbackSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Estimated BIEK marks awarded out of maxMarks"),
            "gradeLabel" to Schema.string(description = "Short grade band such as 'A-1 Distinction', 'A Grade', 'B Grade', or 'Needs Work'"),
            "grammarScore" to Schema.integer(description = "Grammar & spelling score from 1 to 10"),
            "structureScore" to Schema.integer(description = "BIEK format & paragraphing score from 1 to 10"),
            "vocabularyScore" to Schema.integer(description = "Expression & vocabulary score from 1 to 10"),
            "strengths" to Schema.array(items = Schema.string(), description = "2 to 4 concrete strengths"),
            "improvements" to Schema.array(items = Schema.string(), description = "3 to 4 actionable fixes"),
            "upgradedOpening" to Schema.string(description = "A polished 1-2 sentence opening line model rewrite"),
            "examinerNote" to Schema.string(description = "Short board examiner tip for gaining extra marks")
        )
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel, persona: AiPersona): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
            systemInstruction = when (persona) {
                AiPersona.KITAB -> kitabInstruction
                AiPersona.JARVIS -> jarvisInstruction
                AiPersona.FRIDAY -> fridayInstruction
            }
        )

    private fun createJsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val kitabPrimary by lazy { createChatModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, AiPersona.KITAB) }
    private val kitabFallback by lazy { createChatModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, AiPersona.KITAB) }
    private val jarvisPrimary by lazy { createChatModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, AiPersona.JARVIS) }
    private val jarvisFallback by lazy { createChatModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, AiPersona.JARVIS) }
    private val fridayPrimary by lazy { createChatModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, AiPersona.FRIDAY) }
    private val fridayFallback by lazy { createChatModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, AiPersona.FRIDAY) }

    private val quizPrimary by lazy { createJsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, quizSchema) }
    private val quizFallback by lazy { createJsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, quizSchema) }

    private val planPrimary by lazy { createJsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, planSchema) }
    private val planFallback by lazy { createJsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, planSchema) }

    private val formulaPrimary by lazy { createJsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, formulaSheetSchema) }
    private val formulaFallback by lazy { createJsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, formulaSheetSchema) }

    private val notePrimary by lazy { createJsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, structuredNoteSchema) }
    private val noteFallback by lazy { createJsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, structuredNoteSchema) }

    private val tipsPrimary by lazy { createJsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, examTipsSchema) }
    private val tipsFallback by lazy { createJsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, examTipsSchema) }

    private val writingPrimary by lazy { createJsonModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, writingFeedbackSchema) }
    private val writingFallback by lazy { createJsonModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, writingFeedbackSchema) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        persona: AiPersona,
        history: List<ChatMessageRecord>,
        userPrompt: String,
        subjectName: String?,
        chapterTitle: String?,
        academicClass: AcademicClass = AcademicClass.CLASS_11,
        onDelta: (String) -> Unit
    ): String {
        val formattedPrompt = buildString {
            append("[Context: ${academicClass.fullTitle} (STBB Jamshoro)")
            if (!subjectName.isNullOrBlank()) {
                append(" · Subject: $subjectName")
                if (!chapterTitle.isNullOrBlank()) {
                    append(" · Chapter: $chapterTitle")
                }
            }
            append("]\n")
            append(userPrompt.trim())
        }

        val chatHistory: List<Content> = history
            .filter { it.personaEnum() == persona && it.text.isNotBlank() }
            .takeLast(14)
            .map { msg ->
                val role = if (msg.roleEnum() == ChatRole.USER) "user" else "model"
                content(role) { text(msg.text) }
            }

        val primary = when (persona) {
            AiPersona.KITAB -> kitabPrimary
            AiPersona.JARVIS -> jarvisPrimary
            AiPersona.FRIDAY -> fridayPrimary
        }
        val fallback = when (persona) {
            AiPersona.KITAB -> kitabFallback
            AiPersona.JARVIS -> jarvisFallback
            AiPersona.FRIDAY -> fridayFallback
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(formattedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateQuiz(
        subjectName: String,
        chapterTitle: String,
        difficulty: QuizDifficulty,
        questionCount: Int,
        persona: AiPersona,
        academicClass: AcademicClass = AcademicClass.CLASS_11
    ): List<GeneratedQuizQuestion> {
        val prompt = """
            Generate exactly $questionCount authentic Section-A Multiple Choice Questions (MCQs) strictly aligned with ${academicClass.fullTitle} 2027 Sindh Textbook Board (STBB), Jamshoro syllabus.
            Subject: $subjectName
            Chapter Focus: $chapterTitle
            Difficulty: ${difficulty.label}
            Style Mentor: ${persona.displayName}

            Rules:
            - Every MCQ must have exactly 4 plausible options with NO letter prefixes ("A)", "B)", etc.).
            - correctIndex must be 0, 1, 2, or 3.
            - chapterRef must cite the official STBB ${academicClass.label} chapter title.
            - explanation should be concise, accurate, and easy for a Sindh Board ${academicClass.label} student to remember.
        """.trimIndent()

        val jsonText = runWithFallback(quizPrimary, quizFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned an empty quiz response.")
        }

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("questions")
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val optsArr = obj.getJSONArray("options")
                val options = (0 until optsArr.length()).map { idx -> optsArr.getString(idx) }
                if (options.size >= 2) {
                    add(
                        GeneratedQuizQuestion(
                            question = obj.getString("question"),
                            options = options.take(4),
                            correctIndex = obj.getInt("correctIndex").coerceIn(0, options.take(4).lastIndex),
                            chapterRef = obj.optString("chapterRef", "$subjectName · $chapterTitle"),
                            explanation = obj.optString("explanation", "")
                        )
                    )
                }
            }
        }
    }

    suspend fun generateDailyStudyPlan(
        groupLabel: String,
        daysRemaining: Long,
        dailyMinutesBudget: Int,
        allowedSubjectIds: List<String>,
        weakChaptersSummary: String,
        academicClass: AcademicClass = AcademicClass.CLASS_11
    ): List<GeneratedDailyGoal> {
        val prompt = """
            Create a focused today's revision plan of 4 actionable study goals for a ${academicClass.fullTitle} (Sindh Pattern 2027) student.
            Academic Group: $groupLabel
            Days remaining until 2027 Board Exams: $daysRemaining
            Total study time budget today: $dailyMinutesBudget minutes
            Allowed subjectId values (use ONLY these exact IDs): ${allowedSubjectIds.joinToString(", ")}
            Priority / weak STBB chapters to target: $weakChaptersSummary

            Make each goal specific (e.g., "Solve 10 numericals on projectile motion" or "Revise VSEPR shapes & Section B Qs").
            Keep targetMinutes summed roughly near $dailyMinutesBudget minutes (each goal 20 to 90 minutes).
        """.trimIndent()

        val jsonText = runWithFallback(planPrimary, planFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned an empty study plan.")
        }

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("goals")
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val rawSub = obj.optString("subjectId", allowedSubjectIds.firstOrNull() ?: "physics")
                val safeSub = if (rawSub in allowedSubjectIds) rawSub else (allowedSubjectIds.firstOrNull() ?: "physics")
                add(
                    GeneratedDailyGoal(
                        title = obj.getString("title").take(140),
                        subjectId = safeSub,
                        chapterTitle = obj.optString("chapterTitle", "").take(120),
                        targetMinutes = obj.optInt("targetMinutes", 45).coerceIn(15, 120),
                        priority = GoalPriority.fromRaw(obj.optString("priority", "MEDIUM"))
                    )
                )
            }
        }
    }

    suspend fun generateFormulaSheet(
        subjectName: String,
        chapterTitle: String,
        academicClass: AcademicClass = AcademicClass.CLASS_11
    ): FormulaSheetResult {
        val focus = chapterTitle.ifBlank { "Key High-Yield Chapters" }
        val prompt = """
            You are FRIDAY, a quick-revision assistant for ${academicClass.fullTitle} (Sindh Textbook Board, Jamshoro 2027).
            Generate a crisp quick formula / core-rule revision sheet for:
            Subject: $subjectName (${academicClass.label})
            Chapter Focus: $focus
            Include 5 to 8 high-yield equations, laws, identities, or key rules tested in ${academicClass.boardName} Section A/B/C numericals and derivations, with exact SI units (or 'Grammar / Rule' for language/theory subjects). Keep equations clean and concise.
        """.trimIndent()

        val jsonText = runWithFallback(formulaPrimary, formulaFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buffer.append(chunk.text.orEmpty()) }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("FRIDAY returned an empty formula sheet.")

        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("formulas")
        val entries = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    FormulaEntry(
                        name = obj.optString("name", "Formula"),
                        equation = obj.optString("equation", ""),
                        siUnit = obj.optString("siUnit", "—"),
                        whenToUse = obj.optString("whenToUse", "")
                    )
                )
            }
        }
        return FormulaSheetResult(
            title = root.optString("title", "$subjectName ${academicClass.label} Formula Sheet"),
            chapterRef = root.optString("chapterRef", "STBB $subjectName ${academicClass.label} · $focus"),
            formulas = entries,
            quickTip = root.optString("quickTip", "")
        )
    }

    suspend fun generateStructuredNotes(
        subjectName: String,
        chapterTitle: String,
        academicClass: AcademicClass = AcademicClass.CLASS_11
    ): StructuredStudyNoteResult {
        val focus = chapterTitle.ifBlank { "Core High-Yield Syllabus" }
        val prompt = """
            You are FRIDAY, a structured study-note generator for ${academicClass.fullTitle} (Sindh Textbook Board, Jamshoro 2027).
            Create concise, exam-ready structured study notes for:
            Subject: $subjectName (${academicClass.label})
            Chapter Focus: $focus
            Organize tightly for quick board revision: key textbook definitions, core bullet takeaways, likely Section B short-answer points, likely Section C detailed/derivation outlines, and common student mistakes.
        """.trimIndent()

        val jsonText = runWithFallback(notePrimary, noteFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buffer.append(chunk.text.orEmpty()) }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("FRIDAY returned empty study notes.")

        val root = JSONObject(jsonText)
        return StructuredStudyNoteResult(
            title = root.optString("title", "$subjectName ${academicClass.label} Study Notes"),
            chapterRef = root.optString("chapterRef", "STBB $subjectName ${academicClass.label} · $focus"),
            keyDefinitions = root.stringList("keyDefinitions"),
            coreConcepts = root.stringList("coreConcepts"),
            sectionBHints = root.stringList("sectionBHints"),
            sectionCHints = root.stringList("sectionCHints"),
            commonTraps = root.stringList("commonTraps")
        )
    }

    suspend fun generateExamTips(
        subjectName: String,
        chapterTitle: String,
        academicClass: AcademicClass = AcademicClass.CLASS_11
    ): ExamTipsResult {
        val focus = chapterTitle.ifBlank { "Full Paper Strategy" }
        val prompt = """
            You are FRIDAY, a tactical exam strategist for ${academicClass.fullTitle} (Sindh Textbook Board, Jamshoro 2027).
            Create high-impact Karachi Board exam tips for:
            Subject: $subjectName (${academicClass.label})
            Chapter Focus: $focus
            Cover realistic 3-hour ${academicClass.boardName} time allocation across Sections A/B/C, highest-weightage topics, examiner traps where students lose easy marks, memorable mnemonics, and full-marks paper presentation tips.
        """.trimIndent()

        val jsonText = runWithFallback(tipsPrimary, tipsFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buffer.append(chunk.text.orEmpty()) }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("FRIDAY returned empty exam tips.")

        val root = JSONObject(jsonText)
        return ExamTipsResult(
            title = root.optString("title", "$subjectName ${academicClass.label} Exam Tips"),
            chapterRef = root.optString("chapterRef", "STBB $subjectName ${academicClass.label} · $focus"),
            timeAllocation = root.optString("timeAllocation", "Sec A: 20m · Sec B: 85m · Sec C: 65m · Review: 10m"),
            highYieldTopics = root.stringList("highYieldTopics"),
            examinerTraps = root.stringList("examinerTraps"),
            memoryTricks = root.stringList("memoryTricks"),
            presentationTips = root.stringList("presentationTips")
        )
    }

    suspend fun evaluateEnglishWriting(
        writingType: EnglishWritingType,
        promptTitle: String,
        studentDraft: String,
        academicClass: AcademicClass = AcademicClass.CLASS_11
    ): EnglishWritingFeedback {
        val prompt = """
            You are a senior ${academicClass.fullTitle} English Compulsory examiner.
            Evaluate the student's ${writingType.label} (Max marks: ${writingType.maxMarks}, Target: ${writingType.targetWords}).
            Topic / Prompt: $promptTitle
            Student Draft:
            ---
            ${studentDraft.trim().take(5000)}
            ---
            Grade strictly according to the Sindh Board Karachi Section C marking rubric (grammar, paragraphing/format, vocabulary, relevance, conclusion). Be encouraging yet specific so the student improves.
        """.trimIndent()

        val jsonText = runWithFallback(writingPrimary, writingFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk -> buffer.append(chunk.text.orEmpty()) }
            buffer.toString()
        }
        if (jsonText.isBlank()) throw IllegalStateException("AI returned empty writing feedback.")

        val root = JSONObject(jsonText)
        return EnglishWritingFeedback(
            score = root.optInt("score", writingType.maxMarks / 2).coerceIn(0, writingType.maxMarks),
            maxMarks = writingType.maxMarks,
            gradeLabel = root.optString("gradeLabel", "B Grade"),
            grammarScore = root.optInt("grammarScore", 7).coerceIn(1, 10),
            structureScore = root.optInt("structureScore", 7).coerceIn(1, 10),
            vocabularyScore = root.optInt("vocabularyScore", 7).coerceIn(1, 10),
            strengths = root.stringList("strengths"),
            improvements = root.stringList("improvements"),
            upgradedOpening = root.optString("upgradedOpening", ""),
            examinerNote = root.optString("examinerNote", "")
        )
    }

    private fun JSONObject.stringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return (0 until arr.length()).mapNotNull { idx ->
            arr.optString(idx).takeIf { it.isNotBlank() }
        }
    }
}
