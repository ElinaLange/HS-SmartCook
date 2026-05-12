package hsflensburg.smartcook

import androidx.compose.runtime.*
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter

@Composable
actual fun FilePicker(onPicked: (String?) -> Unit) {
    LaunchedEffect(Unit) {
        val parent = Frame()
        try {
            val fd = FileDialog(parent, "Select image", FileDialog.LOAD).apply {
                // Nur Bilder anzeigen (Hinweis: auf macOS kann der Filter vom System ignoriert werden)
                filenameFilter = FilenameFilter { _, name ->
                    val n = name.lowercase()
                    n.endsWith(".jpg") || n.endsWith(".jpeg") ||
                            n.endsWith(".png") || n.endsWith(".webp") || n.endsWith(".gif")
                }
                isMultipleMode = false
            }

            fd.isVisible = true

            val picked: String? = fd.files.firstOrNull()?.absolutePath
                ?: run {
                    val f = fd.file; val d = fd.directory
                    if (f != null && d != null) File(d, f).absolutePath else null
                }

            onPicked(picked)
        } finally {
            parent.dispose()
        }
    }
}

actual val IS_ANDROID: Boolean = false