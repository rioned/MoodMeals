package com.moodmeals

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.moodmeals.ui.AppViewModel
import com.moodmeals.ui.screens.*
import com.moodmeals.ui.theme.MoodMealsTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MoodMealsTheme { Root(vm) } }
    }
}

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val activeIcon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    Tab("home", "Discover", Icons.Outlined.Explore, Icons.Rounded.Explore),
    Tab("planner", "Planner", Icons.Outlined.CalendarMonth, Icons.Rounded.CalendarMonth),
    Tab("grocery", "Groceries", Icons.Outlined.ShoppingBasket, Icons.Rounded.ShoppingBasket),
    Tab("me", "You", Icons.Outlined.PersonOutline, Icons.Rounded.Person),
)

@Composable
fun Root(vm: AppViewModel) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.message) {
        vm.message?.let { snackbar.showSnackbar(it); vm.message = null }
    }
    val backStack by nav.currentBackStackEntryAsState()
    val dest = backStack?.destination
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                tabs.forEach { t ->
                    val selected = dest?.hierarchy?.any { it.route == t.route } == true ||
                        (t.route == "home" && dest?.route == "recommend")
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            nav.navigate(t.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(if (selected) t.activeIcon else t.icon, contentDescription = null, modifier = Modifier.size(25.dp)) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen(vm, onMood = { nav.navigate("recommend") }) }
            composable("recommend") {
                RecommendScreen(vm, onBack = { nav.popBackStack() }, onOpen = { nav.navigate("recipe/$it") })
            }
            composable("recipe/{id}") { e ->
                val id = e.arguments?.getString("id")?.toLongOrNull() ?: 0L
                RecipeScreen(vm, id, onBack = { nav.popBackStack() })
            }
            composable("planner") { PlannerScreen(vm, onOpen = { nav.navigate("recipe/$it") }) }
            composable("grocery") { GroceryScreen(vm) }
            composable("me") {
                ProfileScreen(
                    vm, onOpen = { nav.navigate("recipe/$it") },
                    onGroceries = {
                        nav.navigate("grocery") {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onPlanner = {
                        nav.navigate("planner") {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        }
    }
}
