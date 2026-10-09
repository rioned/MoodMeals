package com.moodmeals.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moodmeals.data.DIETS
import com.moodmeals.ui.AppViewModel

@Composable
fun ProfileScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    var name by remember(vm.profile) { mutableStateOf(vm.profile?.displayName ?: "") }
    var diet by remember(vm.profile) { mutableStateOf(vm.profile?.diet ?: "any") }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Display name") }, singleLine = true)
        }
        item {
            Text("Diet", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DIETS.forEach { d -> FilterChip(diet == d, { diet = d }, label = { Text(d.replaceFirstChar { it.uppercase() }) }) }
            }
            Button(onClick = { vm.saveProfile(name, diet) }) { Text("Save profile") }
        }
        item { Text("❤️ Favorites", style = MaterialTheme.typography.titleMedium) }
        val favs = vm.allRecipes.filter { it.id in vm.favorites }
        if (favs.isEmpty()) item { Text("Tap the heart on a recipe to save it.") }
        items(favs, key = { "f${it.id}" }) { r -> RecipeCard(r, true, { vm.toggleFavorite(r.id) }, { onOpen(r.id) }) }
        item { Text("🧠 Recent moods", style = MaterialTheme.typography.titleMedium) }
        if (vm.history.isEmpty()) item { Text("No mood check-ins yet.") }
        items(vm.history, key = { "h${it.id}" }) { h ->
            val m = vm.moods.firstOrNull { it.id == h.moodId }
            Text("${m?.emoji ?: ""} ${m?.label ?: h.moodId} — ${h.loggedAt.take(16).replace('T', ' ')}" + (h.note?.let { "\n   “$it”" } ?: ""))
        }
    }
}
