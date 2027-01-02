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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SindhSyllabusCatalog
import com.example.model.AiPersona
import com.example.ui.BiekViewModel
import com.example.ui.components.HudBadge
import com.example.ui.components.HudPanel
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BiekTheme

@Composable
fun PaperPatternScreen(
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
    val grandTotal = subject.totalMarks + subject.practicalMarks

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "${selectedClass.boardName} 2027 Paper Pattern",
                subtitle = "${group.label} · Official ${selectedClass.partLabel} (${selectedClass.label}) Marking Scheme"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects, key = { it.id }) { sub ->
                    FilterChip(
                        selected = sub.id == selectedSubjectId,
                        onClick = { selectedSubjectId = sub.id },
                        label = { Text(sub.name) },
                        modifier = Modifier.testTag("pattern_chip_${sub.id}")
                    )
                }
            }
        }

        // Overview KPI Card
        item {
            HudPanel(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Theory: ${subject.totalMarks} marks" +
                                if (subject.practicalMarks > 0) " · Practical: ${subject.practicalMarks} marks" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HudBadge(
                        label = "$grandTotal TOTAL",
                        color = MaterialTheme.colorScheme.primary,
                        containerColor = BiekTheme.accents.primaryIndigoContainer
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        label = "Theory Time",
                        value = "${subject.durationMinutes / 60}h" + if (subject.durationMinutes % 60 > 0) " ${subject.durationMinutes % 60}m" else "",
                        icon = Icons.Rounded.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Sec A MCQs",
                        value = "${subject.mcqCount} Qs",
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "Pass Mark",
                        value = "${subject.passingPercent}%",
                        icon = Icons.Rounded.Verified,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Section-by-Section Breakdown Cards
        items(subject.sections) { sec ->
            val share = if (grandTotal == 0) 0f else sec.marks.toFloat() / grandTotal.toFloat()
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
                        Text(
                            text = sec.sectionName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HudBadge(
                            label = "${sec.marks} Marks",
                            color = BiekTheme.accents.mastery,
                            containerColor = BiekTheme.accents.masteryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { share.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = sec.attemptRule,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "~${sec.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = sec.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Examiner Tip Card
        if (subject.examTip.isNotBlank()) {
            item {
                HudPanel(
                    containerColor = BiekTheme.accents.fridayContainer,
                    borderColor = BiekTheme.accents.friday.copy(alpha = 0.45f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "Examiner Tip",
                            tint = BiekTheme.accents.friday,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Examiner Marking Tip",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BiekTheme.accents.fridayOnContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subject.examTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Ask Kitab (AI) CTA for this paper
        item {
            Button(
                onClick = {
                    viewModel.launchAiWithPrompt(
                        persona = AiPersona.KITAB,
                        subjectId = subject.id,
                        chapterTitle = "Full Paper Pattern",
                        prompt = "Create a high-scoring 2027 guess-paper blueprint and 3-hour time strategy for ${selectedClass.fullTitle} ${subject.name} (${subject.paperPattern})."
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ask_kitab_pattern_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ask Kitab for ${subject.shortName} Guess Paper Strategy")
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
