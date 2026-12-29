package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BrandGradientHeaderBox
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileGridCard
import com.example.ui.components.FileRowCard
import com.example.ui.components.GlassCard
import com.example.ui.components.SearchBarField
import com.example.ui.theme.MemoryViolet
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SunGoldSoft
import com.example.ui.theme.VoiceCoral
import com.example.ui.theme.VoiceCoralSoft
import com.example.ui.theme.WarmPeach
import com.example.ui.viewmodel.FileTypeFilter
import com.example.ui.viewmodel.MemoriesViewModel

@Composable
fun FilesScreen(
    viewModel: MemoriesViewModel,
    onImportDocument: () -> Unit,
    onImportMedia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val files by viewModel.filteredFiles.collectAsStateWithLifecycle()
    val allFiles by viewModel.allFiles.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val query by viewModel.filesQuery.collectAsStateWithLifecycle()
    val selectedFolder by viewModel.selectedFolder.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val isImporting by viewModel.isImporting.collectAsStateWithLifecycle()

    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxSize()) {
        // Glass Header + Floating Glass Search Bar
        Box(modifier = Modifier.fillMaxWidth()) {
            BrandGradientHeaderBox(
                bottomRadius = 28.dp,
                modifier = Modifier.padding(bottom = 26.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 40.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Meri Files",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Text(
                                text = "${allFiles.size} files • Offline safe",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmPeach,
                            )
                        }
                        IconButton(
                            onClick = { isGridView = !isGridView },
                            modifier = Modifier.testTag("files_view_toggle"),
                        ) {
                            Icon(
                                imageVector = if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                contentDescription = if (isGridView) "List view" else "Grid view",
                                tint = Color.White,
                            )
                        }
                        IconButton(
                            onClick = {
                                newFolderName = ""
                                showNewFolderDialog = true
                            },
                            modifier = Modifier.testTag("files_new_folder_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreateNewFolder,
                                contentDescription = "Naya folder",
                                tint = Color.White,
                            )
                        }
                    }
                }
            }

            SearchBarField(
                query = query,
                onQueryChange = viewModel::setFilesQuery,
                placeholder = "Naam, tag ya details se khojein...",
                testTag = "files_search_input",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 18.dp),
            )
        }

        if (isImporting) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Split Glass Import Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassImportCard(
                icon = Icons.Default.UploadFile,
                title = "Add Document",
                subtitle = "PDF, Word, TXT",
                tintColor = MemoryViolet,
                iconBg = Color.White.copy(alpha = 0.22f),
                contentColor = Color.White,
                onClick = onImportDocument,
                modifier = Modifier
                    .weight(1f)
                    .testTag("files_import_doc_btn"),
            )
            GlassImportCard(
                icon = Icons.Default.AddPhotoAlternate,
                title = "Photo / Video",
                subtitle = "Gallery se chunein",
                tintColor = VoiceCoralSoft,
                iconBg = VoiceCoral.copy(alpha = 0.16f),
                contentColor = VoiceCoral,
                titleColor = MaterialTheme.colorScheme.onSurface,
                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onImportMedia,
                modifier = Modifier
                    .weight(1f)
                    .testTag("files_import_media_btn"),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Glass Folder Shelf Cards
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                GlassFolderChip(
                    name = "Sabhi",
                    count = allFiles.size,
                    selected = selectedFolder == "Sabhi",
                    accentBg = MaterialTheme.colorScheme.primaryContainer,
                    accentTint = MaterialTheme.colorScheme.primary,
                    onClick = { viewModel.selectFolder("Sabhi") },
                    modifier = Modifier.testTag("folder_chip_all"),
                )
            }
            items(folders, key = { it.id }) { folder ->
                val count = allFiles.count { it.folderName == folder.name }
                val (bg, tint) = when (folder.iconKey) {
                    "photo" -> VoiceCoralSoft to VoiceCoral
                    "receipt" -> SunGoldSoft to Color(0xFFB37400)
                    "badge" -> MintSoft to MintAccent
                    else -> SkySoft to SkyAccent
                }
                GlassFolderChip(
                    name = folder.name,
                    count = count,
                    selected = selectedFolder == folder.name,
                    accentBg = bg,
                    accentTint = tint,
                    onClick = { viewModel.selectFolder(folder.name) },
                )
            }
        }

        // Compact Type Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(FileTypeFilter.entries) { filter ->
                FilterChip(
                    selected = selectedType == filter,
                    onClick = { viewModel.selectTypeFilter(filter) },
                    label = { Text(filter.label) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color.White.copy(alpha = 0.55f),
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }

        if (files.isEmpty()) {
            EmptyStateView(
                icon = Icons.Default.FolderOpen,
                title = if (allFiles.isEmpty()) "Yahan abhi koi file nahi hai" else "Is filter mein koi file nahi mili",
                subtitle = if (allFiles.isEmpty()) {
                    "Upar se document ya photo add karein. Har file phone ke andar safe copy hogi."
                } else {
                    "Search badlein ya 'Sabhi' folder select karke dekhein."
                },
                actionLabel = if (allFiles.isEmpty()) "Pehli file add karein" else "Filter hatayein",
                onAction = {
                    if (allFiles.isEmpty()) {
                        onImportDocument()
                    } else {
                        viewModel.setFilesQuery("")
                        viewModel.selectFolder("Sabhi")
                        viewModel.selectTypeFilter(FileTypeFilter.ALL)
                    }
                },
            )
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(files, key = { it.id }) { file ->
                    FileGridCard(
                        file = file,
                        onOpen = { viewModel.openFilePreview(file) },
                        onShare = { viewModel.shareFile(file) },
                        onEdit = { viewModel.startEditFile(file) },
                        onDelete = { viewModel.requestDeleteFile(file) },
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(files, key = { it.id }) { file ->
                    FileRowCard(
                        file = file,
                        onOpen = { viewModel.openFilePreview(file) },
                        onShare = { viewModel.shareFile(file) },
                        onEdit = { viewModel.startEditFile(file) },
                        onDelete = { viewModel.requestDeleteFile(file) },
                    )
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("Naya Folder Banayein") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder ka naam") },
                    placeholder = { Text("Jaise: Travel, Study, Bank") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_folder_name_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createFolder(newFolderName)
                        showNewFolderDialog = false
                    },
                    enabled = newFolderName.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("new_folder_save_btn"),
                ) {
                    Text("Banayein")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun GlassImportCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tintColor: Color,
    iconBg: Color,
    contentColor: Color,
    titleColor: Color = contentColor,
    subtitleColor: Color = contentColor.copy(alpha = 0.84f),
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        tintColor = tintColor,
        elevation = 8.dp,
        strong = true,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun GlassFolderChip(
    name: String,
    count: Int,
    selected: Boolean,
    accentBg: Color,
    accentTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        tintColor = if (selected) MemoryViolet else null,
        elevation = if (selected) 8.dp else 4.dp,
        strong = selected,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) Color.White.copy(alpha = 0.24f) else accentBg.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = if (selected) Color.White else accentTint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = "$count file",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}
