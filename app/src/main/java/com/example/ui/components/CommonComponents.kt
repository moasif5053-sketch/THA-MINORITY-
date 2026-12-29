package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.FileEntity
import com.example.data.FolderEntity
import com.example.data.NoteWithAttachments
import com.example.ui.theme.MemoryIndigo
import com.example.ui.theme.MemoryViolet
import com.example.ui.theme.MemoryVioletMid
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldSoft
import com.example.ui.theme.VoiceCoral
import com.example.ui.theme.VoiceCoralSoft
import com.example.ui.theme.WarmPeach
import com.example.ui.theme.noteCardColor
import com.example.util.FormatUtils
import java.io.File

/**
 * Translucent jewel-toned royal-violet glass header backdrop with glossy bottom rim.
 */
@Composable
fun BrandGradientHeaderBox(
    modifier: Modifier = Modifier,
    bottomRadius: Dp = 32.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(bottomStart = bottomRadius, bottomEnd = bottomRadius),
                spotColor = MemoryViolet.copy(alpha = 0.35f),
            )
            .clip(RoundedCornerShape(bottomStart = bottomRadius, bottomEnd = bottomRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MemoryViolet.copy(alpha = 0.90f),
                        MemoryVioletMid.copy(alpha = 0.86f),
                        MemoryIndigo.copy(alpha = 0.92f),
                    ),
                )
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(VoiceCoral.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                    radius = size.width * 0.48f,
                ),
                center = Offset(size.width * 0.92f, size.height * 0.14f),
                radius = size.width * 0.48f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.80f),
                    radius = size.width * 0.42f,
                ),
                center = Offset(size.width * 0.08f, size.height * 0.80f),
                radius = size.width * 0.42f,
            )
        }
        content()
        // Glossy specular bottom edge
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.50f),
                            Color.Transparent,
                        )
                    )
                )
        )
    }
}

@Composable
fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input",
    trailingContent: (@Composable () -> Unit)? = null,
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        elevation = 12.dp,
        strong = true,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("search_clear_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    trailingContent?.invoke()
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
            ),
        )
    }
}

@Composable
fun FileThumbnail(
    storedPath: String,
    mimeType: String,
    fileName: String,
    size: Dp = 56.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier,
) {
    val file = remember(storedPath) { File(storedPath) }
    val isVisual = mimeType.startsWith("image/") && file.exists()

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(fileBadgeBackground(mimeType, fileName)),
        contentAlignment = Alignment.Center,
    ) {
        if (isVisual) {
            AsyncImage(
                model = file,
                contentDescription = fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = fileBadgeIcon(mimeType, fileName),
                contentDescription = FormatUtils.fileTypeLabel(mimeType, fileName),
                tint = fileBadgeTint(mimeType, fileName),
                modifier = Modifier.size(size * 0.46f),
            )
        }
    }
}

@Composable
fun FileFullWidthPreview(
    storedPath: String,
    mimeType: String,
    fileName: String,
    modifier: Modifier = Modifier,
) {
    val file = remember(storedPath) { File(storedPath) }
    val isVisual = mimeType.startsWith("image/") && file.exists()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(fileBadgeBackground(mimeType, fileName)),
        contentAlignment = Alignment.Center,
    ) {
        if (isVisual) {
            AsyncImage(
                model = file,
                contentDescription = fileName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = fileBadgeIcon(mimeType, fileName),
                contentDescription = FormatUtils.fileTypeLabel(mimeType, fileName),
                tint = fileBadgeTint(mimeType, fileName),
                modifier = Modifier.size(44.dp),
            )
        }
    }
}

