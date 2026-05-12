package hsflensburg.smartcook

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun FilePicker(onPicked: (String?) -> Unit) {
    val ctx = LocalContext.current

    // 1) Neuer Foto-Picker (Galerie/Photos)
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPicked(uri.toString()) else onPicked(null)
    }

    // 2) Fallback: alter Picker (öffnet Dateien/„Dokumente“)
    val fallbackPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        onPicked(uri?.toString())
    }

    LaunchedEffect(Unit) {
        if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(ctx)) {
            photoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } else {
            // Geräte ohne Foto-Picker → Fallback
            fallbackPicker.launch("image/*")
        }
    }
}

actual val IS_ANDROID: Boolean = true