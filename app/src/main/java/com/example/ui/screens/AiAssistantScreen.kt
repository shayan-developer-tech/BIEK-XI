package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.SindhSyllabusCatalog
import com.example.model.AiPersona
import com.example.model.ChatMessageRecord
import com.example.model.ChatRole
import com.example.model.DataUiState
import com.example.model.FridayToolType
import com.example.ui.BiekViewModel
import com.example.ui.components.ErrorBanner
import com.example.ui.components.FridayToolkitSheet
import com.example.ui.components.HudBadge
import com.example.ui.components.HudPanel
import com.example.ui.components.MarkdownLiteText
import com.example.ui.theme.BiekTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    viewModel: BiekViewModel,
    modifier: Modifier = Modifier
) {
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val group by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val messagesState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val notesState by viewModel.studyNotesState.collectAsStateWithLifecycle()
    val persona by viewModel.activePersona.collectAsStateWithLifecycle()
    val subjectId by viewModel.chatSubjectId.collectAsStateWithLifecycle()
    val chapterTitle by viewModel.chatChapterTitle.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isAiStreaming.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val activeFridayTool by viewModel.activeFridayTool.collectAsStateWithLifecycle()
    val fridayToolResult by viewModel.fridayToolResult.collectAsStateWithLifecycle()
    val isRunningFridayTool by viewModel.isRunningFridayTool.collectAsStateWithLifecycle()
    val fridayToolError by viewModel.fridayToolError.collectAsStateWithLifecycle()

    val subjects = remember(selectedClass, group) { SindhSyllabusCatalog.subjectsFor(selectedClass, group) }
    val currentSubject = remember(subjectId) { SindhSyllabusCatalog.subjectById(subjectId) }
    val subjectChapters = remember(subjectId) { SindhSyllabusCatalog.chaptersForSubject(subjectId) }
    val allMessages = (messagesState as? DataUiState.Success)?.data ?: emptyList()
    val personaMessages = remember(allMessages, persona) {
        allMessages.filter { it.personaEnum() == persona }
    }
    val savedNotes = (notesState as? DataUiState.Success)?.data ?: emptyList()

    val accent = when (persona) {
        AiPersona.KITAB -> MaterialTheme.colorScheme.primary
        AiPersona.JARVIS -> BiekTheme.accents.jarvis
        AiPersona.FRIDAY -> BiekTheme.accents.friday
    }
    val accentContainer = when (persona) {
        AiPersona.KITAB -> BiekTheme.accents.primaryIndigoContainer
        AiPersona.JARVIS -> BiekTheme.accents.jarvisContainer
        AiPersona.FRIDAY -> BiekTheme.accents.fridayContainer
    }

    var draft by remember { mutableStateOf("") }
    var showNotesSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(personaMessages.size, streamingReply.length) {
        val totalItems = personaMessages.size + if (streamingReply.isNotEmpty() || isStreaming) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    val quickPrompts = remember(persona, currentSubject, chapterTitle, selectedClass) {
        val chapterLabel = chapterTitle.ifBlank { "${currentSubject.name} ${selectedClass.label}" }
        when (persona) {
            AiPersona.KITAB -> listOf(
                "Explain $chapterLabel strictly per STBB ${selectedClass.label} textbook",
                "Important Section B short questions from $chapterLabel",
                "5 quick Section A MCQs with answers from ${currentSubject.name} ${selectedClass.label}",
                "High-weightage guess topics for ${selectedClass.boardName} 2027 ${currentSubject.name}"
            )
            AiPersona.JARVIS -> listOf(
                "Give ${selectedClass.boardName} Section B & C past paper Qs from $chapterLabel",
                "Explain the hardest topic in $chapterLabel with a simple analogy",
                "List key formulas & SI units from STBB ${currentSubject.name} ${selectedClass.label}",
                "How should I structure a full-marks Section C derivation?"
            )
            AiPersona.FRIDAY -> listOf(
                "Quick formula revision sheet for $chapterLabel with SI units",
                "Create structured exam-ready bullet notes for $chapterLabel",
                "Top ${selectedClass.boardName} examiner traps & marking tips for ${currentSubject.name}",
                "3-hour paper time-management plan for ${currentSubject.name} ${selectedClass.label}"
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // --- Unified AI Assistant Switcher (KITAB AI · JARVIS · FRIDAY) ---
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, BiekTheme.accents.hudBorder),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PersonaChip(
                        persona = AiPersona.KITAB,
                        selected = persona == AiPersona.KITAB,
                        accent = MaterialTheme.colorScheme.primary,
                        avatarRes = null,
                        onClick = { viewModel.selectPersona(AiPersona.KITAB) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_kitab_button")
                    )
                    PersonaChip(
                        persona = AiPersona.JARVIS,
                        selected = persona == AiPersona.JARVIS,
                        accent = BiekTheme.accents.jarvis,
                        avatarRes = R.drawable.img_jarvis_core_1797945029394,
                        onClick = { viewModel.selectPersona(AiPersona.JARVIS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_jarvis_button")
                    )
                    PersonaChip(
                        persona = AiPersona.FRIDAY,
                        selected = persona == AiPersona.FRIDAY,
                        accent = BiekTheme.accents.friday,
                        avatarRes = R.drawable.img_friday_core_1797945029645,
                        onClick = { viewModel.selectPersona(AiPersona.FRIDAY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_friday_button")
                    )
                    IconButton(onClick = { showNotesSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmarks,
                            contentDescription = "Saved revision notes",
                            tint = BiekTheme.accents.mastery
                        )
                    }
                    IconButton(
                        onClick = { viewModel.clearActivePersonaChat() },
                        enabled = personaMessages.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.cd_clear_chat),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subjects, key = { it.id }) { s ->
                        FilterChip(
                            selected = subjectId == s.id,
                            onClick = { viewModel.updateChatContext(s.id, "") },
                            label = { Text(s.shortName) }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = chapterTitle.isBlank(),
                            onClick = { viewModel.updateChatContext(subjectId, "") },
                            label = { Text("All Ch") }
                        )
                    }
                    items(subjectChapters, key = { it.id }) { ch ->
                        val label = "Ch. ${ch.number}: ${ch.title}"
                        FilterChip(
                            selected = chapterTitle == label,
                            onClick = { viewModel.updateChatContext(subjectId, label) },
                            label = { Text("Ch ${ch.number}") }
                        )
                    }
                }

                if (persona == AiPersona.FRIDAY) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FridayToolButton(
                            label = "Formulas",
                            icon = Icons.Rounded.Functions,
                            accent = BiekTheme.accents.friday,
                            onClick = { viewModel.runFridayTool(FridayToolType.FORMULAS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("friday_tool_formulas")
                        )
                        FridayToolButton(
                            label = "Notes",
                            icon = Icons.Rounded.Description,
                            accent = BiekTheme.accents.friday,
                            onClick = { viewModel.runFridayTool(FridayToolType.NOTES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("friday_tool_notes")
                        )
                        FridayToolButton(
                            label = "Exam Tips",
                            icon = Icons.Rounded.Lightbulb,
                            accent = BiekTheme.accents.friday,
                            onClick = { viewModel.runFridayTool(FridayToolType.EXAM_TIPS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("friday_tool_tips")
                        )
                    }
                } else if (chapterTitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    HudBadge(
                        label = "FOCUS: ${chapterTitle.uppercase()}",
                        color = accent,
                        containerColor = accentContainer
                    )
                }
            }
        }

        // --- Chat Messages ---
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (personaMessages.isEmpty() && !isStreaming) {
                item {
                    HudPanel(
                        borderColor = accent.copy(alpha = 0.4f),
                        containerColor = accentContainer.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = when (persona) {
                                AiPersona.KITAB -> "Ask Kitab (AI) — Ready for STBB ${selectedClass.label}"
                                AiPersona.JARVIS -> "Good day. JARVIS is online."
                                AiPersona.FRIDAY -> "FRIDAY here — ready to lock those marks in!"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = persona.tagline,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Calibrated for ${selectedClass.fullTitle} (2027). Ask chapter questions, derivations, Section A/B/C past-paper problems, formulas, or exam tips.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            items(personaMessages, key = { it.id }) { message ->
                PortalChatBubble(
                    message = message,
                    accent = accent,
                    accentContainer = accentContainer,
                    onSaveAsNote = {
                        viewModel.saveMessageAsNote(
                            title = "${persona.displayName} · ${currentSubject.shortName} Note",
                            content = message.text,
                            subjectId = subjectId,
                            personaName = persona.displayName
                        )
                    }
                )
            }

            if (isStreaming) {
                item(key = "streaming_bubble") {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(0.95f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = accent,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = if (streamingReply.isEmpty()) "${persona.displayName} is thinking..." else "${persona.displayName} · LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                            if (streamingReply.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                MarkdownLiteText(markdown = streamingReply, accentColor = accent)
                            }
                        }
                    }
                }
            }

            aiError?.let { err -> item { ErrorBanner(message = err) } }
        }

        // --- Quick Prompt Chips ---
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { if (!isStreaming) viewModel.sendAiMessage(prompt) },
                    label = { Text(prompt, maxLines = 1) }
                )
            }
        }

        // --- Composer Bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { if (it.length <= 2000) draft = it },
                placeholder = { Text("Ask ${persona.displayName} about ${currentSubject.name} ${selectedClass.label}...") },
                maxLines = 4,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = BiekTheme.accents.hudBorder
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            Surface(
                color = if (draft.isNotBlank() && !isStreaming) accent else MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = draft.isNotBlank() && !isStreaming) {
                        val toSend = draft
                        draft = ""
                        viewModel.sendAiMessage(toSend)
                    }
                    .testTag("ai_send_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = if (draft.isNotBlank() && !isStreaming) Color.White else BiekTheme.accents.textMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    // FRIDAY Toolkit Sheet
    activeFridayTool?.let { tool ->
        FridayToolkitSheet(
            toolType = tool,
            subjectName = currentSubject.name,
            chapterFocus = chapterTitle,
            isLoading = isRunningFridayTool,
            result = fridayToolResult,
            error = fridayToolError,
            onRetry = { viewModel.runFridayTool(tool) },
            onSaveToNotes = { result -> viewModel.saveFridayResultToNotes(result) },
            onDismiss = { viewModel.dismissFridayTool() }
        )
    }

    // Saved Notes Modal Sheet
    if (showNotesSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNotesSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Saved Revision Notes (${savedNotes.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (savedNotes.isEmpty()) {
                    Text(
                        text = "No notes saved yet. Tap the bookmark icon on any AI answer to save it!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(savedNotes, key = { it.id }) { note ->
                            val badgeColor = when (note.sourcePersona.uppercase()) {
                                "FRIDAY" -> BiekTheme.accents.friday
                                "JARVIS" -> BiekTheme.accents.jarvis
                                else -> MaterialTheme.colorScheme.primary
                            }
                            HudPanel(borderColor = badgeColor.copy(alpha = 0.35f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_item),
                                            tint = BiekTheme.accents.textMuted
                                        )
                                    }
                                }
                                MarkdownLiteText(markdown = note.content, accentColor = badgeColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonaChip(
    persona: AiPersona,
    selected: Boolean,
    accent: Color,
    avatarRes: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) accent else Color.Transparent),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (avatarRes != null) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = persona.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(BiekTheme.accents.kitabStart, BiekTheme.accents.kitabEnd)
                            )
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (persona == AiPersona.KITAB) "Kitab" else persona.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FridayToolButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PortalChatBubble(
    message: ChatMessageRecord,
    accent: Color,
    accentContainer: Color,
    onSaveAsNote: () -> Unit
) {
    val isUser = message.roleEnum() == ChatRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) accentContainer else MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            border = BorderStroke(
                1.dp,
                if (isUser) accent.copy(alpha = 0.35f) else BiekTheme.accents.hudBorder
            ),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (isUser) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    MarkdownLiteText(markdown = message.text, accentColor = accent)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onSaveAsNote) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = stringResource(R.string.cd_save_note),
                                tint = BiekTheme.accents.mastery,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
