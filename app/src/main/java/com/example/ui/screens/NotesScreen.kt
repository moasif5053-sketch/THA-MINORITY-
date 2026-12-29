package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.FileEntity
import com.example.data.NoteAttachmentEntity
import com.example.data.NoteWithAttachments
import com.example.ui.components.BrandGradientHeaderBox
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderPill
import com.example.ui.components.NoteRowCard
import com.example.ui.components.SearchBarField
import com.example.ui.theme.WarmPeach
import com.example.ui.theme.noteCardColor
import com.example.ui.viewmodel.MemoriesViewModel

private val NOTE_COLORS = listOf(
    "white" to "Safed",
    "lavender" to "Lavender",
    "peach" to "Peach",
    "gold" to "Gold",
    "mint" to "Mint",
    "sky" to "Sky",
)

@Composable
fun NotesScreen(
    viewModel: MemoriesViewModel,
    modifier: Modifier = Modifier,
) {
    val notes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val query by viewModel.notesQuery.collectAsStateWithLifecycle()

    val pinnedNotes = remember(notes) { notes.filter { it.note.isPinned } }
    val otherNotes = remember(notes) { notes.filter { !it.note.isPinned } }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Gradient Header + Floating Glass Search Bar
            Box(modifier = Modifier.fillMaxWidth()) {
                BrandGradientHeaderBox(
                    bottomRadius = 28.dp,
                    modifier = Modifier.padding(bottom = 26.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 42.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = "Mere Notes",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                                Text(
                                    text = "${allNotes.size} notes • ${allNotes.count { it.note.isPinned }} pinned",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmPeach,
                                )
                            }
                            if (pinnedNotes.isNotEmpty()) {
                                GlassHeaderPill {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.PushPin,
                                            contentDescription = null,
                                            tint = WarmPeach,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "${pinnedNotes.size} pin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SearchBarField(
                    query = query,
                    onQueryChange = viewModel::setNotesQuery,
                    placeholder = "Note ya tag khojein...",
                    testTag = "notes_search_input",
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 18.dp),
                )
            }

            if (notes.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.StickyNote2,
                    title = if (allNotes.isEmpty()) "Abhi koi note nahi hai" else "Koi milta note nahi mila",
                    subtitle = if (allNotes.isEmpty()) {
                        "Yaad rakhne layak baatein likhein, photos ya files jodein aur zaroori notes pin karein."
                    } else {
                        "Search shabd badalkar fir se dekhein."
                    },
                    actionLabel = if (allNotes.isEmpty()) "Pehla note likhein" else "Search clear karein",
                    onAction = {
                        if (allNotes.isEmpty()) viewModel.openNewNoteEditor()
                        else viewModel.setNotesQuery("")
                    },
                )
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 128.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                ) {
                    if (pinnedNotes.isNotEmpty()) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            Text(
                                text = "Pin kiye gaye notes",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        items(pinnedNotes, key = { "pn_${it.note.id}" }) { note ->
                            NoteRowCard(
                                item = note,
                                onClick = { viewModel.openNoteEditor(note.note.id) },
                                onTogglePin = { viewModel.toggleNotePin(note) },
                                onDelete = { viewModel.requestDeleteNote(note) },
                            )
                        }
                    }

                    if (otherNotes.isNotEmpty()) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            Text(
                                text = if (pinnedNotes.isNotEmpty()) "Baaki notes" else "Sabhi notes",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, top = if (pinnedNotes.isNotEmpty()) 6.dp else 0.dp),
                            )
                        }
                        items(otherNotes, key = { "on_${it.note.id}" }) { note ->
                            NoteRowCard(
                                item = note,
                                onClick = { viewModel.openNoteEditor(note.note.id) },
                                onTogglePin = { viewModel.toggleNotePin(note) },
                                onDelete = { viewModel.requestDeleteNote(note) },
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { viewModel.openNewNoteEditor() },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = RoundedCornerShape(22.dp),
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Naya Note") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 104.dp)
                .testTag("notes_add_fab"),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorDialog(
    viewModel: MemoriesViewModel,
    noteId: Long?,
    onDismiss: () -> Unit,
) {
    val allFiles by viewModel.allFiles.collectAsStateWithLifecycle()
    val isDark = isSystemInDarkTheme()

    var loadedNote by remember { mutableStateOf<NoteWithAttachments?>(null) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var colorKey by remember { mutableStateOf("lavender") }

    val existingAttachments = remember { mutableStateListOf<NoteAttachmentEntity>() }
    val removedAttachments = remember { mutableStateListOf<NoteAttachmentEntity>() }
    val newUris = remember { mutableStateListOf<Uri>() }
    val linkedFiles = remember { mutableStateListOf<FileEntity>() }

    var showSavedFilePicker by remember { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        if (noteId != null) {
            val found = viewModel.repository.getNoteWithAttachments(noteId)
            loadedNote = found
            if (found != null) {
                title = found.note.title
                content = found.note.content
                tags = found.note.tags
                isPinned = found.note.isPinned
                colorKey = found.note.colorKey
                existingAttachments.clear()
                existingAttachments.addAll(found.attachments)
            }
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        newUris.addAll(uris)
    }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        newUris.addAll(uris)
    }

    val bgColor = noteCardColor(colorKey, isDark)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = bgColor,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor),
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("note_editor_back"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Wapas jayein")
                        }
                    },
                    title = {
                        Text(
                            text = if (noteId == null) "Naya Note" else "Note Edit Karein",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = { isPinned = !isPinned },
                            modifier = Modifier.testTag("note_editor_pin"),
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (isPinned) "Pin hatayein" else "Pin karein",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (loadedNote != null) {
                            IconButton(
                                onClick = { viewModel.requestDeleteNote(loadedNote!!) },
                                modifier = Modifier.testTag("note_editor_delete"),
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Note delete karein",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.saveNote(
                                    existingNote = loadedNote,
                                    title = title,
                                    content = content,
                                    tags = tags,
                                    isPinned = isPinned,
                                    colorKey = colorKey,
                                    newAttachmentUris = newUris.toList(),
                                    linkedFiles = linkedFiles.toList(),
                                    removedAttachments = removedAttachments.toList(),
                                )
                            },
                            enabled = title.isNotBlank() || content.isNotBlank() ||
                                existingAttachments.isNotEmpty() || newUris.isNotEmpty() || linkedFiles.isNotEmpty(),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("note_editor_save"),
                        ) {
                            Text("Save")
                        }
                    },
                )
            },
            bottomBar = {
                // Sleek Sticky Frosted Glass Editor Toolbar
                GlassCard(
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                    strong = true,
                    elevation = 12.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        // Color Swatches Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            NOTE_COLORS.forEach { (key, label) ->
                                val swatch = noteCardColor(key, isDark)
                                val selected = colorKey == key
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape,
                                        )
                                        .clickable { colorKey = key },
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = label,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Attachment Pill Buttons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            EditorToolbarPill(
                                icon = Icons.Default.AddPhotoAlternate,
                                label = "Photo",
                                onClick = {
                                    mediaPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                                modifier = Modifier.testTag("note_attach_photo_btn"),
                            )
                            EditorToolbarPill(
                                icon = Icons.Default.AttachFile,
                                label = "File",
                                onClick = { docPicker.launch(arrayOf("*/*")) },
                                modifier = Modifier.testTag("note_attach_doc_btn"),
                            )
                            if (allFiles.isNotEmpty()) {
                                EditorToolbarPill(
                                    icon = Icons.Default.FolderOpen,
                                    label = "Saved File",
                                    onClick = { showSavedFilePicker = true },
                                    modifier = Modifier.testTag("note_attach_saved_btn"),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Title likhein...") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("Apni baat yahan likhein...") },
                    minLines = 7,
                    maxLines = 24,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_content_input"),
                )

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma lagakar)") },
                    placeholder = { Text("Jaise: ghar, shopping, zaroori") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_tags_input"),
                )

                if (existingAttachments.isNotEmpty()) {
                    existingAttachments.forEach { att ->
                        AttachmentRow(
                            title = att.displayName,
                            leading = {
                                FileThumbnail(
                                    storedPath = att.storedPath,
                                    mimeType = att.mimeType,
                                    fileName = att.displayName,
                                    size = 44.dp,
                                    cornerRadius = 10.dp,
                                )
                            },
                            onOpen = {
                                viewModel.openFilePreview(
                                    FileEntity(
                                        id = att.fileId ?: 0L,
                                        displayName = att.displayName,
                                        storedPath = att.storedPath,
                                        mimeType = att.mimeType,
                                        sizeBytes = att.sizeBytes,
                                        createdAt = att.createdAt,
                                        updatedAt = att.createdAt,
                                    )
                                )
                            },
                            onRemove = {
                                existingAttachments.remove(att)
                                removedAttachments.add(att)
                            },
                        )
                    }
                }

                linkedFiles.forEach { file ->
                    AttachmentRow(
                        title = file.displayName,
                        leading = {
                            FileThumbnail(
                                storedPath = file.storedPath,
                                mimeType = file.mimeType,
                                fileName = file.displayName,
                                size = 44.dp,
                                cornerRadius = 10.dp,
                            )
                        },
                        onOpen = { viewModel.openFilePreview(file) },
                        onRemove = { linkedFiles.remove(file) },
                    )
                }

                newUris.forEach { uri ->
                    AttachmentRow(
                        title = "Nayi attachment (save karne par judegi)",
                        leading = {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        },
                        onOpen = {},
                        onRemove = { newUris.remove(uri) },
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showSavedFilePicker) {
        AlertDialog(
            onDismissRequest = { showSavedFilePicker = false },
            title = { Text("Saved file chunein") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(allFiles, key = { it.id }) { file ->
                        val isSelected = linkedFiles.any { it.id == file.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (isSelected) linkedFiles.removeAll { it.id == file.id }
                                    else linkedFiles.add(file)
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (linkedFiles.none { it.id == file.id }) linkedFiles.add(file)
                                    } else {
                                        linkedFiles.removeAll { it.id == file.id }
                                    }
                                },
                            )
                            FileThumbnail(
                                storedPath = file.storedPath,
                                mimeType = file.mimeType,
                                fileName = file.displayName,
                                size = 38.dp,
                                cornerRadius = 8.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = file.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showSavedFilePicker = false }) {
                    Text("Done")
                }
            },
        )
    }
}

@Composable
private fun EditorToolbarPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        shape = RoundedCornerShape(50),
        tintColor = MaterialTheme.colorScheme.primaryContainer,
        elevation = 2.dp,
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun AttachmentRow(
    title: String,
    leading: @Composable () -> Unit,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    GlassCard(
        shape = RoundedCornerShape(16.dp),
        strong = true,
        elevation = 4.dp,
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading()
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Attachment hatayein",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
