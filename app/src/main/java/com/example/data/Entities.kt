package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "folders",
    indices = [Index(value = ["name"], unique = true)]
)
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String = "folder",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_files")
data class FileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayName: String,
    val storedPath: String,
    val mimeType: String,
    val sizeBytes: Long,
    val folderName: String = "",
    val tags: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val isImage: Boolean
        get() = mimeType.startsWith("image/")

    val isVideo: Boolean
        get() = mimeType.startsWith("video/")

    val isAudio: Boolean
        get() = mimeType.startsWith("audio/")

    val isPdf: Boolean
        get() = mimeType == "application/pdf" || displayName.endsWith(".pdf", ignoreCase = true)

    val isText: Boolean
        get() = mimeType.startsWith("text/") ||
            displayName.endsWith(".txt", ignoreCase = true) ||
            displayName.endsWith(".md", ignoreCase = true) ||
            displayName.endsWith(".csv", ignoreCase = true)

    val tagList: List<String>
        get() = tags.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val tags: String = "",
    val isPinned: Boolean = false,
    val colorKey: String = "white",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val tagList: List<String>
        get() = tags.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

@Entity(
    tableName = "note_attachments",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["noteId"])]
)
data class NoteAttachmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val noteId: Long,
    val fileId: Long? = null,
    val displayName: String,
    val storedPath: String,
    val mimeType: String,
    val sizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val isImage: Boolean
        get() = mimeType.startsWith("image/")

    val isVideo: Boolean
        get() = mimeType.startsWith("video/")

    val isPdf: Boolean
        get() = mimeType == "application/pdf" || displayName.endsWith(".pdf", ignoreCase = true)
}

data class NoteWithAttachments(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "noteId"
    )
    val attachments: List<NoteAttachmentEntity>,
)
