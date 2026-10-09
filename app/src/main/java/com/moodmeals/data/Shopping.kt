package com.moodmeals.data

import java.util.Locale

// Best-effort aisle suggestions, not nutritional or dietary classifications.
private val aisleKeywords = linkedMapOf(
    "Pantry" to setOf("oil", "salt", "pepper", "spice", "cinnamon", "honey", "sauce", "vinegar", "sugar", "flour", "cumin", "turmeric", "stock", "broth", "butter", "nuts", "seeds", "almonds", "walnuts", "tea", "coffee", "cocoa"),
    "Chilled & eggs" to setOf("milk", "yogurt", "yoghurt", "cheese", "cream", "eggs", "egg", "feta", "parmesan"),
    "Protein" to setOf("chicken", "beef", "fish", "salmon", "tuna", "shrimp", "prawns", "tofu", "tempeh", "lentils", "beans", "chickpeas", "turkey", "pork"),
    "Bakery & grains" to setOf("bread", "rice", "pasta", "oats", "oat", "quinoa", "noodles", "tortilla", "tortillas", "couscous", "spaghetti", "linguine"),
    "Fruit & veg" to setOf("apple", "apples", "banana", "bananas", "tomato", "tomatoes", "onion", "onions", "garlic", "spinach", "kale", "carrot", "carrots", "broccoli", "avocado", "avocados", "lemon", "lemons", "lime", "berries", "strawberries", "blueberries", "potato", "potatoes", "cucumber", "lettuce", "ginger", "peas", "mushrooms", "cabbage", "orange", "oranges", "mango", "pineapple", "basil", "parsley", "cilantro", "zucchini"),
)

val GROCERY_AISLES = listOf("Fruit & veg", "Protein", "Chilled & eggs", "Bakery & grains", "Pantry", "Other essentials")

fun groceryAisle(name: String): String {
    val words = name.lowercase(Locale.ROOT).split(Regex("[^a-z]+")).toSet()
    return aisleKeywords.entries.firstOrNull { (_, keys) -> words.any { it in keys } }?.key ?: "Other essentials"
}

fun shoppingItems(items: List<GroceryItem>, query: String, checked: Boolean?): List<GroceryItem> =
    items.filter { item ->
        (checked == null || item.checked == checked) &&
            (item.name.contains(query.trim(), ignoreCase = true) || item.quantity.contains(query.trim(), ignoreCase = true))
    }.sortedWith(compareBy<GroceryItem> { it.checked }.thenBy { it.name.lowercase(Locale.ROOT) })

fun shoppingShareText(items: List<GroceryItem>): String {
    val remaining = shoppingItems(items, "", false)
    if (remaining.isEmpty()) return "MoodMeals shopping list\n\nEverything is in the basket!"
    val groups = remaining.groupBy { groceryAisle(it.name) }
    return "MoodMeals shopping list\n\n" + GROCERY_AISLES.filter { it in groups }.joinToString("\n\n") { aisle ->
        aisle + "\n" + groups.getValue(aisle).joinToString("\n") { item ->
            "☐ ${item.name}" + if (item.quantity.isBlank()) "" else " — ${item.quantity}"
        }
    }
}
