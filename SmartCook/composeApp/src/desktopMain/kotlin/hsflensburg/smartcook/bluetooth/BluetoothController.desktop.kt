package hsflensburg.smartcook.bluetooth


import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

actual class BluetoothController actual constructor(platformContext: Any?) {
    init { println(">>> Desktop BluetoothController stub ACTIVE") }
    private val _adapterState = MutableStateFlow(AdapterState.NOT_SUPPORTED)
    actual val adapterState: StateFlow<AdapterState> = _adapterState.asStateFlow()

    private val _scannedDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    actual val scannedDevices: StateFlow<List<DiscoveredDevice>> = _scannedDevices.asStateFlow()

    private val _bondedDevices = MutableStateFlow<List<KnownDevice>>(emptyList())
    actual val bondedDevices: StateFlow<List<KnownDevice>> = _bondedDevices.asStateFlow()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    actual val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    actual val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _weight = MutableStateFlow<WeightReading?>(null)
    actual val weight: StateFlow<WeightReading?> = _weight.asStateFlow()

    // No-Op-Implementierungen
    actual fun startScan() { _isScanning.value = true }
    actual fun stopScan() { _isScanning.value = false }
    actual fun connect(id: String) { _connectionState.value = ConnectionState.Disconnected }
    actual fun disconnect() { _connectionState.value = ConnectionState.Disconnected }
    actual fun refreshKnown() { /* no-op */ }

    actual fun removeFromKnown(id: String): RemoveKnownResult = RemoveKnownResult.NOT_FOUND

    actual fun startWeightNotifications() { /* no-op */ }
    actual fun stopWeightNotifications() { /* no-op */ }
    actual fun tare() { /* no-op */ }
    actual fun tareDevice(): Boolean = false
    actual fun writeToScale(bytes: ByteArray): Boolean = false
    actual fun resetAppTare() { /* no-op */ }
    actual fun dispose() { /* no-op */ }
}