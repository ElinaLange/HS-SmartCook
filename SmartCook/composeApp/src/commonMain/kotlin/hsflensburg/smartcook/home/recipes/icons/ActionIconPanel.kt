// hsflensburg.smartcook.home.recipes.icons/ActionIconPanel.kt
package hsflensburg.smartcook.home.recipes.icons

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ActionIconPanel.kt
@Composable
fun ActionIconPanel(
    painter: Painter,
    iconKey: String?,
    cardMinHeight: Dp = 300.dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()                // <— volle Breite
            .padding(16.dp)
            .heightIn(min = cardMinHeight),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center // <— auch vertikal mittig in der Karte
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()            // <— Box auch breit
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painter,
                contentDescription = iconKey ?: "action",
                modifier = Modifier.size(310.dp),
                tint = LocalContentColor.current
            )
        }
    }
}



