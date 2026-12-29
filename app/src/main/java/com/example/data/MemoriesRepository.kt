package com.example.data

import android.net.Uri
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.Locale

class MemoriesRepository(
    private val folderDao: FolderDao,
    private val fileDao: FileDao,
    private val noteDao: NoteDao,
    val storageManager: FileStorageManager,
) {
    val allFolders: Flow<List<FolderEntity>> = folderDao.observeAll()
    val allFiles: Flow<List<FileEntity>> = fileDao.observeAll()
    val recentFiles: Flow<List<FileEntity>> = fileDao.observeRecent(8)
    val fileCount: Flow<Int> = fileDao.observeCount()

    val allNotes: Flow<List<NoteWithAttachments>> = noteDao.observeAllWithAttachments()
    val recentNotes: Flow<List<NoteWithAttachments>> = noteDao.observeRecentWithAttachments(6)
    val noteCount: Flow<Int> = noteDao.observeCount()

    // ----- Folders -----
    suspend fun ensureDefaultFolders() {
        if (folderDao.getAll().isEmpty()) {
            AppDatabase.DEFAULT_FOLDERS.forEachIndexed { idx, (name, icon) ->
                folderDao.insert(
                    FolderEntity(
                        name = name,
                        iconKey = icon,
                        createdAt = System.currentTimeMillis() + idx
                    )
                )
            }
        }
    }

    suspend fun createFolder(name: String): Result<Long> {
        val clean = name.trim()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Folder ka naam likhein."))
        val id = folderDao.insert(FolderEntity(name = clean))
        return if (id == -1L) {
            Result.failure(IllegalStateException("Is naam ka folder pehle se maujood hai."))
        } else {
            Result.success(id)
        }
    }

    suspend fun deleteFolder(folder: FolderEntity) {
        fileDao.clearFolderName(folder.name)
        folderDao.deleteById(folder.id)
    }

    // ----- Files -----
    suspend fun importFile(
        uri: Uri,
        folderName: String = "",
        tags: String = "",
        description: String = "",
    ): Result<FileEntity> {
        val copiedResult = storageManager.copyUriToInternalStorage(uri)
        return copiedResult.map { info ->
            val effectiveFolder = folderName.ifBlank {
                when {
                    info.mimeType.startsWith("image/") || info.mimeType.startsWith("video/") -> "Photos"
                    else -> "Documents"
                }
            }
            val now = System.currentTimeMillis()
            val entity = FileEntity(
                displayName = info.displayName,
                storedPath = info.storedPath,
                mimeType = info.mimeType,
                sizeBytes = info.sizeBytes,
                folderName = effectiveFolder,
                tags = normalizeTags(tags),
                description = description.trim(),
                createdAt = now,
                updatedAt = now,
            )
            val id = fileDao.insert(entity)
            entity.copy(id = id)
        }
    }

    suspend fun updateFile(file: FileEntity) {
        fileDao.update(
            file.copy(
                displayName = file.displayName.trim().ifBlank { "Untitled" },
                tags = normalizeTags(file.tags),
                description = file.description.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addDescriptionToFile(
        fileId: Long,
        description: String,
        extraTags: String = ""
    ): FileEntity? {
        val existing = fileDao.getById(fileId) ?: return null
        val mergedTags = mergeTags(existing.tags, extraTags)
        val now = System.currentTimeMillis()
        fileDao.updateMetadata(
            id = fileId,
            description = description.trim(),
            tags = mergedTags,
            updatedAt = now
        )
        return existing.copy(description = description.trim(), tags = mergedTags, updatedAt = now)
    }

    suspend fun deleteFile(file: FileEntity) {
        storageManager.deleteStoredFile(file.storedPath)
        fileDao.delete(file)
    }

    suspend fun getFileById(id: Long): FileEntity? = fileDao.getById(id)

    /**
     * Local metadata search used by both UI and Gemini function calling (`search_files`).
     * Never reads or exposes file contents — only name, tags, description, folder, and date.
     */
    suspend fun searchFiles(
        query: String = "",
        tag: String = "",
        folder: String = "",
        dateHint: String = "",
    ): List<FileEntity> {
        val all = fileDao.getAll()
        val q = query.trim().lowercase(Locale.ROOT)
        val t = tag.trim().lowercase(Locale.ROOT)
        val f = folder.trim().lowercase(Locale.ROOT)
        val d = dateHint.trim().lowercase(Locale.ROOT)

        val dateRange = parseDateHint(d)
        val tokens = q.split(Regex("\\s+")).filter { it.length >= 2 }

        return all.filter { file ->
            val nameL = file.displayName.lowercase(Locale.ROOT)
            val tagsL = file.tags.lowercase(Locale.ROOT)
            val descL = file.description.lowercase(Locale.ROOT)
            val folderL = file.folderName.lowercase(Locale.ROOT)
            val dateL = FormatUtils.formatSearchableDate(file.createdAt).lowercase(Locale.ROOT)
            val typeL = FormatUtils.fileTypeSearchKeywords(file.mimeType)
            val combined = "$nameL $tagsL $descL $folderL $dateL $typeL"

            val queryMatch = if (q.isEmpty()) true else {
                combined.contains(q) || (tokens.isNotEmpty() && tokens.any { combined.contains(it) })
            }
            val tagMatch = if (t.isEmpty()) true else tagsL.contains(t) || combined.contains(t)
            val folderMatch = if (f.isEmpty()) true else folderL.contains(f)
            val dateMatch = when {
                d.isEmpty() -> true
                dateRange != null -> file.createdAt in dateRange.first..dateRange.second
                else -> dateL.contains(d)
            }
            queryMatch && tagMatch && folderMatch && dateMatch
        }.sortedByDescending { file ->
            // Rank exact phrase matches higher than partial token matches
            var score = 0
            val nameL = file.displayName.lowercase(Locale.ROOT)
            val tagsL = file.tags.lowercase(Locale.ROOT)
            val descL = file.description.lowercase(Locale.ROOT)
            if (q.isNotEmpty()) {
                if (nameL.contains(q)) score += 10
                if (tagsL.contains(q)) score += 8
                if (descL.contains(q)) score += 6
                tokens.forEach { tok ->
                    if (nameL.contains(tok)) score += 3
                    if (tagsL.contains(tok)) score += 2
                    if (descL.contains(tok)) score += 1
                }
            }
            score
        }
    }

    // ----- Notes -----
    suspend fun createNote(
        title: String,
        content: String,
        tags: String = "",
        isPinned: Boolean = false,
        colorKey: String = "lavender",
        attachmentUris: List<Uri> = emptyList(),
        existingFiles: List<FileEntity> = emptyList(),
    ): Long {
        val now = System.currentTimeMillis()
        val noteId = noteDao.insertNote(
            NoteEntity(
                title = title.trim().ifBlank { "Naya Note" },
                content = content.trim(),
                tags = normalizeTags(tags),
                isPinned = isPinned,
                colorKey = colorKey,
                createdAt = now,
                updatedAt = now,
            )
        )
        attachmentUris.forEach { uri ->
            addAttachmentFromUri(noteId, uri)
        }
        existingFiles.forEach { file ->
            addExistingFileAsAttachment(noteId, file)
        }
        return noteId
    }

    suspend fun updateNote(note: NoteEntity) {
        noteDao.updateNote(
            note.copy(
                title = note.title.trim().ifBlank { "Untitled" },
                content = note.content.trim(),
                tags = normalizeTags(note.tags),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun toggleNotePin(noteId: Long, pinned: Boolean) {
        noteDao.setPinned(noteId, pinned, System.currentTimeMillis())
    }

    suspend fun deleteNote(noteId: Long) {
        val attachments = noteDao.getAttachmentsForNote(noteId)
        attachments.forEach { att ->
            // Only delete physical file if it's an independent note attachment (not linked to saved_files)
            if (att.fileId == null) {
                storageManager.deleteStoredFile(att.storedPath)
            }
        }
        noteDao.deleteNoteById(noteId)
    }

    suspend fun getNoteWithAttachments(noteId: Long): NoteWithAttachments? =
        noteDao.getWithAttachmentsById(noteId)

    suspend fun addAttachmentFromUri(noteId: Long, uri: Uri): Result<NoteAttachmentEntity> {
        return storageManager.copyUriToInternalStorage(uri).map { info ->
            val entity = NoteAttachmentEntity(
                noteId = noteId,
                fileId = null,
                displayName = info.displayName,
                storedPath = info.storedPath,
                mimeType = info.mimeType,
                sizeBytes = info.sizeBytes,
            )
            val id = noteDao.insertAttachment(entity)
            entity.copy(id = id)
        }
    }

    suspend fun addExistingFileAsAttachment(noteId: Long, file: FileEntity): NoteAttachmentEntity {
        val entity = NoteAttachmentEntity(
            noteId = noteId,
            fileId = file.id,
            displayName = file.displayName,
            storedPath = file.storedPath,
            mimeType = file.mimeType,
            sizeBytes = file.sizeBytes,
        )
        val id = noteDao.insertAttachment(entity)
        return entity.copy(id = id)
    }

    suspend fun removeAttachment(attachment: NoteAttachmentEntity) {
        if (attachment.fileId == null) {
            storageManager.deleteStoredFile(attachment.storedPath)
        }
        noteDao.deleteAttachmentById(attachment.id)
    }

    suspend fun searchNotes(query: String): List<NoteWithAttachments> {
        val all = noteDao.getAllWithAttachments()
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return all
        val tokens = q.split(Regex("\\s+")).filter { it.length >= 2 }
        return all.filter { item ->
            val text = "${item.note.title} ${item.note.content} ${item.note.tags}".lowercase(Locale.ROOT)
            text.contains(q) || (tokens.isNotEmpty() && tokens.any { text.contains(it) })
        }
    }

    private fun normalizeTags(raw: String): String {
        return raw.split(",", "，", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .joinToString(", ")
    }

    private fun mergeTags(existing: String, extra: String): String {
        return normalizeTags("$existing, $extra")
    }

    private fun parseDateHint(hint: String): Pair<Long, Long>? {
        if (hint.isBlank()) return null
        val cal = Calendar.getInstance()
        return when {
            hint.contains("today") || hint.contains("आज") || hint.contains("aaj") -> {
                val start = startOfDay(cal)
                start to (start + DAY_MS - 1)
            }
            hint.contains("yesterday") || hint.contains("कल") || hint.contains("kal") -> {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val start = startOfDay(cal)
                start to (start + DAY_MS - 1)
            }
            hint.contains("week") || hint.contains("हफ़्ते") || hint.contains("hafte") || hint.contains("सप्ताह") -> {
                val end = System.currentTimeMillis()
                (end - 7 * DAY_MS) to end
            }
            hint.contains("month") || hint.contains("महीने") || hint.contains("mahine") -> {
                val end = System.currentTimeMillis()
                (end - 30 * DAY_MS) to end
            }
            else -> null
        }
    }

    private fun startOfDay(cal: Calendar): Long {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private companion object {
        const val DAY_MS = 24L * 60L * 60L * 1000L
    }
}
