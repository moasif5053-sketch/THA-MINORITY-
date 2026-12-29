package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FileEntity
import com.example.data.MemoriesRepository
import com.example.data.NoteWithAttachments
import com.example.util.FormatUtils
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.util.UUID

private const val TAG = "AssistantViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_TOOL_ROUNDS = 4

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val matchedFiles: List<FileEntity> = emptyList(),
    val matchedNotes: List<NoteWithAttachments> = emptyList(),
    val isError: Boolean = false,
)

class AssistantViewModel(
    application: Application,
    private val repository: MemoriesRepository,
) : AndroidViewModel(application) {

    val speechHelper = HindiSpeechHelper(application.applicationContext)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _autoSpeak = MutableStateFlow(true)
    val autoSpeak: StateFlow<Boolean> = _autoSpeak.asStateFlow()

    private val _openFileEvent = MutableSharedFlow<FileEntity>(extraBufferCapacity = 4)
    val openFileEvent: SharedFlow<FileEntity> = _openFileEvent.asSharedFlow()

    private val _speechErrorEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val speechErrorEvent: SharedFlow<String> = _speechErrorEvent.asSharedFlow()

    // Lightweight text-only history for multi-turn context (never contains file contents)
    private val conversationHistory = mutableListOf<Content>()

    private val systemInstruction = content {
        text(
            """
            You are the voice AI assistant inside "The Memories", an offline-first personal file, photo, and notes manager.
            Tagline: "Just say it, find it."

            LANGUAGE RULES:
            - Understand Hindi (Devanagari), Hinglish (Hindi in Roman script), and English.
            - ALWAYS reply in simple, friendly, natural Hinglish (Hindi written in English/Roman letters, e.g., "Aapka bijli bill mil gaya hai! Neeche card par tap karein.").
            - Keep replies concise (1 to 3 short sentences). Avoid markdown symbols, asterisks, or long lists.

            STRICT PRIVACY & TRUTH RULES:
            - You ONLY see file metadata (id, name, folder, tags, description, date, size) returned by tools. You NEVER see file contents.
            - When the user asks to find or open a file, photo, bill, receipt, or document, ALWAYS call `search_files` first.
            - NEVER invent, guess, or fabricate any file name or note that was not returned by a tool.
            - If multiple files match, briefly tell the user how many matched and ask which one they want to open (they will also see tappable cards).
            - If no files match, clearly tell the user in Hinglish that no matching file was found.
            - Only call `open_file` when there is a single clear match from `search_files` or the user explicitly specifies which file to open.
            - When the user asks to create/save a note, call `create_note`.
            - When the user asks to search/find notes, call `search_notes`.
            - When the user asks to add/update a description or tags on a file, find the file with `search_files` first if needed, then call `add_description`.
            - SAFETY: NEVER delete any file or note automatically. If the user asks to delete something, explain politely in Hinglish that they should confirm by tapping the delete button on the matched card.
            """.trimIndent()
        )
    }

    private val assistantTools = listOf(
        Tool.functionDeclarations(
            listOf(
                FunctionDeclaration(
                    name = "search_files",
                    description = "Search saved local files and photos by name, tags, description, folder, or date. Returns metadata only, never file contents.",
                    parameters = mapOf(
                        "query" to Schema.string("Keyword or phrase from file name, tag, description, or type"),
                        "tag" to Schema.string("Optional tag filter"),
                        "folder" to Schema.string("Optional folder filter"),
                        "date_hint" to Schema.string("Optional date hint such as today, yesterday, week, month, or month name"),
                    ),
                    optionalParameters = listOf("query", "tag", "folder", "date_hint"),
                ),
                FunctionDeclaration(
                    name = "open_file",
                    description = "Open a specific saved file in preview for the user using its exact file_id from search_files.",
                    parameters = mapOf(
                        "file_id" to Schema.integer("Exact numeric ID of the file returned by search_files"),
                        "file_name" to Schema.string("Optional display name of the file"),
                    ),
                    optionalParameters = listOf("file_name"),
                ),
                FunctionDeclaration(
                    name = "create_note",
                    description = "Create a new text note locally in Room database.",
                    parameters = mapOf(
                        "title" to Schema.string("Short title for the note"),
                        "content" to Schema.string("Main body text of the note"),
                        "tags" to Schema.string("Optional comma-separated tags"),
                    ),
                    optionalParameters = listOf("tags"),
                ),
                FunctionDeclaration(
                    name = "search_notes",
                    description = "Search saved local notes by title, content, or tags.",
                    parameters = mapOf(
                        "query" to Schema.string("Search keyword for finding notes"),
                    ),
                ),
                FunctionDeclaration(
                    name = "add_description",
                    description = "Update the description and optionally tags of a saved file identified by file_id.",
                    parameters = mapOf(
                        "file_id" to Schema.integer("Exact numeric ID of the file"),
                        "description" to Schema.string("Description to save for the file"),
                        "tags" to Schema.string("Optional comma-separated tags to add"),
                    ),
                    optionalParameters = listOf("tags"),
                ),
            )
        )
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemInstruction,
            tools = assistantTools,
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun toggleAutoSpeak() {
        val next = !_autoSpeak.value
        _autoSpeak.value = next
        if (!next) speechHelper.stopSpeaking()
    }

    fun speakMessage(message: ChatMessage) {
        if (speechHelper.speakingMessageId.value == message.id) {
            speechHelper.stopSpeaking()
        } else {
            speechHelper.speak(message.id, message.text)
        }
    }

    fun startVoiceInput() {
        speechHelper.startListening(
            onFinalResult = { spoken -> sendMessage(spoken) },
            onError = { err -> _speechErrorEvent.tryEmit(err) },
        )
    }

    fun stopVoiceInput() {
        speechHelper.stopListening()
    }

    fun clearChat() {
        speechHelper.stopSpeaking()
        conversationHistory.clear()
        _messages.value = emptyList()
    }

    fun removeDeletedFileFromCards(fileId: Long) {
        _messages.value = _messages.value.map { msg ->
            if (msg.matchedFiles.any { it.id == fileId }) {
                msg.copy(matchedFiles = msg.matchedFiles.filterNot { it.id == fileId })
            } else msg
        }
    }

    fun sendMessage(rawText: String) {
        val userText = rawText.trim()
        if (userText.isEmpty() || _isThinking.value) return

        speechHelper.stopSpeaking()
        _messages.value = _messages.value + ChatMessage(isUser = true, text = userText)
        _isThinking.value = true

        viewModelScope.launch {
            try {
                val collectedFiles = linkedMapOf<Long, FileEntity>()
                val collectedNotes = linkedMapOf<Long, NoteWithAttachments>()

                val finalReply = runWithFallback { model ->
                    val chat = model.startChat(history = conversationHistory.toList())
                    var response = chat.sendMessage(userText)
                    var round = 0

                    while (response.functionCalls.isNotEmpty() && round < MAX_TOOL_ROUNDS) {
                        round++
                        val toolParts = mutableListOf<FunctionResponsePart>()
                        for (call in response.functionCalls) {
                            val resultObj = executeToolCall(call, collectedFiles, collectedNotes)
                            toolParts.add(FunctionResponsePart(call.name, resultObj))
                        }
                        response = chat.sendMessage(
                            content(role = "function") {
                                toolParts.forEach { part(it) }
                            }
                        )
                    }

                    response.text?.trim().orEmpty()
                }

                val safeReply = finalReply.ifBlank {
                    when {
                        collectedFiles.isNotEmpty() ->
                            "${collectedFiles.size} matching files mili hain. Neeche card par tap karke kholein."
                        collectedNotes.isNotEmpty() ->
                            "${collectedNotes.size} notes mile hain. Neeche card par tap karein."
                        else -> "Maaf kijiye, abhi jawab nahi ban saka. Phir se try karein."
                    }
                }

                // Keep compact conversation memory
                conversationHistory.add(content("user") { text(userText) })
                conversationHistory.add(content("model") { text(safeReply) })
                if (conversationHistory.size > 16) {
                    repeat(2) { conversationHistory.removeAt(0) }
                }

                val botMsg = ChatMessage(
                    isUser = false,
                    text = safeReply,
                    matchedFiles = collectedFiles.values.toList(),
                    matchedNotes = collectedNotes.values.toList(),
                )
                _messages.value = _messages.value + botMsg
                if (_autoSpeak.value) {
                    speechHelper.speak(botMsg.id, botMsg.text)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Assistant request timed out after fallback", e)
                appendError("Jawab milne mein zyada time laga. Internet check karke phir try karein.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant inference failed", e)
                val detail = e.localizedMessage?.take(140).orEmpty()
                val userFriendly = when {
                    detail.contains("403", ignoreCase = true) ||
                        detail.contains("app check", ignoreCase = true) ->
                        "AI service permission (App Check) mein problem aayi. Baad mein try karein."
                    detail.contains("network", ignoreCase = true) ||
                        detail.contains("unable to resolve host", ignoreCase = true) ->
                        "Internet connection nahi hai. Files aur notes aap offline dekh sakte hain."
                    detail.isNotBlank() ->
                        "AI Assistant se connect nahi ho paya: $detail"
                    else ->
                        "AI Assistant se connect karne mein problem aayi. Phir try karein."
                }
                appendError(userFriendly)
            } finally {
                _isThinking.value = false
            }
        }
    }

    private fun appendError(message: String) {
        val errMsg = ChatMessage(isUser = false, text = message, isError = true)
        _messages.value = _messages.value + errMsg
    }

    private suspend fun executeToolCall(
        call: FunctionCallPart,
        collectedFiles: MutableMap<Long, FileEntity>,
        collectedNotes: MutableMap<Long, NoteWithAttachments>,
    ): JsonObject {
        return when (call.name) {
            "search_files" -> {
                val query = call.args.stringArg("query")
                val tag = call.args.stringArg("tag")
                val folder = call.args.stringArg("folder")
                val dateHint = call.args.stringArg("date_hint")

                val matches = repository.searchFiles(
                    query = query,
                    tag = tag,
                    folder = folder,
                    dateHint = dateHint,
                ).take(15)

                matches.forEach { collectedFiles[it.id] = it }

                buildJsonObject {
                    put("count", matches.size)
                    putJsonArray("files") {
                        matches.forEach { f ->
                            add(
                                buildJsonObject {
                                    put("id", f.id)
                                    put("name", f.displayName)
                                    put("type", FormatUtils.fileTypeLabel(f.mimeType, f.displayName))
                                    put("folder", f.folderName)
                                    put("tags", f.tags)
                                    put("description", f.description)
                                    put("date", FormatUtils.formatFullDate(f.createdAt))
                                    put("size", FormatUtils.formatFileSize(f.sizeBytes))
                                }
                            )
                        }
                    }
                }
            }

            "open_file" -> {
                val fileId = call.args.longArg("file_id")
                val file = fileId?.let { repository.getFileById(it) }
                if (file != null) {
                    collectedFiles[file.id] = file
                    _openFileEvent.tryEmit(file)
                    buildJsonObject {
                        put("opened", true)
                        put("file_id", file.id)
                        put("name", file.displayName)
                    }
                } else {
                    buildJsonObject {
                        put("opened", false)
                        put("error", "File not found in local database")
                    }
                }
            }

            "create_note" -> {
                val title = call.args.stringArg("title").ifBlank { "Naya Note" }
                val content = call.args.stringArg("content")
                val tags = call.args.stringArg("tags")
                val newId = repository.createNote(
                    title = title,
                    content = content,
                    tags = tags,
                )
                val created = repository.getNoteWithAttachments(newId)
                if (created != null) collectedNotes[created.note.id] = created
                buildJsonObject {
                    put("created", true)
                    put("note_id", newId)
                    put("title", title)
                }
            }

            "search_notes" -> {
                val query = call.args.stringArg("query")
                val matches = repository.searchNotes(query).take(12)
                matches.forEach { collectedNotes[it.note.id] = it }
                buildJsonObject {
                    put("count", matches.size)
                    putJsonArray("notes") {
                        matches.forEach { n ->
                            add(
                                buildJsonObject {
                                    put("id", n.note.id)
                                    put("title", n.note.title)
                                    put("preview", n.note.content.take(180))
                                    put("tags", n.note.tags)
                                    put("pinned", n.note.isPinned)
                                    put("date", FormatUtils.formatShortDate(n.note.updatedAt))
                                }
                            )
                        }
                    }
                }
            }

            "add_description" -> {
                val fileId = call.args.longArg("file_id")
                val description = call.args.stringArg("description")
                val tags = call.args.stringArg("tags")
                val updated = fileId?.let { repository.addDescriptionToFile(it, description, tags) }
                if (updated != null) {
                    collectedFiles[updated.id] = updated
                    buildJsonObject {
                        put("updated", true)
                        put("file_id", updated.id)
                        put("name", updated.displayName)
                        put("description", updated.description)
                        put("tags", updated.tags)
                    }
                } else {
                    buildJsonObject {
                        put("updated", false)
                        put("error", "File not found")
                    }
                }
            }

            else -> buildJsonObject {
                put("error", "Unknown function: ${call.name}")
            }
        }
    }

    private fun Map<String, kotlinx.serialization.json.JsonElement>.stringArg(key: String): String {
        val elem = this[key] as? JsonPrimitive ?: return ""
        return elem.contentOrNull.orEmpty()
    }

    private fun Map<String, kotlinx.serialization.json.JsonElement>.longArg(key: String): Long? {
        val elem = this[key] as? JsonPrimitive ?: return null
        return elem.longOrNull ?: elem.contentOrNull?.toLongOrNull()
    }

    override fun onCleared() {
        speechHelper.release()
        super.onCleared()
    }

    class Factory(
        private val application: Application,
        private val repository: MemoriesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AssistantViewModel(application, repository) as T
        }
    }
}
