package com.moodmeals.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.moodmeals.data.*
import com.moodmeals.ui.AppViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ProfileScreen(vm: AppViewModel, onOpen: (Long) -> Unit, onGroceries: () -> Unit, onPlanner: () -> Unit) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var section by rememberSaveable { mutableStateOf("Saved recipes") }
    var quickOnly by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var shoppingRecipe by remember { mutableStateOf<Recipe?>(null) }
    val favorites = vm.allRecipes.filter { it.id in vm.favorites }
    val shown = favorites.filter { (!quickOnly || it.prepMinutes <= 20) && it.title.contains(query.trim(), ignoreCase = true) }
    val displayName = vm.profile?.displayName?.trim()?.takeIf { it.isNotEmpty() }
    val dietLabel = when (vm.diet) { "vegetarian" -> "Vegetarian"; "vegan" -> "Vegan"; else -> "Everything welcome" }
    val remaining = vm.groceries.count { !it.checked }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Your kitchen, your way", style = MaterialTheme.typography.headlineSmall)
                    Text("A little more you in every meal.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Rounded.Spa, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF244F40), Color(0xFF39775E))), RoundedCornerShape(28.dp)).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = CircleShape, color = Color(0xFFFFF2D9)) {
                        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                            if (displayName == null) Icon(Icons.Rounded.RamenDining, null, Modifier.size(30.dp), tint = Color(0xFF244F40))
                            else Text(displayName.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = Color(0xFF244F40))
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text("YOUR LITTLE FOOD CORNER", style = MaterialTheme.typography.labelMedium, color = Color(0xFFCCE2CD))
                        Text(displayName ?: "Hello, food lover", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFF6E8))
                    }
                    IconButton(onClick = { editing = true }) { Icon(Icons.Rounded.Edit, "Edit profile and food preferences", tint = Color(0xFFFFF2D9)) }
                }
                Spacer(Modifier.height(16.dp))
                Text(dietLabel, style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFF2D9))
                Text("Save what you love. Plan it. Shop it.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0EBDF))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KitchenStat("Saved", favorites.size, Icons.Rounded.FavoriteBorder, Modifier.weight(1f)) { section = "Saved recipes" }
                KitchenStat("Planned", vm.plans.size, Icons.Rounded.CalendarMonth, Modifier.weight(1f), onPlanner)
                KitchenStat("To buy", remaining, Icons.Rounded.ShoppingBasket, Modifier.weight(1f), onGroceries)
            }
        }
        item {
            OutlinedCard(onClick = onGroceries, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalMall, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text("Your next market trip", style = MaterialTheme.typography.titleMedium)
                        Text(if (remaining == 0) "Build a list from your saved recipes below." else "$remaining items waiting · open your shopping list", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(20.dp))
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Saved recipes", "Mood journal").forEach { label ->
                    FilterChip(selected = section == label, onClick = { section = label }, label = { Text(label) }, leadingIcon = { Icon(if (label == "Saved recipes") Icons.Rounded.Bookmarks else Icons.Rounded.AutoStories, null, Modifier.size(18.dp)) })
                }
            }
        }
        if (section == "Saved recipes") {
            if (favorites.isNotEmpty()) item {
                Column {
                    OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(18.dp), placeholder = { Text("Find a saved recipe") }, leadingIcon = { Icon(Icons.Rounded.Search, null) })
                    FilterChip(quickOnly, { quickOnly = !quickOnly }, label = { Text("20 minutes or less") }, leadingIcon = { Icon(Icons.Rounded.Schedule, null, Modifier.size(18.dp)) })
                    Text("Shop ingredients for the recipe's listed servings. Items already on your list are skipped; quantities aren't increased.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (shown.isEmpty()) item {
                ProfileEmpty(Icons.Rounded.FavoriteBorder, if (favorites.isEmpty()) "Keep your delicious discoveries" else "No recipes match", if (favorites.isEmpty()) "Tap a recipe's heart to save it here. Then turn its ingredients into a shopping list." else "Try another search or turn off the quick-meal filter.")
            }
            items(shown, key = { "f${it.id}" }) { recipe ->
                Column {
                    RecipeCard(recipe, true, { vm.toggleFavorite(recipe.id) }, { onOpen(recipe.id) })
                    TextButton(onClick = { shoppingRecipe = recipe }, modifier = Modifier.align(Alignment.End)) {
                        Icon(Icons.Rounded.AddShoppingCart, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Shop ingredients")
                    }
                }
            }
        } else {
            item {
                Text("Your recent check-ins", style = MaterialTheme.typography.titleMedium)
                Text("A little space to notice how you've been feeling. Showing your latest ${vm.history.size} entries.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (vm.history.isEmpty()) item { ProfileEmpty(Icons.Rounded.SelfImprovement, "Start with how you feel", "Choose a mood on Discover. Your check-in and optional note will appear here.") }
            items(vm.history, key = { "h${it.id}" }) { log ->
                val mood = vm.moods.firstOrNull { it.id == log.moodId }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        MoodGlyph(log.moodId, Modifier.size(44.dp))
                        Column(Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(mood?.label ?: log.moodId, style = MaterialTheme.typography.titleMedium)
                            val date = runCatching { LocalDateTime.parse(log.loggedAt).format(DateTimeFormatter.ofPattern("MMM d · HH:mm")) }.getOrDefault(log.loggedAt.take(16).replace('T', ' '))
                            Text(date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            log.note?.takeIf { it.isNotBlank() }?.let { Spacer(Modifier.height(8.dp)); Text(it, style = MaterialTheme.typography.bodyMedium) }
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(6.dp))
                Text("Your kitchen data is stored on this device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (editing) EditKitchenProfile(vm, onDismiss = { editing = false })
    shoppingRecipe?.let { recipe ->
        val fresh = recipeShoppingItems(recipe.ingredients, vm.groceries)
        AlertDialog(
            onDismissRequest = { shoppingRecipe = null }, icon = { Icon(Icons.Rounded.ShoppingBasket, null) },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Shop ${recipe.title}") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 280.dp)) {
                    item { Text("For ${recipe.servings} servings. Existing list items, including purchased ones, are kept unchanged.") }
                    if (fresh.isEmpty()) item { Text("All ingredients are already on your list.") }
                    items(fresh) { Text("• ${it.name}" + if (it.quantity.isBlank()) "" else " — ${it.quantity}") }
                }
            },
            confirmButton = { Button(onClick = { vm.shopRecipe(recipe); shoppingRecipe = null }, enabled = fresh.isNotEmpty()) { Text("Add ${fresh.size} items") } },
            dismissButton = { TextButton(onClick = { shoppingRecipe = null }) { Text("Close") } },
        )
    }
}

@Composable
private fun KitchenStat(label: String, count: Int, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            Text("$count", style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileEmpty(icon: ImageVector, title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun EditKitchenProfile(vm: AppViewModel, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(vm.profile?.displayName.orEmpty()) }
    var diet by rememberSaveable { mutableStateOf(vm.diet) }
    AlertDialog(
        onDismissRequest = onDismiss, icon = { Icon(Icons.Rounded.Tune, null) }, title = { Text("Make it yours") },
        containerColor = MaterialTheme.colorScheme.surface,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Food preference", style = MaterialTheme.typography.titleSmall)
                Column {
                    DIETS.forEach { option ->
                        FilterChip(diet == option, { diet = option }, label = { Text(if (option == "any") "Everything welcome" else option.replaceFirstChar { it.uppercase() }) }, leadingIcon = { Icon(if (diet == option) Icons.Rounded.CheckCircle else Icons.Rounded.Circle, null, Modifier.size(18.dp)) })
                    }
                }
                Text("Used to filter recipe recommendations. Your saved recipes stay in your collection.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { vm.saveProfile(name.trim(), diet); onDismiss() }) { Text("Save preferences") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
