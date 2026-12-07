package com.RomeroVictor.myapplication1.presentation.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.RomeroVictor.myapplication1.domain.model.UserRole
import kotlin.reflect.KClass

private data class TabItem(val route: Any, val label: String, val icon: ImageVector)

private val driverTabs = listOf(
    TabItem(DriverHomeRoute, "Inicio", Icons.Filled.Home),
    TabItem(SearchRoute, "Buscar", Icons.Filled.Search),
    TabItem(MyReservationsRoute, "Mis reservas", Icons.AutoMirrored.Filled.ReceiptLong),
    TabItem(ProfileRoute, "Perfil", Icons.Filled.Person),
)

private val ownerTabs = listOf(
    TabItem(OwnerDashboardRoute, "Inicio", Icons.Filled.Home),
    TabItem(MyGaragesRoute, "Mis cocheras", Icons.Filled.Garage),
    TabItem(OwnerReservationsRoute, "Reservas", Icons.Filled.CalendarToday),
    TabItem(ProfileRoute, "Perfil", Icons.Filled.Person),
)

fun homeRouteFor(role: UserRole): Any = if (role == UserRole.OWNER) OwnerDashboardRoute else DriverHomeRoute

/** Navega a la pestaña conservando el estado de cada una (patrón estándar de bottom nav). */
fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Reemplaza toda la pila (login, logout, cambio de rol). */
fun NavHostController.navigateClearingStack(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavDestination?.isRoute(route: Any): Boolean =
    this?.hierarchy?.any { it.hasRoute(route::class as KClass<*>) } == true

@Composable
fun AppNavHost(role: UserRole?) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val tabs = if (role == UserRole.OWNER) ownerTabs else driverTabs
    val showBottomBar = role != null && tabs.any { destination.isRoute(it.route) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = destination.isRoute(tab.route),
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SplashRoute,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {
            authGraph(navController)
            driverGraph(navController)
            ownerGraph(navController)
            profileGraph(navController)
        }
    }
}
