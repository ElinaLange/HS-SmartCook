package hsflensburg.smartcook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import hsflensburg.smartcook.ui.theme.ApplySystemBars
import hsflensburg.smartcook.ui.theme.SmartCookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val monitor = remember { hsflensburg.smartcook.utils.NetworkMonitorAndroid(this) }
            val isOffline by monitor.isOffline.collectAsState(initial = true)
            DisposableEffect(Unit) { onDispose { monitor.dispose() } }

            SmartCookTheme {
                ApplySystemBars()
                App(isOffline = isOffline)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    SmartCookTheme {
        App()
    }
}