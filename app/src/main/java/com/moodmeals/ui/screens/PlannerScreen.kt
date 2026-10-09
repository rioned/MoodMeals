package com.moodmeals.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moodmeals.data.MEAL_TYPES
import com.moodmeals.ui.AppViewModel
import java.time.format.DateTimeFormatter

@Composable
fun PlannerScreen(vm: AppViewModel, onOpen: (Long) -> Unit) {
    var picking by remember { mutableStateOf<Pair<java.time.LocalDate, String>?>(null) }
    val fmt = DateTimeFormatter.ofPattern("EEEE, MMM d")
    Column(Modifier.fillMaxSize()) {
        Loading(vm.loading)
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { vm.shiftWeek(-1) }) { Text("◀ Prev") }
            Text(
                "Week of ${vm.weekStart.format(DateTimeFormatter.ofPattern("MMM d"))}",
                Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            TextButton(onClick = { vm.shiftWeek(1) }) { Text("Next ▶") }
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items((0..6).map { vm.weekStart.plusDays(it.toLong()) }, key = { it.toString() }) { day ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(day.format(fmt), style = MaterialTheme.typography.titleSmall)
                        MEAL_TYPES.forEach { t ->
                            val plan = vm.plans.firstOrNull { it.planDate == day.toString() && it.mealType == t }
                            val recipe = plan?.let { vm.recipe(it.recipeId) }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(t.replaceFirstChar { it.uppercase() }, Modifier.width(88.dp), style = MaterialTheme.typography.labelMedium)
                                if (recipe != null) {
                                    Text("${recipe.emoji} ${recipe.title}", Modifier.weight(1f).clickable { onOpen(recipe.id) })
                                    TextButton(onClick = { vm.removePlan(plan.id) }) { Text("✕") }
                                } else {
                                    TextButton(onClick = { picking = day to t }, Modifier.weight(1f)) { Text("+ add") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    picking?.let { (day, meal) ->
        val options = vm.visibleRecipes(vm.allRecipes).filter { it.mealType == meal }
        AlertDialog(
            onDismissRequest = { picking = null },
            title = { Text("Pick a $meal") },
            text = {
                LazyColumn {
                    items(options, key = { it.id }) { r ->
                        Text(
                            "${r.emoji} ${r.title}",
                            Modifier.fillMaxWidth().clickable { vm.planMeal(r.id, day, meal); picking = null }.padding(vertical = 10.dp),
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { picking = null }) { Text("Cancel") } },
        )
    }
}
