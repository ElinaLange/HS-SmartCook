package hsflensburg.smartcook.bluetooth

data class DiscoveredDevice(
    val id: String,              // MAC oder deviceId
    val name: String? = null,
    val rssi: Int? = null
)

data class KnownDevice(
    val id: String,
    val name: String? = null,
    val isSystemBonded: Boolean = false
)

enum class AdapterState { ON, OFF, NOT_SUPPORTED }

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    data class Connecting(val id: String) : ConnectionState()
    data class Connected(val id: String) : ConnectionState()
    data class Failed(val id: String?, val reason: String) : ConnectionState()
}

enum class RemoveKnownResult {
    REMOVED,
    SYSTEM_BONDED,
    NOT_FOUND
}

enum class WeightUnit { G, KG, LB, OZ }

data class WeightReading(
    val grams: Double,
    val unit: WeightUnit,
    val stable: Boolean = false,
)
