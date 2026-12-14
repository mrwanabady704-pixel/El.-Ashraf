package com.example.data.media

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID

object MediaFileHelper {
    private const val MEDIA_DIR = "tour_media"
    private const val MAX_LANGUAGE_TEXT_CHARS = 30_000

    fun copyUriToInternalStorage(
        context: Context,
        sourceUri: Uri,
        fallbackExtension: String = "bin"
    ): Pair<String, String> {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(sourceUri).orEmpty()
        val displayName = queryDisplayName(context, sourceUri)
        val ext = displayName
            ?.substringAfterLast('.', "")
            ?.takeIf { it.isNotBlank() && it.length <= 6 }
            ?: extensionFromMime(mimeType, fallbackExtension)

        val mediaFolder = File(context.filesDir, MEDIA_DIR).apply { mkdirs() }
        val targetFile = File(mediaFolder, "${UUID.randomUUID()}.$ext")
        resolver.openInputStream(sourceUri)?.use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return Uri.fromFile(targetFile).toString() to mimeType
    }

    fun createRecordedAudioFile(context: Context): File {
        val mediaFolder = File(context.filesDir, MEDIA_DIR).apply { mkdirs() }
        return File(mediaFolder, "marwan_voice_${UUID.randomUUID()}.m4a")
    }

    fun readLanguageFileContent(context: Context, sourceUri: Uri): Triple<String, String, String> {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(sourceUri) ?: "text/plain"
        val fileName = queryDisplayName(context, sourceUri) ?: "language_script.txt"
        val text = resolver.openInputStream(sourceUri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
            val raw = reader.readText()
            if (raw.length > MAX_LANGUAGE_TEXT_CHARS) raw.take(MAX_LANGUAGE_TEXT_CHARS) else raw
        }.orEmpty()
        return Triple(fileName, mimeType, text)
    }

    fun queryDisplayName(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun deleteLocalFileIfOwned(uriString: String) {
        if (!uriString.startsWith("file://")) return
        try {
            val file = File(Uri.parse(uriString).path ?: return)
            if (file.exists() && file.parentFile?.name == MEDIA_DIR) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun extensionFromMime(mime: String, fallback: String): String = when {
        mime.contains("png") -> "png"
        mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
        mime.contains("webp") -> "webp"
        mime.contains("mp4") -> "mp4"
        mime.contains("mp3") || mime.contains("mpeg") -> "mp3"
        mime.contains("wav") -> "wav"
        mime.contains("ogg") -> "ogg"
        mime.contains("aac") || mime.contains("m4a") -> "m4a"
        mime.contains("json") -> "json"
        mime.contains("plain") -> "txt"
        else -> fallback
    }
}
