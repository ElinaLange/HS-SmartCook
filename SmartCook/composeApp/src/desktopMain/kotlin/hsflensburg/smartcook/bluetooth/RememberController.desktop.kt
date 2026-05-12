package hsflensburg.smartcook.bluetooth

import androidx.compose.runtime.Composable

@Composable
/** Liefert eine per-Compose rememberte Instanz (Android nutzt Context, Desktop Stub). */
actual fun rememberBluetoothController(): BluetoothController {
    return BluetoothController(null)
}

@Composable
/** UI-Helfer: Stellt sicher, dass Berechtigungen erteilt & Bluetooth eingeschaltet ist. */
actual fun RequireBluetoothReady(content: @Composable () -> Unit) {
}