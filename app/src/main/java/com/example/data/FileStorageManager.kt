package com.example.data

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class CopiedFileInfo(
    val displayName: String,
    val storedPath: String,
    val mimeType: String,
    val sizeBytes: Long,
)

class FileStorageManager(private val context: Context) {

    private val storageDir: File
        get() = File(context.filesDir, "memories_files").apply {
            if (!exists()) mkdirs()
        }

    suspend fun copyUriToInternalStorage(uri: Uri): Result<CopiedFileInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val originalName = queryDisplayName(resolver, uri) ?: "file_${System.currentTimeMillis()}"
                val resolvedMime = resolver.getType(uri)
                    ?: guessMimeFromName(originalName)
                    ?: "application/octet-stream"

                val extension = extractExtension(originalName, resolvedMime)
                val targetFile = File(
                    storageDir,
                    if (extension.isNotBlank()) "${UUID.randomUUID()}.$extension"
                    else UUID.randomUUID().toString()
                )

                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: throw IllegalStateException("File open nahi ho saki.")

                val finalName = if (originalName.contains('.') || extension.isBlank()) {
                    originalName
                } else {
                    "$originalName.$extension"
                }

                CopiedFileInfo(
                    displayName = finalName,
                    storedPath = targetFile.absolutePath,
                    mimeType = resolvedMime,
                    sizeBytes = targetFile.length()
                )
            }
        }

    suspend fun deleteStoredFile(path: String): Boolean = withContext(Dispatchers.IO) {
        if (path.isBlank()) return@withContext true
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete() else true
        }.getOrDefault(false)
    }

    suspend fun readTextPreview(path: String, maxChars: Int = 8000): String =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(path)
                if (!file.exists()) return@runCatching "File device par nahi mili."
                val text = file.bufferedReader().use { reader ->
                    val buf = CharArray(maxChars)
                    val read = reader.read(buf)
                    if (read > 0) String(buf, 0, read) else ""
                }
                if (file.length() > maxChars) "$text\n\n...(baaki hissa dekhne ke liye dusre app mein kholein)" else text
            }.getOrElse { "File padhi nahi ja saki." }
        }

    fun getContentUri(storedPath: String): Uri? {
        val file = File(storedPath)
        if (!file.exists()) return null
        return runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }.getOrNull()
    }

    fun openExternally(storedPath: String, mimeType: String): Result<Unit> = runCatching {
        val uri = getContentUri(storedPath)
            ?: throw IllegalStateException("File device par available nahi hai.")
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            throw IllegalStateException("Is type ki file kholne ke liye koi app nahi mila.")
        }
    }

    fun shareFile(storedPath: String, mimeType: String, title: String): Result<Unit> = runCatching {
        val uri = getContentUri(storedPath)
            ?: throw IllegalStateException("Share karne ke liye file available nahi hai.")
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType.ifBlank { "*/*" }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "File share karein").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? {
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull()
    }

    private fun guessMimeFromName(name: String): String? {
        val ext = name.substringAfterLast('.', "").lowercase()
        if (ext.isBlank()) return null
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
    }

    private fun extractExtension(name: String, mimeType: String): String {
        val fromName = name.substringAfterLast('.', "").lowercase()
        if (fromName.isNotBlank() && fromName != name.lowercase() && fromName.length <= 8) {
            return fromName
        }
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType).orEmpty()
    }
}
