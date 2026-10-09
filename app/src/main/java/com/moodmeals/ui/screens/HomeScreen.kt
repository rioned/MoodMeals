package com.moodmeals.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.moodmeals.data.Mood
import com.moodmeals.ui.AppViewModel

@Composable
fun HomeScreen(vm: AppViewModel, onMood: () -> Unit) {
    var note by rememberSaveable { mutableStateOf("") }
    val name = vm.profile?.displayName?.takeIf { it.isNotBlank() }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(140.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(Icons.Rounded.RamenDining, null, Modifier.padding(12.dp).size(26.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("MoodMeals", style = MaterialTheme.typography.titleLarge)
                    Text("A little care, on a plate", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Rounded.WbSunny, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(26.dp))
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            BoxWithConstraints(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF244F40), Color(0xFF39775E))), RoundedCornerShape(28.dp),
                ).padding(22.dp),
            ) {
                val showArtwork = maxWidth >= 260.dp
                Column(Modifier.fillMaxWidth().padding(end = if (showArtwork) 96.dp else 0.dp)) {
                    Text(if (name == null) "YOUR DAILY CHECK-IN" else "HELLO, $name", color = Color(0xFFC9DEC9), style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(12.dp))
                    Text("Good food.\nBetter mood.", color = Color(0xFFFFF6E8), style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(10.dp))
                    Text("Find a little nourishment for how you feel.", color = Color(0xFFE0EBDF), style = MaterialTheme.typography.bodyMedium)
                }
                if (showArtwork) BowlArtwork(Modifier.align(Alignment.CenterEnd).size(96.dp))
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(top = 12.dp, bottom = 2.dp)) {
                Text("How are you feeling?", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text("Pick your mood. We'll find your food.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = note, onValueChange = { note = it },
                placeholder = { Text("A note about your day (optional)", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Rounded.EditNote, null) },
                shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(), maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        }
        if (vm.loading) item(span = { GridItemSpan(maxLineSpan) }) { Loading(true) }
        items(vm.moods, key = { it.id }) { m ->
            MoodTile(m) {
                vm.chooseMood(m, note)
                note = ""
                onMood()
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Spa, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Small check-ins. A little more care.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MoodTile(m: Mood, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, moodAccent(m.id).copy(alpha = .32f)),
    ) {
        Column(Modifier.padding(16.dp).fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                MoodGlyph(m.id, Modifier.size(56.dp))
                Surface(shape = CircleShape, color = moodAccent(m.id).copy(alpha = .12f)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.padding(6.dp).size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(m.label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(m.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, minLines = 2)
        }
    }
}
