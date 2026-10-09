package com.moodmeals.data

import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeShoppingTest {
    @Test fun `recipe shopping skips existing items and combines repeated ingredients`() {
        val ingredients = listOf(Ingredient(" Tomatoes ", "2"), Ingredient("tomatoes", "1"), Ingredient("Salt", "pinch"), Ingredient("", "1"))
        val existing = listOf(GroceryItem(1, " SALT ", "", true))
        assertEquals(listOf(GroceryInsert("Tomatoes", "2 + 1")), recipeShoppingItems(ingredients, existing))
    }

    @Test fun `recipe shopping handles empty lists and quantities`() {
        assertEquals(emptyList<GroceryInsert>(), recipeShoppingItems(emptyList(), emptyList()))
        assertEquals(listOf(GroceryInsert("Rice", "")), recipeShoppingItems(listOf(Ingredient("Rice")), emptyList()))
    }
}
