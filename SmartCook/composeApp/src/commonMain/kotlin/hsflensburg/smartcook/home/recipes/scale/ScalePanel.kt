package hsflensburg.smartcook.home.recipes.scale

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import hsflensburg.smartcook.bluetooth.AdapterState
import hsflensburg.smartcook.bluetooth.BluetoothViewModel
import hsflensburg.smartcook.bluetooth.ConnectionState
import kotlin.math.roundToInt
import hsflensburg.smartcook.ui.theme.*

@Composable
fun ScalePanel(
    targetGrams: Double?,
    bluetoothViewModel: BluetoothViewModel,
    modifier: Modifier = Modifier,
    ringSize: Dp = 200.dp,
    ringStroke: Dp = 14.dp,
    onOpenBluetooth: (() -> Unit)? = null,
    cardMinHeight: Dp = 300.dp,
) {
    val connection    by bluetoothViewModel.connection.collectAsState()
    val adapterState  by bluetoothViewModel.adapterState.collectAsState()
    val weightReading by bluetoothViewModel.weight.collectAsState()
    val isTaring by bluetoothViewModel.isTaring.collectAsState()

    LaunchedEffect(adapterState) {
        if (adapterState == AdapterState.OFF) {
            bluetoothViewModel.stopWeightNotifications()
            bluetoothViewModel.disconnect()
        }
    }

    LaunchedEffect(connection) {
        if (connection is ConnectionState.Connected) {
            bluetoothViewModel.startWeightNotifications()
        } else {
            bluetoothViewModel.stopWeightNotifications()
        }
    }

    val isConnected = connection is ConnectionState.Connected
    if (!isConnected) {
        Column(
            modifier = modifier.
            fillMaxWidth().
            padding(16.dp)
            .heightIn(min = cardMinHeight),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val msg = when (adapterState) {
                AdapterState.NOT_SUPPORTED -> "Bluetooth is not supported on this device."
                AdapterState.OFF -> "Bluetooth is turned off."
                else -> "No Bluetooth scale connected."
            }
            Text(msg, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = { onOpenBluetooth?.invoke() },
                enabled = onOpenBluetooth != null
            ) { Text("Go to Bluetooth devices") }
        }
        return
    }

    val grams = weightReading?.grams ?: 0.0
    val target = (targetGrams ?: 0.0).coerceAtLeast(0.0)
    val tolerance = 2.0

    val progress = if (target > 0.0) (grams / target).toFloat().coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(progress)

    val pourState = rememberPourState(
        grams = grams,
        target = target,
        tolerance = tolerance
    )

    val dynamicColor: Color =
        if (target > 0.0) stateColor(pourState) else MaterialTheme.colorScheme.primary
    val animatedColor by animateColorAsState(dynamicColor)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .heightIn(min = cardMinHeight),
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Box(
            modifier = Modifier
                .size(ringSize)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            WeightRing(
                progress = 1f,
                stroke = ringStroke,
                track = true,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.20f)
            )
            WeightRing(
                progress = animatedProgress,
                stroke = ringStroke,
                track = false,
                color = animatedColor
            )
            Text(
                text = "${grams.roundToInt()}g",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
        }
        if (targetGrams != null && target > 0.0) {
            Spacer(Modifier.height(6.dp))

            Text("Target: ${targetGrams.roundToInt()}g (±${tolerance.roundToInt()} g)",
                style = MaterialTheme.typography.bodyLarge
            )
            val diff = (target - grams)

            Spacer(Modifier.height(4.dp))

            Text(
                if (diff > 0) "Remaining ${diff.roundToInt()} g"
                else if (diff < 0) "Over target by: ${(-diff).roundToInt()} g"
                else "Exactly right",
                style = MaterialTheme.typography.labelLarge,
                color = animatedColor
            )
        }

        Spacer(Modifier.height(15.dp))

        Row {
            OutlinedButton(
                onClick = {
                    bluetoothViewModel.tareSmart { success, usedHardware ->
                    }
                          },
                enabled = !isTaring,
                modifier = Modifier
                    .height(56.dp)
                    .width(150.dp),
                shape = MaterialTheme.shapes.extraLarge,
                contentPadding = PaddingValues(24.dp, 14.dp)
            ) {
                if (isTaring) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Tare…", style = MaterialTheme.typography.titleLarge)
                } else {
                    Text("Tare", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

private enum class PourState { BELOW, IN_RANGE, ABOVE }

@Composable
private fun rememberPourState(
    grams: Double,
    target: Double,
    tolerance: Double
): PourState {
    return when {
        target <= 0.0 -> PourState.BELOW
        grams < target - tolerance -> PourState.BELOW
        grams > target + tolerance -> PourState.ABOVE
        else -> PourState.IN_RANGE
    }
}

@Composable
private fun stateColor(state: PourState): Color {
    val below = if (isSystemInDarkTheme()) WarmSand else Color(0xFFFF8F00)
    val ok    = ForestGreen
    val over  = MaterialTheme.colorScheme.error
    val target = when (state) {
        PourState.BELOW    -> below
        PourState.IN_RANGE -> ok
        PourState.ABOVE    -> over
    }
    return animateColorAsState(target).value
}

@Composable
private fun WeightRing(
    progress: Float,
    stroke: Dp,
    track: Boolean,
    color: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val diameter = size.minDimension
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f
        )
        val arcSize = Size(diameter, diameter)
        val strokePx = stroke.toPx()

        val sweep = if (track) 360f else 360f * progress

        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
    }
}



