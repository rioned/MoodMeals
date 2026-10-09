package com.moodmeals

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
        setContent { MoodMealsTheme { Root(vm) } }
    }
}

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    Tab("home", "Mood", Icons.Filled.EmojiEmotions),
    Tab("planner", "Planner", Icons.Filled.CalendarMonth),
    Tab("grocery", "Groceries", Icons.Filled.ShoppingCart),
    Tab("me", "Me", Icons.Filled.Person),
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
            NavigationBar {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = dest?.hierarchy?.any { it.route == t.route } == true,
                        onClick = {
                            nav.navigate(t.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label) },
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
            composable("me") { ProfileScreen(vm, onOpen = { nav.navigate("recipe/$it") }) }
        }
    }
}
