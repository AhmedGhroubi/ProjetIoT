package com.example.projetiot.data

import com.google.gson.annotations.SerializedName
import java.util.Calendar


/**
 * Data models for the Smart Fridge API.
 */

// --- Models for /api/fridge-contents ---

/**
 * Response body for [GET /api/fridge-contents].
 * Contains a count and a list of all items.
 */
data class FridgeResponse(
    val count: Int,
    val items: List<FridgeItem>
)

/**
 * Represents a single item in the fridge.
 * This includes data from the DB and the dynamically-added 'imageUrl'.
 */
data class FridgeItem(
    val name: String,
    val expiration_date: String?, // ISO date string, e.g., "2025-11-20T00:00:00.000Z"
    val is_approximate: Boolean?,
    val imageUrl: String ,// URL to TheMealDB ingredient image
    // You may also get the MongoDB '_id' field if you need it:
     @SerializedName("_id") val id: String
)

/**
 * Response body for [GET /api/recipe].
 * Contains the item used for the search and a list of recipe results.
 */
data class RecipeResponse(
    val recipe_for_item: RecipeForItem,
    val recipes: List<RecipeInfo>
)

/**
 * Details about the item that the recipes are based on.
 */
data class RecipeForItem(
    val name: String,
    val image: String // URL to TheMealDB ingredient image
)

/**
 * Represents a single recipe idea from TheMealDB.
 */
data class RecipeInfo(
    val title: String,
    val description: String,
    val thumbnail: String, // URL to the recipe image
    val source: String? // URL to the recipe source (website or YouTube)
)


// --- DATA CLASSES (The missing part) ---

/**
 * Response body for [GET /api/fridge-contents].
 * Matches the 'FridgeResponse' from our Node.js server.
 */

/**
 * Represents a single item in the fridge.
 * I'm naming this 'Product' to match your Composable code.
 */
data class Product(
    val name: String,
    // Use @SerializedName to match the snake_case from the server
    @SerializedName("expiration_date") val expiration_date: String?, // Make this nullable
    @SerializedName("is_approximate") val is_approximate: Boolean?,
    @SerializedName("imageUrl") val imageUrl: String
)


// --- HELPER FUNCTIONS (Updated for null-safety) ---

fun calculateDaysRemaining(expirationDate: String?): Int {
    // If no date, treat as "safe"
    if (expirationDate == null) return 999

    return try {
        // Your existing logic was good, just moved inside the try
        val dateString = expirationDate.split("T")[0]
        val parts = dateString.split("-")
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        val day = parts[2].toInt()

        val calendar = Calendar.getInstance()
        val expCalendar = Calendar.getInstance()
        expCalendar.set(year, month - 1, day)

        val diffMs = expCalendar.timeInMillis - calendar.timeInMillis
        // Use .toInt() at the end
        (diffMs / (1000 * 60 * 60 * 24)).toInt()
    } catch (e: Exception) {
        -99 // Return a specific error number
    }
}

fun formatDate(expirationDate: String?): String {
    // If no date, return "N/A"
    if (expirationDate == null) return "N/A"

    return try {
        // Your existing logic
        val dateString = expirationDate.split("T")[0]
        val parts = dateString.split("-")
        "$parts[2] / $parts[1] / $parts[0]"
    } catch (e: Exception) {
        "Invalid Date"
    }
}