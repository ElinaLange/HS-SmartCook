// hsflensburg.smartcook.home.recipes.time/StepTimerInline.kt
package hsflensburg.smartcook.home.recipes.time

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.max

@Composable
fun StepTimerInline(
    instruction: String,
    modifier: Modifier = Modifier,
    autoStart: Boolean = false,
    ringSize: Dp = 200.dp,
    ringStroke: Dp = 14.dp,
    cardMinHeight: Dp = 300.dp,
    fixedWindow: Pair<Int,Int>? = null,
    onFinished: () -> Unit = {}
) {
    val window = remember(instruction, fixedWindow) {
        fixedWindow ?: parseDurationWindow(instruction)
    } ?: return

    val (minSecRaw, maxSecRaw) = window
    val (minSec, maxSec) = remember(window) {
        if (minSecRaw == maxSecRaw) {
            val pad = max(60, (maxSecRaw * 0.25f).toInt())
            (maxSecRaw - pad).coerceAtLeast(10) to (maxSecRaw + pad)
        } else {
            minSecRaw to maxSecRaw
        }
    }

    var selected by remember(window) {
        mutableStateOf(
            if (minSecRaw == maxSecRaw) maxSecRaw else ((minSecRaw + maxSecRaw) / 2)
        )
    }
    var remaining by remember(selected) { mutableStateOf(selected) }
    var running   by remember { mutableStateOf(autoStart) }

    // Countdown
    LaunchedEffect(running, remaining, instruction) {
        if (running && remaining > 0) {
            while (running && remaining > 0) {
                delay(1000)
                remaining--
            }
            if (remaining == 0) {
                running = false
                onFinished()
            }
        }
    }
    val progress = if (selected == 0) 0f else 1f - (remaining / selected.toFloat())

    Column(
        modifier = Modifier.padding(16.dp).heightIn(min = cardMinHeight), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(ringSize)
                .padding(vertical = 8.dp)
        ) {
            Ring(progress = 1f, alpha = 0.15f, size = ringSize, stroke = ringStroke)
            Ring(progress = progress, alpha = 1f, size = ringSize, stroke = ringStroke)

            val mins = (selected + 59) / 60
            Text(
                text = if (remaining == selected) "$mins Min" else formatMMSS(remaining),
                style = MaterialTheme.typography.h4,
                textAlign = TextAlign.Center
            )

        }

        Spacer(Modifier.height(15.dp))

        // –/+ 1 Minute (innerhalb des berechneten Fensters)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            OutlinedButton(
                onClick = {
                    val next = (selected - 60).coerceAtLeast(minSec)
                    selected = next; remaining = next; running = false
                },
                enabled = !running && selected > minSec
            ) { Text("– 1 Min") }

            OutlinedButton(
                onClick = {
                    val next = (selected + 60).coerceAtMost(maxSec)
                    selected = next; remaining = next; running = false
                },
                enabled = !running && selected < maxSec
            ) { Text("+ 1 Min") }
        }

        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = {
                if (remaining == 0) remaining = selected
                running = !running
            }) { Text(if (running) "Pause" else "Start") }

            Spacer(Modifier.width(16.dp))

            TextButton(onClick = {
                running = false
                remaining = selected
            }) { Text("Reset") }
        }
    }
}

