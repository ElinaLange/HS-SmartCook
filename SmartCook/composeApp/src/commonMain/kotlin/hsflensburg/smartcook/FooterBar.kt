package hsflensburg.smartcook

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavDestination.Companion.hierarchy
import hsflensburg.smartcook.ui.theme.MossGreen
import hsflensburg.smartcook.ui.theme.SandBeigeSurf
import hsflensburg.smartcook.ui.theme.OnLightInk

data class TabItem<T : Any>(
    val destination: T,
    val icon: ImageVector,
    val label: String
)

@Composable
fun FooterBar(
    navController: NavController,
    tabs: List<TabItem<*>>
) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentDest = backStack?.destination
    val currentRoute = currentDest?.route.orEmpty()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MossGreen,
        contentColor = OnLightInk,
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            contentColor = OnLightInk,
            tonalElevation = 0.dp
        ) {
            tabs.forEach { tab ->
                val tabKey = tab.destination.routeKey()

                val selected =
                    when (tab.destination) {
                        is RecipesPage -> {
                            currentRoute.startsWith("recipes/")
                                    || currentRoute == "recipes/form"
                                    || currentDest?.hierarchy?.any { it.route == tabKey } == true
                        }
                        is SettingsPage -> {
                            currentDest?.hierarchy?.any { it.route == tabKey } == true
                                    || currentDest?.hierarchy?.any { it.route == BluetoothConnectPage.routeKey() } == true
                        }
                        else -> {
                            currentDest?.hierarchy?.any { it.route == tabKey } == true
                        }
                    }

                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        if (!selected) {
                            navController.navigate(tab.destination) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = {
                        Text(
                            tab.label,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnLightInk,
                        selectedTextColor = OnLightInk,
                        unselectedIconColor = OnLightInk,
                        unselectedTextColor = OnLightInk,
                        indicatorColor = SandBeigeSurf.copy(alpha = 0.35f)
                    ),
                    alwaysShowLabel = true
                )
            }
        }
    }
}

private fun Any.routeKey(): String =
    this::class.qualifiedName ?: this::class.simpleName ?: toString()


//        BottomNavigation(
//            backgroundColor = Color.Transparent,
//            contentColor    = OnLightInk,
//            elevation = 0.dp
//        ) {
//            tabs.forEach { tab ->
//                val tabRoute = tab.destination.toString()
//                val isSelected = currentRoute == tabRoute
//
//                BottomNavigationItem(
//                    icon = { Icon(tab.icon, contentDescription = tab.label) },
//                    label = { Text(tab.label) },
//                    selected = isSelected,
//                    selectedContentColor   = SandBeigeSurf,
//                    unselectedContentColor = OnLightInk.copy(alpha = .65f),
//                    onClick = {
//                        if (!isSelected) {
//                            navController.navigate(tab.destination) {
//                                popUpTo(HomePage) { inclusive = false }
//                                launchSingleTop = true
//                                restoreState = true
//                            }
//                        }
//                    }
//                )
//            }
//        }
//    }

