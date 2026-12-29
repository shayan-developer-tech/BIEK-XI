package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ExamTipsResult
import com.example.model.FormulaSheetResult
import com.example.model.FridayToolResult
import com.example.model.FridayToolType
import com.example.model.StructuredStudyNoteResult
import com.example.ui.theme.BiekTheme
import com.example.ui.theme.FormulaMonoStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridayToolkitSheet(
    toolType: FridayToolType,
    subjectName: String,
    chapterFocus: String,
    isLoading: Boolean,
    error: String?,
    result: FridayToolResult?,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onSaveToNotes: (FridayToolResult) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val amber = BiekTheme.accents.friday
    val amberContainer = BiekTheme.accents.fridayContainer

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HudBadge(
                        label = "FRIDAY · ${toolType.label.uppercase()}",
                        color = amber,
                        containerColor = amberContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (chapterFocus.isBlank()) "$subjectName XI" else "$subjectName · $chapterFocus",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    CenteredLoadingState(
                        message = "FRIDAY is compiling your BIEK XI ${toolType.label.lowercase()}..."
                    )
                }

                error != null -> {
                    ErrorBanner(message = error)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Try Again")
                    }
                }

                result != null -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        when (result) {
                            is FridayToolResult.Formulas -> formulaItems(result.data)
                            is FridayToolResult.Notes -> structuredNoteItems(result.data)
                            is FridayToolResult.Tips -> examTipsItems(result.data)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRetry,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Refresh")
                        }
                        Button(
                            onClick = { onSaveToNotes(result) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = amber,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("friday_save_note_button")
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save to Notes")
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.formulaItems(data: FormulaSheetResult) {
    item {
        Text(
            text = data.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = data.chapterRef,
            style = MaterialTheme.typography.labelSmall,
            color = BiekTheme.accents.jarvis
        )
    }
    items(data.formulas) { entry ->
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BiekTheme.accents.friday.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    HudBadge(
                        label = entry.siUnit,
                        color = BiekTheme.accents.jarvis,
                        containerColor = BiekTheme.accents.jarvisContainer
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.equation,
                        style = FormulaMonoStyle,
                        color = BiekTheme.accents.friday,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                if (entry.whenToUse.isNotBlank()) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = entry.whenToUse,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    if (data.quickTip.isNotBlank()) {
        item {
            HudPanel(
                borderColor = BiekTheme.accents.mastery.copy(alpha = 0.55f),
                containerColor = BiekTheme.accents.masteryContainer.copy(alpha = 0.4f)
            ) {
                Text(
                    text = "FRIDAY NUMERICAL TIP",
                    style = MaterialTheme.typography.labelSmall,
                    color = BiekTheme.accents.mastery
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = data.quickTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.structuredNoteItems(data: StructuredStudyNoteResult) {
    item {
        Text(
            text = data.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = data.chapterRef,
            style = MaterialTheme.typography.labelSmall,
            color = BiekTheme.accents.jarvis
        )
    }
    if (data.keyDefinitions.isNotEmpty()) {
        item { BulletSectionCard("Key Definitions", data.keyDefinitions, BiekTheme.accents.jarvis) }
    }
    if (data.coreConcepts.isNotEmpty()) {
        item { BulletSectionCard("Core Takeaways", data.coreConcepts, BiekTheme.accents.friday) }
    }
    if (data.sectionBHints.isNotEmpty()) {
        item { BulletSectionCard("Section B (Short Questions)", data.sectionBHints, BiekTheme.accents.mastery) }
    }
    if (data.sectionCHints.isNotEmpty()) {
        item { BulletSectionCard("Section C (Detailed & Derivations)", data.sectionCHints, BiekTheme.accents.jarvis) }
    }
    if (data.commonTraps.isNotEmpty()) {
        item { BulletSectionCard("Common Exam Traps", data.commonTraps, MaterialTheme.colorScheme.error) }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.examTipsItems(data: ExamTipsResult) {
    item {
        Text(
            text = data.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = data.chapterRef,
            style = MaterialTheme.typography.labelSmall,
            color = BiekTheme.accents.jarvis
        )
    }
    item {
        HudPanel(
            borderColor = BiekTheme.accents.friday.copy(alpha = 0.6f),
            containerColor = BiekTheme.accents.fridayContainer.copy(alpha = 0.45f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = BiekTheme.accents.friday,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "3-HOUR BIEK TIME SPLIT",
                    style = MaterialTheme.typography.labelSmall,
                    color = BiekTheme.accents.friday
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = data.timeAllocation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
    if (data.highYieldTopics.isNotEmpty()) {
        item { BulletSectionCard("High-Yield Topics", data.highYieldTopics, BiekTheme.accents.mastery) }
    }
    if (data.examinerTraps.isNotEmpty()) {
        item { BulletSectionCard("Examiner Traps to Avoid", data.examinerTraps, MaterialTheme.colorScheme.error) }
    }
    if (data.memoryTricks.isNotEmpty()) {
        item { BulletSectionCard("Memory Tricks & Mnemonics", data.memoryTricks, BiekTheme.accents.friday) }
    }
    if (data.presentationTips.isNotEmpty()) {
        item { BulletSectionCard("Full-Marks Presentation Tips", data.presentationTips, BiekTheme.accents.jarvis) }
    }
}

@Composable
private fun BulletSectionCard(
    heading: String,
    items: List<String>,
    accent: androidx.compose.ui.graphics.Color
) {
    HudPanel(borderColor = accent.copy(alpha = 0.45f)) {
        Text(
            text = heading.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = accent
        )
        Spacer(modifier = Modifier.height(6.dp))
        items.forEach { bullet ->
            Text(
                text = "•  $bullet",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}
