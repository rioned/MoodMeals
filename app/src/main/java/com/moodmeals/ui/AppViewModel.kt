package com.moodmeals.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.moodmeals.data.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    var loading by mutableStateOf(false); private set
    var message by mutableStateOf<String?>(null)

    var moods by mutableStateOf<List<Mood>>(emptyList()); private set
    var allRecipes by mutableStateOf<List<Recipe>>(emptyList()); private set
    var selectedMood by mutableStateOf<Mood?>(null); private set
    var moodRecipes by mutableStateOf<List<Recipe>>(emptyList()); private set
    var favorites by mutableStateOf<Set<Long>>(emptySet()); private set
    var profile by mutableStateOf<Profile?>(null); private set
    var weekStart by mutableStateOf(mondayOf(LocalDate.now())); private set
    var plans by mutableStateOf<List<MealPlan>>(emptyList()); private set
    var groceries by mutableStateOf<List<GroceryItem>>(emptyList()); private set
    var history by mutableStateOf<List<MoodLog>>(emptyList()); private set

    init { loadAll() }

    private fun launch(showLoading: Boolean = false, block: suspend () -> Unit) {
        viewModelScope.launch {
            if (showLoading) loading = true
            try { block() } catch (e: Exception) { message = e.message ?: "Something went wrong" }
            if (showLoading) loading = false
        }
    }

    fun recipe(id: Long): Recipe? = allRecipes.firstOrNull { it.id == id }
    val diet: String get() = profile?.diet ?: "any"

    fun loadAll() = launch(true) {
        moods = repo.moods()
        allRecipes = repo.allRecipes()
        favorites = repo.favoriteIds()
        profile = repo.profile()
        history = repo.moodHistory()
        groceries = repo.groceries()
        plans = repo.plansBetween(weekStart.toString(), weekStart.plusDays(6).toString())
    }

    // ---- Moods ----
    fun chooseMood(mood: Mood, note: String?) = launch(true) {
        selectedMood = mood
        moodRecipes = repo.recipesForMood(mood.id)
        repo.logMood(mood.id, note)
        history = repo.moodHistory()
    }

    fun visibleRecipes(list: List<Recipe>): List<Recipe> = list.filter { r ->
        when (diet) {
            "vegan" -> r.diet == "vegan"
            "vegetarian" -> r.diet != "any"
            else -> true
        }
    }

    // ---- Favorites ----
    fun toggleFavorite(recipeId: Long) = launch {
        val make = recipeId !in favorites
        repo.setFavorite(recipeId, make)
        favorites = if (make) favorites + recipeId else favorites - recipeId
    }

    // ---- Profile ----
    fun saveProfile(name: String, diet: String) = launch {
        repo.saveProfile(name, diet)
        profile = repo.profile()
        message = "Profile saved"
    }

    // ---- Planner ----
    fun shiftWeek(weeks: Long) = launch {
        weekStart = weekStart.plusWeeks(weeks)
        plans = repo.plansBetween(weekStart.toString(), weekStart.plusDays(6).toString())
    }

    fun planMeal(recipeId: Long, date: LocalDate, mealType: String) = launch {
        repo.planMeal(recipeId, date.toString(), mealType)
        reloadPlans()
        message = "Added to your plan"
    }

    fun removePlan(id: Long) = launch {
        repo.removePlan(id)
        reloadPlans()
    }

    private suspend fun reloadPlans() {
        plans = repo.plansBetween(weekStart.toString(), weekStart.plusDays(6).toString())
    }

    // ---- Grocery ----
    fun buildGroceryFromPlan() = launch(true) {
        val existing = groceries.map { it.name.lowercase() }.toSet()
        val merged = linkedMapOf<String, MutableList<String>>()
        plans.mapNotNull { recipe(it.recipeId) }.forEach { r ->
            r.ingredients.forEach { ing ->
                merged.getOrPut(ing.name) { mutableListOf() }.add(ing.quantity)
            }
        }
        val fresh = merged.filterKeys { it.lowercase() !in existing }
            .map { (name, qtys) -> GroceryInsert(name, qtys.filter { it.isNotBlank() }.joinToString(" + ")) }
        repo.addGrocery(fresh)
        groceries = repo.groceries()
        message = if (fresh.isEmpty()) "Nothing new to add" else "Added ${fresh.size} items"
    }

    fun addGrocery(name: String, qty: String) = launch {
        if (name.isBlank()) return@launch
        repo.addGrocery(listOf(GroceryInsert(name.trim(), qty.trim())))
        groceries = repo.groceries()
    }

    fun shopRecipe(recipe: Recipe) = launch {
        val fresh = recipeShoppingItems(recipe.ingredients, repo.groceries())
        if (fresh.isNotEmpty()) repo.addGrocery(fresh)
        groceries = repo.groceries()
        message = if (fresh.isEmpty()) "These ingredients are already on your list" else "Added ${fresh.size} ingredients to Groceries"
    }

    fun setChecked(item: GroceryItem, checked: Boolean) = launch {
        repo.setChecked(item.id, checked)
        groceries = repo.groceries()
    }

    fun deleteGrocery(id: Long) = launch {
        repo.deleteGrocery(id)
        groceries = repo.groceries()
    }

    fun clearChecked() = launch {
        repo.clearChecked()
        groceries = repo.groceries()
    }
}

fun mondayOf(d: LocalDate): LocalDate = d.minusDays((d.dayOfWeek.value - 1).toLong())
