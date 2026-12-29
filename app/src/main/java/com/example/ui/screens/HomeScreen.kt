package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.FileEntity
import com.example.ui.components.BrandGradientHeaderBox
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FileFullWidthPreview
import com.example.ui.components.FileRowCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderPill
import com.example.ui.components.NoteRowCard
import com.example.ui.components.SearchBarField
import com.example.ui.theme.BrandLatinFont
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SunGoldSoft
import com.example.ui.theme.VoiceCoral
import com.example.ui.theme.VoiceCoralDark
import com.example.ui.theme.VoiceCoralSoft
import com.example.ui.theme.WarmPeach
import com.example.ui.viewmodel.MemoriesViewModel
import com.example.util.FormatUtils

@Composable
fun HomeScreen(
    viewModel: MemoriesViewModel,
    onOpenMicAssistant: () -> Unit,
    onImportDocument: () -> Unit,
    onImportMedia: () -> Unit,
    onNavigateFiles: () -> Unit,
    onNavigateNotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeQuery by viewModel.homeQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.homeSearchResults.collectAsStateWithLifecycle()
    val recentFiles by viewModel.recentFiles.collectAsStateWithLifecycle()
    val recentNotes by viewModel.recentNotes.collectAsStateWithLifecycle()
    val fileCount by viewModel.fileCount.collectAsStateWithLifecycle()
    val noteCount by viewModel.noteCount.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
    ) {
        // 1. Jewel Glass Header + Floating Glass Search Bar
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                BrandGradientHeaderBox(
                    bottomRadius = 32.dp,
                    modifier = Modifier.padding(bottom = 26.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 44.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                shadowElevation = 8.dp,
                                color = Color.Transparent,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_memories_logo),
                                    contentDescription = "The Memories logo",
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    fontFamily = BrandLatinFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                )
                                Text(
                                    text = stringResource(R.string.app_tagline),
                                    fontFamily = BrandLatinFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = WarmPeach,
                                    maxLines = 1,
                                )
                            }
                            GlassHeaderPill {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = WarmPeach,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Offline",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Namaste! Aaj kya dhundhein?",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Text(
                            text = "Aapki sabhi files, photos aur notes safe hain",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.84f),
                        )
                    }
                }

                SearchBarField(
                    query = homeQuery,
                    onQueryChange = viewModel::setHomeQuery,
                    placeholder = "File, tag ya note khojein...",
                    testTag = "home_search_input",
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 18.dp),
                )
            }
        }

        if (homeQuery.isNotBlank()) {
            val totalMatches = searchResults.files.size + searchResults.notes.size
            if (totalMatches == 0) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.Description,
                        title = "Kuch nahi mila",
                        subtitle = "\"$homeQuery\" ke liye koi file ya note nahi mila. Mic dabakar bolkar poochhein.",
                        actionLabel = "Assistant se poochhein",
                        onAction = onOpenMicAssistant,
                    )
                }
            } else {
                if (searchResults.files.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Matching Files (${searchResults.files.size})",
                            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 10.dp),
                        )
                    }
                    items(searchResults.files, key = { "hf_${it.id}" }) { file ->
                        FileRowCard(
                            file = file,
                            onOpen = { viewModel.openFilePreview(file) },
                            onShare = { viewModel.shareFile(file) },
                            onEdit = { viewModel.startEditFile(file) },
                            onDelete = { viewModel.requestDeleteFile(file) },
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp),
                        )
                    }
                }
                if (searchResults.notes.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Matching Notes (${searchResults.notes.size})",
                            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 10.dp),
                        )
                    }
                    items(searchResults.notes, key = { "hn_${it.note.id}" }) { note ->
                        NoteRowCard(
                            item = note,
                            onClick = { viewModel.openNoteEditor(note.note.id) },
                            onTogglePin = { viewModel.toggleNotePin(note) },
                            onDelete = { viewModel.requestDeleteNote(note) },
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        } else {
            // 2. Frosted Glass Voice Mic Orb Card
            item {
                Spacer(modifier = Modifier.height(18.dp))
                VoiceOrbShowcaseCard(
                    onMicClick = onOpenMicAssistant,
                    modifier = Modifier.padding(horizontal = 18.dp),
                )
            }

            // 3. Glass Quick Action Tiles
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassQuickActionCard(
                        icon = Icons.Default.UploadFile,
                        label = "Add File",
                        bgTint = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        onClick = onImportDocument,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_add_file_btn"),
                    )
                    GlassQuickActionCard(
                        icon = Icons.Default.AddPhotoAlternate,
                        label = "Add Photo",
                        bgTint = VoiceCoralSoft,
                        iconTint = VoiceCoral,
                        onClick = onImportMedia,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_add_photo_btn"),
                    )
                    GlassQuickActionCard(
                        icon = Icons.AutoMirrored.Filled.NoteAdd,
                        label = "Naya Note",
                        bgTint = SunGoldSoft,
                        iconTint = Color(0xFFB37400),
                        onClick = { viewModel.openNewNoteEditor() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_add_note_btn"),
                    )
                }
            }

            // 4. Frosted Tinted Bento Stats Tiles
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassStatTile(
                        count = fileCount.toString(),
                        label = "Files",
                        icon = Icons.Default.FolderOpen,
                        accentBg = SkySoft,
                        accentColor = SkyAccent,
                        onClick = onNavigateFiles,
                        modifier = Modifier.weight(1f),
                    )
                    GlassStatTile(
                        count = noteCount.toString(),
                        label = "Notes",
                        icon = Icons.Default.StickyNote2,
                        accentBg = MintSoft,
                        accentColor = MintAccent,
                        onClick = onNavigateNotes,
                        modifier = Modifier.weight(1f),
                    )
                    GlassStatTile(
                        count = folders.size.toString(),
                        label = "Folders",
                        icon = Icons.Default.Folder,
                        accentBg = MaterialTheme.colorScheme.primaryContainer,
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateFiles,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 5. Recent Files Glass Polaroid Carousel
            item {
                SectionHeader(
                    title = "Recent Files",
                    actionLabel = if (recentFiles.isNotEmpty()) "Sab dekhein" else null,
                    onAction = onNavigateFiles,
                    modifier = Modifier.padding(start = 18.dp, end = 10.dp, top = 22.dp, bottom = 8.dp),
                )
            }

            if (recentFiles.isEmpty()) {
                item {
                    GlassInviteBanner(
                        icon = Icons.Default.FolderOpen,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Pehli file add karein",
                        subtitle = "Bills, Aadhar, PDF ya photos offline safe rakhein.",
                        onClick = onImportDocument,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
            } else {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(recentFiles, key = { "rf_${it.id}" }) { file ->
                            GlassPolaroidRecentCard(
                                file = file,
                                onClick = { viewModel.openFilePreview(file) },
                            )
                        }
                    }
                }
            }

            // 6. Recent Notes
            item {
                SectionHeader(
                    title = "Recent Notes",
                    actionLabel = if (recentNotes.isNotEmpty()) "Sab dekhein" else null,
                    onAction = onNavigateNotes,
                    modifier = Modifier.padding(start = 18.dp, end = 10.dp, top = 22.dp, bottom = 8.dp),
                )
            }

            if (recentNotes.isEmpty()) {
                item {
                    GlassInviteBanner(
                        icon = Icons.Outlined.StickyNote2,
                        iconBg = SunGoldSoft,
                        iconTint = Color(0xFFB37400),
                        title = "Pehla note banayein",
                        subtitle = "Zaroori baatein likhein aur photos bhi jodein.",
                        onClick = { viewModel.openNewNoteEditor() },
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
            } else {
                items(recentNotes.take(4), key = { "rn_${it.note.id}" }) { note ->
                    NoteRowCard(
                        item = note,
                        onClick = { viewModel.openNoteEditor(note.note.id) },
                        onTogglePin = { viewModel.toggleNotePin(note) },
                        onDelete = { viewModel.requestDeleteNote(note) },
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceOrbShowcaseCard(
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "homeOrbPulse")
    val ringScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1450), RepeatMode.Reverse),
        label = "ringScale",
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_voice_hero_card"),
        shape = RoundedCornerShape(28.dp),
        elevation = 12.dp,
        strong = true,
        onClick = onMicClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VoiceCoralSoft.copy(alpha = 0.9f),
                ) {
                    Text(
                        text = "Voice AI Sahayak",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = VoiceCoralDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Bas bolo, turant mil jayega",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Hindi • Hinglish • English",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    VoiceExamplePill("\"Bijli bill\"")
                    VoiceExamplePill("\"Naya note\"")
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(98.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .scale(ringScale)
                        .clip(CircleShape)
                        .background(VoiceCoral.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(VoiceCoral.copy(alpha = 0.25f))
                )
                Surface(
                    onClick = onMicClick,
                    shape = CircleShape,
                    shadowElevation = 12.dp,
                    color = Color.Transparent,
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("home_big_mic_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFF8A75), VoiceCoral, VoiceCoralDark),
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Bolkar poochhein",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceExamplePill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun GlassQuickActionCard(
    icon: ImageVector,
    label: String,
    bgTint: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        elevation = 6.dp,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgTint.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GlassStatTile(
    count: String,
    label: String,
    icon: ImageVector,
    accentBg: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        tintColor = accentBg,
        elevation = 5.dp,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = count,
                    fontFamily = BrandLatinFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = accentColor,
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun GlassPolaroidRecentCard(
    file: FileEntity,
    onClick: () -> Unit,
) {
    GlassCard(
        modifier = Modifier
            .width(146.dp)
            .testTag("recent_file_card_${file.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = 8.dp,
        strong = true,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.08f)
                    .clip(RoundedCornerShape(15.dp)),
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
                        .padding(6.dp),
                ) {
                    Text(
                        text = FormatUtils.fileTypeLabel(file.mimeType, file.displayName),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.28f), RoundedCornerShape(50))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = file.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Text(
                text = FormatUtils.formatShortDate(file.updatedAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun GlassInviteBanner(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = 6.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBg.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
