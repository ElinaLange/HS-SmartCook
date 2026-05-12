package hsflensburg.smartcook.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.*
import java.util.UUID
import android.util.Log
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.os.Build

@SuppressLint("MissingPermission")
actual class BluetoothController actual constructor(platformContext: Any?) {

    private val context = platformContext as Context

    private val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter: BluetoothAdapter? get() = manager.adapter
    private val leScanner: BluetoothLeScanner? get() = adapter?.bluetoothLeScanner

    private val prefs = context.getSharedPreferences("bluetooth_prefs", Context.MODE_PRIVATE)
    private val PREF_KEY = "known_devices"

    private var tareOffsetGrams = 0.0

    private fun loadKnown(): MutableSet<KnownDevice> =
        prefs.getStringSet(PREF_KEY, emptySet())!!
            .mapNotNull { it.split("|", limit = 2).let { parts ->
                val id = parts.getOrNull(0) ?: return@mapNotNull null
                val name = parts.getOrNull(1)
                KnownDevice(id, if (name.isNullOrBlank()) null else name)
            } }.toMutableSet()

    private fun saveKnown(devs: Set<KnownDevice>) {
        val asStrings = devs.map { "${it.id}|${it.name ?: ""}" }.toSet()
        prefs.edit().putStringSet(PREF_KEY, asStrings).apply()
    }

    private val knownManual: MutableSet<KnownDevice> = loadKnown()

    private fun mergedKnown(): List<KnownDevice> {
        val sysBonded = adapter?.bondedDevices?.map { KnownDevice(it.address, it.name) } ?: emptyList()
        return (sysBonded + knownManual).distinctBy { it.id }
    }

    private val _adapterState = MutableStateFlow(
        when {
            adapter == null -> AdapterState.NOT_SUPPORTED
            adapter?.isEnabled == true -> AdapterState.ON
            else -> AdapterState.OFF
        }
    )
    actual val adapterState: StateFlow<AdapterState> = _adapterState.asStateFlow()

    private val _scanned = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    actual val scannedDevices: StateFlow<List<DiscoveredDevice>> = _scanned.asStateFlow()

    private val _bonded = MutableStateFlow<List<KnownDevice>>(emptyList())
    actual val bondedDevices: StateFlow<List<KnownDevice>> = _bonded.asStateFlow()

    private val _connection = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    actual val connectionState: StateFlow<ConnectionState> = _connection.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    actual val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _weight = MutableStateFlow<WeightReading?>(null)
    actual val weight: StateFlow<WeightReading?> = _weight.asStateFlow()

    private enum class ScaleProtocol { WSS, UART_FFE1, FFF0_FFF4, UNKNOWN }

    private var protocol: ScaleProtocol = ScaleProtocol.UNKNOWN
    private var weightChar: BluetoothGattCharacteristic? = null
    private var uartWriteChar: BluetoothGattCharacteristic? = null
    private var notifyEnabled = false

    // GATT UUIDs (Standard WSS)
    private val UUID_WSS: UUID = UUID.fromString("0000181D-0000-1000-8000-00805f9b34fb")
    private val UUID_WEIGHT_MEAS: UUID = UUID.fromString("00002A9D-0000-1000-8000-00805f9b34fb")
    private val UUID_CCCD: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    private val UUID_FFE0 = UUID.fromString("0000FFE0-0000-1000-8000-00805F9B34FB")
    private val UUID_FFE1 = UUID.fromString("0000FFE1-0000-1000-8000-00805F9B34FB")
    private val UUID_FFF0 = UUID.fromString("0000FFF0-0000-1000-8000-00805F9B34FB")
    private val UUID_FFF4 = UUID.fromString("0000FFF4-0000-1000-8000-00805F9B34FB")


    private var gatt: BluetoothGatt? = null
    private val seen = LinkedHashMap<String, DiscoveredDevice>()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var connectTimeoutJob: Job? = null

    @Suppress("DEPRECATION")
    private fun writeCccd(gatt: BluetoothGatt, cccd: BluetoothGattDescriptor, value: ByteArray): Boolean {
        return if (Build.VERSION.SDK_INT >= 33) {
            // 0 == SUCCESS
            val rc = gatt.writeDescriptor(cccd, value)
            rc == 0
        } else {
            cccd.value = value
            gatt.writeDescriptor(cccd)
        }
    }

    @Suppress("DEPRECATION")
    private fun writeChar(
        gatt: BluetoothGatt,
        ch: BluetoothGattCharacteristic,
        value: ByteArray,
        writeType: Int
    ): Boolean {
        return if (Build.VERSION.SDK_INT >= 33) {
            val rc = gatt.writeCharacteristic(ch, value, writeType)
            rc == 0
        } else {
            ch.writeType = writeType
            ch.value = value
            gatt.writeCharacteristic(ch)
        }
    }

    private fun enableNotifications(gatt: BluetoothGatt, ch: BluetoothGattCharacteristic): Boolean {
        val props = ch.properties
        val supportsIndicate = (props and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
        val ok1 = gatt.setCharacteristicNotification(ch, true)
        val cccd = ch.getDescriptor(UUID_CCCD) ?: return ok1
        val value = if (supportsIndicate)
            BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
        else
            BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE

        val ok2 = writeCccd(gatt, cccd, value)
        notifyEnabled = ok1 && ok2
        return notifyEnabled
    }

    private fun disableNotifications(gatt: BluetoothGatt, ch: BluetoothGattCharacteristic) {
        runCatching {
            gatt.setCharacteristicNotification(ch, false)
            ch.getDescriptor(UUID_CCCD)?.let { cccd ->
                writeCccd(gatt, cccd, BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE)
            }
        }
        notifyEnabled = false
    }

    private fun gattErrorMessage(status: Int): String = when (status) {
        BluetoothGatt.GATT_FAILURE -> "General GATT failure"
        133 -> "GATT error (133) – device unreachable"
        257 -> "Device unreachable (257)"
        else -> "Error code $status"
    }

    // --- SFLOAT (IEEE-11073 16-bit) -> Double
    private fun parseSFloat(b0: Int, b1: Int): Double {
        // 16-bit: 12-bit Mantisse, 4-bit Exponent (Base-10), Little Endian
        val raw = (b1 shl 8) or b0
        val mantissa = (raw and 0x0FFF).let { if (it and 0x0800 != 0) it or -0x1000 else it } // sign-extend 12-bit
        val exponent = (raw shr 12).let { if (it and 0x0008 != 0) it or -0x10 else it }       // sign-extend 4-bit
        return mantissa * Math.pow(10.0, exponent.toDouble())
    }

    private fun parseWeightMeasurement(bytes: ByteArray): WeightReading? {
        if (bytes.isEmpty()) return null
        val flags = bytes[0].toInt() and 0xFF
        val isSiUnit = (flags and 0x01) == 0 // 0: SI(kg), 1: Imperial(lb)
        // Weight SFLOAT at bytes[1..2] (little endian)
        if (bytes.size < 3) return null
        val sfloat = parseSFloat(bytes[1].toInt() and 0xFF, bytes[2].toInt() and 0xFF)
        return if (isSiUnit) {
            // kg -> g
            WeightReading(grams = sfloat * 1000.0, unit = WeightUnit.KG)
        } else {
            // lb -> g
            WeightReading(grams = sfloat * 453.59237, unit = WeightUnit.LB)
        }
    }

    private fun refreshKnownList() {
        _bonded.value = mergedKnown()
    }

    private val callback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val id = result.device.address ?: return
            seen[id] = DiscoveredDevice(
                id = id,
                name = result.device.name ?: result.scanRecord?.deviceName,
                rssi = result.rssi
            )
            _scanned.value = seen.values.toList()
        }
        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            results.forEach { onScanResult(ScanSettings.CALLBACK_TYPE_ALL_MATCHES, it) }
        }
        override fun onScanFailed(errorCode: Int) { }
    }

    actual fun refreshKnown() {
        refreshKnownList()
    }

    actual fun removeFromKnown(id: String): RemoveKnownResult {
        val isSystem = adapter?.bondedDevices?.any { it.address == id } == true
        if (isSystem) return RemoveKnownResult.SYSTEM_BONDED

        val removed = knownManual.removeIf { it.id == id }
        return if (removed) {
            saveKnown(knownManual)
            refreshKnownList()
            RemoveKnownResult.REMOVED
        } else {
            RemoveKnownResult.NOT_FOUND
        }
    }


    actual fun startScan() {
        if (adapter == null || adapter?.isEnabled != true) {
            _adapterState.value = if (adapter == null) AdapterState.NOT_SUPPORTED else AdapterState.OFF
            _isScanning.value = false
            return
        }
        _bonded.value = adapter!!.bondedDevices.map { KnownDevice(it.address, it.name) }
        seen.clear()
        refreshKnownList()
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        leScanner?.startScan(emptyList(), settings, callback)
        _isScanning.value = true
    }

    actual fun stopScan() {
        leScanner?.stopScan(callback)
        _isScanning.value = false
    }

    actual fun connect(id: String) {
        val device = adapter?.getRemoteDevice(id) ?: run {
            _connection.value = ConnectionState.Failed(id, "Device not found")
            return
        }

        _connection.value = ConnectionState.Connecting(id)
        gatt?.disconnect()
        gatt?.close()
        gatt = null
        tareOffsetGrams = 0.0
        weightChar = null
        _weight.value = null
        notifyEnabled = false

        val targetId = id
        gatt = device.connectGatt(context, false, object : BluetoothGattCallback() {

            override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
                when (newState) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        connectTimeoutJob?.cancel()
                        _connection.value = ConnectionState.Connected(targetId)
                        g.discoverServices()

                        val entry = KnownDevice(targetId, device.name)
                        if (knownManual.none { it.id == targetId } &&
                            _bonded.value.none { it.id == targetId }) {
                            knownManual.add(entry)
                            saveKnown(knownManual)
                            refreshKnownList()
                        }
                    }
                    BluetoothProfile.STATE_DISCONNECTED -> {
                        connectTimeoutJob?.cancel()
                        // Wenn status != SUCCESS, war’s ein Fehler → Failed melden
                        if (status != BluetoothGatt.GATT_SUCCESS &&
                            (connectionState.value is ConnectionState.Connecting ||
                                    connectionState.value is ConnectionState.Connected)) {
                            _connection.value = ConnectionState.Failed(targetId, gattErrorMessage(status))
                        } else {
                            _connection.value = ConnectionState.Disconnected
                        }
                        weightChar?.let { disableNotifications(g, it) }
                        weightChar = null
                        tareOffsetGrams = 0.0
                        _weight.value = null
                        g.close()
                    }
                }
            }


            override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) return

                // Reset Auswahl
                protocol = ScaleProtocol.UNKNOWN
                weightChar = null
                uartWriteChar = null

                // 1) Standard: Weight Scale Service (WSS)
                g.getService(UUID_WSS)?.getCharacteristic(UUID_WEIGHT_MEAS)?.let { ch ->
                    val canNotifyOrIndicate =
                        (ch.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                                (ch.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
                    if (canNotifyOrIndicate) {
                        protocol = ScaleProtocol.WSS
                        weightChar = ch
                        enableNotifications(g, ch)
                        Log.d("SmartCookBLE", "Protocol=WSS, subscribed to 0x2A9D")
                        return
                    }
                }

                // 2) UART-artig: FFE0/FFE1 (viele Kaffee-/Küchenwaagen senden ASCII)
                g.getService(UUID_FFE0)?.let { svc ->
                    val notify = svc.getCharacteristic(UUID_FFE1)
                    val canNotifyOrIndicate =
                        (notify.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                                (notify.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
                    if (notify != null && canNotifyOrIndicate) {
                        protocol = ScaleProtocol.UART_FFE1
                        weightChar = notify
                        enableNotifications(g, notify)
                        // optionale Write-Char merken (für späteres Hardware-Tare)
                        uartWriteChar = svc.characteristics.firstOrNull {
                            (it.properties and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0
                        }
                        Log.d("SmartCookBLE", "Protocol=UART_FFE1, subscribed to FFE1")
                        return
                    }
                }

                // 3) FFFx-Profil: FFF0/FFF4 (häufig binär, z. B. Gramm*10, LE)
                g.getService(UUID_FFF0)?.let { svc ->
                    val notify = svc.getCharacteristic(UUID_FFF4)
                    val canNotifyOrIndicate =
                        (notify.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                                (notify.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
                    if (notify != null &&
                        canNotifyOrIndicate) {
                        protocol = ScaleProtocol.FFF0_FFF4
                        weightChar = notify
                        enableNotifications(g, notify)
                        uartWriteChar = svc.characteristics.firstOrNull {
                            (it.properties and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0
                        }
                        Log.d("SmartCookBLE", "Protocol=FFF0_FFF4, subscribed to FFF4")
                        return
                    }
                }

                // 4) Fallback: alle NOTIFY-Chars abonnieren (Debug-Hilfe)
                val anyNotify = g.services
                    .flatMap { it.characteristics }
                    .filter {
                        (it.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                                (it.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
                    }

                anyNotify.forEach { enableNotifications(g, it) }
                protocol = ScaleProtocol.UNKNOWN
                Log.d("SmartCookBLE", "Protocol=UNKNOWN, subscribed to ${anyNotify.size} NOTIFY chars for debug")
            }


            override fun onCharacteristicChanged(g: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
                val value = characteristic.value ?: return

                when (protocol) {
                    ScaleProtocol.WSS -> {
                        if (characteristic.uuid == UUID_WEIGHT_MEAS) {
                            parseWeightMeasurement(value)?.let { reading ->
                                val net = reading.copy(grams = reading.grams - tareOffsetGrams)
                                _weight.value = net
                            }
                        }
                    }
                    ScaleProtocol.UART_FFE1 -> {
                        // oft ASCII
                        val grams = parseAsciiGrams(value)
                        if (grams != null) {
                            val net = grams - tareOffsetGrams
                            val display = if (kotlin.math.abs(net) < 0.3) 0.0 else net
                            _weight.value = WeightReading(grams = display, unit = WeightUnit.G)
                        } else {
                            Log.d("SmartCookBLE", "UART bytes: ${bytesToHex(value)}")
                        }
                    }
                    ScaleProtocol.FFF0_FFF4 -> {
                        val grams = parseFFFxBinary(value)
                        if (grams != null) {
                            _weight.value = WeightReading(grams = grams - tareOffsetGrams, unit = WeightUnit.G)
                        } else {
                            Log.d("SmartCookBLE", "FFFx bytes: ${bytesToHex(value)}")
                        }
                    }
                    ScaleProtocol.UNKNOWN -> {
                        // Debug: alles loggen, und WSS trotzdem versuchen
                        if (characteristic.uuid == UUID_WEIGHT_MEAS) {
                            parseWeightMeasurement(value)?.let {
                                val net = it.copy(grams = it.grams - tareOffsetGrams)
                                _weight.value = net
                            }
                        } else {
                            // Versuche ASCII, sonst hex loggen
                            val grams = parseAsciiGrams(value)
                            if (grams != null) {
                                val net = grams - tareOffsetGrams
                                val display = if (kotlin.math.abs(net) < 0.3) 0.0 else net
                                _weight.value = WeightReading(grams = display, unit = WeightUnit.G)
                            } else {
                                Log.d("SmartCookBLE", "Notify ${characteristic.uuid}: ${bytesToHex(value)}")
                            }
                        }
                    }
                }
            }
        })


        connectTimeoutJob?.cancel()
        connectTimeoutJob = scope.launch {
            delay(7_000)
            val st = connectionState.value
            if (st is ConnectionState.Connecting && st.id == targetId) {
                try {
                    gatt?.disconnect()
                    gatt?.close()
                } catch (_: Exception) {}
                gatt = null
                _connection.value = ConnectionState.Failed(targetId, "Device unreachable (Timeout)")
            }
        }
    }

    private fun discoverScaleProtocol(g: BluetoothGatt) {
        protocol = ScaleProtocol.UNKNOWN
        weightChar = null
        uartWriteChar = null

        // 1) Standard: Weight Scale Service
        g.getService(UUID_WSS)?.getCharacteristic(UUID_WEIGHT_MEAS)?.let { ch ->
            val canNotifyOrIndicate =
                (ch.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                        (ch.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
            if (canNotifyOrIndicate) {
                protocol = ScaleProtocol.WSS
                weightChar = ch
                enableNotifications(g, ch)
                Log.d("SmartCookBLE", "Protocol=WSS, subscribed to 0x2A9D")
                return
            }
        }

        // 2) UART-ähnlich (HM-10): FFE0/FFE1 (ASCII-Gewichte)
        g.getService(UUID_FFE0)?.let { svc ->
            val notify = svc.getCharacteristic(UUID_FFE1)
            if (notify != null && notify.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0 || (BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0) {
                protocol = ScaleProtocol.UART_FFE1
                weightChar = notify
                enableNotifications(g, notify)
                uartWriteChar = svc.characteristics.firstOrNull {
                    val p = it.properties
                    (p and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ||
                            (p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
                } ?: notify
                // optional: write-char ist oft ebenfalls FFE1 oder weitere FFE*-Chars am selben Service
                svc.characteristics.firstOrNull {
                    it.properties and BluetoothGattCharacteristic.PROPERTY_WRITE != 0
                }?.let { uartWriteChar = it }
                Log.d("SmartCookBLE", "Protocol=UART_FFE1, subscribed to FFE1")
                return
            }
        }

        // 3) FFFx-Profil: FFF0/FFF4 (binär, häufig Gramm*10, LE)
        g.getService(UUID_FFF0)?.let { svc ->
            val notify = svc.getCharacteristic(UUID_FFF4)
            val canNotifyOrIndicate =
                (notify.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                        (notify.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
            if (notify != null &&
                canNotifyOrIndicate) {
                protocol = ScaleProtocol.FFF0_FFF4
                weightChar = notify
                enableNotifications(g, notify)
                uartWriteChar = svc.characteristics.firstOrNull {
                    val p = it.properties
                    (p and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ||
                            (p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
                } ?: notify
                // optional write-char suchen
                svc.characteristics.firstOrNull {
                    it.properties and BluetoothGattCharacteristic.PROPERTY_WRITE != 0
                }?.let { uartWriteChar = it }
                Log.d("SmartCookBLE", "Protocol=FFF0_FFF4, subscribed to FFF4")
                return
            }
        }

        // 4) Fallback: ALLE Notify-Chars abonnieren (Debug)
        val any = g.services
            .flatMap { it.characteristics }
            .filter { it.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0 }

        any.forEach { enableNotifications(g, it) }
        protocol = ScaleProtocol.UNKNOWN
        Log.d("SmartCookBLE", "Protocol=UNKNOWN, subscribed to ${any.size} NOTIFY chars for debug")
    }


    actual fun startWeightNotifications() {
        gatt?.let { g ->
            weightChar?.let { if (!notifyEnabled) enableNotifications(g, it) }
        }
    }

    actual fun stopWeightNotifications() {
        gatt?.let { g ->
            weightChar?.let { disableNotifications(g, it) }
        }
        _weight.value = null
    }

    actual fun disconnect() {
        gatt?.disconnect()
        gatt?.close()
        gatt = null
        tareOffsetGrams = 0.0
        _weight.value = null
        _connection.value = ConnectionState.Disconnected
    }

    actual fun tareDevice(): Boolean {
        val g = gatt ?: return false
        val ch = uartWriteChar ?: weightChar ?: return false

        // Schreib-Typ passend setzen
        val writeType =
            if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0)
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            else
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT

        // Kandidaten (häufige Kommandos bei UART-basierten Scales)
        val candidates = listOf(
            "T\r\n", "T\n", "T",
            "tare\r\n", "tare\n", "tare",
            "ZERO\r\n", "ZERO\n", "ZERO"
        ).map { it.toByteArray(Charsets.UTF_8) }

        for (cmd in candidates) {
            ch.value = cmd
            val ok = writeChar(g, ch, cmd, writeType)
            Log.d("SmartCookBLE", "tareDevice write ${bytesToHex(cmd)} to ${ch.uuid}, ok=$ok")
            if (ok) return true
        }
        return false
    }


    actual fun tare() {
        _weight.value?.let { cur ->
            tareOffsetGrams += cur.grams
            _weight.value = cur.copy(grams = 0.0)
        }
    }

    actual fun writeToScale(bytes: ByteArray): Boolean {
        val g = gatt ?: return false
        val ch = uartWriteChar ?: weightChar ?: return false
        val writeType =
            if ((ch.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0)
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            else
                BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        val ok = writeChar(g, ch, bytes, writeType)
        Log.d("SmartCookBLE", "writeToScale ${bytesToHex(bytes)} to ${ch.uuid}, ok=$ok")
        return ok
    }

    actual fun resetAppTare() {
        // setzt den lokalen Offset auf 0, damit nach echtem Geräte-Tare nichts gestapelt wird
        tareOffsetGrams = 0.0
    }


    private fun bytesToHex(b: ByteArray) = b.joinToString(" ") { String.format("%02X", it) }

    private fun parseAsciiWeight(bytes: ByteArray): Double? {
        // Beispiel: "+12.3 g", "12.3g", "-0.5", "  10 "
        val s = try { String(bytes, Charsets.UTF_8).trim() } catch (_: Exception) { return null }
        // Erst Zahlen inkl. Dezimalpunkt & Vorzeichen finden
        val m = Regex("[-+]?\\d+(?:[\\.,]\\d+)?").find(s) ?: return null
        val num = m.value.replace(',', '.')
        return num.toDoubleOrNull()
    }

    private var asciiScaleFactor: Double? = null

    private fun parseAsciiGrams(bytes: ByteArray): Double? {
        // Beispielpayloads: "9.88 g", "988", "+12.3g", "-05", "0.012 kg"
        val s = try { String(bytes, Charsets.UTF_8).trim() } catch (_: Exception) { return null }
        val lower = s.lowercase()
        // Zahl (mit optionalem Vorzeichen/Dezimalpunkt/Komma) finden
        val m = Regex("[-+]?\\d+(?:[\\.,]\\d+)?").find(s) ?: return null
        val rawStr = m.value.replace(',', '.')
        val hasDecimal = rawStr.contains('.')
        val num = rawStr.toDoubleOrNull() ?: return null

        // explizite Einheit
        if ("kg" in lower) return num * 1000.0
        val hasG = " g" in lower || lower.endsWith("g")

        // mit Dezimalpunkt: direkt in g
        if (hasDecimal) return num

        // Integerwerte: viele Waagen senden Centigramme (z.B. "10" = 0.10 g)
        // Heuristik: < 100 -> sicher < 1 g => Centigramme
        val factor = asciiScaleFactor ?: if (num < 100.0) 0.01 else 1.0
        asciiScaleFactor = factor

        return num * factor
    }


    private fun parseFFFxBinary(bytes: ByteArray): Double? {
        // Heuristik: mind. 2 Bytes -> LE in 0.1 g
        if (bytes.size < 2) return null
        val raw = (bytes[1].toInt() and 0xFF shl 8) or (bytes[0].toInt() and 0xFF)
        return raw / 10.0
    }

    private val stateReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)) {
                    BluetoothAdapter.STATE_ON -> {
                        _adapterState.value = AdapterState.ON
                        refreshKnownList()
                    }
                    BluetoothAdapter.STATE_OFF,
                    BluetoothAdapter.STATE_TURNING_OFF,
                    BluetoothAdapter.STATE_TURNING_ON -> {
                        _adapterState.value = if (adapter == null) AdapterState.NOT_SUPPORTED else AdapterState.OFF
                        runCatching { stopScan() }
                        runCatching { disconnect() }
                        _scanned.value = emptyList()
                        _weight.value = null
                    }
                }
            }
        }
    }

    init {
        context.registerReceiver(
            stateReceiver,
            IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        )
        runCatching {
            _adapterState.value = when {
                adapter == null -> AdapterState.NOT_SUPPORTED
                adapter?.isEnabled == true -> AdapterState.ON
                else -> AdapterState.OFF
            }
        }.onFailure {
            _adapterState.value = if (adapter == null) AdapterState.NOT_SUPPORTED else AdapterState.OFF
        }
    }

    actual fun dispose() {
        runCatching { context.unregisterReceiver(stateReceiver) }
    }
}
