package hsflensburg.smartcook

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

actual fun readFileData(path: String, context: Any): Pair<ByteArray, String> {
    val ctx = context as Context
    val uri = Uri.parse(path)

    return when (uri.scheme?.lowercase()) {
        "content" -> {
            val resolver = ctx.contentResolver

            val nameFromCursor = resolver.query(
                uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
            )?.use { c ->
                val ix = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (ix >= 0 && c.moveToFirst()) c.getString(ix) else null
            }

            val mime = resolver.getType(uri)
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
            val fallback = (uri.lastPathSegment ?: "image-${System.currentTimeMillis()}")
                .substringAfterLast('/')
            val safeName = (nameFromCursor ?: fallback).let {
                try { URLDecoder.decode(it, StandardCharsets.UTF_8.name()) } catch (_: Exception) { it }
            }.let {
                if ('.' !in it && !ext.isNullOrBlank()) "$it.$ext" else it
            }

            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not open input stream for $uri")

            bytes to safeName
        }

        "file" -> {
            val f = File(uri.path ?: error("Empty file path"))
            f.readBytes() to (f.name.ifBlank { "file-${System.currentTimeMillis()}" })
        }

        else -> {
            val decoded = try {
                URLDecoder.decode(path, StandardCharsets.UTF_8.name())
            } catch (_: Exception) { path }
            val f = File(decoded)
            require(f.exists() && f.isFile) { "File not found: ${f.path}" }
            f.readBytes() to (f.name.ifBlank { "file-${System.currentTimeMillis()}" })
        }
    }
}
