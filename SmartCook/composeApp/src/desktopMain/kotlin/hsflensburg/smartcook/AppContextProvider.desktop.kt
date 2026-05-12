import androidx.compose.runtime.Composable
import java.io.File

@Composable
actual fun getContext(): Any {
    return Unit
}

actual fun saveNotificationShown(value: Boolean, context: Any) {
    try {
        val file = File("notifications.txt")
        file.writeText(value.toString())
        println("Notification status saved: $value")
    } catch (e: Exception) {
        println("Error saving notification status: ${e.message}")
    }
}

actual fun getNotificationShown(context: Any): Boolean {
    return try {
        val file = File("notifications.txt")
        if (file.exists()) {
            file.readText().toBoolean()
        } else {
            false
        }
    } catch (e: Exception) {
        println("Error reading notification status: ${e.message}")
        false
    }
}
