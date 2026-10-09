package com.moodmeals.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.moodmeals.data.*
import com.moodmeals.ui.AppViewModel
import java.time.format.DateTimeFormatter

@Composable
fun GroceryScreen(vm: AppViewModel) {
    var adding by rememberSaveable { mutableStateOf(false) }
    var shopping by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Need") }
    var clearBasket by rememberSaveable { mutableStateOf(false) }
    var removing by remember { mutableStateOf<GroceryItem?>(null) }
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(view, shopping) {
        val previous = view.keepScreenOn
        view.keepScreenOn = shopping
        onDispose { view.keepScreenOn = previous }
    }
    val total = vm.groceries.size
    val checked = vm.groceries.count { it.checked }
    val remaining = total - checked
    val progress by animateFloatAsState(if (total == 0) 0f else checked.toFloat() / total, label = "basket progress")
    val visible = shoppingItems(vm.groceries, query, when (filter) { "Need" -> false; "Basket" -> true; else -> null })
    val groups = visible.groupBy { groceryAisle(it.name) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (shopping) "Let's shop" else "Your market list", style = MaterialTheme.typography.headlineSmall)
                Text(if (shopping) "$remaining left · screen stays awake" else "Less wandering. More good food.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(enabled = remaining > 0, onClick = {
                try {
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shoppingShareText(vm.groceries))
                    }, "Share your shopping list"))
                } catch (_: ActivityNotFoundException) { vm.message = "No sharing app is available" }
            }) { Icon(Icons.Rounded.IosShare, "Share remaining groceries") }
        }
        Loading(vm.loading)
        if (shopping) {
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary)
                TextButton(onClick = { shopping = false }) { Text("Finish shopping") }
            }
        }
        Box(Modifier.weight(1f)) {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!shopping) {
                    item {
                        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF244F40), Color(0xFF39775E))), RoundedCornerShape(26.dp)).padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("FROM LIST TO FEAST", style = MaterialTheme.typography.labelMedium, color = Color(0xFFCCE2CD))
                                    Spacer(Modifier.height(8.dp))
                                    Text(if (total == 0) "A fresh start." else if (remaining == 0) "Basket complete!" else "$remaining to pick up", style = MaterialTheme.typography.headlineSmall, color = Color(0xFFFFF6E8))
                                }
                                Icon(if (total > 0 && remaining == 0) Icons.Rounded.TaskAlt else Icons.Rounded.ShoppingBasket, null, Modifier.size(48.dp), tint = Color(0xFFE6CB8B))
                            }
                            Spacer(Modifier.height(16.dp))
                            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Color(0xFFE6CB8B), trackColor = Color.White.copy(alpha = .16f))
                            Spacer(Modifier.height(8.dp))
                            Text(if (total == 0) "Add a few essentials or bring in your meal plan." else "$checked of $total items in your basket", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE0EBDF))
                            if (total > 0) {
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { shopping = true; filter = "Need"; query = "" },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFF2D9), contentColor = Color(0xFF244F40)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) { Icon(Icons.Rounded.LocalMall, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Start shopping") }
                            }
                        }
                    }
                    item {
                        OutlinedCard(
                            onClick = { vm.buildGroceryFromPlan() }, enabled = vm.plans.isNotEmpty() && !vm.loading,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                    Text("Bring in your meal plan", style = MaterialTheme.typography.titleSmall)
                                    val start = vm.weekStart.format(DateTimeFormatter.ofPattern("MMM d"))
                                    Text(if (vm.plans.isEmpty()) "Plan meals first in the Planner tab" else "Week of $start · ${vm.plans.size} planned meals", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Rounded.Add, null)
                            }
                        }
                    }
                    item {
                        Column {
                            Text("The usual essentials", style = MaterialTheme.typography.titleSmall)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Bananas", "Eggs", "Milk", "Tomatoes", "Bread", "Rice").forEach { name ->
                                    val exists = vm.groceries.any { it.name.equals(name, ignoreCase = true) }
                                    SuggestionChip(onClick = { vm.addGrocery(name, "") }, enabled = !exists, label = { Text(name) }, icon = { Icon(if (exists) Icons.Rounded.Check else Icons.Rounded.Add, null, Modifier.size(16.dp)) })
                                }
                            }
                        }
                    }
                }
                if (total > 0) {
                    item {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it }, placeholder = { Text("Find an item") },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Clear search") } },
                        )
                    }
                    item {
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Need" to remaining, "Basket" to checked, "All" to total).forEach { (label, count) ->
                                FilterChip(selected = filter == label, onClick = { filter = label }, label = { Text("$label $count") })
                            }
                        }
                    }
                }
                if (visible.isEmpty()) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(if (remaining == 0 && total > 0) Icons.Rounded.CheckCircle else Icons.Rounded.Eco, null, Modifier.size(42.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(10.dp))
                            Text(when { query.isNotBlank() -> "No matching items"; total == 0 -> "Good meals start here"; filter == "Basket" -> "Your basket is waiting"; else -> "You're all stocked up!" }, style = MaterialTheme.typography.titleMedium)
                            Text(when { query.isNotBlank() -> "Try a different name or quantity."; total == 0 -> "Tap + Add item to make it your own."; filter == "Basket" -> "Tap an item as you pick it up."; else -> "Check the Basket tab before you go." }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                GROCERY_AISLES.forEach { aisle ->
                    val aisleItems = groups[aisle].orEmpty()
                    if (aisleItems.isNotEmpty()) {
                        item(key = "aisle:$aisle") {
                            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val icon = when (aisle) { "Fruit & veg" -> Icons.Rounded.Eco; "Protein" -> Icons.Rounded.SetMeal; "Chilled & eggs" -> Icons.Rounded.Kitchen; "Bakery & grains" -> Icons.Rounded.BakeryDining; "Pantry" -> Icons.Rounded.Inventory2; else -> Icons.Rounded.LocalMall }
                                Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(aisle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text("${aisleItems.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        items(aisleItems, key = { it.id }) { item ->
                            Surface(shape = RoundedCornerShape(18.dp), color = if (item.checked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Row(
                                    Modifier.fillMaxWidth().toggleable(value = item.checked, role = Role.Checkbox, onValueChange = { vm.setChecked(item, it) }).padding(start = 12.dp, end = 4.dp, top = if (shopping) 12.dp else 6.dp, bottom = if (shopping) 12.dp else 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Checkbox(checked = item.checked, onCheckedChange = null)
                                    Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium, textDecoration = if (item.checked) TextDecoration.LineThrough else null, color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                                        if (item.quantity.isNotBlank()) Text(item.quantity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { removing = item }) { Icon(Icons.Rounded.DeleteOutline, "Remove ${item.name}", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                                }
                            }
                        }
                    }
                }
                if (checked > 0) item {
                    TextButton(onClick = { clearBasket = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.DoneAll, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Clear purchased items ($checked)")
                    }
                }
            }
            ExtendedFloatingActionButton(
                onClick = { adding = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Rounded.Add, null) }, text = { Text("Add item") },
            )
        }
    }
    if (adding) AddGroceryDialog(onDismiss = { adding = false }, onAdd = { name, qty -> vm.addGrocery(name, qty); adding = false })
    if (clearBasket) AlertDialog(
        onDismissRequest = { clearBasket = false }, icon = { Icon(Icons.Rounded.ShoppingBasket, null) },
        title = { Text("Ready for a fresh list?") }, text = { Text("Remove $checked purchased items? Everything you still need will stay on your list.") },
        confirmButton = { TextButton(onClick = { vm.clearChecked(); clearBasket = false }) { Text("Clear purchased") } },
        dismissButton = { TextButton(onClick = { clearBasket = false }) { Text("Keep items") } },
    )
    removing?.let { item ->
        AlertDialog(onDismissRequest = { removing = null }, title = { Text("Remove ${item.name}?") }, text = { Text("This item will be removed from your shopping list.") },
            confirmButton = { TextButton(onClick = { vm.deleteGrocery(item.id); removing = null }) { Text("Remove") } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AddGroceryDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, icon = { Icon(Icons.Rounded.AddShoppingCart, null) },
        title = { Text("What's on your list?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Item name") }, placeholder = { Text("e.g. Cherry tomatoes") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantity (optional)") }, placeholder = { Text("e.g. 500 g or 2 packs") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("1 kg", "500 g", "1 pack", "1 L").forEach { amount -> SuggestionChip(onClick = { quantity = amount }, label = { Text(amount) }) }
                }
                if (name.isNotBlank()) Text("Suggested aisle: ${groceryAisle(name)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = { Button(onClick = { onAdd(name.trim(), quantity.trim()) }, enabled = name.isNotBlank()) { Text("Add to list") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
