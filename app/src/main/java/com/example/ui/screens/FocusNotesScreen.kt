package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SindhSyllabusCatalog
import com.example.model.DataUiState
import com.example.model.ExamGroup
import com.example.model.StudyNote
import com.example.ui.BiekViewModel
import com.example.ui.components.HudBadge
import com.example.ui.components.HudPanel
import com.example.ui.components.MarkdownLiteText
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BiekTheme

@Composable
fun FocusNotesScreen(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    var sectionIndex by remember { mutableIntStateOf(0) } // 0 = Focus Timer, 1 = Notes Vault, 2 = Planner & Alerts

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            SectionHeader(
                title = "Focus & Notes",
                subtitle = "Pomodoro study timer, cloud notes & daily board goals"
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                listOf("Timer", "Notes", "Goals").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = sectionIndex == idx,
                        onClick = { sectionIndex = idx },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = 3),
                        modifier = Modifier.testTag("focus_tab_${label.lowercase()}")
                    ) {
                        Text(label)
                    }
                }
            }
        }

        when (sectionIndex) {
            0 -> FocusTimerContent(viewModel = viewModel, modifier = Modifier.weight(1f))
            1 -> NotesVaultContent(viewModel = viewModel, modifier = Modifier.weight(1f))
            else -> PlannerScreen(viewModel = viewModel, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun FocusTimerContent(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val presetMinutes by viewModel.focusPresetMinutes.collectAsStateWithLifecycle()
    val secondsLeft by viewModel.focusSecondsLeft.collectAsStateWithLifecycle()
    val running by viewModel.focusRunning.collectAsStateWithLifecycle()
    val focusSubjectId by viewModel.focusSubjectId.collectAsStateWithLifecycle()
    val sessionsToday by viewModel.focusSessionsToday.collectAsStateWithLifecycle()
    val minutesToday by viewModel.focusMinutesToday.collectAsStateWithLifecycle()

    val group = (profileState as? DataUiState.Success)?.data?.groupEnum() ?: ExamGroup.PRE_ENGINEERING
    val subjects = remember(group) { SindhSyllabusCatalog.subjectsForGroup(group) }
    val activeSubject = remember(focusSubjectId) { SindhSyllabusCatalog.subjectById(focusSubjectId) }

    val totalSeconds = (presetMinutes * 60).coerceAtLeast(1)
    val sweepFraction = (secondsLeft.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val mins = (secondsLeft / 60).toString().padStart(2, '0')
    val secs = (secondsLeft % 60).toString().padStart(2, '0')

    val ringColor = if (presetMinutes <= 15) BiekTheme.accents.mastery else MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    listOf(25 to "25m Focus", 50 to "50m Deep", 5 to "5m Break", 15 to "15m Rest")
                ) { (minsPreset, label) ->
                    FilterChip(
                        selected = presetMinutes == minsPreset,
                        onClick = { viewModel.setFocusPreset(minsPreset) },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            HudPanel {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (presetMinutes <= 15) "Recharge Break" else "Deep Focus · ${activeSubject.name}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ringColor
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(210.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = trackColor,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * sweepFraction,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$mins:$secs",
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (running) "Stay locked in" else "Ready to begin",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.resetFocusTimer() },
                            shape = CircleShape,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset")
                        }
                        Button(
                            onClick = { viewModel.toggleFocusTimer() },
                            colors = ButtonDefaults.buttonColors(containerColor = ringColor, contentColor = Color.White),
                            shape = CircleShape,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("focus_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (running) "Pause timer" else "Start timer",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (running) "Pause" else "Start Focus")
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Tag Subject",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects, key = { it.id }) { sub ->
                        FilterChip(
                            selected = focusSubjectId == sub.id,
                            onClick = { viewModel.setFocusSubject(sub.id) },
                            label = { Text(sub.shortName) }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HudPanel(modifier = Modifier.weight(1f)) {
                    Text("Sessions Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "$sessionsToday",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HudPanel(modifier = Modifier.weight(1f)) {
                    Text("Focus Minutes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "$minutesToday min",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = BiekTheme.accents.mastery
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesVaultContent(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val notesState by viewModel.studyNotesState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val group = (profileState as? DataUiState.Success)?.data?.groupEnum() ?: ExamGroup.PRE_ENGINEERING
    val subjects = remember(group) { SindhSyllabusCatalog.subjectsForGroup(group) }
    val allNotes = (notesState as? DataUiState.Success)?.data ?: emptyList()

    var query by remember { mutableStateOf("") }
    var filterSubjectId by remember { mutableStateOf("all") }
    var showNewNoteDialog by remember { mutableStateOf(false) }
    var expandedNote by remember { mutableStateOf<StudyNote?>(null) }

    val filtered = remember(allNotes, query, filterSubjectId) {
        allNotes.filter { note ->
            val matchSub = filterSubjectId == "all" || note.subjectId == filterSubjectId
            val matchQ = query.isBlank() ||
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true)
            matchSub && matchQ
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search revision notes...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showNewNoteDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("add_new_note_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New note", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterSubjectId == "all",
                        onClick = { filterSubjectId = "all" },
                        label = { Text("All (${allNotes.size})") }
                    )
                }
                items(subjects, key = { it.id }) { sub ->
                    FilterChip(
                        selected = filterSubjectId == sub.id,
                        onClick = { filterSubjectId = sub.id },
                        label = { Text(sub.shortName) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                HudPanel(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = if (allNotes.isEmpty())
                            "No notes saved yet. Tap + New above or save answers straight from Ask Kitab (AI), FRIDAY, or English Writing!"
                        else "No notes match your search filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { note ->
                val sub = SindhSyllabusCatalog.subjectById(note.subjectId)
                val badgeColor = when (note.sourcePersona.uppercase()) {
                    "FRIDAY" -> BiekTheme.accents.friday
                    "JARVIS" -> BiekTheme.accents.jarvis
                    "WRITING" -> BiekTheme.accents.mastery
                    else -> MaterialTheme.colorScheme.primary
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
                    onClick = { expandedNote = note },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HudBadge(
                                    label = sub.shortName,
                                    color = MaterialTheme.colorScheme.primary,
                                    containerColor = BiekTheme.accents.primaryIndigoContainer
                                )
                                if (note.sourcePersona.isNotBlank()) {
                                    HudBadge(
                                        label = note.sourcePersona.uppercase(),
                                        color = badgeColor,
                                        containerColor = badgeColor.copy(alpha = 0.14f)
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_item),
                                    tint = BiekTheme.accents.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showNewNoteDialog) {
        var noteTitle by remember { mutableStateOf("") }
        var noteBody by remember { mutableStateOf("") }
        var noteSubId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "physics") }
        AlertDialog(
            onDismissRequest = { showNewNoteDialog = false },
            title = { Text("New Revision Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects, key = { it.id }) { s ->
                            FilterChip(
                                selected = noteSubId == s.id,
                                onClick = { noteSubId = s.id },
                                label = { Text(s.shortName) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { if (it.length <= 140) noteTitle = it },
                        label = { Text("Note title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { if (it.length <= 6000) noteBody = it },
                        label = { Text("Key points, formulas, or reminders") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (noteBody.isNotBlank()) {
                            viewModel.saveMessageAsNote(
                                title = noteTitle.ifBlank { "Study Note" },
                                content = noteBody,
                                subjectId = noteSubId,
                                personaName = "MANUAL"
                            )
                            showNewNoteDialog = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNewNoteDialog = false }) { Text("Cancel") }
            }
        )
    }

    expandedNote?.let { note ->
        AlertDialog(
            onDismissRequest = { expandedNote = null },
            title = { Text(note.title) },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    item {
                        MarkdownLiteText(markdown = note.content, accentColor = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { expandedNote = null }) { Text("Close") }
            }
        )
    }
}
