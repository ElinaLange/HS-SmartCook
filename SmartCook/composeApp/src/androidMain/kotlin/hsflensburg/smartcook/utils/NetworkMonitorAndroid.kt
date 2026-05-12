package hsflensburg.smartcook.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NetworkMonitorAndroid(context: Context) {
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _isOffline = MutableStateFlow(true)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()

    private val networks: MutableMap<Network, NetworkCapabilities> = mutableMapOf()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            cm.getNetworkCapabilities(network)?.let { caps ->
                synchronized(networks) { networks[network] = caps }
            }
            emitDebounced()
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            synchronized(networks) { networks[network] = caps }
            emitDebounced()
        }

        override fun onLost(network: Network) {
            synchronized(networks) { networks.remove(network) }
            emitDebounced()
        }

        override fun onUnavailable() {
            emitDebounced()
        }
    }

    init {
        cm.activeNetwork?.let { n ->
            cm.getNetworkCapabilities(n)?.let { caps ->
                synchronized(networks) { networks[n] = caps }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            cm.registerDefaultNetworkCallback(callback)
        } else {
            val req = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, callback)
        }

        emitNow()
    }

    private var pendingJob: Job? = null
    private fun emitDebounced() {
        pendingJob?.cancel()
        pendingJob = scope.launch {
            delay(300)
            emitNow()
        }
    }

    private fun emitNow() {
        val online = synchronized(networks) {
            networks.values.any { caps ->
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
        }
        _isOffline.value = !online
    }

    fun dispose() {
        runCatching { cm.unregisterNetworkCallback(callback) }
        scope.cancel()
    }
}
