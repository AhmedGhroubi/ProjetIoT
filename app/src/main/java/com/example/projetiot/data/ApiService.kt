package com.example.projetiot.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

// In app/src/main/java/com/example/projetiot/data/ApiService.kt
interface ApiService {

    /**
     * [GET] Fetches the current list of items in the fridge.
     * Corresponds to: GET /api/fridge-contents
     */
    @GET("api/fridge-contents")
    suspend fun getFridgeContents(): FridgeResponse

    /**
     * [GET] Fetches recipe ideas based on fridge inventory.
     * Prioritizes items expiring soon.
     * Corresponds to: GET /api/recipe
     */
    @GET("api/recipe")
    suspend fun getRecipes(): RecipeResponse
}