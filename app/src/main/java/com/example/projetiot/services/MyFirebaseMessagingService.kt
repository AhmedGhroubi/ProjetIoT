package com.example.projetiot.services

import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.projetiot.MainApplication
import com.example.projetiot.R

import com.example.projetiot.data.FridgeRepository
import com.example.projetiot.data.RetrofitClient
import com.example.projetiot.data.local.AppDatabase
import com.example.projetiot.data.local.Notification
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    // Lazily initialize the repository, ensuring it uses the application context
    val database by lazy { AppDatabase.getDatabase(this) }
    private val fridgeRepository: FridgeRepository by lazy{
        val app = application as MainApplication
        FridgeRepository(RetrofitClient.api, database.notificationDao())
    }

    /**
     * Called when a new FCM token is generated. This token is used to send push
     * notifications to this specific device.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token generated: $token")
        sendTokenToServer(token)
    }

    /**
     * Called when a new push notification is received.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        Log.d("FCM", "From: ${remoteMessage.from}")

        // Handle notifications with a payload
        remoteMessage.notification?.let {
            val title = it.title ?: "New Alert"
            val body = it.body ?: "You have a new alert."

            Log.d("FCM", "Message Notification Body: $body")

            // Save the notification to the local database
            GlobalScope.launch {
                fridgeRepository.insertNotification(Notification(title = title, message = body))
            }

            // Also, display a system notification so the user sees it immediately
            sendSystemNotification(title, body)
        }
    }

    private fun sendTokenToServer(token: String) {
        GlobalScope.launch {
            try {
                fridgeRepository.subscribeToNotifications(token)
                Log.d("FCM", "Token successfully sent to server.")
            } catch (e: Exception) {
                Log.e("FCM", "Failed to send token to server.", e)
            }
        }
    }

    private fun sendSystemNotification(title: String, message: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(this, "sensor_alerts")
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setAutoCancel(true) // Dismiss notification on tap
            .build()

        // Use a unique ID for the notification
        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}