package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.FileStorageManager
import com.example.data.MemoriesRepository
import com.example.firebase.configureAppCheck
import com.example.ui.components.AuroraGlassBackdrop
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditFileDialog
import com.example.ui.components.FilePreviewDialog
import com.example.ui.components.GlassCard
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoteEditorDialog
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MemoryViolet
import com.example.ui.theme.TheMemoriesTheme
import com.example.ui.viewmodel.AssistantViewModel
import com.example.ui.viewmodel.MemoriesViewModel

private const val ROUTE_HOME = "home"
private const val ROUTE_FILES = "files"
private const val ROUTE_NOTES = "notes"
private const val ROUTE_ASSISTANT = "assistant"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val DESTINATIONS = listOf(
    NavDestination(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(ROUTE_FILES, "Files", Icons.Filled.Folder, Icons.Outlined.Folder, "nav_files"),
    NavDestination(ROUTE_NOTES, "Notes", Icons.Filled.StickyNote2, Icons.Outlined.StickyNote2, "nav_notes"),
    NavDestination(ROUTE_ASSISTANT, "Assistant", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_assistant"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check FIRST with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = MemoriesRepository(
            folderDao = db.folderDao(),
            fileDao = db.fileDao(),
            noteDao = db.noteDao(),
            storageManager = FileStorageManager(applicationContext),
        )

        setContent {
            TheMemoriesTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }

                val memoriesViewModel: MemoriesViewModel = viewModel(
                    factory = MemoriesViewModel.Factory(repository)
                )
                val assistantViewModel: AssistantViewModel = viewModel(
                    factory = AssistantViewModel.Factory(application, repository)
                )

                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "splashTransition",
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        TheMemoriesApp(
                            memoriesViewModel = memoriesViewModel,
                            assistantViewModel = assistantViewModel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TheMemoriesApp(
    memoriesViewModel: MemoriesViewModel,
    assistantViewModel: AssistantViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val snackbarHostState = remember { SnackbarHostState() }
    var autoStartAssistantMic by remember { mutableStateOf(false) }

    val folders by memoriesViewModel.folders.collectAsStateWithLifecycle()
    val previewFile by memoriesViewModel.previewFile.collectAsStateWithLifecycle()
    val editingFile by memoriesViewModel.editingFile.collectAsStateWithLifecycle()
    val deletingFile by memoriesViewModel.deletingFile.collectAsStateWithLifecycle()
    val showNoteEditor by memoriesViewModel.showNoteEditor.collectAsStateWithLifecycle()
    val editingNoteId by memoriesViewModel.editingNoteId.collectAsStateWithLifecycle()
    val deletingNote by memoriesViewModel.deletingNote.collectAsStateWithLifecycle()

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 15)
    ) { uris ->
        if (uris.isNotEmpty()) {
            memoriesViewModel.importFiles(uris, folderOverride = "Photos")
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            memoriesViewModel.importFiles(uris)
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(Unit) {
        memoriesViewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        assistantViewModel.openFileEvent.collect { file ->
            memoriesViewModel.openFilePreview(file)
        }
    }

    AuroraGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = Color.Transparent,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (useRail) 0.dp else 88.dp),
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useRail) {
                            NavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                            ) {
                            DESTINATIONS.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag),
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.weight(1f),
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                viewModel = memoriesViewModel,
                                onOpenMicAssistant = {
                                    autoStartAssistantMic = true
                                    navigateTo(ROUTE_ASSISTANT)
                                },
                                onImportDocument = { docPickerLauncher.launch(arrayOf("*/*")) },
                                onImportMedia = {
                                    mediaPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                                onNavigateFiles = { navigateTo(ROUTE_FILES) },
                                onNavigateNotes = { navigateTo(ROUTE_NOTES) },
                            )
                        }
                        composable(ROUTE_FILES) {
                            FilesScreen(
                                viewModel = memoriesViewModel,
                                onImportDocument = { docPickerLauncher.launch(arrayOf("*/*")) },
                                onImportMedia = {
                                    mediaPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                            )
                        }
                        composable(ROUTE_NOTES) {
                            NotesScreen(viewModel = memoriesViewModel)
                        }
                        composable(ROUTE_ASSISTANT) {
                            AssistantScreen(
                                assistantViewModel = assistantViewModel,
                                autoStartMic = autoStartAssistantMic,
                                onAutoStartMicConsumed = { autoStartAssistantMic = false },
                                onOpenFile = { file -> memoriesViewModel.openFilePreview(file) },
                                onDeleteFileRequest = { file -> memoriesViewModel.requestDeleteFile(file) },
                                onOpenNote = { noteId -> memoriesViewModel.openNoteEditor(noteId) },
                                onShowMessage = { msg -> memoriesViewModel.showToast(msg) },
                            )
                        }
                    }
                }

                // Elevated Floating Capsule Bottom Navigation Bar (Compact screens)
                if (!useRail) {
                    FloatingCapsuleBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = ::navigateTo,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                    )
                }
                }
            }
        }
    }

    // Global File Preview Dialog
    previewFile?.let { file ->
        FilePreviewDialog(
            file = file,
            textPreviewLoader = { path -> memoriesViewModel.readTextPreview(path) },
            onDismiss = { memoriesViewModel.closeFilePreview() },
            onOpenExternal = { memoriesViewModel.openFileExternal(file) },
            onShare = { memoriesViewModel.shareFile(file) },
            onEdit = if (file.id > 0L) ({ memoriesViewModel.startEditFile(file) }) else null,
            onDelete = if (file.id > 0L) ({ memoriesViewModel.requestDeleteFile(file) }) else null,
        )
    }

    editingFile?.let { file ->
        EditFileDialog(
            file = file,
            folders = folders,
            onSave = { updated -> memoriesViewModel.saveEditedFile(updated) },
            onDismiss = { memoriesViewModel.dismissEditFile() },
        )
    }

    if (showNoteEditor) {
        NoteEditorDialog(
            viewModel = memoriesViewModel,
            noteId = editingNoteId,
            onDismiss = { memoriesViewModel.closeNoteEditor() },
        )
    }

    deletingFile?.let { file ->
        ConfirmDeleteDialog(
            title = "File delete karein?",
            message = "Kya aap sach mein \"${file.displayName}\" ko hamesha ke liye delete karna chahte hain?",
            onConfirm = {
                val id = file.id
                memoriesViewModel.confirmDeleteFile()
                assistantViewModel.removeDeletedFileFromCards(id)
            },
            onDismiss = { memoriesViewModel.dismissDeleteFile() },
        )
    }

    deletingNote?.let { noteItem ->
        ConfirmDeleteDialog(
            title = "Note delete karein?",
            message = "Kya aap sach mein \"${noteItem.note.title}\" ko hamesha ke liye delete karna chahte hain?",
            onConfirm = { memoriesViewModel.confirmDeleteNote() },
            onDismiss = { memoriesViewModel.dismissDeleteNote() },
        )
    }
}

@Composable
private fun FloatingCapsuleBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        strong = true,
        elevation = 16.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DESTINATIONS.forEach { dest ->
                val selected = currentRoute == dest.route
                val pillColor by animateColorAsState(
                    targetValue = if (selected) MemoryViolet.copy(alpha = 0.16f)
                    else Color.Transparent,
                    label = "navPill",
                )
                val tintColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "navTint",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillColor)
                        .clickable { onNavigate(dest.route) }
                        .testTag(dest.testTag),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = dest.label,
                            tint = tintColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = tintColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
