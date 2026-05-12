package hsflensburg.smartcook

import java.io.File
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

actual fun readFileData(path: String, context: Any): Pair<ByteArray, String> {
    val file: File = try {
        when {
            path.startsWith("file:", ignoreCase = true) -> File(URI(path))
            else -> {
                val decoded = try {
                    URLDecoder.decode(path, StandardCharsets.UTF_8.name())
                } catch (_: Exception) {
                    path
                }
                File(decoded)
            }
        }
    } catch (_: Exception) {
        File(path.removePrefix("file://"))
    }

    require(file.exists() && file.isFile) { "File not found: ${file.path}" }

    val bytes = file.readBytes()
    val name  = file.name.ifBlank { "file-${System.currentTimeMillis()}" }
    return bytes to name
}
