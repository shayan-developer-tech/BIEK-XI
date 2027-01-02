package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.BiekAiService
import com.example.data.BiekRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.model.AcademicClass
import com.example.model.DataUiState
import com.example.model.ExamDefaults
import com.example.model.ExamGroup
import com.example.ui.AppTab
import com.example.ui.BiekViewModel
import com.example.ui.components.PortalHeaderBar
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EnglishWritingScreen
import com.example.ui.screens.FocusNotesScreen
import com.example.ui.screens.OmrMcqScreen
import com.example.ui.screens.PaperPatternScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.theme.BiekTheme
import com.example.ui.theme.BiekXiTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PREFS_NAME = "biek_portal_prefs"
private const val KEY_DARK_THEME = "dark_theme_enabled"
private const val KEY_SELECTED_CLASS = "selected_academic_class"
private const val KEY_SELECTED_GROUP = "selected_exam_group"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Enable full edge-to-edge layout immediately.
        enableEdgeToEdge()

        val launchIntent = intent
        val appContext = applicationContext

        // STEP 2: Render first Compose frame immediately, then initialize Firebase App Check off the main thread
        // before touching Auth/Firestore so SurfaceSyncGroup never times out on startup.
        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            var initialClass by remember { mutableStateOf(AcademicClass.CLASS_11) }
            var initialGroup by remember { mutableStateOf(ExamGroup.PRE_ENGINEERING) }
            var firebaseReady by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                withFrameNanos { }
                val (savedDark, savedClass, savedGroup) = withContext(Dispatchers.IO) {
                    val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val isDark = prefs.getBoolean(KEY_DARK_THEME, false)
                    val ac = AcademicClass.fromRaw(prefs.getString(KEY_SELECTED_CLASS, null))
                    val rawGroup = prefs.getString(KEY_SELECTED_GROUP, null)
                    val grp = ExamGroup.entries.firstOrNull { it.name == rawGroup }
                        ?: ExamGroup.groupsForClass(ac).first()
                    configureAppCheck(appContext, launchIntent)
                    Triple(isDark, ac, grp)
                }
                darkTheme = savedDark
                initialClass = savedClass
                initialGroup = savedGroup
                firebaseReady = true
            }

            BiekXiTheme(darkTheme = darkTheme) {
                if (!firebaseReady) {
                    StartupSurface()
                } else {
                    AppContent(
                        darkTheme = darkTheme,
                        initialClass = initialClass,
                        initialGroup = initialGroup,
                        onSelectionChanged = { ac, grp ->
                            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                .edit()
                                .putString(KEY_SELECTED_CLASS, ac.name)
                                .putString(KEY_SELECTED_GROUP, grp.name)
                                .apply()
                        },
                        onToggleTheme = {
                            val next = !darkTheme
                            darkTheme = next
                            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                .edit()
                                .putBoolean(KEY_DARK_THEME, next)
                                .apply()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StartupSurface() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            BiekTheme.accents.primaryIndigo,
                            BiekTheme.accents.kitabEnd
                        )
                    )
                )
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = "Loading BIEK Karachi Class 11 Portal",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun AppContent(
    darkTheme: Boolean,
    initialClass: AcademicClass,
    initialGroup: ExamGroup,
    onSelectionChanged: (AcademicClass, ExamGroup) -> Unit,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val firestore by produceState<FirebaseFirestore?>(initialValue = null, user.uid) {
                withFrameNanos { }
                val databaseId = context.getString(R.string.firestore_database_id)
                value = withContext(Dispatchers.IO) {
                    FirebaseFirestore.getInstance(databaseId)
                }
            }

            val db = firestore
            if (db == null) {
                StartupSurface()
            } else {
                val biekViewModel: BiekViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            BiekViewModel(
                                repository = BiekRepository(db),
                                aiService = BiekAiService(),
                                currentUserId = user.uid,
                                initialDisplayName = user.displayName ?: "Student",
                                initialClass = initialClass,
                                initialGroup = initialGroup,
                                onSelectionChanged = onSelectionChanged
                            )
                        }
                    }
                )
                MainPortalShell(
                    viewModel = biekViewModel,
                    darkTheme = darkTheme,
                    onToggleTheme = onToggleTheme
                )
            }
        }
    }
}

