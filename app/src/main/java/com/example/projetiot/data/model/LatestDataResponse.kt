package com.example.projetiot.data.model

import com.google.gson.annotations.SerializedName

data class LatestDataResponse(
    val timestamp: String,
    @SerializedName("sensorData")
    val sensorData: SensorData,
    @SerializedName("image_base64")
    val imageBase64: String,
    @SerializedName("detected_items")
    val eventType: String
)
