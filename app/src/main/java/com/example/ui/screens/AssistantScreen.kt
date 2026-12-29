package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FileEntity
import com.example.data.NoteWithAttachments
import com.example.ui.components.BrandGradientHeaderBox
import com.example.ui.components.FileThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassHeaderPill
import com.example.ui.components.NoteRowCard
import com.example.ui.theme.MemoryViolet
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SunGoldSoft
import com.example.ui.theme.VoiceCoral
import com.example.ui.theme.VoiceCoralDark
import com.example.ui.theme.VoiceCoralSoft
import com.example.ui.theme.WarmPeach
import com.example.ui.viewmodel.AssistantViewModel
import com.example.ui.viewmodel.ChatMessage
import com.example.util.FormatUtils

private data class PromptCardData(
    val icon: ImageVector,
    val title: String,
    val prompt: String,
    val bg: Color,
    val tint: Color,
)

@Composable
fun AssistantScreen(
    assistantViewModel: AssistantViewModel,
    autoStartMic: Boolean,
    onAutoStartMicConsumed: () -> Unit,
    onOpenFile: (FileEntity) -> Unit,
    onDeleteFileRequest: (FileEntity) -> Unit,
    onOpenNote: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val messages by assistantViewModel.messages.collectAsStateWithLifecycle()
    val isThinking by assistantViewModel.isThinking.collectAsStateWithLifecycle()
    val autoSpeak by assistantViewModel.autoSpeak.collectAsStateWithLifecycle()
    val isListening by assistantViewModel.speechHelper.isListening.collectAsStateWithLifecycle()
    val partialText by assistantViewModel.speechHelper.partialText.collectAsStateWithLifecycle()
    val speakingId by assistantViewModel.speechHelper.speakingMessageId.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            assistantViewModel.startVoiceInput()
        } else {
            onShowMessage("Awaaz se poochhne ke liye mic permission zaroori hai. Aap likh kar bhi poochh sakte hain.")
        }
    }

    fun triggerMicToggle() {
        if (isListening) {
            assistantViewModel.stopVoiceInput()
        } else {
            val hasPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                assistantViewModel.startVoiceInput()
            } else {
                audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    LaunchedEffect(autoStartMic) {
        if (autoStartMic) {
            onAutoStartMicConsumed()
            triggerMicToggle()
        }
    }

    LaunchedEffect(Unit) {
        assistantViewModel.speechErrorEvent.collect { msg ->
            onShowMessage(msg)
        }
    }

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val statusText = when {
        isListening -> "Sun raha hoon..."
        isThinking -> "Soch raha hoon..."
        else -> "Ready • Hindi, Hinglish, English"
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        // Brand Gradient Glass Header
        BrandGradientHeaderBox(bottomRadius = 26.dp) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Voice Sahayak",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isListening) VoiceCoral else Color(0xFF7AF0B8))
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmPeach,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = assistantViewModel::toggleAutoSpeak,
                        modifier = Modifier.testTag("assistant_tts_toggle"),
                    ) {
                        Icon(
                            imageVector = if (autoSpeak) Icons.AutoMirrored.Filled.VolumeUp
                            else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (autoSpeak) "Awaaz band karein" else "Awaaz chalu karein",
                            tint = Color.White,
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = assistantViewModel::clearChat,
                            modifier = Modifier.testTag("assistant_clear_chat"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Chat saaf karein",
                                tint = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GlassHeaderPill(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.PrivacyTip,
                            contentDescription = null,
                            tint = WarmPeach,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Sirf naam, tag aur description AI ko jaata hai — file ka data nahi.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.94f),
                        )
                    }
                }
            }
        }

        // Chat Area
        Box(modifier = Modifier.weight(1f)) {
            if (messages.isEmpty()) {
                val promptCards = remember {
                    listOf(
                        PromptCardData(Icons.Default.FolderOpen, "Recent Files", "Meri recent files dikhao", SkySoft, SkyAccent),
                        PromptCardData(Icons.Default.ReceiptLong, "Bills Dhundhein", "Bill aur receipts dhundho", VoiceCoralSoft, VoiceCoral),
                        PromptCardData(Icons.AutoMirrored.Filled.NoteAdd, "Naya Note", "Aaj ka ek note banao", SunGoldSoft, Color(0xFFB37400)),
                        PromptCardData(Icons.Default.Search, "Notes Khojein", "Mere notes khojo", MintSoft, MintAccent),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Giant Interactive Voice Orb
                    val infinite = rememberInfiniteTransition(label = "welcomeOrb")
                    val pulse by infinite.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.15f,
                        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
                        label = "pulse",
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(144.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .scale(pulse)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(VoiceCoral.copy(alpha = 0.24f), Color.Transparent)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        )
                        Surface(
                            onClick = { triggerMicToggle() },
                            shape = CircleShape,
                            shadowElevation = 12.dp,
                            color = Color.Transparent,
                            modifier = Modifier.size(84.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFF856F), VoiceCoral, VoiceCoralDark)
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Bolkar poochhein",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Boliye ya likhiye — main dhundh doonga",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Neeche kisi suggestion par tap karein ya mic dabayein",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2x2 Frosted Glass Prompt Cards Grid
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        promptCards.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { card ->
                                    GlassCard(
                                        shape = RoundedCornerShape(20.dp),
                                        elevation = 6.dp,
                                        onClick = { assistantViewModel.sendMessage(card.prompt) },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(card.bg.copy(alpha = 0.85f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = card.icon,
                                                    contentDescription = null,
                                                    tint = card.tint,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                            Text(
                                                text = card.title,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatMessageBubble(
                            message = msg,
                            isSpeaking = speakingId == msg.id,
                            onToggleSpeak = { assistantViewModel.speakMessage(msg) },
                            onOpenFile = onOpenFile,
                            onDeleteFileRequest = onDeleteFileRequest,
                            onOpenNote = onOpenNote,
                        )
                    }
                    if (isThinking) {
                        item { ThinkingIndicatorBubble() }
                    }
                }
            }
        }

        // Live Listening Banner
        AnimatedVisibility(visible = isListening) {
            GlassCard(
                shape = RoundedCornerShape(20.dp),
                tintColor = VoiceCoral.copy(alpha = 0.35f),
                elevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PulsingDot()
                    Text(
                        text = if (partialText.isNotBlank()) partialText else "Sun raha hoon... boliye",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = VoiceCoralDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = assistantViewModel::stopVoiceInput) {
                        Text("Rokein")
                    }
                }
            }
        }

        // Floating Glass Pill Composer (leaves comfortable clearance above floating bottom nav bar)
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 94.dp),
            shape = RoundedCornerShape(32.dp),
            strong = true,
            elevation = 14.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val infinite = rememberInfiniteTransition(label = "micPulse")
                val pulseScale by infinite.animateFloat(
                    initialValue = 1f,
                    targetValue = if (isListening) 1.12f else 1f,
                    animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
                    label = "micScale",
                )

                Surface(
                    onClick = { triggerMicToggle() },
                    shape = CircleShape,
                    color = if (isListening) VoiceCoralDark else VoiceCoral,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .scale(pulseScale)
                        .testTag("assistant_mic_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (isListening) "Sunna band karein" else "Bolkar poochhein",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Yahan likh kar poochhein...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assistant_text_input"),
                )

                Surface(
                    onClick = {
                        if (inputText.isNotBlank() && !isThinking) {
                            assistantViewModel.sendMessage(inputText)
                            inputText = ""
                        }
                    },
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isThinking) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("assistant_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Bhejein",
                            tint = if (inputText.isNotBlank() && !isThinking) Color.White
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
    onOpenFile: (FileEntity) -> Unit,
    onDeleteFileRequest: (FileEntity) -> Unit,
    onOpenNote: (Long) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!message.isUser) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(MemoryViolet, VoiceCoral))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            val bubbleShape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isUser) 20.dp else 6.dp,
                bottomEnd = if (message.isUser) 6.dp else 20.dp,
            )

            val bubbleContent: @Composable () -> Unit = {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (message.isError) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp),
                            )
                        }
                        Text(
                            text = message.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = when {
                                message.isUser -> Color.White
                                message.isError -> MaterialTheme.colorScheme.onErrorContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }

                    if (!message.isUser && !message.isError) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            onClick = onToggleSpeak,
                            shape = RoundedCornerShape(50),
                            color = if (isSpeaking) VoiceCoralSoft.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.68f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("assistant_speak_btn_${message.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isSpeaking) "Bolna rokein" else "Sunein",
                                    tint = if (isSpeaking) VoiceCoralDark else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (isSpeaking) "Rokein" else "Sunein",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSpeaking) VoiceCoralDark else MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            if (message.isUser) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 285.dp)
                        .shadow(6.dp, bubbleShape, spotColor = MemoryViolet.copy(alpha = 0.35f))
                        .clip(bubbleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(MemoryViolet, Color(0xFF5632D8))
                            )
                        ),
                ) {
                    bubbleContent()
                }
            } else {
                GlassCard(
                    shape = bubbleShape,
                    tintColor = if (message.isError) MaterialTheme.colorScheme.errorContainer else null,
                    strong = true,
                    elevation = 5.dp,
                    modifier = Modifier.widthIn(max = 285.dp),
                ) {
                    bubbleContent()
                }
            }
        }

        if (message.matchedFiles.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .padding(start = 38.dp)
                    .fillMaxWidth(0.9f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                message.matchedFiles.forEach { file ->
                    AssistantMatchedFileCard(
                        file = file,
                        onOpen = { onOpenFile(file) },
                        onDelete = { onDeleteFileRequest(file) },
                    )
                }
            }
        }

        if (message.matchedNotes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .padding(start = 38.dp)
                    .fillMaxWidth(0.9f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                message.matchedNotes.forEach { note: NoteWithAttachments ->
                    NoteRowCard(
                        item = note,
                        onClick = { onOpenNote(note.note.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantMatchedFileCard(
    file: FileEntity,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("assistant_file_card_${file.id}"),
        shape = RoundedCornerShape(18.dp),
        strong = true,
        elevation = 6.dp,
        onClick = onOpen,
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FileThumbnail(
                storedPath = file.storedPath,
                mimeType = file.mimeType,
                fileName = file.displayName,
                size = 50.dp,
                cornerRadius = 12.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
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
                Text(
                    text = "${file.folderName.ifBlank { "File" }} • ${FormatUtils.formatShortDate(file.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("assistant_file_delete_${file.id}"),
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ThinkingIndicatorBubble() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(MemoryViolet, VoiceCoral))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
        GlassCard(
            shape = RoundedCornerShape(20.dp),
            strong = true,
            elevation = 4.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                Text(
                    text = "Soch raha hoon...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PulsingDot() {
    val infinite = rememberInfiniteTransition(label = "dot")
    val scale by infinite.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "dotScale",
    )
    Box(
        modifier = Modifier
            .size(12.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(VoiceCoralDark)
    )
}
