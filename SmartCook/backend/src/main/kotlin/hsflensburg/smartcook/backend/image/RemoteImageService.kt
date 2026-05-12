package hsflensburg.smartcook.backend.image

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.net.InetAddress
import java.util.concurrent.TimeUnit

@Service
class RemoteImageService(
    private val storage: ImageStorageService,
    @Value("\${app.images.allowedTypes:image/jpeg,image/png,image/webp,image/gif,image/avif}")
    private val allowedTypesCsv: String
) {
    private val allowedTypes = allowedTypesCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
    private val maxBytes = 20L * 1024 * 1024

    private val imageClient: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .retryOnConnectionFailure(false)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    fun downloadAndStore(url: String, referer: String? = null): String? {
        if (!url.startsWith("http")) return null
        if (isPrivateAddress(url)) {
            println("RemoteImageService: blocked private address for $url")
            return null
        }

        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "SmartCookCrawler/1.0 (+https://smartcook.local)")
            .header("Accept", "image/*")
            .apply { if (referer != null) header("Referer", referer) }
            .build()

        return try {
            imageClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    println("RemoteImageService: HTTP ${resp.code} for $url")
                    return null
                }

                val ct = resp.header("Content-Type")?.substringBefore(';')?.trim()
                val filenameHint = guessFilename(url)
                val extAllowed = filenameHint?.substringAfterLast('.', "")?.lowercase().let { ext ->
                    when (ext) {
                        "jpg", "jpeg" -> "image/jpeg"
                        "png" -> "image/png"
                        "webp" -> "image/webp"
                        "gif" -> "image/gif"
                        "avif" -> "image/avif"
                        else -> null
                    }
                }

                val typeOk = when {
                    ct != null && ct in allowedTypes -> true
                    ct.isNullOrBlank() && extAllowed != null -> true
                    else -> false
                }
                if (!typeOk) {
                    println("RemoteImageService: rejected content-type=$ct, filename=$filenameHint for $url")
                    return null
                }

                val body = resp.body ?: return null
                val len = body.contentLength()
                if (len > 0 && len > maxBytes) {
                    println("RemoteImageService: too large ($len) for $url")
                    return null
                }

                body.byteStream().use { stream ->
                    return storage.storeStream(
                        stream,
                        filenameHint = filenameHint,
                        contentType = ct ?: extAllowed,
                        maxBytes = maxBytes
                    )
                }
            }
        } catch (t: Exception) {
            println("RemoteImageService: download failed for $url: ${t.message}")
            null
        }
    }

//    fun downloadAndStore(url: String, client: OkHttpClient): String? {
//        if (!url.startsWith("http")) return null
//        if (isPrivateAddress(url)) return null  // SSRF-Schutz
//
//        val req = Request.Builder()
//            .url(url)
//            .header("User-Agent", "SmartCookCrawler/1.0 (+https://smartcook.local)")
//            .header("Accept", "image/*")
//            .build()
//
//        client.newCall(req).execute().use { resp ->
//            if (!resp.isSuccessful) return null
//
//            val ct = resp.header("Content-Type")?.substringBefore(';')?.trim()
//            if (ct != null && ct !in allowedTypes) return null
//
//            val body = resp.body ?: return null
//            val len = body.contentLength()
//            if (len > 0 && len > maxBytes) return null
//
//            val filenameHint = guessFilename(url)
//            body.byteStream().use { stream ->
//                return storage.storeStream(stream, filenameHint = filenameHint, contentType = ct, maxBytes = maxBytes)
//            }
//        }
//    }

    private fun guessFilename(url: String): String? =
        url.substringAfterLast('/').substringBefore('?').takeIf { it.contains('.') }

    private fun isPrivateAddress(url: String): Boolean {
        return try {
            val host = url.toHttpUrl().host
            val addrs = InetAddress.getAllByName(host)
            addrs.any {
                it.isAnyLocalAddress || it.isLoopbackAddress || it.isSiteLocalAddress ||
                        it.hostAddress.startsWith("169.254.") // link-local
            }
        } catch (_: Exception) {
            true
        }
    }
}
