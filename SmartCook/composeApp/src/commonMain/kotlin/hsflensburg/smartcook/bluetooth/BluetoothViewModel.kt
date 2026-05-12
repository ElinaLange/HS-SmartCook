package hsflensburg.smartcook.bluetooth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.math.abs

class BluetoothViewModel(
    private val controller: BluetoothController
) : ViewModel() {
    val adapterState = controller.adapterState
    val scanned      = controller.scannedDevices
    val bonded       = controller.bondedDevices
    val connection   = controller.connectionState
    val isScanning   = controller.isScanning
    val weight       = controller.weight

    private val _isTaring = MutableStateFlow(false)
    val isTaring: StateFlow<Boolean> = _isTaring


    fun refreshKnown() = controller.refreshKnown()
    fun removeFromKnown(id: String): RemoveKnownResult = controller.removeFromKnown(id)
    fun startScan() = controller.startScan()
    fun stopScan()  = controller.stopScan()
    fun connect(id: String) = controller.connect(id)
    fun disconnect() = controller.disconnect()

    fun tare() = controller.tare()
    fun startWeightNotifications() = controller.startWeightNotifications()
    fun stopWeightNotifications()  = controller.stopWeightNotifications()

    fun tareHardware(onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { controller.tareDevice() }
            onDone(ok)
        }
    }

    fun tareSmart(onResult: (Boolean, Boolean) -> Unit = { _, _ -> }) {
        if (_isTaring.value) return
        _isTaring.value = true
        viewModelScope.launch {
            var usedHardware = false
            var success = false
            try {
                val variants = listOf(
                    "T\r\n", "T\n", "T",
                    "ZERO\r\n", "Z\r\n"
                ).map { it.toByteArray(Charsets.UTF_8) }

                for (cmd in variants) {
                    val wrote = withContext(Dispatchers.IO) { controller.writeToScale(cmd) }
                    delay(150)

                    val zeroReached = withTimeoutOrNull(1500) {
                        weight
                            .filter { it != null }
                            .map { abs(it!!.grams) }
                            .first { it < 0.3 }
                    } != null

                    if (wrote && zeroReached) {
                        controller.resetAppTare()
                        usedHardware = true
                        success = true
                        break
                    }
                }

                if (!success) {
                    controller.tare()
                    usedHardware = false
                    success = true
                }
            } finally {
                _isTaring.value = false
                onResult(success, usedHardware)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        controller.dispose()
    }

}
