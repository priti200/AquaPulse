package com.aquapulse.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.aquapulse.app.MainActivity
import com.aquapulse.app.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Firebase Cloud Messaging Service for handling push notifications
 * Receives notifications about nearby water quality alerts
 */
@AndroidEntryPoint
class AquaPulseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val CHANNEL_ID = "aquapulse_alerts"
        private const val NOTIFICATION_ID = 1001
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        // Handle notification payload
        message.notification?.let { notification ->
            showNotification(
                title = notification.title ?: "Water Quality Alert",
                body = notification.body ?: "New water quality issue reported nearby"
            )
        }

        // Handle data payload
        message.data.isNotEmpty().let {
            handleDataPayload(message.data)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send token to server for targeted notifications
        sendTokenToServer(token)
    }

    private fun showNotification(title: String, body: String) {
        createNotificationChannel()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Water Quality Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications about water quality issues in your area"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun handleDataPayload(data: Map<String, String>) {
        // Handle custom data payload
        val alertType = data["alert_type"]
        val severity = data["severity"]
        val location = data["location"]
        
        // Process based on alert type
        // Could trigger local database updates, etc.
    }

    private fun sendTokenToServer(token: String) {
        // TODO: Send FCM token to your backend server
        // This allows targeted notifications based on user location
    }
}

