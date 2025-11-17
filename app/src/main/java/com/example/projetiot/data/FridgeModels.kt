package com.example.projetiot.data



import com.google.gson.annotations.SerializedName

/**
 * Represents the overall status of the fridge, fetched from the API.
 */
data class FridgeStatus(
    @SerializedName("id")
    val id: String,

    @SerializedName("temperature_celsius")
    val temperature: Double,

    @SerializedName("is_door_open")
    val isDoorOpen: Boolean,

    @SerializedName("items")
    val items: List<FoodItem>
)

/**
 * Represents a single food item inside the fridge.
 */
data class FoodItem(
    @SerializedName("name")
    val name: String,

    @SerializedName("expiry_date")
    val expiryDate: String, // Using String for simplicity, could be a Date object

    @SerializedName("quantity")
    val quantity: Int
)
