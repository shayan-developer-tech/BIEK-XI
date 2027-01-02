package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SindhSyllabusCatalog
import com.example.model.AiPersona
import com.example.model.DataUiState
import com.example.model.QuizDifficulty
import com.example.ui.BiekViewModel
import com.example.ui.components.CenteredLoadingState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.HudBadge
import com.example.ui.components.HudPanel
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BiekTheme
import kotlinx.coroutines.delay

@Composable
fun OmrMcqScreen(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = AI MCQs, 1 = OMR Bubble Sheet

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            SectionHeader(
                title = "OMR & Section-A MCQs",
                subtitle = "Practice official Karachi Board bubbles & AI-generated MCQs"
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("omr_mode_ai")
                ) {
                    Text("AI MCQ Quiz")
                }
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("omr_mode_sheet")
                ) {
                    Text("OMR Bubble Sheet")
                }
            }
        }

        if (modeIndex == 0) {
            AiMcqQuizContent(viewModel = viewModel, modifier = Modifier.weight(1f))
        } else {
            OmrBubbleSheetContent(viewModel = viewModel, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AiMcqQuizContent(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val group by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val attemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val subjectId by viewModel.quizSubjectId.collectAsStateWithLifecycle()
    val chapterTitle by viewModel.quizChapterTitle.collectAsStateWithLifecycle()
    val difficulty by viewModel.quizDifficulty.collectAsStateWithLifecycle()
    val persona by viewModel.quizPersona.collectAsStateWithLifecycle()
    val questions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val answers by viewModel.quizAnswers.collectAsStateWithLifecycle()
    val currentIndex by viewModel.quizCurrentIndex.collectAsStateWithLifecycle()
    val submitted by viewModel.quizSubmitted.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingQuiz.collectAsStateWithLifecycle()
    val quizError by viewModel.quizError.collectAsStateWithLifecycle()

    val subjects = remember(selectedClass, group) { SindhSyllabusCatalog.subjectsFor(selectedClass, group) }
    val chapters = remember(subjectId) { SindhSyllabusCatalog.chaptersForSubject(subjectId) }
    val attempts = (attemptsState as? DataUiState.Success)?.data ?: emptyList()

    var questionCount by remember { mutableIntStateOf(5) }
    val accent = MaterialTheme.colorScheme.primary

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isGenerating) {
            item {
                HudPanel(borderColor = accent) {
                    CenteredLoadingState(
                        message = "${persona.displayName} is crafting $questionCount STBB ${selectedClass.label} MCQs..."
                    )
                }
            }
            return@LazyColumn
        }

        if (questions.isEmpty()) {
            quizError?.let { err -> item { ErrorBanner(message = err) } }

            item {
                HudPanel {
                    Text(
                        text = "1. Subject",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subjects, key = { it.id }) { s ->
                            FilterChip(
                                selected = subjectId == s.id,
                                onClick = { viewModel.setQuizSubject(s.id) },
                                label = { Text(s.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "2. Chapter Focus",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = chapterTitle == "All Chapters (Mixed)",
                                onClick = { viewModel.setQuizChapter("All Chapters (Mixed)") },
                                label = { Text("All Ch") }
                            )
                        }
                        items(chapters, key = { it.id }) { ch ->
                            val label = "Ch. ${ch.number}: ${ch.title}"
                            FilterChip(
                                selected = chapterTitle == label,
                                onClick = { viewModel.setQuizChapter(label) },
                                label = { Text("Ch ${ch.number}") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "3. Difficulty & Length",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QuizDifficulty.entries) { diff ->
                            FilterChip(
                                selected = difficulty == diff,
                                onClick = { viewModel.setQuizDifficulty(diff) },
                                label = { Text(diff.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(5, 8, 10)) { count ->
                            FilterChip(
                                selected = questionCount == count,
                                onClick = { questionCount = count },
                                label = { Text("$count MCQs") }
                            )
                        }
                        items(AiPersona.entries) { p ->
                            FilterChip(
                                selected = persona == p,
                                onClick = { viewModel.setQuizPersona(p) },
                                label = { Text(p.displayName) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.startAiQuiz(questionCount) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_quiz_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate $questionCount MCQs (${persona.displayName})")
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Recent OMR & Quiz History",
                    subtitle = "Automatically saved to your cloud account"
                )
            }

            if (attempts.isEmpty()) {
                item {
                    HudPanel(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                        Text(
                            text = "No quizzes completed yet. Launch your first Section-A drill above!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(attempts.take(10), key = { it.id }) { attempt ->
                    val sub = SindhSyllabusCatalog.subjectById(attempt.subjectId)
                    val pct = ((attempt.score * 100f) / attempt.totalQuestions.coerceAtLeast(1L)).toInt()
                    val scoreColor = when {
                        pct >= 80 -> BiekTheme.accents.mastery
                        pct >= 50 -> BiekTheme.accents.friday
                        else -> BiekTheme.accents.danger
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${sub.name} · ${attempt.chapterTitle}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${attempt.difficulty} · ${attempt.assistantUsed}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HudBadge(
                                label = "${attempt.score}/${attempt.totalQuestions} ($pct%)",
                                color = scoreColor,
                                containerColor = scoreColor.copy(alpha = 0.14f)
                            )
                        }
                    }
                }
            }
        } else {
            // Active AI MCQ Quiz + Live OMR Bubbles Strip
            val currentQ = questions[currentIndex]
            val selectedOpt = answers[currentIndex]
            val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()

            item {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }

            if (submitted) {
                val score = questions.indices.count { answers[it] == questions[it].correctIndex }
                val pct = ((score * 100f) / questions.size).toInt()
                item {
                    val scoreColor = when {
                        pct >= 80 -> BiekTheme.accents.mastery
                        pct >= 50 -> BiekTheme.accents.friday
                        else -> BiekTheme.accents.danger
                    }
                    HudPanel(borderColor = scoreColor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Result: $score / ${questions.size}",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = scoreColor
                                )
                                Text(
                                    text = "$pct% accuracy · Synced to cloud history",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(onClick = { viewModel.resetQuiz() }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New")
                            }
                        }
                    }
                }
            }

            // Compact OMR Quick Jump Strip
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(questions.indices.toList()) { idx ->
                        val ans = answers[idx]
                        val bg = when {
                            submitted && ans == questions[idx].correctIndex -> BiekTheme.accents.mastery
                            submitted && ans != null -> BiekTheme.accents.danger
                            idx == currentIndex -> MaterialTheme.colorScheme.primary
                            ans != null -> BiekTheme.accents.primaryIndigoContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = if (submitted && ans != null || idx == currentIndex) Color.White else MaterialTheme.colorScheme.onSurface
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .clickable { viewModel.moveQuizQuestion(idx - currentIndex) }
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = fg
                            )
                        }
                    }
                }
            }

            item {
                HudPanel {
                    Text(
                        text = "Q${currentIndex + 1} of ${questions.size} · ${currentQ.chapterRef}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentQ.question,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentQ.options.forEachIndexed { optIdx, optText ->
                            val letter = ('A' + optIdx).toString()
                            val isSelected = selectedOpt == optIdx
                            val isCorrect = optIdx == currentQ.correctIndex
                            val borderColor = when {
                                submitted && isCorrect -> BiekTheme.accents.mastery
                                submitted && isSelected && !isCorrect -> BiekTheme.accents.danger
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> BiekTheme.accents.hudBorder
                            }
                            val bg = when {
                                submitted && isCorrect -> BiekTheme.accents.masteryContainer
                                submitted && isSelected && !isCorrect -> BiekTheme.accents.dangerContainer
                                isSelected -> BiekTheme.accents.primaryIndigoContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            Surface(
                                color = bg,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.25.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .clickable(enabled = !submitted) {
                                        viewModel.selectQuizAnswer(currentIndex, optIdx)
                                    }
                                    .testTag("quiz_option_${currentIndex}_$optIdx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // OMR Bubble
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected || (submitted && isCorrect)) borderColor else Color.Transparent)
                                            .border(1.5.dp, borderColor, CircleShape)
                                    ) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected || (submitted && isCorrect)) Color.White else borderColor
                                        )
                                    }
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (submitted && isCorrect) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = BiekTheme.accents.mastery, modifier = Modifier.size(20.dp))
                                    } else if (submitted && isSelected) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = "Wrong", tint = BiekTheme.accents.danger, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (submitted && currentQ.explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Explanation: ${currentQ.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.moveQuizQuestion(-1) },
                        enabled = currentIndex > 0
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev")
                    }

                    if (!submitted && currentIndex == questions.lastIndex) {
                        Button(
                            onClick = { viewModel.submitQuiz() },
                            colors = ButtonDefaults.buttonColors(containerColor = BiekTheme.accents.mastery, contentColor = Color.White),
                            modifier = Modifier.testTag("submit_quiz_button")
                        ) {
                            Text("Submit OMR")
                        }
                    } else {
                        Button(
                            onClick = { viewModel.moveQuizQuestion(1) },
                            enabled = currentIndex < questions.lastIndex
                        ) {
                            Text("Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OmrBubbleSheetContent(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val group by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val subjects = remember(selectedClass, group) { SindhSyllabusCatalog.subjectsFor(selectedClass, group) }
    var selectedSubjectId by remember(subjects) { mutableStateOf(subjects.firstOrNull()?.id ?: "physics") }
    if (subjects.none { it.id == selectedSubjectId }) {
        selectedSubjectId = subjects.firstOrNull()?.id ?: "physics"
    }
    val subject = remember(selectedSubjectId) { SindhSyllabusCatalog.subjectById(selectedSubjectId) }
    val totalBubbles = subject.mcqCount

    val selections = remember(selectedSubjectId) { mutableStateMapOf<Int, Int>() }
    val answerKey = remember(selectedSubjectId) { mutableStateMapOf<Int, Int>() }
    var isSettingKey by remember(selectedSubjectId) { mutableStateOf(false) }
    var graded by remember(selectedSubjectId) { mutableStateOf(false) }

    // 20-minute BIEK Section A timer
    var timerRunning by remember { mutableStateOf(false) }
    var secondsLeft by remember(selectedSubjectId) { mutableIntStateOf(20 * 60) }
    LaunchedEffect(timerRunning) {
        while (timerRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        if (secondsLeft == 0) timerRunning = false
    }

    val mins = (secondsLeft / 60).toString().padStart(2, '0')
    val secs = (secondsLeft % 60).toString().padStart(2, '0')
    val correctCount = (1..totalBubbles).count { q ->
        val user = selections[q]
        val key = answerKey[q]
        user != null && key != null && user == key
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects, key = { it.id }) { sub ->
                    FilterChip(
                        selected = sub.id == selectedSubjectId,
                        onClick = { selectedSubjectId = sub.id },
                        label = { Text("${sub.shortName} (${sub.mcqCount})") }
                    )
                }
            }
        }

        item {
            HudPanel {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${subject.name} OMR Sheet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Filled: ${selections.size} / $totalBubbles · Key: ${answerKey.size} / $totalBubbles",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = if (timerRunning) BiekTheme.accents.primaryIndigoContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { timerRunning = !timerRunning }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = "Toggle OMR Timer",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$mins:$secs",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isSettingKey,
                        onClick = { isSettingKey = false },
                        label = { Text("Fill Bubbles") }
                    )
                    FilterChip(
                        selected = isSettingKey,
                        onClick = {
                            isSettingKey = true
                            graded = false
                        },
                        label = { Text("Set Answer Key") }
                    )
                }

                if (graded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HudBadge(
                        label = "Scored $correctCount / ${answerKey.size.coerceAtLeast(1)} graded bubbles",
                        color = BiekTheme.accents.mastery,
                        containerColor = BiekTheme.accents.masteryContainer
                    )
                }
            }
        }

        // OMR Rows
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isSettingKey) "Tap official Answer Key bubbles (A–D)" else "Bubble your answers (past paper / textbook MCQ drill)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSettingKey) BiekTheme.accents.friday else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    for (q in 1..totalBubbles) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Q${q.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(38.dp)
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf("A", "B", "C", "D").forEachIndexed { idx, letter ->
                                    val chosen = if (isSettingKey) answerKey[q] == idx else selections[q] == idx
                                    val keyMatches = graded && answerKey[q] == idx
                                    val wrongPick = graded && selections[q] == idx && answerKey[q] != null && answerKey[q] != idx

                                    val bubbleBg = when {
                                        keyMatches -> BiekTheme.accents.mastery
                                        wrongPick -> BiekTheme.accents.danger
                                        chosen && isSettingKey -> BiekTheme.accents.friday
                                        chosen -> MaterialTheme.colorScheme.primary
                                        else -> Color.Transparent
                                    }
                                    val bubbleBorder = when {
                                        keyMatches -> BiekTheme.accents.mastery
                                        wrongPick -> BiekTheme.accents.danger
                                        isSettingKey -> BiekTheme.accents.friday.copy(alpha = 0.7f)
                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(bubbleBg)
                                            .border(1.5.dp, bubbleBorder, CircleShape)
                                            .clickable {
                                                if (isSettingKey) {
                                                    answerKey[q] = idx
                                                } else if (!graded) {
                                                    selections[q] = idx
                                                }
                                            }
                                            .testTag("omr_bubble_${q}_$letter")
                                    ) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (bubbleBg != Color.Transparent) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        selections.clear()
                        graded = false
                        timerRunning = false
                        secondsLeft = 20 * 60
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Clear Sheet")
                }
                Button(
                    onClick = {
                        if (answerKey.isEmpty()) {
                            isSettingKey = true
                        } else {
                            graded = true
                            timerRunning = false
                            viewModel.saveBlankOmrResult(subject.id, correctCount, answerKey.size)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BiekTheme.accents.mastery, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("grade_omr_button")
                ) {
                    Text(if (answerKey.isEmpty()) "Enter Key First" else "Grade & Save")
                }
            }
        }
    }
}
