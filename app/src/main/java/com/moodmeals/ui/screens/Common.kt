package com.moodmeals.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moodmeals.data.Recipe

@Composable
fun Loading(visible: Boolean) {
    if (visible) LinearProgressIndicator(Modifier.fillMaxWidth())
}

@Composable
fun RecipeCard(r: Recipe, favorite: Boolean, onFavorite: () -> Unit, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(r.emoji, fontSize = 38.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(r.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${r.mealType.replaceFirstChar { it.uppercase() }} • ${r.prepMinutes} min • ${r.calories} kcal",
                    style = MaterialTheme.typography.bodySmall,
                )
                if (r.diet != "any") AssistChip(onClick = {}, label = { Text(r.diet) })
            }
            IconButton(onClick = onFavorite) {
                Text(if (favorite) "❤️" else "🤍", fontSize = 22.sp)
            }
        }
    }
}
