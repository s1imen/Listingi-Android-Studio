package com.example.a26files

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatSize(bytes: Long?): String = when {
    bytes == null -> "считаю…"
    bytes < 1024 -> "$bytes Б"
    bytes < 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f КБ", bytes / 1024.0)
    bytes < 1024L * 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f МБ",bytes / 1024.0 / 1024)
    else -> String.format(Locale.getDefault(), "%.1f ГБ", bytes / 1024.0 / 1024 /1024)
    }

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(millis))

fun iconFor(item: FileItem): String {
    if (item.isFolder) return "\uD83D\uDCC1"
    return when (item.file.extension.lowercase()) {
        "jpg", "jpeg", "png", "gif", "webp" -> "\uD83D\uDDBC\uFE0F"
        "mp3", "wav", "ogg", "m4a" -> "\uD83C\uDFB5"
        "mp4", "mkv", "avi" -> "\uD83C\uDFAC"
        "pdf", "doc", "docx", "txt" -> "\uD83D\uDCC4"
        "zip", "rar", "7z" -> "\uD83D\uDDDC\uFE0F"
        "apk" -> "\uD83D\uDCE6"
        else -> "\uD83D\uDCC3"
    }
}
