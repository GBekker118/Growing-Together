package com.example.growingtogether.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.growingtogether.MainActivity

object WeeklyPregnancyNotifications {
    // Unique ID for the notification channel
    private const val CHANNEL_ID = "pregnancy_weekly_channel"

    // Visible name of the channel in system settings
    private const val CHANNEL_NAME = "Pregnancy Weekly Updates"

    // Creates the notification channel, needed so that the app can show notifications
    private fun ensureChannel(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(channel)
        }
    }

    // Sends the weekly pregnancy notification
    fun sendWeeklyUpdate(context: Context, babyId: String, babyName: String?, week: Int) {
        ensureChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigateTo", "dashboard")
            putExtra("babyId", babyId)
        }
        val pending = PendingIntent.getActivity(
            context,
            (babyId + week).hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val title = "Week $week update"
        val text = "${babyName ?: "Your baby"} has entered week $week — tap for this week's insights."

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()

        nm.notify(("weekly_$babyId").hashCode(), notification)
    }
}
