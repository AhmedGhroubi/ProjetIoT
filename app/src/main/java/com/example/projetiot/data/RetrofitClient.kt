package com.example.projetiot.data
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// In app/src/main/java/com/example/projetiot/data/RetrofitClient.kt
object RetrofitClient {

    // IMPORTANT: Replace this with your actual API's base URL.
    // If you are testing with a local server on your computer, use http://10.0.2.2:PORT/
    // because the Android emulator runs in its own virtual machine.
    private const val BASE_URL = "https://api.your-iot-project.com/"

    // A "lazy" delegate means the ApiService will only be created the very first time it's accessed.
    val apiService: com.google.firebase.appdistribution.gradle.ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
            .build()
            .create(ApiService::class.java)
    }
}