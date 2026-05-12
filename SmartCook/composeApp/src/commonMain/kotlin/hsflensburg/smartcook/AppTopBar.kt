package hsflensburg.smartcook

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import hsflensburg.smartcook.ui.theme.MossGreen
import hsflensburg.smartcook.ui.theme.OnLightInk
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.WifiOff


@Composable
fun AppTopBar(
    navController: NavController,
    showBack: Boolean,
    isOffline: Boolean,
    onProfileClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MossGreen,
        contentColor = OnLightInk,
        elevation = 8.dp,
        shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp)
    ) {
        TopAppBar(
            backgroundColor = Color.Transparent,
            contentColor = OnLightInk,
            elevation = 0.dp,
            title = {
                Text(
                    "SMARTCOOK",
                    fontSize = 20.sp,
                    color = OnLightInk,
                    modifier = Modifier.padding(start = 15.dp)
                )
            },
            navigationIcon = if (showBack) {
                {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                }
            } else null,
            actions = {
                if (isOffline) {
                    Box(Modifier.padding(end = 6.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.WifiOff,
                            contentDescription = "Offline",
                            tint = Color(0xFFFFE082),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = "Profile",
                        tint = OnLightInk,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        )
    }
}
