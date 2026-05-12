package hsflensburg.smartcook.utils

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.time.Duration.Companion.seconds

class NetworkMonitorDesktop(
    private val probeHost: String = "1.1.1.1",
    private val probePort: Int = 53,
    private val timeoutMs: Int = 1500
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _isOffline = MutableStateFlow(true)
    val isOffline: StateFlow<Boolean> = _isOffline

    init {
        scope.launch {
            while (isActive) {
                val online = probeOnce()
                _isOffline.value = !online
                delay(3.seconds)
            }
        }
    }

    private fun probeOnce(): Boolean {
        return try {
            Socket().use { s ->
                s.connect(InetSocketAddress(probeHost, probePort), timeoutMs)
                true
            }
        } catch (e: IOException) {
            false
        }
    }

    fun dispose() { scope.cancel() }
}