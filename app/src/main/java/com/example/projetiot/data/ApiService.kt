package com.example.projetiot.data

import com.example.projetiot.data.model.LatestDataResponse
import com.example.projetiot.data.model.SensorData
import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class SubscriptionRequest(
    @SerializedName("fcmToken") val fcmToken: String
)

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

    /**
     * [GET] Fetches the most recent image and sensor data from the fridge.
     * Corresponds to: GET /api/latest-data
     */
    @GET("api/latest-data")
    suspend fun getLatestData(): LatestDataResponse

    @GET("api/latest-sensor-data")
    suspend fun getLatestSensorData(): SensorData

    /**
     * [POST] Subscribes a device to receive push notifications.
     * Corresponds to: POST /api/subscribe
     */
    @POST("api/subscribe")
    suspend fun subscribeToNotifications(@Body request: SubscriptionRequest)
}