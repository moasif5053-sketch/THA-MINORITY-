package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders ORDER BY createdAt ASC")
    suspend fun getAll(): List<FolderEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(folder: FolderEntity): Long

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FileDao {
    @Query("SELECT * FROM saved_files ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<FileEntity>>

    @Query("SELECT * FROM saved_files ORDER BY updatedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<FileEntity>>

    @Query("SELECT * FROM saved_files ORDER BY updatedAt DESC")
    suspend fun getAll(): List<FileEntity>

    @Query("SELECT * FROM saved_files WHERE id = :id")
    suspend fun getById(id: Long): FileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(file: FileEntity): Long

    @Update
    suspend fun update(file: FileEntity)

    @Delete
    suspend fun delete(file: FileEntity)

    @Query("UPDATE saved_files SET folderName = '' WHERE folderName = :folderName")
    suspend fun clearFolderName(folderName: String)

    @Query("UPDATE saved_files SET description = :description, tags = :tags, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateMetadata(id: Long, description: String, tags: String, updatedAt: Long)

    @Query("SELECT COUNT(*) FROM saved_files")
    fun observeCount(): Flow<Int>
}

@Dao
interface NoteDao {
    @Transaction
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAllWithAttachments(): Flow<List<NoteWithAttachments>>

    @Transaction
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC LIMIT :limit")
    fun observeRecentWithAttachments(limit: Int): Flow<List<NoteWithAttachments>>

    @Transaction
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    suspend fun getAllWithAttachments(): List<NoteWithAttachments>

    @Transaction
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getWithAttachmentsById(id: Long): NoteWithAttachments?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("UPDATE notes SET isPinned = :pinned, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean, updatedAt: Long)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: NoteAttachmentEntity): Long

    @Query("DELETE FROM note_attachments WHERE id = :id")
    suspend fun deleteAttachmentById(id: Long)

    @Query("SELECT * FROM note_attachments WHERE noteId = :noteId")
    suspend fun getAttachmentsForNote(noteId: Long): List<NoteAttachmentEntity>

    @Query("SELECT COUNT(*) FROM notes")
    fun observeCount(): Flow<Int>
}
