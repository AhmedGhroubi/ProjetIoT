package com.example.projetiot.data

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

// In app/src/main/java/com/example/projetiot/data/ApiService.kt
interface ApiService {

    /**
     * Fetches the current status of a specific fridge.
     * The {fridgeId} part of the URL will be replaced by the value passed to the function.
     * For example, getFridgeStatus("my_fridge_123") would call "/fridge/my_fridge_123/status".
     */
    @GET("fridge/{fridgeId}/status")
    suspend fun getFridgeStatus(@Path("fridgeId") fridgeId: String): Response<FridgeStatus>

    // You could add more API calls here later, for example:
    // @POST("fridge/{fridgeId}/settings")
    // suspend fun updateFridgeSettings(...)
}