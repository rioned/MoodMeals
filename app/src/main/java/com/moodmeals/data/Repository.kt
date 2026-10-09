package com.moodmeals.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDateTime

@Serializable
private data class Catalog(
    val moods: List<Mood>,
    val recipes: List<Recipe>,
    val links: List<Link>,
) {
    @Serializable
    data class Link(val recipe_id: Long, val mood_id: String)
}

/** Everything the user creates; persisted as one JSON file in app-private storage. */
@Serializable
private data class UserData(
    val profile: Profile = Profile("local"),
    val favorites: Set<Long> = emptySet(),
    val plans: List<MealPlan> = emptyList(),
    val logs: List<MoodLog> = emptyList(),
    val groceries: List<GroceryItem> = emptyList(),
    val nextId: Long = 1,
)

/** Local-only data layer: catalog is bundled in assets, user data lives on the device. */
class Repository(context: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = File(context.filesDir, "userdata.json")

    private val catalog: Catalog =
        json.decodeFromString(context.assets.open("catalog.json").bufferedReader().use { it.readText() })

    private var data: UserData =
        runCatching { json.decodeFromString<UserData>(file.readText()) }.getOrDefault(UserData())

    private fun update(block: (UserData) -> UserData) {
        data = block(data)
        val tmp = File(file.path + ".tmp")
        tmp.writeText(json.encodeToString(UserData.serializer(), data))
        tmp.renameTo(file)
    }

    private fun newId(): Long { val id = data.nextId; update { it.copy(nextId = id + 1) }; return id }

    // ---- Catalog ----
    fun moods(): List<Mood> = catalog.moods.sortedBy { it.sortOrder }
    fun allRecipes(): List<Recipe> = catalog.recipes.sortedBy { it.title }
    fun recipesForMood(moodId: String): List<Recipe> {
        val ids = catalog.links.filter { it.mood_id == moodId }.map { it.recipe_id }.toSet()
        return catalog.recipes.filter { it.id in ids }
    }

    // ---- Profile ----
    fun profile(): Profile = data.profile
    fun saveProfile(name: String, diet: String) =
        update { it.copy(profile = Profile("local", name.ifBlank { null }, diet)) }

    // ---- Favorites ----
    fun favoriteIds(): Set<Long> = data.favorites
    fun setFavorite(recipeId: Long, favorite: Boolean) =
        update { it.copy(favorites = if (favorite) it.favorites + recipeId else it.favorites - recipeId) }

    // ---- Meal plan ----
    fun plansBetween(from: String, to: String): List<MealPlan> =
        data.plans.filter { it.planDate in from..to }

    fun planMeal(recipeId: Long, date: String, mealType: String) {
        val id = newId()
        update { d ->
            d.copy(plans = d.plans.filterNot { it.planDate == date && it.mealType == mealType } +
                MealPlan(id, recipeId, date, mealType))
        }
    }

    fun removePlan(id: Long) = update { d -> d.copy(plans = d.plans.filterNot { it.id == id }) }

    // ---- Mood log ----
    fun logMood(moodId: String, note: String?) {
        val id = newId()
        update { d ->
            d.copy(logs = d.logs + MoodLog(id, moodId, note?.ifBlank { null }, LocalDateTime.now().toString()))
        }
    }

    fun moodHistory(limit: Int = 30): List<MoodLog> = data.logs.sortedByDescending { it.loggedAt }.take(limit)

    // ---- Grocery ----
    fun groceries(): List<GroceryItem> = data.groceries.sortedWith(compareBy({ it.checked }, { it.name }))

    fun addGrocery(items: List<GroceryInsert>) {
        val added = items.map { GroceryItem(newId(), it.name, it.quantity) }
        update { it.copy(groceries = it.groceries + added) }
    }

    fun setChecked(id: Long, checked: Boolean) =
        update { d -> d.copy(groceries = d.groceries.map { if (it.id == id) it.copy(checked = checked) else it }) }

    fun deleteGrocery(id: Long) = update { d -> d.copy(groceries = d.groceries.filterNot { it.id == id }) }
    fun clearChecked() = update { d -> d.copy(groceries = d.groceries.filterNot { it.checked }) }
}
