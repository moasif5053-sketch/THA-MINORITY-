package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FileEntity
import com.example.data.FolderEntity
import com.example.data.MemoriesRepository
import com.example.data.NoteAttachmentEntity
import com.example.data.NoteWithAttachments
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FileTypeFilter(val label: String) {
    ALL("Sabhi"),
    PHOTO("Photos"),
    VIDEO("Videos"),
    PDF("PDF"),
    DOC("Docs"),
}

data class HomeSearchResults(
    val files: List<FileEntity> = emptyList(),
    val notes: List<NoteWithAttachments> = emptyList(),
)

class MemoriesViewModel(
    val repository: MemoriesRepository,
) : ViewModel() {

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // ----- Reactive Room Streams -----
    val folders: StateFlow<List<FolderEntity>> = repository.allFolders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFiles: StateFlow<List<FileEntity>> = repository.allFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentFiles: StateFlow<List<FileEntity>> = repository.recentFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fileCount: StateFlow<Int> = repository.fileCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allNotes: StateFlow<List<NoteWithAttachments>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentNotes: StateFlow<List<NoteWithAttachments>> = repository.recentNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val noteCount: StateFlow<Int> = repository.noteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // ----- Home search -----
    private val _homeQuery = MutableStateFlow("")
    val homeQuery: StateFlow<String> = _homeQuery.asStateFlow()

    val homeSearchResults: StateFlow<HomeSearchResults> = combine(
        _homeQuery, allFiles, allNotes
    ) { query, files, notes ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            HomeSearchResults()
        } else {
            val matchedFiles = files.filter { f ->
                "${f.displayName} ${f.tags} ${f.description} ${f.folderName}".lowercase().contains(q)
            }
            val matchedNotes = notes.filter { n ->
                "${n.note.title} ${n.note.content} ${n.note.tags}".lowercase().contains(q)
            }
            HomeSearchResults(matchedFiles, matchedNotes)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeSearchResults())

    fun setHomeQuery(q: String) {
        _homeQuery.value = q
    }

    // ----- Files filters -----
    private val _filesQuery = MutableStateFlow("")
    val filesQuery: StateFlow<String> = _filesQuery.asStateFlow()

    private val _selectedFolder = MutableStateFlow("Sabhi")
    val selectedFolder: StateFlow<String> = _selectedFolder.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow(FileTypeFilter.ALL)
    val selectedTypeFilter: StateFlow<FileTypeFilter> = _selectedTypeFilter.asStateFlow()

    val filteredFiles: StateFlow<List<FileEntity>> = combine(
        allFiles, _filesQuery, _selectedFolder, _selectedTypeFilter
    ) { files, query, folder, type ->
        val q = query.trim().lowercase()
        files.filter { file ->
            val folderOk = folder == "Sabhi" || file.folderName == folder
            val typeOk = when (type) {
                FileTypeFilter.ALL -> true
                FileTypeFilter.PHOTO -> file.isImage
                FileTypeFilter.VIDEO -> file.isVideo
                FileTypeFilter.PDF -> file.isPdf
                FileTypeFilter.DOC -> !file.isImage && !file.isVideo && !file.isPdf
            }
            val queryOk = q.isEmpty() ||
                "${file.displayName} ${file.tags} ${file.description} ${file.folderName}".lowercase().contains(q)
            folderOk && typeOk && queryOk
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setFilesQuery(q: String) {
        _filesQuery.value = q
    }

    fun selectFolder(name: String) {
        _selectedFolder.value = name
    }

    fun selectTypeFilter(filter: FileTypeFilter) {
        _selectedTypeFilter.value = filter
    }

    // ----- Notes search -----
    private val _notesQuery = MutableStateFlow("")
    val notesQuery: StateFlow<String> = _notesQuery.asStateFlow()

    val filteredNotes: StateFlow<List<NoteWithAttachments>> = combine(
        allNotes, _notesQuery
    ) { notes, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) notes
        else notes.filter { item ->
            "${item.note.title} ${item.note.content} ${item.note.tags}".lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setNotesQuery(q: String) {
        _notesQuery.value = q
    }

    // ----- Global modal preview & editing states (shared across Home/Files/Notes/Assistant) -----
    private val _previewFile = MutableStateFlow<FileEntity?>(null)
    val previewFile: StateFlow<FileEntity?> = _previewFile.asStateFlow()

    private val _editingFile = MutableStateFlow<FileEntity?>(null)
    val editingFile: StateFlow<FileEntity?> = _editingFile.asStateFlow()

    private val _deletingFile = MutableStateFlow<FileEntity?>(null)
    val deletingFile: StateFlow<FileEntity?> = _deletingFile.asStateFlow()

    private val _editingNoteId = MutableStateFlow<Long?>(null)
    val editingNoteId: StateFlow<Long?> = _editingNoteId.asStateFlow()

    private val _showNoteEditor = MutableStateFlow(false)
    val showNoteEditor: StateFlow<Boolean> = _showNoteEditor.asStateFlow()

    private val _deletingNote = MutableStateFlow<NoteWithAttachments?>(null)
    val deletingNote: StateFlow<NoteWithAttachments?> = _deletingNote.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultFolders()
        }
    }

    // ----- File Actions -----
    fun importFiles(uris: List<Uri>, folderOverride: String = "") {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isImporting.value = true
            var successCount = 0
            var failCount = 0
            val activeFolder = folderOverride.ifBlank {
                if (_selectedFolder.value != "Sabhi") _selectedFolder.value else ""
            }
            uris.forEach { uri ->
                val result = repository.importFile(uri, folderName = activeFolder)
                if (result.isSuccess) successCount++ else failCount++
            }
            _isImporting.value = false
            val msg = when {
                successCount > 0 && failCount == 0 ->
                    if (successCount == 1) "File safely save ho gayi!" else "$successCount files safely save ho gayin!"
                successCount > 0 && failCount > 0 ->
                    "$successCount files save hui, $failCount nahi ho sakin."
                else -> "File add karne mein problem aayi. Phir try karein."
            }
            _toastMessage.tryEmit(msg)
        }
    }

    fun openFilePreview(file: FileEntity) {
        _previewFile.value = file
    }

    fun closeFilePreview() {
        _previewFile.value = null
    }

    fun openFileExternal(file: FileEntity) {
        repository.storageManager.openExternally(file.storedPath, file.mimeType)
            .onFailure { _toastMessage.tryEmit(it.message ?: "File open nahi ho saki.") }
    }

    fun shareFile(file: FileEntity) {
        repository.storageManager.shareFile(file.storedPath, file.mimeType, file.displayName)
            .onFailure { _toastMessage.tryEmit(it.message ?: "Share karne mein problem aayi.") }
    }

    fun startEditFile(file: FileEntity) {
        _previewFile.value = null
        _editingFile.value = file
    }

    fun dismissEditFile() {
        _editingFile.value = null
    }

    fun saveEditedFile(file: FileEntity) {
        viewModelScope.launch {
            repository.updateFile(file)
            _editingFile.value = null
            _toastMessage.tryEmit("File details save ho gayin.")
        }
    }

    fun requestDeleteFile(file: FileEntity) {
        _deletingFile.value = file
    }

    fun dismissDeleteFile() {
        _deletingFile.value = null
    }

    fun confirmDeleteFile() {
        val target = _deletingFile.value ?: return
        viewModelScope.launch {
            repository.deleteFile(target)
            _deletingFile.value = null
            if (_previewFile.value?.id == target.id) _previewFile.value = null
            _toastMessage.tryEmit("File delete ho gayi.")
        }
    }

    fun createFolder(name: String) {
        viewModelScope.launch {
            repository.createFolder(name)
                .onSuccess {
                    _selectedFolder.value = name.trim()
                    _toastMessage.tryEmit("Naya folder '$name' ban gaya.")
                }
                .onFailure {
                    _toastMessage.tryEmit(it.message ?: "Folder nahi ban saka.")
                }
        }
    }

    suspend fun readTextPreview(path: String): String =
        repository.storageManager.readTextPreview(path)

    // ----- Note Actions -----
    fun openNewNoteEditor() {
        _editingNoteId.value = null
        _showNoteEditor.value = true
    }

    fun openNoteEditor(noteId: Long) {
        _editingNoteId.value = noteId
        _showNoteEditor.value = true
    }

    fun closeNoteEditor() {
        _showNoteEditor.value = false
        _editingNoteId.value = null
    }

    fun saveNote(
        existingNote: NoteWithAttachments?,
        title: String,
        content: String,
        tags: String,
        isPinned: Boolean,
        colorKey: String,
        newAttachmentUris: List<Uri>,
        linkedFiles: List<FileEntity>,
        removedAttachments: List<NoteAttachmentEntity>,
    ) {
        viewModelScope.launch {
            try {
                if (existingNote == null) {
                    repository.createNote(
                        title = title,
                        content = content,
                        tags = tags,
                        isPinned = isPinned,
                        colorKey = colorKey,
                        attachmentUris = newAttachmentUris,
                        existingFiles = linkedFiles,
                    )
                    _toastMessage.tryEmit("Note save ho gaya!")
                } else {
                    repository.updateNote(
                        existingNote.note.copy(
                            title = title,
                            content = content,
                            tags = tags,
                            isPinned = isPinned,
                            colorKey = colorKey,
                        )
                    )
                    removedAttachments.forEach { repository.removeAttachment(it) }
                    newAttachmentUris.forEach { uri ->
                        repository.addAttachmentFromUri(existingNote.note.id, uri)
                    }
                    linkedFiles.forEach { file ->
                        repository.addExistingFileAsAttachment(existingNote.note.id, file)
                    }
                    _toastMessage.tryEmit("Note update ho gaya!")
                }
                closeNoteEditor()
            } catch (e: Exception) {
                _toastMessage.tryEmit("Note save karne mein problem aayi.")
            }
        }
    }

    fun toggleNotePin(item: NoteWithAttachments) {
        viewModelScope.launch {
            repository.toggleNotePin(item.note.id, !item.note.isPinned)
        }
    }

    fun requestDeleteNote(item: NoteWithAttachments) {
        _deletingNote.value = item
    }

    fun dismissDeleteNote() {
        _deletingNote.value = null
    }

    fun confirmDeleteNote() {
        val target = _deletingNote.value ?: return
        viewModelScope.launch {
            repository.deleteNote(target.note.id)
            _deletingNote.value = null
            if (_editingNoteId.value == target.note.id) closeNoteEditor()
            _toastMessage.tryEmit("Note delete ho gaya.")
        }
    }

    fun showToast(message: String) {
        _toastMessage.tryEmit(message)
    }

    class Factory(private val repository: MemoriesRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MemoriesViewModel(repository) as T
        }
    }
}
