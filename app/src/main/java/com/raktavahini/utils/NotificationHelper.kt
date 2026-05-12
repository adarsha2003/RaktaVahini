package com.raktavahini.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.raktavahini.MainActivity
import com.raktavahini.R

class NotificationHelper(private val context: Context) {
    private val channelId = "raktavahini_channel"
    private val emergencyChannelId = "emergency_channel"
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
        createEmergencyChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Donation Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for blood donations"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createEmergencyChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                emergencyChannelId,
                "Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Urgent notifications for nearby blood requests"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showThankYouNotification() {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Standard icon
            .setContentTitle("Thank You, Hero!")
            .setContentText("Your recent blood donation has been logged. You are saving lives!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }

    fun showEmergencyNotification(bloodGroup: String, urgency: String, lat: Double, lng: Double) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, emergencyChannelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("URGENT: $bloodGroup Blood Needed!")
            .setContentText("Urgency: $urgency. Tap to see location.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(0, "Open App", pendingIntent)
            .build()

        notificationManager.notify(1002, notification)
    }
}
