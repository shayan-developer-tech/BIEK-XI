package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SindhSyllabusCatalog
import com.example.model.DataUiState
import com.example.model.GoalPriority
import com.example.reminders.QuizReminderScheduler
import com.example.ui.BiekViewModel
import com.example.ui.components.ErrorBanner
import com.example.ui.components.HudBadge
import com.example.ui.components.HudPanel
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BiekTheme
import kotlin.math.abs

@Composable
fun PlannerScreen(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val group by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val goalsState by viewModel.studyGoalsState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val generatedPlan by viewModel.generatedPlan.collectAsStateWithLifecycle()
    val isGeneratingPlan by viewModel.isGeneratingPlan.collectAsStateWithLifecycle()
    val planError by viewModel.planError.collectAsStateWithLifecycle()

    val subjects = remember(selectedClass, group) { SindhSyllabusCatalog.subjectsFor(selectedClass, group) }
    val goals = (goalsState as? DataUiState.Success)?.data ?: emptyList()
    val reminders = (remindersState as? DataUiState.Success)?.data ?: emptyList()

    var sectionIndex by remember { mutableIntStateOf(0) } // 0 = Daily Goals, 1 = Quiz Reminders
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionNotice = if (granted) {
            "Quiz reminder notifications enabled!"
        } else {
            "Notification permission denied. Reminders are saved in-app; enable notifications in system settings for alerts."
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            SectionHeader(
                title = "Study Planner",
                subtitle = "Dynamic daily goals & practice quiz alerts"
            )
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = sectionIndex == 0,
                    onClick = { sectionIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("planner_tab_goals")
                ) {
                    Text("Daily Goals (${goals.count { !it.completed }})")
                }
                SegmentedButton(
                    selected = sectionIndex == 1,
                    onClick = { sectionIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("planner_tab_reminders")
                ) {
                    Text("Quiz Alerts (${reminders.count { it.enabled }})")
                }
            }
        }

        if (sectionIndex == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.generateAiStudyPlan() },
                            enabled = !isGeneratingPlan,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BiekTheme.accents.friday,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_generate_plan_button")
                        ) {
                            if (isGeneratingPlan) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Plan Today")
                            }
                        }
                        OutlinedButton(
                            onClick = { showAddGoalDialog = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_goal_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_goal))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Goal")
                        }
                    }
                }

                planError?.let { err ->
                    item { ErrorBanner(message = err) }
                }

                if (generatedPlan.isNotEmpty()) {
                    item {
                        HudPanel(borderColor = BiekTheme.accents.friday) {
                            Text(
                                text = "FRIDAY'S PROPOSED ${selectedClass.boardName} ${selectedClass.label.uppercase()} PLAN",
                                style = MaterialTheme.typography.labelSmall,
                                color = BiekTheme.accents.friday
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            generatedPlan.forEach { suggested ->
                                val sub = SindhSyllabusCatalog.subjectById(suggested.subjectId)
                                Text(
                                    text = "• [${sub.shortName} · ${suggested.targetMinutes}m] ${suggested.title}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.applyGeneratedPlan() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Add All to Today")
                                }
                                TextButton(onClick = { viewModel.dismissGeneratedPlan() }) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                if (goals.isEmpty()) {
                    item {
                        HudPanel(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                            Text(
                                text = "Your study queue is clear.",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap 'AI Plan Today' to generate a targeted STBB revision schedule based on your remaining 2027 countdown.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(goals, key = { it.id }) { goal ->
                        val sub = SindhSyllabusCatalog.subjectById(goal.subjectId)
                        val priorityColor = when (goal.priorityEnum()) {
                            GoalPriority.HIGH -> MaterialTheme.colorScheme.error
                            GoalPriority.MEDIUM -> BiekTheme.accents.friday
                            GoalPriority.LOW -> BiekTheme.accents.jarvis
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, BiekTheme.accents.hudBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleGoalCompleted(goal.id, !goal.completed) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (goal.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (goal.completed) "Completed" else "Pending",
                                    tint = if (goal.completed) BiekTheme.accents.mastery else BiekTheme.accents.jarvis,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = goal.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        textDecoration = if (goal.completed) TextDecoration.LineThrough else null,
                                        color = if (goal.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HudBadge(
                                            label = "${sub.shortName} · ${goal.targetMinutes}m",
                                            color = BiekTheme.accents.jarvis,
                                            containerColor = BiekTheme.accents.jarvisContainer
                                        )
                                        HudBadge(
                                            label = goal.priorityEnum().name,
                                            color = priorityColor,
                                            containerColor = priorityColor.copy(alpha = 0.14f)
                                        )
                                    }
                                    if (goal.chapterTitle.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = goal.chapterTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BiekTheme.accents.textMuted
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteStudyGoal(goal.id) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_item),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !QuizReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                showAddReminderDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_reminder_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = stringResource(R.string.cd_add_reminder), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Quiz Alert")
                        }
                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !QuizReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val sent = QuizReminderScheduler.sendTestNotification(
                                        context,
                                        "${selectedClass.boardName} ${selectedClass.label} Practice Quiz Drill",
                                        subjects.firstOrNull()?.name ?: "Physics"
                                    )
                                    permissionNotice = if (sent) {
                                        "Test notification sent!"
                                    } else {
                                        "Enable notifications in Android Settings to receive alerts."
                                    }
                                }
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Test Alert")
                        }
                    }
                }

                permissionNotice?.let { notice ->
                    item {
                        HudPanel(
                            borderColor = BiekTheme.accents.jarvis.copy(alpha = 0.5f),
                            containerColor = BiekTheme.accents.jarvisContainer.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (reminders.isEmpty()) {
                    item {
                        HudPanel(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)) {
                            Text(
                                text = "No quiz reminders scheduled",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Set daily reminders for Section-A MCQ drills so you never lose exam momentum.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(reminders, key = { it.id }) { reminder ->
                        val sub = SindhSyllabusCatalog.subjectById(reminder.subjectId)
                        val timeText = String.format("%02d:%02d", reminder.hour.toInt(), reminder.minute.toInt())
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(
                                1.dp,
                                if (reminder.enabled) BiekTheme.accents.jarvis.copy(alpha = 0.45f)
                                else BiekTheme.accents.hudBorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (reminder.enabled) BiekTheme.accents.jarvis else BiekTheme.accents.textMuted,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reminder.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$timeText · ${sub.name} · ${if (reminder.repeatDaily) "Daily" else "Once"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { enabled ->
                                        viewModel.toggleReminder(reminder.id, enabled) {
                                            if (enabled) {
                                                QuizReminderScheduler.scheduleReminder(
                                                    context,
                                                    reminder.requestCode.toInt(),
                                                    reminder.title,
                                                    sub.name,
                                                    reminder.hour.toInt(),
                                                    reminder.minute.toInt(),
                                                    reminder.repeatDaily
                                                )
                                            } else {
                                                QuizReminderScheduler.cancelReminder(context, reminder.requestCode.toInt())
                                            }
                                        }
                                    }
                                )
                                IconButton(
                                    onClick = {
                                        viewModel.deleteReminder(reminder.id) {
                                            QuizReminderScheduler.cancelReminder(context, reminder.requestCode.toInt())
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_delete_item),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGoalDialog) {
        var title by remember { mutableStateOf("") }
        var chapter by remember { mutableStateOf("") }
        var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "physics") }
        var minutes by remember { mutableFloatStateOf(45f) }
        var priority by remember { mutableStateOf(GoalPriority.MEDIUM) }

        AlertDialog(
            onDismissRequest = { showAddGoalDialog = false },
            title = { Text("New Revision Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 140) title = it },
                        label = { Text("Goal (e.g., Solve Ch 3 numericals)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chapter,
                        onValueChange = { if (it.length <= 120) chapter = it },
                        label = { Text("STBB Chapter (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects, key = { it.id }) { s ->
                            FilterChip(
                                selected = subjectId == s.id,
                                onClick = { subjectId = s.id },
                                label = { Text(s.shortName) }
                            )
                        }
                    }
                    Text(
                        text = "Duration: ${minutes.toInt()} minutes",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = minutes,
                        onValueChange = { minutes = it },
                        valueRange = 15f..180f,
                        steps = 10
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GoalPriority.entries.forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (title.isNotBlank()) {
                            viewModel.addStudyGoal(title, subjectId, chapter, minutes.toInt(), priority)
                            showAddGoalDialog = false
                        }
                    },
                    enabled = title.isNotBlank()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoalDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddReminderDialog) {
        AddReminderDialog(
            subjects = subjects,
            onDismiss = { showAddReminderDialog = false },
            onSave = { title, subjectId, hour, minute, repeatDaily ->
                val reqCode = (abs((System.currentTimeMillis() % 899999L).toInt()) + 1000)
                val subName = SindhSyllabusCatalog.subjectById(subjectId).name
                viewModel.addReminder(title, subjectId, hour, minute, repeatDaily, reqCode) { code ->
                    QuizReminderScheduler.scheduleReminder(
                        context = context,
                        requestCode = code,
                        title = title,
                        subjectName = subName,
                        hour = hour,
                        minute = minute,
                        repeatDaily = repeatDaily
                    )
                }
                showAddReminderDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReminderDialog(
    subjects: List<com.example.model.SubjectInfo>,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("Evening Section-A MCQ Drill") }
    var subjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "physics") }
    var repeatDaily by remember { mutableStateOf(true) }
    val timeState = rememberTimePickerState(initialHour = 19, initialMinute = 0, is24Hour = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Quiz Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 120) title = it },
                    label = { Text("Reminder title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subjects, key = { it.id }) { s ->
                        FilterChip(
                            selected = subjectId == s.id,
                            onClick = { subjectId = s.id },
                            label = { Text(s.shortName) }
                        )
                    }
                }
                TimePicker(state = timeState)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Repeat daily", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = repeatDaily, onCheckedChange = { repeatDaily = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, subjectId, timeState.hour, timeState.minute, repeatDaily)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
