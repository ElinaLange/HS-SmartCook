package hsflensburg.smartcook.home

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import hsflensburg.smartcook.AppEvents
import hsflensburg.smartcook.IS_ANDROID
import hsflensburg.smartcook.SettingsPage
import hsflensburg.smartcook.UiEvent
import hsflensburg.smartcook.bluetooth.*
import kotlinx.coroutines.launch
import hsflensburg.smartcook.ui.theme.MossGreen
import hsflensburg.smartcook.ui.theme.SandBeigeSurf

@Composable
fun BluetoothDevicesView(
    navController: NavController,
    navBack: (() -> Unit)? = null,
    bluetoothViewModel: BluetoothViewModel,
    showSnackbar: (String) -> Unit
) {
    if (!IS_ANDROID) {
        UnsupportedBluetoothScreen(navBack)
        return
    }
    RequireBluetoothReady {
        val bonded by bluetoothViewModel.bonded.collectAsState()
        val scanned by bluetoothViewModel.scanned.collectAsState()
        val connection by bluetoothViewModel.connection.collectAsState()
        val adapterState by bluetoothViewModel.adapterState.collectAsState()
        val isScanning by bluetoothViewModel.isScanning.collectAsState()

        LaunchedEffect(adapterState) {
            if (adapterState == AdapterState.ON) {
                bluetoothViewModel.refreshKnown()
                if (isScanning) {
                    bluetoothViewModel.startScan()
                }
            }
        }
        LaunchedEffect(Unit) { bluetoothViewModel.refreshKnown() }
        DisposableEffect(Unit) { onDispose { bluetoothViewModel.stopScan() } }

        val connectedId = (connection as? ConnectionState.Connected)?.id
        var pendingRemoveId by remember { mutableStateOf<String?>(null) }

        val scannedFiltered = remember(scanned, connectedId) {
            if (connectedId == null) scanned else scanned.filter { it.id != connectedId }
        }

        LaunchedEffect(connection) {
            val failed = connection as? ConnectionState.Failed
            if (failed != null) {
                AppEvents.emit(UiEvent.ShowSnackbar("Connection failed: ${failed.reason}"))
                bluetoothViewModel.disconnect()
            }
        }

        val bondedSorted = remember(bonded, connectedId) {
            if (connectedId == null) bonded
            else {
                val connected = bonded.find { it.id == connectedId }
                val others = bonded.filter { it.id != connectedId }
                listOfNotNull(connected) + others
            }
        }

        val connectingId = (connection as? ConnectionState.Connecting)?.id
        val connectingName = remember(connectingId, bonded, scanned) {
            if (connectingId == null) null
            else bonded.firstOrNull { it.id == connectingId }?.name
                ?: scanned.firstOrNull { it.id == connectingId }?.name
                ?: connectingId
        }

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing
                .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        ) { innerPadding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        TextButton(
                            onClick = {
                                val popped = navController.popBackStack(SettingsPage, inclusive = false)
                                if (!popped) {
                                    navController.navigate(SettingsPage) {
                                        popUpTo(0)
                                        launchSingleTop = true
                                    }
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            Spacer(Modifier.width(6.dp))
                            Text("Back to Settings")
                        }

                        Spacer(Modifier.height(4.dp))
                    }

                    item {
                        Text("Bluetooth Connection", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(6.dp))
                        CompactBanner(
                            "Only Bluetooth kitchen scales are supported. Other Bluetooth devices cannot be paired with SmartCook."
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    item { Text("My devices", style = MaterialTheme.typography.titleMedium) }
                    if (bondedSorted.isEmpty()) {
                        item { Text("No known devices.", style = MaterialTheme.typography.bodyMedium) }
                    } else {
                        items(bondedSorted, key = { it.id }) { d ->
                            val rowConnecting = connectingId == d.id
                            DeviceRow(
                                name = d.name ?: "Unknown",
                                isConnected = connectedId == d.id,
                                removable = !d.isSystemBonded,
                                systemBonded = d.isSystemBonded,
                                isConnecting = rowConnecting,
                                onConnect = { bluetoothViewModel.connect(d.id) },
                                onDisconnect = { bluetoothViewModel.disconnect() },
                                onRemove = { pendingRemoveId = d.id }
                            )
                        }
                    }

                    item { Spacer(Modifier.height(8.dp)); HorizontalDivider(); Spacer(Modifier.height(8.dp)) }

                    item { Text("Other devices", style = MaterialTheme.typography.titleMedium) }
                    item {
                        Column {
                            Row {
                                if (isScanning) {
                                    OutlinedButton(onClick = { }, enabled = false) {
                                        Text("Start scan")
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(onClick = { bluetoothViewModel.stopScan() }) {
                                        Text("Stop")
                                    }
                                } else {
                                    Button(onClick = { bluetoothViewModel.startScan() }) {
                                        Text("Start scan")
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(onClick = { bluetoothViewModel.stopScan() }) {
                                        Text("Stop")
                                    }
                                }
                            }

                            AnimatedVisibility(visible = isScanning) {
                                Row(
                                    modifier = Modifier
                                        .padding(top = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Scanning…", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    items(scannedFiltered, key = { it.id }) { d ->
                        val rowConnecting = connectingId == d.id
                        DeviceRow(
                            name = d.name ?: d.id,
                            rssi = d.rssi,
                            isConnected = false,
                            removable = false,
                            systemBonded = false,
                            isConnecting = rowConnecting,
                            onConnect = { bluetoothViewModel.connect(d.id) },
                            onDisconnect = { bluetoothViewModel.disconnect() },
                            onRemove = {}
                        )
                    }

                    item { Spacer(Modifier.height(32.dp)) }
                }

                if (connectingId != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.32f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            tonalElevation = 6.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(12.dp))
                                Text("Connecting…")
                                connectingName?.let {
                                    Spacer(Modifier.height(4.dp))
                                    Text(it, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

            }
        }

        // Confirm-Dialog
        if (pendingRemoveId != null) {
            AlertDialog(
                onDismissRequest = { pendingRemoveId = null },
                title = { Text("Remove device?") },
                text = { Text("Remove this device from “My devices”?") },
                confirmButton = {
                    TextButton(onClick = {
                        if (connectedId == pendingRemoveId) {
                            bluetoothViewModel.disconnect()
                        }
                        val res = bluetoothViewModel.removeFromKnown(pendingRemoveId!!)
                        pendingRemoveId = null

                        val msg = when (res) {
                            RemoveKnownResult.REMOVED ->
                                "Device removed."
                            RemoveKnownResult.SYSTEM_BONDED ->
                                "System-paired devices can’t be removed here. Please unpair in system Bluetooth settings."
                            RemoveKnownResult.NOT_FOUND ->
                                "Device wasn’t in “My devices”."
                        }
                        AppEvents.emit(UiEvent.ShowSnackbar(msg))
                    }) { Text("Remove") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingRemoveId = null }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun CompactBanner(text: String) {
    Row(
        modifier = Modifier
            .background(SandBeigeSurf)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .background(MossGreen)
        )
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun DeviceRow(
    name: String,
    rssi: Int? = null,
    isConnected: Boolean,
    removable: Boolean,
    systemBonded: Boolean,
    isConnecting: Boolean = false,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onRemove: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyLarge)
                if (rssi != null) Text("RSSI: $rssi dBm", style = MaterialTheme.typography.bodySmall)
                if (systemBonded) Text("System-paired", style = MaterialTheme.typography.bodySmall)
                if (isConnecting) Text("Connecting…", style = MaterialTheme.typography.bodySmall)
            }
            if (isConnected) {
                OutlinedButton(onClick = onDisconnect) { Text("Disconnect") }
            } else {
                Button(onClick = onConnect, enabled = !isConnecting) {
                    if (isConnecting) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Connecting…")
                    } else {
                        Text("Connect")
                    }
                }
            }

            Spacer(Modifier.width(4.dp))

            if (removable) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove device")
                }
            }
            if (systemBonded) {
                Text("System-coupled", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun UnsupportedBluetoothScreen(navBack: (() -> Unit)?) {
    Scaffold { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Bluetooth on Desktop", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "Connecting Bluetooth scales is not available on Desktop yet. " +
                        "You can use the Android app to pair and weigh live.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            if (navBack != null) {
                Button(onClick = navBack) { Text("Back to Settings") }
            }
        }
    }
}
