package com.moodmeals.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingTest {
    @Test fun `shopping view searches names and quantities and hides basket items`() {
        val items = listOf(GroceryItem(1, "Tomatoes", "500 g"), GroceryItem(2, "Rice", "1 kg", true))
        assertEquals(listOf(1L), shoppingItems(items, " 500 ", false).map { it.id })
        assertEquals(emptyList<GroceryItem>(), shoppingItems(items, "rice", false))
        assertEquals(listOf(2L), shoppingItems(items, "RICE", true).map { it.id })
        assertEquals(2, shoppingItems(items, "", null).size)
    }

    @Test fun `share list includes only remaining items with their quantities`() {
        val text = shoppingShareText(listOf(GroceryItem(1, "Tomatoes", "500 g"), GroceryItem(2, "Rice", "1 kg", true)))
        assertEquals("MoodMeals shopping list\n\nFruit & veg\n☐ Tomatoes — 500 g", text)
        assertEquals("MoodMeals shopping list\n\nEverything is in the basket!", shoppingShareText(emptyList()))
    }

    @Test fun `ingredients are grouped by useful store aisles`() {
        assertEquals("Fruit & veg", groceryAisle("  Cherry Tomatoes  "))
        assertEquals("Chilled & eggs", groceryAisle("Greek yogurt"))
        assertEquals("Protein", groceryAisle("Chicken breast"))
        assertEquals("Bakery & grains", groceryAisle("Brown rice"))
        assertEquals("Pantry", groceryAisle("Olive oil"))
        assertEquals("Other essentials", groceryAisle("Kitchen towels"))
    }
}
