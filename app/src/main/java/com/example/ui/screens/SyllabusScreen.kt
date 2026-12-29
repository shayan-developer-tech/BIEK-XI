package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val progressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
    val customState by viewModel.customChaptersState.collectAsStateWithLifecycle()

    val group = (profileState as? DataUiState.Success)?.data?.groupEnum() ?: ExamGroup.PRE_ENGINEERING
    val subjects = remember(group) { SindhSyllabusCatalog.subjectsForGroup(group) }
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

    // Overall group syllabus stats (matches screenshot header card: "0% · 0 / 51 chapters done")
    val groupStats = remember(subjects, progressMap, customBySubject) {
        var total = 0
        var done = 0
        subjects.forEach { sub ->
            val stbb = SindhSyllabusCatalog.chaptersForSubject(sub.id)
            val custom = customBySubject[sub.id].orEmpty()
            total += stbb.size + custom.size
            done += stbb.count { (progressMap[it.id]?.progressPercent ?: 0L) >= 100L }
            done += custom.count { it.completed }
        }
        val pct = if (total == 0) 0 else ((done * 100f) / total).toInt()
        Triple(done, total, pct)
    }

    val currentSubject = remember(selectedSubjectId) { SindhSyllabusCatalog.subjectById(selectedSubjectId) }
    val currentChapters = remember(selectedSubjectId) { SindhSyllabusCatalog.chaptersForSubject(selectedSubjectId) }
    val currentCustom = remember(selectedSubjectId, customBySubject) { customBySubject[selectedSubjectId].orEmpty() }

    var activeChapter by remember { mutableStateOf<SyllabusChapter?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var customInput by remember(selectedSubjectId) { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // --- Summary Hero Card matching screenshot ---
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${group.label} — Class 11 Syllabus",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Track your Sindh Textbook Board (STBB) chapters and add custom topics. Progress saves automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${groupStats.third}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${groupStats.first} / ${groupStats.second} chapters done",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (groupStats.third / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }

        // --- Adaptive Two-Pane (Tablets/Foldables >= 600.dp) or Single-Pane (Phones) ---
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val isWide = maxWidth >= 600.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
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
                            val stbb = SindhSyllabusCatalog.chaptersForSubject(sub.id)
                            val custom = customBySubject[sub.id].orEmpty()
                            val done = stbb.count { (progressMap[it.id]?.progressPercent ?: 0L) >= 100L } +
                                custom.count { it.completed }
                            val total = stbb.size + custom.size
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
                        customInput = customInput,
                        onCustomInputChange = { if (it.length <= 160) customInput = it },
                        onAddCustom = {
                            if (customInput.isNotBlank()) {
                                viewModel.addCustomChapter(currentSubject.id, customInput)
                                customInput = ""
                            }
                        },
                        onResetClick = { showResetConfirm = true },
                        onToggleStbb = { ch, done ->
                            viewModel.toggleChapterDone(
                                chapterId = ch.id,
                                subjectId = ch.subjectId,
                                currentlyDone = done,
                                existingNotes = progressMap[ch.id]?.notes.orEmpty()
                            )
                        },
                        onOpenChapterDetail = { activeChapter = it },
                        onToggleCustom = { c, checked -> viewModel.toggleCustomChapter(c.id, checked) },
                        onDeleteCustom = { viewModel.deleteCustomChapter(it.id) },
                        modifier = Modifier
                            .weight(0.64f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(subjects, key = { it.id }) { sub ->
                            val stbb = SindhSyllabusCatalog.chaptersForSubject(sub.id)
                            val custom = customBySubject[sub.id].orEmpty()
                            val done = stbb.count { (progressMap[it.id]?.progressPercent ?: 0L) >= 100L } +
                                custom.count { it.completed }
                            val total = stbb.size + custom.size
                            SubjectCompactCard(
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
                        customInput = customInput,
                        onCustomInputChange = { if (it.length <= 160) customInput = it },
                        onAddCustom = {
                            if (customInput.isNotBlank()) {
                                viewModel.addCustomChapter(currentSubject.id, customInput)
                                customInput = ""
                            }
                        },
                        onResetClick = { showResetConfirm = true },
                        onToggleStbb = { ch, done ->
                            viewModel.toggleChapterDone(
                                chapterId = ch.id,
                                subjectId = ch.subjectId,
                                currentlyDone = done,
                                existingNotes = progressMap[ch.id]?.notes.orEmpty()
                            )
                        },
                        onOpenChapterDetail = { activeChapter = it },
                        onToggleCustom = { c, checked -> viewModel.toggleCustomChapter(c.id, checked) },
                        onDeleteCustom = { viewModel.deleteCustomChapter(it.id) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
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
private fun SubjectCard(
    subject: SubjectInfo,
    doneCount: Int,
    totalCount: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val pct = if (totalCount == 0) 0 else ((doneCount * 100f) / totalCount).toInt()
    Surface(
        color = MaterialTheme.colorScheme.surface,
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
                trackColor = MaterialTheme.colorScheme.surfaceVariant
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
    onClick: () -> Unit
) {
    val pct = if (totalCount == 0) 0 else ((doneCount * 100f) / totalCount).toInt()
    Surface(
        color = if (selected) BiekTheme.accents.primaryIndigoContainer else MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else BiekTheme.accents.hudBorder
        ),
        modifier = Modifier
            .width(152.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("subject_chip_${subject.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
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
                    color = if (selected) MaterialTheme.colorScheme.primary else BiekTheme.accents.textMuted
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
                trackColor = MaterialTheme.colorScheme.surfaceVariant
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(chapters, key = { it.id }) { chapter ->
                    val progress = progressMap[chapter.id]
                    val pct = (progress?.progressPercent ?: 0L).toInt()
                    val isDone = pct >= 100
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenChapterDetail(chapter) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("chapter_card_${chapter.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isDone,
                            onCheckedChange = { onToggleStbb(chapter, isDone) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                checkmarkColor = Color.White,
                                uncheckedColor = BiekTheme.accents.textMuted
                            ),
                            modifier = Modifier.testTag("chapter_checkbox_${chapter.id}")
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ch ${chapter.number}: ${chapter.title}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (isDone) BiekTheme.accents.textMuted else MaterialTheme.colorScheme.onSurface
                            )
                            if (pct in 1..99) {
                                Text(
                                    text = "$pct% in progress · tap to edit or ask AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        color = BiekTheme.accents.hudBorderSubtle,
                        modifier = Modifier.padding(start = 48.dp, end = 8.dp)
                    )
                }

                if (customChapters.isNotEmpty()) {
                    item(key = "custom_header") {
                        Text(
                            text = "CUSTOM TOPICS & REVISION NOTES",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = BiekTheme.accents.textMuted,
                            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 4.dp)
                        )
                    }
                    items(customChapters, key = { "custom_${it.id}" }) { custom ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("custom_chapter_${custom.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = custom.completed,
                                onCheckedChange = { checked -> onToggleCustom(custom, checked) },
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
                                onClick = { onDeleteCustom(custom) },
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
                        HorizontalDivider(
                            color = BiekTheme.accents.hudBorderSubtle,
                            modifier = Modifier.padding(start = 48.dp, end = 8.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = BiekTheme.accents.hudBorderSubtle)

            // Bottom Inline Add Custom Chapter/Topic Bar (exact screenshot match!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = onCustomInputChange,
                    placeholder = {
                        Text(
                            text = "Add a custom chapter, topic, or revision note...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = BiekTheme.accents.hudBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_chapter_input")
                )
                Button(
                    onClick = onAddCustom,
                    enabled = customInput.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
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
                    Text("Add")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChapterDetailSheet(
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "STBB ${subject.name} XI · Chapter ${chapter.number} · ${chapter.weightageTag}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = chapter.keyTopics,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Ask Kitab / JARVIS Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onAskAi(
                            AiPersona.KITAB,
                            "Explain Chapter ${chapter.number} (${chapter.title}) from STBB ${subject.name} Class XI simply using clear headings and everyday analogies."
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
                            "Give BIEK Karachi past paper-style Section B (short) and Section C (detailed) questions for STBB ${subject.name} Class XI Chapter ${chapter.number}: ${chapter.title}, with mark allocations."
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
