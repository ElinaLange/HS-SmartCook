package hsflensburg.smartcook.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.*

@Composable
actual fun rememberBluetoothController(): BluetoothController {
    val ctx = LocalContext.current
    return remember(ctx) { BluetoothController(ctx) }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
actual fun RequireBluetoothReady(content: @Composable () -> Unit) {
    val ctx = LocalContext.current

    val btPermissions = if (Build.VERSION.SDK_INT >= 31) {
        listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        listOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val permissionsState = rememberMultiplePermissionsState(btPermissions)
    val enableBtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { /* no-op; state updates via receiver below */ }

    val adapter = remember { BluetoothAdapter.getDefaultAdapter() }
    var isEnabled by remember { mutableStateOf(adapter?.isEnabled == true) }

    DisposableEffect(Unit) {
        val filter = android.content.IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    isEnabled = (state == BluetoothAdapter.STATE_ON)
                }
            }
        }
        ctx.registerReceiver(receiver, filter)
        onDispose { ctx.unregisterReceiver(receiver) }
    }

    fun openAppSettings() {
        ctx.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", ctx.packageName, null)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    fun openBluetoothSettings() {
        ctx.startActivity(
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    @Composable
    fun CenteredCard(
        icon: @Composable () -> Unit,
        title: String,
        subtitle: String? = null,
        actions: @Composable RowScope.() -> Unit
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    icon()
                    Spacer(Modifier.height(12.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    if (subtitle != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) { actions() }
                }
            }
        }
    }

    // 1) Permissions gate
    val allGranted = permissionsState.allPermissionsGranted
    val anyDeniedPermanently = permissionsState.permissions.any {
        it.status is PermissionStatus.Denied &&
                !(it.status as PermissionStatus.Denied).shouldShowRationale
    }

    when {
        !allGranted -> {
            CenteredCard(
                icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                title = "Bluetooth permissions required",
                subtitle = "SmartCook needs Bluetooth access to discover and connect to your kitchen scale."
            ) {
                Button(onClick = { permissionsState.launchMultiplePermissionRequest() }) {
                    Text("Grant permissions")
                }
                if (anyDeniedPermanently) {
                    OutlinedButton(onClick = { openAppSettings() }) {
                        Icon(Icons.Default.Settings, contentDescription = "Open settings")
                    }
                }
            }
            return
        }

        // 2) Device doesn’t support Bluetooth
        adapter == null -> {
            CenteredCard(
                icon = { Icon(Icons.Default.ErrorOutline, contentDescription = null) },
                title = "Bluetooth not supported",
                subtitle = "This device does not support Bluetooth."
            ) {
                OutlinedButton(onClick = { openAppSettings() }) {
                    Text("OK")
                }
            }
            return
        }

        // 3) Bluetooth disabled
        !isEnabled -> {
            CenteredCard(
                icon = { Icon(Icons.Default.Bluetooth, contentDescription = null) },
                title = "Bluetooth is turned off",
                subtitle = "Turn on Bluetooth to connect your kitchen scale."
            ) {
                Button(onClick = {
                    enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                }) { Text("Turn on Bluetooth") }
                OutlinedIconButton(onClick = { openBluetoothSettings() }) {
                    Icon(Icons.Default.Settings, contentDescription = "Open settings")
                }
            }
            return
        }

        // 4) Ready → render content
        else -> content()
    }
}

