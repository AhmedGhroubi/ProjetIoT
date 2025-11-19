package com.example.projetiot.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton object to create and hold the Retrofit API instance.
 */
object RetrofitClient {

    // Your server's base URL
    private const val BASE_URL = "https://fxqxbnqv-5001.uks1.devtunnels.ms/"

    // 1. Build the Retrofit instance
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create()) // Use Gson to parse JSON
        .build()

    // 2. Define the 'api' variable
    // This is the line that defines 'api'.
    // Retrofit takes your 'FridgeApi' interface and creates a fully
    // functional class from it.
    val api: ApiService = retrofit.create(ApiService::class.java)
}