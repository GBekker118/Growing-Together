package com.example.growingtogether.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.example.growingtogether.R
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.model.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.*

class NotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    // Function that starts worker and checks today's events
    @RequiresApi(Build.VERSION_CODES.O)
    override fun doWork(): Result {

        val title = inputData.getString("title")
        val message = inputData.getString("message")
        val eventId = inputData.getString("eventId")

        return if (!title.isNullOrEmpty() && !message.isNullOrEmpty() && !eventId.isNullOrEmpty()) {
            // Worker scheduled to show notification
            Log.d("NotificationWorker", "Executing showNotification for eventId=$eventId at ${LocalDateTime.now()}")
            if (!hasNotified(eventId)) {
                showNotification(title, message, eventId)
                markNotified(eventId)
            } else {
                Log.d("NotificationWorker", "Already notified for eventId=$eventId today.")
            }
            Result.success()
        } else {
            // Worker fetches events from API and schedules notifications
            val sharedPrefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
            val username = sharedPrefs.getString("username", null)
            if (username.isNullOrEmpty()) {
                Log.e("NotificationWorker", "No logged-in user found")
                Result.failure()
            } else {
                fetchEventsAndSchedule(username)
                Result.success()
            }
        }
    }

    // Function to fetch events from API
    @RequiresApi(Build.VERSION_CODES.O)
    private fun fetchEventsAndSchedule(username: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance.getEvents(username)
                if (response.isSuccessful) {
                    val events = response.body() ?: emptyList()
                    Log.d("NotificationWorker", "Fetched ${events.size} events for $username")
                    for (event in events) {
                        scheduleNotification(event)
                    }
                } else {
                    Log.e("NotificationWorker", "API error: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("NotificationWorker", "Error fetching events: ${e.message}")
            }
        }
    }

    // Function to check if an event is today and notifies user
    @RequiresApi(Build.VERSION_CODES.O)
    private fun scheduleNotification(event: Event) {
        val eventDateTime = try {
            event.date?.let { date ->
                event.time?.let { time -> convertToLocalDateTime(date, time) }
            } ?: return
        } catch (e: Exception) {
            Log.e("NotificationWorker", "Error parsing event date/time for '${event.title}': ${e.message}")
            return
        }

        val notifyWindowStart = eventDateTime.minusHours(2)
        val notifyWindowEnd = eventDateTime.plusMinutes(10)
        val now = LocalDateTime.now()

        if (now.isAfter(notifyWindowEnd)) {
            Log.d("NotificationWorker", "Skipping past event '${event.title}' (Event: $eventDateTime, Now: $now)")
            return
        }

        val delayMillis = if (now.isAfter(notifyWindowStart)) {
            0L
        } else {
            Duration.between(now, notifyWindowStart).toMillis()
        }

        Log.d(
            "NotificationWorker",
            "Scheduling '${event.title}' | Event time: $eventDateTime | Notify window: $notifyWindowStart → $notifyWindowEnd | Current time: $now | Delay(ms): $delayMillis"
        )

        val workData = workDataOf(
            "title" to (event.title ?: "Event"),
            "message" to "Starts at ${eventDateTime.toLocalTime()}",
            "eventId" to event.eventID.toString()
        )

        val request = OneTimeWorkRequestBuilder<NotificationWorker>()
            .setInitialDelay(delayMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
            .setInputData(workData)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    // Function to display notification
    @RequiresApi(Build.VERSION_CODES.O)
    private fun showNotification(title: String, message: String, eventId: String) {
        val channelId = "event_channel"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Event Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notificationColor = ContextCompat.getColor(context, R.color.purple)

        val intent = android.content.Intent(context, com.example.growingtogether.MainActivity::class.java).apply {
            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigateTo", "event_calender")
            putExtra("eventId", eventId)
        }

        val pendingIntent = android.app.PendingIntent.getActivity(
            context,
            eventId.hashCode(),
            intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                    (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) android.app.PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setColor(notificationColor)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(eventId.hashCode(), notification)
    }

    // Function to check if the notification for this event has already been shown today
    @RequiresApi(Build.VERSION_CODES.O)
    private fun hasNotified(eventId: String): Boolean {
        val prefs = context.getSharedPreferences("event_notifications", Context.MODE_PRIVATE)
        val lastNotified = prefs.getString(eventId, "")
        return lastNotified == LocalDate.now().toString()
    }

    // Function to mark an event that has been notified today
    @RequiresApi(Build.VERSION_CODES.O)
    private fun markNotified(eventId: String) {
        val prefs = context.getSharedPreferences("event_notifications", Context.MODE_PRIVATE)
        prefs.edit().putString(eventId, LocalDate.now().toString()).apply()
    }

    // Function to check if the app is currently open and visible to the user.
    private fun isAppInForeground(context: Context): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val appProcesses = activityManager.runningAppProcesses ?: return false
        val packageName = context.packageName
        for (appProcess in appProcesses) {
            if (appProcess.importance == android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
                && appProcess.processName == packageName
            ) {
                return true
            }
        }
        return false
    }

    companion object {
        // Convert date/time
        @RequiresApi(Build.VERSION_CODES.O)
        private fun convertToLocalDateTime(dateStr: String, timeStr: String): LocalDateTime {
            return try {
                val instant = Instant.parse(dateStr)
                val baseDateTime = instant.atZone(ZoneId.systemDefault()).toLocalDateTime()

                val timeParts = timeStr.split(":")
                val hour = timeParts.getOrNull(0)?.toIntOrNull() ?: 0
                val minute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

                baseDateTime.withHour(hour).withMinute(minute).withSecond(0)
            } catch (e: Exception) {
                Log.e("NotificationWorker", "Date parsing failed for '$dateStr' and '$timeStr': ${e.message}")
                LocalDateTime.now()
            }
        }

        // Function to schedule a notification for any event immediately
        @RequiresApi(Build.VERSION_CODES.O)
        fun scheduleNotificationForEvent(context: Context, event: Event) {
            val eventDateTime = try {
                event.date?.let { date -> event.time?.let { time -> convertToLocalDateTime(date, time) } }
            } catch (e: Exception) {
                Log.e("NotificationWorker", "Error parsing event date/time for '${event.title}': ${e.message}")
                return
            } ?: return

            val notifyWindowStart = eventDateTime.minusHours(2)
            val notifyWindowEnd = eventDateTime.plusMinutes(10)
            val now = LocalDateTime.now()

            if (now.isAfter(notifyWindowEnd)) return

            val delayMillis = if (now.isAfter(notifyWindowStart)) 0L
            else Duration.between(now, notifyWindowStart).toMillis()

            val workData = workDataOf(
                "title" to (event.title ?: "Event"),
                "message" to "Starts at ${eventDateTime.toLocalTime()}",
                "eventId" to event.eventID.toString()
            )

            val request = OneTimeWorkRequestBuilder<NotificationWorker>()
                .setInitialDelay(delayMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
                .setInputData(workData)
                .addTag(event.eventID!!)  // tag it
                .build()

            // Enqueue unique work to prevent duplicates
            WorkManager.getInstance(context).enqueueUniqueWork(
                "notify_event_${event.eventID}",
                ExistingWorkPolicy.KEEP,
                request
            )

            Log.d("NotificationWorker", "Scheduled notification for '${event.title}' in $delayMillis ms")
        }
    }
}
