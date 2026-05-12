import androidx.compose.runtime.Composable

@Composable
expect fun getContext(): Any
expect fun saveNotificationShown(value: Boolean, context: Any)
expect fun getNotificationShown(context: Any): Boolean