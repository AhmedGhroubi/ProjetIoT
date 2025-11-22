package com.example.projetiot.data

import android.util.Log
import com.example.projetiot.data.local.Notification
import com.example.projetiot.data.local.NotificationDao
import com.example.projetiot.data.model.LatestDataResponse

class FridgeRepository(
    private val apiService: ApiService,
    private val notificationDao: NotificationDao
) {

    suspend fun getFridgeContents(): FridgeResponse {
        try {
            return apiService.getFridgeContents()
        } catch (e: Exception) {
            Log.e("FridgeRepository", "Failed to get fridge contents", e)
            throw e
        }
    }

    suspend fun getRecipes(): RecipeResponse {
        try {
            return apiService.getRecipes()
        } catch (e: Exception) {
            Log.e("FridgeRepository", "Failed to get recipes", e)
            throw e
        }
    }

    suspend fun getLatestData(): LatestDataResponse {
        try {
            return apiService.getLatestData()
        } catch (e: Exception) {
            Log.e("FridgeRepository", "Failed to get latest data", e)
            throw e
        }
    }

    fun getAllNotifications() = notificationDao.getAllNotifications()

    fun getUnreadNotificationCount() = notificationDao.getUnreadNotificationCount()

    suspend fun markNotificationAsRead(notificationId: Int) {
        notificationDao.markAsRead(notificationId)
    }

    suspend fun insertNotification(notification: Notification) {
        notificationDao.insert(notification)
    }

    suspend fun deleteAllNotifications() {
        notificationDao.deleteAll()
    }

    suspend fun subscribeToNotifications(token: String) {
        apiService.subscribeToNotifications(SubscriptionRequest(token))
    }
}