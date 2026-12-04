package com.gymsupps.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gymsupps.app.ui.screens.calendar.CalendarScreen
import com.gymsupps.app.ui.screens.daydetail.DayDetailScreen
import com.gymsupps.app.ui.screens.supplements.SupplementsScreen
import com.gymsupps.app.ui.theme.GymSuppsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymSuppsTheme {
                GymSuppsApp()
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Calendar : Screen("calendar", "Workouts", Icons.Default.CalendarMonth)
    data object Supplements : Screen("supplements", "Supplements", Icons.Default.Medication)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymSuppsApp() {
    val navController = rememberNavController()
    val items = listOf(Screen.Calendar, Screen.Supplements)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            // Hide bottom bar on day detail
            val showBottomBar = currentDestination?.route?.startsWith("day/") != true

            if (showBottomBar) {
                NavigationBar {
                    items.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Calendar.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    onDayClick = { date ->
                        navController.navigate("day/$date")
                    }
                )
            }
            composable(Screen.Supplements.route) {
                SupplementsScreen()
            }
            composable("day/{date}") { backStackEntry ->
                val date = backStackEntry.arguments?.getString("date") ?: return@composable
                DayDetailScreen(
                    date = date,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
