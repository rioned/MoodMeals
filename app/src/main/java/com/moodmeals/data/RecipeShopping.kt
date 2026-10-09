package com.moodmeals.data

import java.util.Locale

/** Add only missing names; preserve quantities rather than guessing unit conversions. */
fun recipeShoppingItems(ingredients: List<Ingredient>, existing: List<GroceryItem>): List<GroceryInsert> {
    val names = existing.map { it.name.trim().lowercase(Locale.ROOT) }.toSet()
    return ingredients.filter { it.name.isNotBlank() }
        .groupBy { it.name.trim().lowercase(Locale.ROOT) }
        .filterKeys { it !in names }
        .values.map { group ->
            GroceryInsert(group.first().name.trim(), group.map { it.quantity.trim() }.filter { it.isNotBlank() }.joinToString(" + "))
        }
}
