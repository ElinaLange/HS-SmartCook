package hsflensburg.smartcook.backend.image

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.UUID
import kotlin.io.path.exists
import kotlin.io.path.extension
import kotlin.io.path.moveTo
@Service
class ImageStorageService(
    @Value("\${app.upload.dir}") val uploadDir: String
) {
    fun store(file: MultipartFile): String {
        val filename = "${UUID.randomUUID()}-${file.originalFilename}"
        val target = Paths.get(uploadDir)
            .apply { toFile().mkdirs() }
            .resolve(filename)
        file.transferTo(target)
        // Return the relative path to the image
        return "/images/$filename"
    }

    /**
     * Speichert ein Bild aus einem InputStream.
     * - Bestimmt Dateiendung aus Content-Type oder URL-Hint (falls vorhanden)
     * - Legt Datei mit HASH-Name ab, um Duplikate zu vermeiden
     */
    fun storeStream(
        input: InputStream,
        filenameHint: String? = null,
        contentType: String? = null,
        maxBytes: Long = 20L * 1024 * 1024
    ): String {
        val dir = ensureDir()

        // erst in Temp schreiben und dabei Hash berechnen + Größenlimit prüfen
        val tmp: Path = Files.createTempFile("dlimg-", ".tmp")
        val md = MessageDigest.getInstance("SHA-256")
        var total = 0L

        input.use { raw ->
            DigestInputStream(raw, md).use { dis ->
                Files.newOutputStream(tmp).use { out ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var read = dis.read(buffer)
                    while (read > 0) {
                        total += read
                        if (total > maxBytes) {
                            try {
                                Files.deleteIfExists(tmp)
                            } catch (_: Exception) {
                            }
                            throw IllegalArgumentException("Image too large (> ${maxBytes / (1024 * 1024)} MB)")
                        }
                        out.write(buffer, 0, read)
                        read = dis.read(buffer)
                    }
                }
            }
        }

        val sha = md.digest().joinToString("") { "%02x".format(it) }
        val ext = extensionFrom(contentType, true) ?: extensionFrom(filenameHint)
        val finalName = "$sha.$ext"
        val target = dir.resolve(finalName)

        if (!target.exists()) {
            // atomar verschieben
            Files.move(tmp, target)
        } else {
            Files.deleteIfExists(tmp)
        }

        return "/images/$finalName"
    }

    private fun ensureDir(): Path =
        Paths.get(uploadDir).apply { toFile().mkdirs() }

    private fun extensionFrom(input: String?, isContentType: Boolean = false): String? =
        when {
            isContentType -> when (input?.lowercase()?.substringBefore(';')?.trim()) {
                "image/jpeg", "image/jpg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                "image/gif" -> "gif"
                "image/avif" -> "avif"
                else -> null
            }

            else -> input
                ?.substringAfterLast('/', missingDelimiterValue = input)
                ?.substringBefore('?')
                ?.substringAfterLast('.', "")
                ?.takeIf { it.isNotBlank() && it.length <= 5 }
        }
}
