import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable

@Composable
actual fun getContext(): Any {
    return LocalContext.current
}

actual fun saveNotificationShown(value: Boolean, context: Any) {
    val appContext = context as Context
    val sharedPreferences = appContext.getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
    sharedPreferences.edit().putBoolean("notificationsShown", value).apply()
    println("Notification status saved: $value")
}

actual fun getNotificationShown(context: Any): Boolean {
    val appContext = context as Context
    val sharedPreferences = appContext.getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
    return sharedPreferences.getBoolean("notificationsShown", false).also {
        println("Notification status loaded: $it")
    }
}
