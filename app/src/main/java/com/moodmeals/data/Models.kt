package com.moodmeals.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Mood(
    val id: String,
    val label: String,
    val emoji: String,
    val description: String,
    @SerialName("sort_order") val sortOrder: Int = 0,
)

@Serializable
data class Ingredient(val name: String, val quantity: String = "")

@Serializable
data class Recipe(
    val id: Long,
    val title: String,
    val description: String = "",
    val emoji: String = "🍽️",
    @SerialName("meal_type") val mealType: String,
    val diet: String = "any",
    @SerialName("prep_minutes") val prepMinutes: Int = 15,
    val calories: Int = 0,
    val servings: Int = 2,
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<String> = emptyList(),
    @SerialName("why_it_helps") val whyItHelps: String = "",
)

@Serializable
data class RecipeMoodRow(val recipe: Recipe)

@Serializable
data class Profile(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String? = null,
    val diet: String = "any",
)

@Serializable
data class FavoriteRow(@SerialName("recipe_id") val recipeId: Long)

@Serializable
data class FavoriteInsert(@SerialName("recipe_id") val recipeId: Long)

@Serializable
data class MealPlan(
    val id: Long = 0,
    @SerialName("recipe_id") val recipeId: Long,
    @SerialName("plan_date") val planDate: String,
    @SerialName("meal_type") val mealType: String,
)

@Serializable
data class MealPlanInsert(
    @SerialName("recipe_id") val recipeId: Long,
    @SerialName("plan_date") val planDate: String,
    @SerialName("meal_type") val mealType: String,
)

@Serializable
data class MoodLog(
    val id: Long = 0,
    @SerialName("mood_id") val moodId: String,
    val note: String? = null,
    @SerialName("logged_at") val loggedAt: String = "",
)

@Serializable
data class MoodLogInsert(
    @SerialName("mood_id") val moodId: String,
    val note: String? = null,
)

@Serializable
data class GroceryItem(
    val id: Long = 0,
    val name: String,
    val quantity: String = "",
    val checked: Boolean = false,
)

@Serializable
data class GroceryInsert(val name: String, val quantity: String = "")

val MEAL_TYPES = listOf("breakfast", "lunch", "dinner", "snack")
val DIETS = listOf("any", "vegetarian", "vegan")
