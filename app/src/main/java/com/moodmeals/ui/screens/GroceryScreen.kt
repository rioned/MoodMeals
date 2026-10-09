package com.moodmeals.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.moodmeals.ui.AppViewModel

@Composable
fun GroceryScreen(vm: AppViewModel) {
    var name by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Loading(vm.loading)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(name, { name = it }, Modifier.weight(2f), label = { Text("Item") }, singleLine = true)
            OutlinedTextField(qty, { qty = it }, Modifier.weight(1f), label = { Text("Qty") }, singleLine = true)
            Button(onClick = { vm.addGrocery(name, qty); name = ""; qty = "" }, enabled = name.isNotBlank()) { Text("Add") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.buildGroceryFromPlan() }) { Text("From this week's plan") }
            TextButton(onClick = { vm.clearChecked() }, enabled = vm.groceries.any { it.checked }) { Text("Clear checked") }
        }
        if (vm.groceries.isEmpty()) Text("Your list is empty. Plan some meals, then tap \"From this week's plan\".", Modifier.padding(top = 16.dp))
        LazyColumn {
            items(vm.groceries, key = { it.id }) { g ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(g.checked, { vm.setChecked(g, it) })
                    Text(
                        listOf(g.quantity, g.name).filter { it.isNotBlank() }.joinToString(" "),
                        Modifier.weight(1f),
                        textDecoration = if (g.checked) TextDecoration.LineThrough else null,
                    )
                    TextButton(onClick = { vm.deleteGrocery(g.id) }) { Text("✕") }
                }
            }
        }
    }
}
