package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SindhSyllabusCatalog
import com.example.model.AcademicClass
import com.example.model.AiPersona
import com.example.model.ChapterProgress
import com.example.model.ChapterStatus
import com.example.model.CustomChapter
import com.example.model.DataUiState
import com.example.model.ExamGroup
import com.example.model.FridayToolType
import com.example.model.SubjectInfo
import com.example.model.SyllabusChapter
import com.example.ui.BiekViewModel
import com.example.ui.theme.BiekTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val group by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val progressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
    val customState by viewModel.customChaptersState.collectAsStateWithLifecycle()

    val subjects = remember(selectedClass, group) { SindhSyllabusCatalog.subjectsFor(selectedClass, group) }
    var selectedSubjectId by remember(subjects) {
        mutableStateOf(subjects.firstOrNull()?.id ?: "physics")
    }
    if (subjects.none { it.id == selectedSubjectId }) {
        selectedSubjectId = subjects.firstOrNull()?.id ?: "physics"
    }

    val progressList = (progressState as? DataUiState.Success)?.data ?: emptyList()
    val progressMap = remember(progressList) { progressList.associateBy { it.chapterId } }
    val allCustom = (customState as? DataUiState.Success)?.data ?: emptyList()
    val customBySubject = remember(allCustom) { allCustom.groupBy { it.subjectId } }

    // Overall and per-subject group syllabus stats computed once per input change
    val (subjectStatsById, groupStats) = remember(subjects, progressMap, customBySubject) {
        var total = 0
        var done = 0
        val perSubject = HashMap<String, Pair<Int, Int>>(subjects.size)
        subjects.forEach { sub ->
            val stbb = SindhSyllabusCatalog.chaptersForSubject(sub.id)
            val custom = customBySubject[sub.id].orEmpty()
            val subTotal = stbb.size + custom.size
            val subDone = stbb.count { (progressMap[it.id]?.progressPercent ?: 0L) >= 100L } +
                custom.count { it.completed }
            perSubject[sub.id] = subDone to subTotal
            total += subTotal
            done += subDone
        }
        val pct = if (total == 0) 0 else ((done * 100f) / total).toInt()
        perSubject to Triple(done, total, pct)
    }

    val currentSubject = remember(selectedSubjectId) { SindhSyllabusCatalog.subjectById(selectedSubjectId) }
    val currentChapters = remember(selectedSubjectId) { SindhSyllabusCatalog.chaptersForSubject(selectedSubjectId) }
    val currentCustom = remember(selectedSubjectId, customBySubject) { customBySubject[selectedSubjectId].orEmpty() }

    var activeChapter by remember { mutableStateOf<SyllabusChapter?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var customInput by remember(selectedSubjectId) { mutableStateOf("") }
    var expandedChapterIds by remember(selectedSubjectId) { mutableStateOf(setOf<String>()) }

    val onToggleExpandSubtopics: (String) -> Unit = { chId ->
        expandedChapterIds = if (chId in expandedChapterIds) {
            expandedChapterIds - chId
        } else {
            expandedChapterIds + chId
        }
    }

    val onAddCustomAction = {
        if (customInput.isNotBlank()) {
            viewModel.addCustomChapter(currentSubject.id, customInput)
            customInput = ""
        }
    }

    val onToggleStbbAction: (SyllabusChapter, Boolean) -> Unit = { ch, done ->
        viewModel.toggleChapterDone(
            chapterId = ch.id,
            subjectId = ch.subjectId,
            currentlyDone = done,
            existingNotes = progressMap[ch.id]?.notes.orEmpty()
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            // --- Tablet / Foldable / Desktop Two-Pane Layout ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GroupSummaryCard(
                    academicClass = selectedClass,
                    group = group,
                    doneCount = groupStats.first,
                    totalCount = groupStats.second,
                    percent = groupStats.third,
                    compact = false
                )

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.36f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(subjects, key = { it.id }) { sub ->
                            val (done, total) = subjectStatsById[sub.id] ?: (0 to 0)
                            SubjectCard(
                                subject = sub,
                                doneCount = done,
                                totalCount = total,
                                selected = sub.id == selectedSubjectId,
                                onClick = { selectedSubjectId = sub.id }
                            )
                        }
                    }

                    ChapterChecklistPane(
                        subject = currentSubject,
                        chapters = currentChapters,
                        customChapters = currentCustom,
                        progressMap = progressMap,
                        expandedChapterIds = expandedChapterIds,
                        onToggleExpand = onToggleExpandSubtopics,
                        customInput = customInput,
                        onCustomInputChange = { if (it.length <= 160) customInput = it },
                        onAddCustom = onAddCustomAction,
                        onResetClick = { showResetConfirm = true },
                        onToggleStbb = onToggleStbbAction,
                        onOpenChapterDetail = { activeChapter = it },
                        onToggleCustom = { c, checked -> viewModel.toggleCustomChapter(c.id, checked) },
                        onDeleteCustom = { viewModel.deleteCustomChapter(it.id) },
                        modifier = Modifier
                            .weight(0.64f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            // --- Mobile Unified Scroll Layout (Full-height chapters + 2-column subject grid + docked Add bar) ---
            val subjectRows = remember(subjects) { subjects.chunked(2) }
            val currentDone = currentChapters.count { (progressMap[it.id]?.progressPercent ?: 0L) >= 100L } +
                currentCustom.count { it.completed }
            val currentTotal = currentChapters.size + currentCustom.size

            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Compact Overall Group Summary Card
                    item(key = "group_summary") {
                        GroupSummaryCard(
                            academicClass = selectedClass,
                            group = group,
                            doneCount = groupStats.first,
                            totalCount = groupStats.second,
                            percent = groupStats.third,
                            compact = true
                        )
                    }

                    // 2. 2-Column Subject Grid showing all subjects at once
                    item(key = "subjects_grid") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            subjectRows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { sub ->
                                        val (done, total) = subjectStatsById[sub.id] ?: (0 to 0)
                                        SubjectCompactCard(
                                            subject = sub,
                                            doneCount = done,
                                            totalCount = total,
                                            selected = sub.id == selectedSubjectId,
                                            onClick = { selectedSubjectId = sub.id },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // 3. Complete Chapter Checklist Panel (single crisp rounded card, zero double borders or gaps)
                    item(key = "chapter_panel_${currentSubject.id}") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = currentSubject.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "$currentDone / $currentTotal chapters completed · Tap row for notes & AI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        onClick = { showResetConfirm = true },
                                        modifier = Modifier.testTag("reset_subject_button")
                                    ) {
                                        Text(
                                            text = "Reset",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = BiekTheme.accents.danger
                                        )
                                    }
                                }

                                HorizontalDivider(color = BiekTheme.accents.hudBorderSubtle)

                                currentChapters.forEachIndexed { index, chapter ->
                                    val progress = progressMap[chapter.id]
                                    val pct = (progress?.progressPercent ?: 0L).toInt()
                                    val isDone = pct >= 100
                                    ChapterRowItem(
                                        chapter = chapter,
                                        pct = pct,
                                        isDone = isDone,
                                        isExpanded = chapter.id in expandedChapterIds,
                                        onToggleExpand = { onToggleExpandSubtopics(chapter.id) },
                                        onToggleDone = { onToggleStbbAction(chapter, isDone) },
                                        onClick = { activeChapter = chapter }
                                    )
                                    if (index < currentChapters.lastIndex || currentCustom.isNotEmpty()) {
                                        HorizontalDivider(
                                            color = BiekTheme.accents.hudBorderSubtle,
                                            modifier = Modifier.padding(start = 52.dp, end = 12.dp)
                                        )
                                    }
                                }

                                if (currentCustom.isNotEmpty()) {
                                    Text(
                                        text = "CUSTOM TOPICS & REVISION NOTES",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BiekTheme.accents.textMuted,
                                        modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 4.dp)
                                    )
                                    currentCustom.forEachIndexed { index, custom ->
                                        CustomChapterRow(
                                            custom = custom,
                                            onToggle = { checked -> viewModel.toggleCustomChapter(custom.id, checked) },
                                            onDelete = { viewModel.deleteCustomChapter(custom.id) }
                                        )
                                        if (index < currentCustom.lastIndex) {
                                            HorizontalDivider(
                                                color = BiekTheme.accents.hudBorderSubtle,
                                                modifier = Modifier.padding(start = 52.dp, end = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Docked Inline Add Bar pinned above the NavigationBar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BiekTheme.accents.hudBorder)
                        )
                        AddCustomChapterBar(
                            value = customInput,
                            onValueChange = { if (it.length <= 160) customInput = it },
                            onAdd = onAddCustomAction
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset ${currentSubject.name}?") },
            text = { Text("This resets all STBB chapter progress and unchecks custom topics for ${currentSubject.name}. Your custom topic names stay intact.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetSubject(currentSubject.id, currentSubject.name)
                        showResetConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_reset_subject_button")
                ) {
                    Text("Reset", color = BiekTheme.accents.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }

    activeChapter?.let { chapter ->
        ChapterDetailSheet(
            academicClass = selectedClass,
            chapter = chapter,
            existing = progressMap[chapter.id],
            onDismiss = { activeChapter = null },
            onSave = { status, pct, notes ->
                viewModel.saveChapterProgress(chapter.id, chapter.subjectId, status, pct, notes)
                activeChapter = null
            },
            onAskAi = { persona, prompt ->
                activeChapter = null
                viewModel.launchAiWithPrompt(
                    persona = persona,
                    subjectId = chapter.subjectId,
                    chapterTitle = "Ch. ${chapter.number}: ${chapter.title}",
                    prompt = prompt
                )
            },
            onLaunchFriday = { toolType ->
                activeChapter = null
                viewModel.launchFridayToolForChapter(
                    subjectId = chapter.subjectId,
                    chapterTitle = "Ch. ${chapter.number}: ${chapter.title}",
                    toolType = toolType
                )
            },
            onStartQuiz = {
                activeChapter = null
                viewModel.launchQuickQuizForChapter(
                    subjectId = chapter.subjectId,
                    chapterTitle = "Ch. ${chapter.number}: ${chapter.title}",
                    persona = AiPersona.KITAB
                )
            }
        )
    }
}

@Composable
private fun GroupSummaryCard(
    academicClass: AcademicClass,
    group: ExamGroup,
    doneCount: Int,
    totalCount: Int,
    percent: Int,
    compact: Boolean
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = if (compact) 14.dp else 16.dp, vertical = if (compact) 12.dp else 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${group.label} — ${academicClass.label} Syllabus",
                        style = if (compact) {
                            MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        } else {
                            MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (compact) {
                            "${academicClass.boardName} · STBB chapters & subtopics"
                        } else {
                            "Track your ${academicClass.fullTitle} Sindh Textbook Board (STBB) chapters, subtopics, and custom topics. Progress saves automatically."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (compact) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$percent%",
                        style = (if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium)
                            .copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$doneCount / $totalCount done",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(if (compact) 8.dp else 10.dp))
            LinearProgressIndicator(
                progress = { (percent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectInfo,
    doneCount: Int,
    totalCount: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val pct = if (totalCount == 0) 0 else ((doneCount * 100f) / totalCount).toInt()
    Surface(
        color = if (selected) BiekTheme.accents.primaryIndigoContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else BiekTheme.accents.hudBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("subject_card_${subject.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) MaterialTheme.colorScheme.primary else BiekTheme.accents.textMuted
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$doneCount / $totalCount completed",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SubjectCompactCard(
    subject: SubjectInfo,
    doneCount: Int,
    totalCount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pct = if (totalCount == 0) 0 else ((doneCount * 100f) / totalCount).toInt()
    Surface(
        color = if (selected) BiekTheme.accents.primaryIndigoContainer else MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else BiekTheme.accents.hudBorder
        ),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("subject_chip_${subject.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subject.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) MaterialTheme.colorScheme.primary else BiekTheme.accents.textMuted
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = subject.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = if (selected) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceVariant,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$doneCount / $totalCount done",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ChapterChecklistPane(
    subject: SubjectInfo,
    chapters: List<SyllabusChapter>,
    customChapters: List<CustomChapter>,
    progressMap: Map<String, ChapterProgress>,
    expandedChapterIds: Set<String>,
    onToggleExpand: (String) -> Unit,
    customInput: String,
    onCustomInputChange: (String) -> Unit,
    onAddCustom: () -> Unit,
    onResetClick: () -> Unit,
    onToggleStbb: (SyllabusChapter, Boolean) -> Unit,
    onOpenChapterDetail: (SyllabusChapter) -> Unit,
    onToggleCustom: (CustomChapter, Boolean) -> Unit,
    onDeleteCustom: (CustomChapter) -> Unit,
    modifier: Modifier = Modifier
) {
    val doneCount = chapters.count { (progressMap[it.id]?.progressPercent ?: 0L) >= 100L } +
        customChapters.count { it.completed }
    val totalCount = chapters.size + customChapters.size

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Card Header + Reset Subject
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$doneCount / $totalCount chapters completed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = onResetClick,
                    modifier = Modifier.testTag("reset_subject_button")
                ) {
                    Text(
                        text = "Reset Subject",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = BiekTheme.accents.danger
                    )
                }
            }

            HorizontalDivider(color = BiekTheme.accents.hudBorderSubtle)

            // Checklist Items
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(chapters, key = { it.id }) { chapter ->
                    val progress = progressMap[chapter.id]
                    val pct = (progress?.progressPercent ?: 0L).toInt()
                    val isDone = pct >= 100
                    ChapterRowItem(
                        chapter = chapter,
                        pct = pct,
                        isDone = isDone,
                        isExpanded = chapter.id in expandedChapterIds,
                        onToggleExpand = { onToggleExpand(chapter.id) },
                        onToggleDone = { onToggleStbb(chapter, isDone) },
                        onClick = { onOpenChapterDetail(chapter) }
                    )
                    HorizontalDivider(
                        color = BiekTheme.accents.hudBorderSubtle,
                        modifier = Modifier.padding(start = 52.dp, end = 12.dp)
                    )
                }

                if (customChapters.isNotEmpty()) {
                    item(key = "custom_header") {
                        Text(
                            text = "CUSTOM TOPICS & REVISION NOTES",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BiekTheme.accents.textMuted,
                            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
                        )
                    }
                    items(customChapters, key = { "custom_${it.id}" }) { custom ->
                        CustomChapterRow(
                            custom = custom,
                            onToggle = { checked -> onToggleCustom(custom, checked) },
                            onDelete = { onDeleteCustom(custom) }
                        )
                        HorizontalDivider(
                            color = BiekTheme.accents.hudBorderSubtle,
                            modifier = Modifier.padding(start = 52.dp, end = 12.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = BiekTheme.accents.hudBorderSubtle)

            AddCustomChapterBar(
                value = customInput,
                onValueChange = onCustomInputChange,
                onAdd = onAddCustom
            )
        }
    }
}

@Composable
private fun ChapterRowItem(
    chapter: SyllabusChapter,
    pct: Int,
    isDone: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleDone: () -> Unit,
    onClick: () -> Unit
) {
    val subtopics = remember(chapter) { chapter.allSubtopics }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(start = 4.dp, end = 6.dp, top = 6.dp, bottom = 4.dp)
                .testTag("chapter_card_${chapter.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isDone,
                onCheckedChange = { onToggleDone() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = Color.White,
                    uncheckedColor = BiekTheme.accents.textMuted
                ),
                modifier = Modifier.testTag("chapter_checkbox_${chapter.id}")
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            ) {
                Text(
                    text = "Ch ${chapter.number}: ${chapter.title}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (isDone) BiekTheme.accents.textMuted else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (pct in 1..99) {
                        "$pct% in progress · ${chapter.keyTopics}"
                    } else {
                        chapter.keyTopics
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (pct in 1..99) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (pct in 1..99) {
                Surface(
                    color = BiekTheme.accents.primaryIndigoContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
            }
            if (subtopics.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleExpand)
                        .testTag("expand_subtopics_${chapter.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = if (isExpanded) BiekTheme.accents.primaryIndigoContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${subtopics.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (isExpanded) "Hide subtopics" else "Show subtopics",
                                tint = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open chapter details",
                    tint = BiekTheme.accents.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded && subtopics.isNotEmpty(),
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 14.dp, bottom = 10.dp, top = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "SUBTOPICS (${subtopics.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                subtopics.forEach { topic ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                        )
                        Text(
                            text = topic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomChapterRow(
    custom: CustomChapter,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("custom_chapter_${custom.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = custom.completed,
            onCheckedChange = onToggle,
            colors = CheckboxDefaults.colors(
                checkedColor = BiekTheme.accents.mastery,
                checkmarkColor = Color.White
            )
        )
        Text(
            text = custom.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                textDecoration = if (custom.completed) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = if (custom.completed) BiekTheme.accents.textMuted else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_custom_${custom.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_item),
                tint = BiekTheme.accents.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AddCustomChapterBar(
    value: String,
    onValueChange: (String) -> Unit,
    onAdd: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = "Add custom chapter or topic...",
                    style = MaterialTheme.typography.bodySmall,
                    color = BiekTheme.accents.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = BiekTheme.accents.hudBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("custom_chapter_input")
        )
        Button(
            onClick = onAdd,
            enabled = value.isNotBlank(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = BiekTheme.accents.textMuted
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("add_custom_chapter_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_custom_chapter),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterDetailSheet(
    academicClass: AcademicClass,
    chapter: SyllabusChapter,
    existing: ChapterProgress?,
    onDismiss: () -> Unit,
    onSave: (ChapterStatus, Int, String) -> Unit,
    onAskAi: (AiPersona, String) -> Unit,
    onLaunchFriday: (FridayToolType) -> Unit,
    onStartQuiz: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var status by remember(chapter.id) { mutableStateOf(existing?.statusEnum() ?: ChapterStatus.NOT_STARTED) }
    var progressValue by remember(chapter.id) { mutableFloatStateOf((existing?.progressPercent ?: 0L).toFloat()) }
    var notes by remember(chapter.id) { mutableStateOf(existing?.notes ?: "") }
    val subject = SindhSyllabusCatalog.subjectById(chapter.subjectId)
    val subtopics = remember(chapter) { chapter.allSubtopics }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "STBB ${subject.name} ${academicClass.label} · Chapter ${chapter.number} · ${chapter.weightageTag}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (subtopics.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BiekTheme.accents.hudBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Chapter Subtopics (${subtopics.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        subtopics.forEach { topic ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                                )
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = chapter.keyTopics,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Ask Kitab / JARVIS Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onAskAi(
                            AiPersona.KITAB,
                            "Explain Chapter ${chapter.number} (${chapter.title}) from STBB ${subject.name} ${academicClass.label} simply using clear headings and everyday analogies."
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Explain", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        onAskAi(
                            AiPersona.JARVIS,
                            "Give ${academicClass.boardName} Karachi past paper-style Section B (short) and Section C (detailed) questions for STBB ${subject.name} ${academicClass.label} Chapter ${chapter.number}: ${chapter.title}, with mark allocations."
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Past Qs", maxLines = 1)
                }
            }

            // FRIDAY Tactical Toolkit
            Text(
                text = "FRIDAY Quick Revision",
                style = MaterialTheme.typography.labelMedium,
                color = BiekTheme.accents.friday
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onLaunchFriday(FridayToolType.FORMULAS) },
                    border = BorderStroke(1.dp, BiekTheme.accents.friday.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BiekTheme.accents.friday),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chapter_friday_formulas")
                ) {
                    Icon(Icons.Rounded.Functions, contentDescription = "Formulas", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Formulas", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { onLaunchFriday(FridayToolType.NOTES) },
                    border = BorderStroke(1.dp, BiekTheme.accents.friday.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BiekTheme.accents.friday),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chapter_friday_notes")
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = "Notes", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Notes", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { onLaunchFriday(FridayToolType.EXAM_TIPS) },
                    border = BorderStroke(1.dp, BiekTheme.accents.friday.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BiekTheme.accents.friday),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chapter_friday_tips")
                ) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = "Exam Tips", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tips", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }

            Button(
                onClick = onStartQuiz,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BiekTheme.accents.mastery,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Launch 5-MCQ OMR Practice")
            }

            Text(
                text = "Mastery Status",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ChapterStatus.entries) { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = {
                            status = option
                            progressValue = option.defaultPercent.toFloat()
                        },
                        label = { Text(option.label) }
                    )
                }
            }

            Text(
                text = "Completion: ${progressValue.toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = progressValue,
                onValueChange = { progressValue = it },
                valueRange = 0f..100f
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 2000) notes = it },
                label = { Text("Chapter notes & weak topics") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(status, progressValue.toInt(), notes) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_chapter_progress_button")
            ) {
                Text("Save Chapter Progress")
            }
            Box(modifier = Modifier.height(12.dp))
        }
    }
}
