package com.moodmeals.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moodmeals.data.MEAL_TYPES
import com.moodmeals.ui.AppViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(vm: AppViewModel, id: Long, onBack: () -> Unit) {
    val r = vm.recipe(id)
    var show by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(r?.title ?: "Recipe") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = {
                if (r != null) IconButton(onClick = { vm.toggleFavorite(r.id) }) {
                    Text(if (r.id in vm.favorites) "❤️" else "🤍", fontSize = 22.sp)
                }
            },
        )
        if (r == null) { Text("Recipe not found", Modifier.padding(16.dp)); return }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(r.emoji, fontSize = 72.sp)
            Text(r.description, style = MaterialTheme.typography.bodyLarge)
            Text("${r.prepMinutes} min • ${r.calories} kcal • serves ${r.servings} • ${r.diet}", style = MaterialTheme.typography.labelLarge)
            if (r.whyItHelps.isNotBlank()) Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Text("💡 ${r.whyItHelps}", Modifier.padding(12.dp))
            }
            Text("Ingredients", style = MaterialTheme.typography.titleMedium)
            r.ingredients.forEach { Text("• ${it.quantity} ${it.name}".replace("•  ", "• ")) }
            Text("Steps", style = MaterialTheme.typography.titleMedium)
            r.steps.forEachIndexed { i, s -> Text("${i + 1}. $s") }
            Button(onClick = { show = true }, Modifier.fillMaxWidth()) { Text("Add to meal plan") }
        }
    }
    if (show && r != null) PlanDialog(
        defaultMeal = r.mealType,
        onDismiss = { show = false },
        onPick = { date, meal -> vm.planMeal(r.id, date, meal); show = false },
    )
}

@Composable
fun PlanDialog(defaultMeal: String, onDismiss: () -> Unit, onPick: (LocalDate, String) -> Unit) {
    val ctx = LocalContext.current
    var date by remember { mutableStateOf(LocalDate.now()) }
    var meal by remember { mutableStateOf(defaultMeal) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan this meal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    DatePickerDialog(ctx, { _, y, m, d -> date = LocalDate.of(y, m + 1, d) }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                }) { Text("Date: $date") }
                MEAL_TYPES.forEach { t ->
                    Row {
                        RadioButton(meal == t, { meal = t })
                        Text(t.replaceFirstChar { it.uppercase() }, Modifier.padding(top = 12.dp))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onPick(date, meal) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
