package hsflensburg.smartcook

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage


@Composable
actual fun RemoteImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier,
    contentScale: ContentScale
) {
    if (imageUrl != null) {
        AsyncImage(
            model = baseUrl + imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            onError = { e -> Log.e("IMG", "load fail", e.result.throwable) },
            onSuccess = { Log.d("IMG", "ok: ${it.result.request.data}") }
        )
    }
}