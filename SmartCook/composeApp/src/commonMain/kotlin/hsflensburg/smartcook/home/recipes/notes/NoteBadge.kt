package hsflensburg.smartcook.home.recipes.notes

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape

@Composable
fun NoteBadge(
    show: Boolean,
    pulsing: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFD32F2F)
) {
    if (!show) return

    val scale by if (pulsing) {
        val t = rememberInfiniteTransition(label = "pulse")
        t.animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseScale"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Surface(
        color = color,
        shape = CircleShape,
        elevation = 0.dp,
        modifier = modifier
            .size(18.dp)
            .scale(scale)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                "!",
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.overline,
                modifier = Modifier.padding(bottom = 1.dp)
            )
        }
    }
}
