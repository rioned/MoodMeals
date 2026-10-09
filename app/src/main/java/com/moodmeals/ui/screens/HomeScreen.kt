package com.moodmeals.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moodmeals.data.Mood
import com.moodmeals.ui.AppViewModel

@Composable
fun HomeScreen(vm: AppViewModel, onMood: () -> Unit) {
    var note by remember { mutableStateOf("") }
    val name = vm.profile?.displayName?.takeIf { it.isNotBlank() } ?: ""
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Loading(vm.loading)
        Text("Hi $name 👋", style = MaterialTheme.typography.headlineSmall)
        Text("How are you feeling right now?", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            note, { note = it }, label = { Text("Optional note about your day") },
            modifier = Modifier.fillMaxWidth(), maxLines = 2,
        )
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(vm.moods, key = { it.id }) { m ->
                MoodTile(m) {
                    vm.chooseMood(m, note)
                    note = ""
                    onMood()
                }
            }
        }
    }
}

@Composable
private fun MoodTile(m: Mood, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(m.emoji, fontSize = 44.sp)
            Text(m.label, style = MaterialTheme.typography.titleMedium)
            Text(m.description, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }
    }
}
