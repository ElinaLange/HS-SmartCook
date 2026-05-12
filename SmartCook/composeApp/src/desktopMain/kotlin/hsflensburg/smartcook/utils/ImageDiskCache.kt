package hsflensburg.smartcook.utils

import java.io.File
import java.nio.file.Paths
import java.security.MessageDigest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

object ImageDiskCache {
    private val cacheDir: File by lazy {
        val dir = Paths.get(System.getProperty("user.home"), ".smartcook", "image-cache").toFile()
        dir.mkdirs(); dir
    }

    var ttl: Duration = 30.days
    var sizeLimitBytes: Long = 250L * 1024 * 1024

    private fun sha256(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun fileFor(url: String) = File(cacheDir, sha256(url) + ".bin")

    fun read(url: String): ByteArray? {
        val f = fileFor(url)
        if (!f.exists() || f.length() == 0L) return null
        val ageMs = System.currentTimeMillis() - f.lastModified()
        if (ageMs > ttl.inWholeMilliseconds) return null
        return runCatching { f.readBytes() }.getOrNull()
    }

    fun write(url: String, bytes: ByteArray) {
        val f = fileFor(url)
        runCatching { f.writeBytes(bytes) }
        runCatching { cleanupIfTooLarge() }
    }

    private fun cleanupIfTooLarge() {
        val files = cacheDir.listFiles()?.filter { it.isFile } ?: return
        val total = files.sumOf { it.length() }
        if (total <= sizeLimitBytes) return

        files.sortedBy { it.lastModified() }
            .fold(total to 0L) { acc, file ->
                val (running, _) = acc
                if (running <= sizeLimitBytes) return
                runCatching { file.delete() }
                (running - file.length()) to 0L
            }
    }
}
