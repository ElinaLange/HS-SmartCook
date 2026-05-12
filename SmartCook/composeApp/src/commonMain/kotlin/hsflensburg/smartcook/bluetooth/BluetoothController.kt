package hsflensburg.smartcook.bluetooth

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

expect class BluetoothController(platformContext: Any?) {
    val adapterState: StateFlow<AdapterState>
    val scannedDevices: StateFlow<List<DiscoveredDevice>>
    val bondedDevices: StateFlow<List<KnownDevice>>
    val connectionState: StateFlow<ConnectionState>
    val isScanning: StateFlow<Boolean>

    fun refreshKnown()
    fun removeFromKnown(id: String): RemoveKnownResult
    fun startScan()
    fun stopScan()
    fun connect(id: String)
    fun disconnect()

    val weight: StateFlow<WeightReading?>
    fun startWeightNotifications()
    fun stopWeightNotifications()
    fun tare()
    fun tareDevice(): Boolean
    fun writeToScale(bytes: ByteArray): Boolean
    fun resetAppTare(): Unit
    fun dispose()
}

@Composable
/** Liefert eine per-Compose rememberte Instanz (Android nutzt Context, Desktop Stub). */
expect fun rememberBluetoothController(): BluetoothController

@Composable
/** UI-Helfer: Stellt sicher, dass Berechtigungen erteilt & Bluetooth eingeschaltet ist. */
expect fun RequireBluetoothReady(content: @androidx.compose.runtime.Composable () -> Unit)
