package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val enLocale = Locale.ENGLISH

    fun formatShortDate(millis: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - millis
        val oneMin = 60_000L
        val oneHour = 3_600_000L
        val oneDay = 86_400_000L
        return when {
            diff < oneMin -> "Abhi-abhi"
            diff < oneHour -> "${diff / oneMin} min pehle"
            diff < oneDay -> "${diff / oneHour} ghante pehle"
            diff < 2 * oneDay -> "Kal"
            else -> SimpleDateFormat("d MMM yyyy", enLocale).format(Date(millis))
        }
    }

    fun formatFullDate(millis: Long): String {
        return SimpleDateFormat("d MMMM yyyy, h:mm a", enLocale).format(Date(millis))
    }

    fun formatSearchableDate(millis: Long): String {
        val en = SimpleDateFormat("yyyy-MM-dd MMMM MMM dd", Locale.ENGLISH).format(Date(millis))
        val hi = SimpleDateFormat("d MMMM yyyy", Locale("hi", "IN")).format(Date(millis))
        return "$en $hi"
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.ENGLISH, "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.ENGLISH, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun fileTypeLabel(mimeType: String, fileName: String): String = when {
        mimeType.startsWith("image/") -> "Photo"
        mimeType.startsWith("video/") -> "Video"
        mimeType.startsWith("audio/") -> "Audio"
        mimeType == "application/pdf" || fileName.endsWith(".pdf", ignoreCase = true) -> "PDF"
        mimeType.startsWith("text/") || fileName.endsWith(".txt", ignoreCase = true) -> "Text"
        mimeType.contains("word") || fileName.endsWith(".doc", true) || fileName.endsWith(".docx", true) -> "Document"
        mimeType.contains("sheet") || fileName.endsWith(".xls", true) || fileName.endsWith(".xlsx", true) -> "Sheet"
        else -> "File"
    }

    fun fileTypeSearchKeywords(mimeType: String): String = when {
        mimeType.startsWith("image/") -> "image photo picture tasveer फ़ोटो फोटो pic"
        mimeType.startsWith("video/") -> "video movie clip वीडियो विडियो"
        mimeType.startsWith("audio/") -> "audio voice recording song ऑडियो आवाज़"
        mimeType == "application/pdf" -> "pdf document दस्तावेज़ doc"
        mimeType.startsWith("text/") -> "text txt document नोट"
        else -> "file document दस्तावेज़"
    }
}