private fun fileBadgeIcon(mimeType: String, fileName: String): ImageVector = when {
    mimeType.startsWith("image/") -> Icons.Default.Image
    mimeType.startsWith("video/") -> Icons.Default.VideoFile
    mimeType.startsWith("audio/") -> Icons.Default.AudioFile
    mimeType == "application/pdf" || fileName.endsWith(".pdf", true) -> Icons.Default.PictureAsPdf
    mimeType.startsWith("text/") || fileName.endsWith(".txt", true) -> Icons.Default.Description
    else -> Icons.AutoMirrored.Filled.InsertDriveFile
}

@Composable
fun fileBadgeBackground(mimeType: String, fileName: String): Color = when {
    mimeType.startsWith("image/") -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
    mimeType.startsWith("video/") -> SkySoft.copy(alpha = 0.9f)
    mimeType.startsWith("audio/") -> SunGoldSoft.copy(alpha = 0.9f)
    mimeType == "application/pdf" || fileName.endsWith(".pdf", true) -> VoiceCoralSoft.copy(alpha = 0.9f)
    mimeType.startsWith("text/") || fileName.endsWith(".txt", true) -> MintSoft.copy(alpha = 0.9f)
    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
}

@Composable
fun fileBadgeTint(mimeType: String, fileName: String): Color = when {
    mimeType.startsWith("image/") -> MaterialTheme.colorScheme.primary
    mimeType.startsWith("video/") -> SkyAccent
    mimeType.startsWith("audio/") -> Color(0xFF9C6900)
    mimeType == "application/pdf" || fileName.endsWith(".pdf", true) -> VoiceCoral
    mimeType.startsWith("text/") || fileName.endsWith(".txt", true) -> MintAccent
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FileRowCard(
    file: FileEntity,
    onOpen: () -> Unit,
    onShare: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("file_card_${file.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = 6.dp,
        onClick = onOpen,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FileThumbnail(
                storedPath = file.storedPath,
                mimeType = file.mimeType,
                fileName = file.displayName,
                size = 60.dp,
                cornerRadius = 16.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (file.description.isNotBlank()) {
                    Text(
                        text = file.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (file.folderName.isNotBlank()) {
                        SmallBadgePill(
                            text = file.folderName,
                            bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            fg = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    file.tagList.take(2).forEach { tag ->
                        SmallBadgePill(
                            text = "#$tag",
                            bg = Color.White.copy(alpha = 0.55f),
                            fg = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${FormatUtils.fileTypeLabel(file.mimeType, file.displayName)} • ${FormatUtils.formatFileSize(file.sizeBytes)} • ${FormatUtils.formatShortDate(file.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (onShare != null || onEdit != null || onDelete != null) {
                FileActionMenu(
                    fileId = file.id,
                    menuExpanded = menuExpanded,
                    onToggle = { menuExpanded = it },
                    onOpen = onOpen,
                    onShare = onShare,
                    onEdit = onEdit,
                    onDelete = onDelete,
                )
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
fun FileGridCard(
    file: FileEntity,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("file_card_${file.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = 7.dp,
        onClick = onOpen,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(16.dp)),
            ) {
                FileFullWidthPreview(
                    storedPath = file.storedPath,
                    mimeType = file.mimeType,
                    fileName = file.displayName,
                    modifier = Modifier.fillMaxSize(),
                )
                GlassHeaderPill(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp),
                ) {
                    Text(
                        text = FormatUtils.fileTypeLabel(file.mimeType, file.displayName),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, bottom = 10.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = file.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${file.folderName.ifBlank { FormatUtils.formatFileSize(file.sizeBytes) }} • ${FormatUtils.formatShortDate(file.updatedAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                FileActionMenu(
                    fileId = file.id,
                    menuExpanded = menuExpanded,
                    onToggle = { menuExpanded = it },
                    onOpen = onOpen,
                    onShare = onShare,
                    onEdit = onEdit,
                    onDelete = onDelete,
                )
            }
        }
    }
}

@Composable
private fun FileActionMenu(
    fileId: Long,
    menuExpanded: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpen: () -> Unit,
    onShare: (() -> Unit)?,
    onEdit: (() -> Unit)?,
    onDelete: (() -> Unit)?,
) {
    Box {
        IconButton(
            onClick = { onToggle(true) },
            modifier = Modifier.testTag("file_menu_$fileId"),
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Options",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { onToggle(false) },
        ) {
            DropdownMenuItem(
                text = { Text("Open karein") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, null) },
                onClick = { onToggle(false); onOpen() },
            )
            if (onEdit != null) {
                DropdownMenuItem(
                    text = { Text("Edit / Tags") },
                    leadingIcon = { Icon(Icons.Default.Edit, null) },
                    onClick = { onToggle(false); onEdit() },
                )
            }
            if (onShare != null) {
                DropdownMenuItem(
                    text = { Text("Share karein") },
                    leadingIcon = { Icon(Icons.Default.Share, null) },
                    onClick = { onToggle(false); onShare() },
                )
            }
            if (onDelete != null) {
                DropdownMenuItem(
                    text = { Text("Delete karein", color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                    },
                    onClick = { onToggle(false); onDelete() },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteRowCard(
    item: NoteWithAttachments,
    onClick: () -> Unit,
    onTogglePin: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val tint = noteCardColor(item.note.colorKey, isDark)
    val firstImage = remember(item.attachments) {
        item.attachments.firstOrNull { it.isImage && File(it.storedPath).exists() }
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("note_card_${item.note.id}"),
        shape = RoundedCornerShape(22.dp),
        tintColor = tint,
        elevation = if (item.note.isPinned) 10.dp else 6.dp,
        onClick = onClick,
    ) {
        Column {
            if (firstImage != null) {
                AsyncImage(
                    model = File(firstImage.storedPath),
                    contentDescription = firstImage.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp)
                        .clip(RoundedCornerShape(16.dp)),
                )
            }
            Column(modifier = Modifier.padding(start = 15.dp, top = 10.dp, bottom = 14.dp, end = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.note.title.ifBlank { "Untitled" },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (onTogglePin != null) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.testTag("note_pin_${item.note.id}"),
                        ) {
                            Icon(
                                imageVector = if (item.note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (item.note.isPinned) "Unpin" else "Pin karein",
                                tint = if (item.note.isPinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    } else if (item.note.isPinned) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(17.dp),
                        )
                    }
                    if (onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("note_delete_${item.note.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete note",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                if (item.note.content.isNotBlank()) {
                    Text(
                        text = item.note.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                }

                if (item.attachments.size > (if (firstImage != null) 1 else 0)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(end = 12.dp),
                    ) {
                        item.attachments.take(4).forEach { att ->
                            FileThumbnail(
                                storedPath = att.storedPath,
                                mimeType = att.mimeType,
                                fileName = att.displayName,
                                size = 40.dp,
                                cornerRadius = 10.dp,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 12.dp),
                ) {
                    if (item.attachments.isNotEmpty()) {
                        SmallBadgePill(
                            text = "${item.attachments.size} file",
                            bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            fg = MaterialTheme.colorScheme.onPrimaryContainer,
                            icon = Icons.Default.AttachFile,
                        )
                    }
                    item.note.tagList.take(2).forEach { tag ->
                        SmallBadgePill(
                            text = "#$tag",
                            bg = Color.White.copy(alpha = 0.55f),
                            fg = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = FormatUtils.formatShortDate(item.note.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
            }
        }
    }
}

@Composable
fun SmallBadgePill(
    text: String,
    bg: Color,
    fg: Color,
    icon: ImageVector? = null,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Polaroid-stack glass empty state inspired by The Memories logo.
 */
@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .size(width = 74.dp, height = 84.dp)
                    .offset(x = (-10).dp, y = (-2).dp)
                    .rotate(-12f),
                shape = RoundedCornerShape(16.dp),
                color = WarmPeach.copy(alpha = 0.85f),
            ) {}
            GlassCard(
                modifier = Modifier
                    .size(width = 80.dp, height = 90.dp)
                    .offset(x = 6.dp, y = 2.dp)
                    .rotate(5f),
                shape = RoundedCornerShape(18.dp),
                strong = true,
                elevation = 10.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .offset(x = 38.dp, y = (-34).dp)
                    .clip(CircleShape)
                    .background(SunGold)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .shadow(10.dp, RoundedCornerShape(24.dp), spotColor = MemoryViolet.copy(alpha = 0.35f))
                    .testTag("empty_state_action"),
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("confirm_delete_button"),
            ) {
                Text("Haan, delete karein")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_delete_button"),
            ) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilePreviewDialog(
    file: FileEntity,
    textPreviewLoader: suspend (String) -> String,
    onDismiss: () -> Unit,
    onOpenExternal: () -> Unit,
    onShare: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    var textContent by remember(file.storedPath) { mutableStateOf<String?>(null) }
    val localFile = remember(file.storedPath) { File(file.storedPath) }

    LaunchedEffect(file.storedPath) {
        if (file.isText && localFile.exists()) {
            textContent = textPreviewLoader(file.storedPath)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(28.dp),
            strong = true,
            elevation = 16.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = file.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${FormatUtils.fileTypeLabel(file.mimeType, file.displayName)} • ${FormatUtils.formatFileSize(file.sizeBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("preview_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when {
                    file.isImage && localFile.exists() -> {
                        AsyncImage(
                            model = localFile,
                            contentDescription = file.displayName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp, max = 360.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        )
                    }
                    file.isText -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 280.dp),
                        ) {
                            Text(
                                text = textContent ?: "File load ho rahi hai...",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp),
                            )
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                FileThumbnail(
                                    storedPath = file.storedPath,
                                    mimeType = file.mimeType,
                                    fileName = file.displayName,
                                    size = 72.dp,
                                    cornerRadius = 18.dp,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (localFile.exists()) "Dusre app mein open karke dekhein" else "File device par nahi mili",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Date: ${FormatUtils.formatFullDate(file.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (file.folderName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Folder: ${file.folderName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (file.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = file.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (file.tagList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        file.tagList.forEach { tag ->
                            SmallBadgePill(
                                text = "#$tag",
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                fg = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onOpenExternal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_open_external_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_share_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share", maxLines = 1)
                    }
                }

                if (onEdit != null || onDelete != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (onEdit != null) {
                            TextButton(
                                onClick = onEdit,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preview_edit_button"),
                            ) {
                                Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Edit Details")
                            }
                        }
                        if (onDelete != null) {
                            TextButton(
                                onClick = onDelete,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preview_delete_button"),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error,
                                ),
                            ) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditFileDialog(
    file: FileEntity,
    folders: List<FolderEntity>,
    onSave: (FileEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(file.id) { mutableStateOf(file.displayName) }
    var selectedFolder by remember(file.id) { mutableStateOf(file.folderName) }
    var tags by remember(file.id) { mutableStateOf(file.tags) }
    var description by remember(file.id) { mutableStateOf(file.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("File Details Edit Karein", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("File ka naam") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_file_name_input"),
                )
                Column {
                    Text(
                        text = "Folder chunein",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        folders.forEach { folder ->
                            FilterChip(
                                selected = selectedFolder == folder.name,
                                onClick = { selectedFolder = folder.name },
                                label = { Text(folder.name) },
                                leadingIcon = {
                                    Icon(Icons.Default.Folder, null, modifier = Modifier.size(16.dp))
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma lagakar likhein)") },
                    placeholder = { Text("Jaise: bijli bill, zaroori, 2026") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_file_tags_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details (taaki bolkar jaldi mile)") },
                    placeholder = { Text("Is file mein kya hai...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_file_desc_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        file.copy(
                            displayName = name,
                            folderName = selectedFolder,
                            tags = tags,
                            description = description,
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("edit_file_save_button"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
