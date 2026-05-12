package hsflensburg.smartcook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect

@Composable actual fun ApplySystemBars() {
    val sysUi = com.google.accompanist.systemuicontroller.rememberSystemUiController()
    val bg = androidx.compose.material3.MaterialTheme.colorScheme.background
    val darkIcons = !isSystemInDarkTheme()
    SideEffect { sysUi.setSystemBarsColor(bg, darkIcons = darkIcons) }
}
