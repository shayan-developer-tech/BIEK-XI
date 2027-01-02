package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.DataUiState
import com.example.model.EnglishWritingType
import com.example.ui.BiekViewModel
import com.example.ui.components.ErrorBanner
import com.example.ui.components.HudBadge
import com.example.ui.components.HudPanel
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BiekTheme

@Composable
fun EnglishWritingScreen(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val feedback by viewModel.writingFeedback.collectAsStateWithLifecycle()
    val isEvaluating by viewModel.isEvaluatingWriting.collectAsStateWithLifecycle()
    val evalError by viewModel.writingError.collectAsStateWithLifecycle()
    val notesState by viewModel.studyNotesState.collectAsStateWithLifecycle()

    var selectedType by remember { mutableStateOf(EnglishWritingType.ESSAY) }
    var promptTitle by remember(selectedType) { mutableStateOf(selectedType.samplePrompts.first()) }
    var draft by remember { mutableStateOf("") }

    val wordCount = remember(draft) {
        draft.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val savedDrafts = remember(notesState) {
        ((notesState as? DataUiState.Success)?.data ?: emptyList())
            .filter { it.subjectId == "english" && it.sourcePersona == "WRITING" }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "English Writing Studio",
                subtitle = "${selectedClass.boardName} Karachi ${selectedClass.label} Section C · Formats, drafts & AI grading"
            )
        }

        // Format Picker Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EnglishWritingType.entries) { type ->
                    FilterChip(
                        selected = type == selectedType,
                        onClick = {
                            selectedType = type
                            viewModel.clearWritingFeedback()
                        },
                        label = { Text("${type.label} (${type.maxMarks}m)") },
                        modifier = Modifier.testTag("writing_type_${type.name.lowercase()}")
                    )
                }
            }
        }

        // Official Format Guide Card
        item {
            HudPanel(
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                containerColor = BiekTheme.accents.primaryIndigoContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedType.label} Blueprint",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HudBadge(
                        label = "${selectedType.maxMarks} Marks · ${selectedType.targetWords}",
                        color = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                selectedType.structureGuide.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Topic / Sample Prompts
        item {
            Text(
                text = "Choose a ${selectedClass.boardName} Practice Prompt",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(selectedType.samplePrompts) { sample ->
                    AssistChip(
                        onClick = { promptTitle = sample },
                        label = { Text(sample, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }

        // Editor Card
        item {
            HudPanel {
                OutlinedTextField(
                    value = promptTitle,
                    onValueChange = { if (it.length <= 120) promptTitle = it },
                    label = { Text("Topic / Prompt Title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writing_topic_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 5500) draft = it },
                    label = { Text("Write your ${selectedType.label.lowercase()} here...") },
                    minLines = 7,
                    maxLines = 14,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writing_draft_input")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$wordCount words · Target: ${selectedType.targetWords}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${draft.length}/5500",
                        style = MaterialTheme.typography.labelSmall,
                        color = BiekTheme.accents.textMuted
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.evaluateEnglishWriting(selectedType, promptTitle, draft) },
                        enabled = !isEvaluating && draft.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("evaluate_writing_button")
                    ) {
                        if (isEvaluating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Grading...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Grade with AI")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                viewModel.saveMessageAsNote(
                                    title = "${selectedType.label}: $promptTitle".take(140),
                                    content = draft.trim(),
                                    subjectId = "english",
                                    personaName = "WRITING"
                                )
                            }
                        },
                        enabled = draft.isNotBlank(),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("save_writing_draft_button")
                    ) {
                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = stringResource(R.string.cd_save_note), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save")
                    }
                }
            }
        }

        evalError?.let { err ->
            item { ErrorBanner(message = err) }
        }

        // AI Examiner Rubric Feedback Card
        feedback?.let { fb ->
            item {
                val ratio = fb.score.toFloat() / fb.maxMarks.coerceAtLeast(1).toFloat()
                val bandColor = when {
                    ratio >= 0.8f -> BiekTheme.accents.mastery
                    ratio >= 0.6f -> MaterialTheme.colorScheme.primary
                    else -> BiekTheme.accents.friday
                }
                HudPanel(borderColor = bandColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Estimated ${selectedClass.boardName} Score",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${fb.score} / ${fb.maxMarks} marks",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = bandColor
                            )
                        }
                        HudBadge(
                            label = fb.gradeLabel,
                            color = bandColor,
                            containerColor = bandColor.copy(alpha = 0.14f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ScoreBarRow("Grammar & Spelling", fb.grammarScore)
                    ScoreBarRow("Structure & Format", fb.structureScore)
                    ScoreBarRow("Vocabulary & Flow", fb.vocabularyScore)

                    if (fb.strengths.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Strengths",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BiekTheme.accents.mastery
                        )
                        fb.strengths.forEach { s ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BiekTheme.accents.mastery, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                                Text(s, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (fb.improvements.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "How to Score Higher",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = BiekTheme.accents.friday
                        )
                        fb.improvements.forEach { tip ->
                            Text("• $tip", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                        }
                    }

                    if (fb.upgradedOpening.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Model Upgraded Opening",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(fb.upgradedOpening, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (fb.examinerNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = BiekTheme.accents.friday, modifier = Modifier.size(16.dp))
                            Text(fb.examinerNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Saved Drafts Section
        if (savedDrafts.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Saved Writing Drafts",
                    subtitle = "Tap any draft to load it back into the editor"
                )
            }
            items(savedDrafts, key = { it.id }) { note ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
                    onClick = {
                        promptTitle = note.title.substringAfter(": ", note.title)
                        draft = note.content
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_item),
                                tint = BiekTheme.accents.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreBarRow(label: String, scoreOutOf10: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp)
        )
        LinearProgressIndicator(
            progress = { (scoreOutOf10 / 10f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
        Text(
            text = "$scoreOutOf10/10",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(34.dp)
        )
    }
}
