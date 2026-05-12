package hsflensburg.smartcook.utils

import android.net.Uri as AndroidUri

actual object Uri {
    actual fun decode(encoded: String): String =
        AndroidUri.decode(encoded)

    actual fun encode(decoded: String): String =
        AndroidUri.encode(decoded)
}