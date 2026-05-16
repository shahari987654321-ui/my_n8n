package com.khuslah.admin.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.khuslah.admin.ui.screens.CustomerManagementScreen
import com.khuslah.admin.ui.screens.GlobalControlScreen
import com.khuslah.admin.ui.screens.PinScreen
import com.khuslah.admin.ui.theme.*

// ── Route Constants ───────────────────────────────────────────────────────
private const val ROUTE_PIN  = "pin"
private const val ROUTE_MAIN = "main"

// ── Routes ────────────────────────────────────────────────────────────────
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object GlobalControl      : Screen("global_control",      "التحكم العام",  Icons.Filled.Home)
    object CustomerManagement : Screen("customer_management", "إدارة العملاء", Icons.Filled.Person)
}

private val bottomNavItems = listOf(Screen.GlobalControl, Screen.CustomerManagement)

// ── Root Nav Graph (PIN gate → Main Scaffold) ────────────────────────────
@Composable
fun KhuslahNavGraph() {
    val rootNavController = rememberNavController()

    NavHost(
        navController    = rootNavController,
        startDestination = ROUTE_PIN,
        // Smooth full-screen fade between pin → main
        enterTransition  = { fadeIn(tween(300)) },
        exitTransition   = { fadeOut(tween(200)) },
        popEnterTransition  = { fadeIn(tween(300)) },
        popExitTransition   = { fadeOut(tween(200)) },
    ) {
        composable(ROUTE_PIN) {
            PinScreen(
                onUnlocked = {
                    rootNavController.navigate(ROUTE_MAIN) {
                        // Remove the PIN screen from the back-stack permanently
                        popUpTo(ROUTE_PIN) { inclusive = true }
                    }
                }
            )
        }
        composable(ROUTE_MAIN) {
            MainScaffold()
        }
    }
}

// ── Main Scaffold (unchanged from original) ───────────────────────────────
@Composable
private fun MainScaffold() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = MatteBlack,
        bottomBar = {
            NavigationBar(
                containerColor    = DarkSurface,
                contentColor      = LightGray,
                tonalElevation    = 0.dp,
                modifier          = Modifier.height(70.dp),
            ) {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.route == screen.route } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick  = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label,
                            )
                        },
                        label = {
                            Text(
                                text       = screen.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = MatteGold,
                            selectedTextColor   = MatteGold,
                            indicatorColor      = MatteGoldAlpha,
                            unselectedIconColor = LightGray,
                            unselectedTextColor = LightGray,
                        ),
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.GlobalControl.route,
            modifier         = Modifier.padding(innerPadding),
            enterTransition  = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 6 }
            },
            exitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 6 }
            },
            popEnterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 6 }
            },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 6 }
            },
        ) {
            composable(Screen.GlobalControl.route) {
                GlobalControlScreen()
            }
            composable(Screen.CustomerManagement.route) {
                CustomerManagementScreen()
            }
        }
    }
}
