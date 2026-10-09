package com.moodmeals.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moodmeals.data.MEAL_TYPES
import com.moodmeals.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendScreen(vm: AppViewModel, onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val mood = vm.selectedMood
    var filter by remember { mutableStateOf<String?>(null) }
    val list = vm.visibleRecipes(vm.moodRecipes).filter { filter == null || it.mealType == filter }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (mood != null) MoodGlyph(mood.id, Modifier.size(36.dp))
                    Text(if (mood != null) "${mood.label} picks" else "Picks", style = MaterialTheme.typography.titleLarge)
                }
            },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
        )
        Loading(vm.loading)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(filter == null, { filter = null }, label = { Text("All") })
            MEAL_TYPES.forEach { t ->
                FilterChip(filter == t, { filter = if (filter == t) null else t }, label = { Text(t.replaceFirstChar { it.uppercase() }) })
            }
        }
        if (list.isEmpty() && !vm.loading) {
            Text("No recipes match your diet and filters.", Modifier.padding(16.dp))
        }
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(list, key = { it.id }) { r ->
                RecipeCard(r, r.id in vm.favorites, { vm.toggleFavorite(r.id) }, { onOpen(r.id) })
            }
        }
    }
}
