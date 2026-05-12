package hsflensburg.smartcook

import org.jetbrains.compose.resources.painterResource
import smartcook.composeapp.generated.resources.Res
import smartcook.composeapp.generated.resources.ic_launcher_playstore
import androidx.compose.ui.window.Window
import androidx.compose.runtime.*
import androidx.compose.ui.window.application
import hsflensburg.smartcook.ui.theme.SmartCookTheme
import hsflensburg.smartcook.utils.NetworkMonitorDesktop

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "SmartCook",
        icon = painterResource(Res.drawable.ic_launcher_playstore)
    ) {
        val monitor = remember { NetworkMonitorDesktop() }
        val isOffline by monitor.isOffline.collectAsState(initial = true)
        DisposableEffect(Unit) { onDispose { monitor.dispose() } }

        SmartCookTheme {
            App(isOffline = isOffline)
        }
    }
}