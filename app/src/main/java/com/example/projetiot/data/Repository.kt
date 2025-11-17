package com.example.projetiot.data

import android.util.Log

/**
 * Repository to manage all data related to the smart fridge.
 *
 * This class is the single source of truth for fridge data.
 * It abstracts away the data source (network, local database, etc.)
 * from the ViewModels.
 *
 * @param apiService The Retrofit service for network calls.
 * // You might also add:
 * // @param fridgeItemDao The Room DAO for local caching.
 */
class FridgeRepository(
    private val apiService: ApiService
    // private val fridgeItemDao: FridgeItemDao
) {

    /**
     * Fetches the current list of items in the fridge.
     * * In a real app, this would also handle error mapping
     * and potentially save the result to a local Room database.
     */
    suspend fun getFridgeContents(): FridgeResponse {
        // For now, it just calls the API directly.
        // We wrap it in a try/catch to handle network errors.
        try {
            return apiService.getFridgeContents()
        } catch (e: Exception) {
            // In a real app, you'd log this error and might
            // return a custom Error state or throw a custom exception.
            Log.e("FridgeRepository", "Failed to get fridge contents", e)
            throw e // Re-throw for the ViewModel to catch
        }
    }

    /**
     * Fetches recipe ideas from the server.
     */
    suspend fun getRecipes(): RecipeResponse {
        try {
            return apiService.getRecipes()
        } catch (e: Exception) {
            Log.e("FridgeRepository", "Failed to get recipes", e)
            throw e
        }
    }
}