private val portalPrimaryTabs = listOf(
    AppTab.SYLLABUS,
    AppTab.OMR,
    AppTab.PATTERN,
    AppTab.WRITING,
    AppTab.FOCUS
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainPortalShell(
    viewModel: BiekViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? DataUiState.Success)?.data
    val activeClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val activeGroup by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val examTargetMillis = profile?.examTargetDateMillis ?: ExamDefaults.defaultExamDateMillis2027()

    var showDatePicker by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val wideThresholdPx = remember(density) { with(density) { 600.dp.roundToPx() } }
    var rootWidthPx by remember { mutableIntStateOf(0) }
    val isWide = rootWidthPx >= wideThresholdPx

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = selectedTab != AppTab.SYLLABUS) {
        viewModel.selectTab(AppTab.SYLLABUS)
    }

    val handleSignOut: () -> Unit = {
        signOut(credentialManager = CredentialManager.create(context), scope = scope)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { size -> rootWidthPx = size.width }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWide) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BiekTheme.accents.hudBorderSubtle)
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                        portalPrimaryTabs.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = portalTabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.compactLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = BiekTheme.accents.primaryIndigoContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                PortalHeaderBar(
                    activeClass = activeClass,
                    activeGroup = activeGroup,
                    examTargetMillis = examTargetMillis,
                    darkTheme = darkTheme,
                    isAiActive = selectedTab == AppTab.AI_KITAB,
                    onSelectClass = { viewModel.selectClass(it) },
                    onSelectGroup = { viewModel.updateExamGroup(it) },
                    onEditDate = { showDatePicker = true },
                    onToggleTheme = onToggleTheme,
                    onOpenAskKitab = { viewModel.selectTab(AppTab.AI_KITAB) },
                    onSignOut = handleSignOut
                )

                // Horizontal Portal Tab Strip on Tablets / Foldables (exact screenshot match!)
                if (isWide) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                portalPrimaryTabs.forEach { tab ->
                                    val selected = selectedTab == tab
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (selected) BiekTheme.accents.primaryIndigoContainer
                                                else MaterialTheme.colorScheme.surface
                                            )
                                            .clickable { viewModel.selectTab(tab) }
                                            .padding(horizontal = 12.dp, vertical = 9.dp)
                                            .testTag("wide_nav_${tab.route}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = portalTabIcon(tab, selected),
                                            contentDescription = tab.label,
                                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(BiekTheme.accents.hudBorderSubtle)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        AppTab.SYLLABUS -> SyllabusScreen(viewModel = viewModel)
                        AppTab.OMR -> OmrMcqScreen(viewModel = viewModel)
                        AppTab.PATTERN -> PaperPatternScreen(viewModel = viewModel)
                        AppTab.WRITING -> EnglishWritingScreen(viewModel = viewModel)
                        AppTab.FOCUS -> FocusNotesScreen(viewModel = viewModel)
                        AppTab.AI_KITAB -> AiAssistantScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = examTargetMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { viewModel.updateExamTargetDate(it) }
                        showDatePicker = false
                    }
                ) {
                    Text("Save Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private fun portalTabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.SYLLABUS -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    AppTab.OMR -> if (selected) Icons.Rounded.Checklist else Icons.Outlined.Checklist
    AppTab.PATTERN -> if (selected) Icons.Rounded.Description else Icons.Outlined.Description
    AppTab.WRITING -> if (selected) Icons.Rounded.EditNote else Icons.Outlined.EditNote
    AppTab.FOCUS -> if (selected) Icons.Rounded.Timer else Icons.Outlined.Timer
    AppTab.AI_KITAB -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
}
