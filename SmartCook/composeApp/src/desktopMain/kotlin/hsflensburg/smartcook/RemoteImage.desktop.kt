package hsflensburg.smartcook

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import hsflensburg.smartcook.client.ClientHooks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import org.jetbrains.skia.Image as SkiaImage
import hsflensburg.smartcook.utils.ImageDiskCache

@Composable
actual fun RemoteImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier,
    contentScale: ContentScale
) {

    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var failed by remember(imageUrl) { mutableStateOf(false) }
    var notified by remember(imageUrl) { mutableStateOf(false) }

    LaunchedEffect(imageUrl) {
        bitmap = null
        failed = false
        notified = false

        val url = imageUrl ?: return@LaunchedEffect
        val fullUrl = baseUrl + url

        val cached = withContext(Dispatchers.IO) { ImageDiskCache.read(fullUrl) }
        if (cached != null) {
            runCatching { SkiaImage.makeFromEncoded(cached).toComposeImageBitmap() }
                .onSuccess { bmp -> bitmap = bmp }
                .onFailure { }
        }

        val netResult = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5_000
                    readTimeout = 7_000
                }
                conn.inputStream.use { it.readBytes() }
            }
        }

        netResult.onSuccess { bytes ->
            withContext(Dispatchers.IO) { ImageDiskCache.write(fullUrl, bytes) }

            runCatching { SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap() }
                .onSuccess { bmp -> bitmap = bmp }
                .onFailure {
                    failed = true
                    if (!notified) {
                        ClientHooks.showSnackbar("Couldn’t decode image.")
                        notified = true
                    }
                }
        }.onFailure { e ->
            if (bitmap == null && cached == null) {
                val retryCached = withContext(Dispatchers.IO) { ImageDiskCache.read(fullUrl) }
                if (retryCached != null) {
                    runCatching { SkiaImage.makeFromEncoded(retryCached).toComposeImageBitmap() }
                        .onSuccess { bmp -> bitmap = bmp }
                }
            }

            failed = (bitmap == null)
            if (!notified) {
                when (e) {
                    is UnknownHostException, is ConnectException ->
                        ClientHooks.showSnackbar("Can’t reach image host. Check your connection.")
                    is SSLException ->
                        ClientHooks.showSnackbar("Secure connection failed for image.")
                    else ->
                        ClientHooks.showSnackbar("Image load failed: ${e.message ?: "unknown error"}")
                }
                notified = true
            }
        }
    }

    when {
        bitmap != null -> Image(
            bitmap = bitmap!!,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
        failed || imageUrl == null -> Box(modifier = modifier)
        else -> Box(modifier = modifier)
    }
}