// PregnancyWeekWorker.kt
package com.example.growingtogether.notifications

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.growingtogether.api.RetrofitClient

class PregnancyWeekWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result {
        try {
            // Load saved username from user session
            val shared = applicationContext.getSharedPreferences("user_session", Context.MODE_PRIVATE)
            val username = shared.getString("username", null) ?: return Result.success()

            // Fetch all babies linked to the logged-in user
            val babies = try {
                RetrofitClient.instance.getBabyInfo(username)
            } catch (e: Exception) {
                Log.e("PregWeekWorker", "API error: ${e.message}")
                return Result.retry()
            }

            // Loop through each baby and check if a new week has started
            for (baby in babies) {
                // If baby.babyID is empty, skip or build fallback key
                val babyKey = baby.babyID?.takeIf { it.isNotEmpty() } ?: (baby.username + "_local")
                val last = PregnancyPrefs.getLastNotifiedWeek(applicationContext, babyKey)
                if (!baby.conceptionDate.isNullOrEmpty()) {
                    val weeks = PregnancyUtils.weeksFromConception(baby.conceptionDate)
                    if (weeks in 0..40 && weeks != last) {
                        WeeklyPregnancyNotifications.sendWeeklyUpdate(applicationContext, babyKey, baby.name, weeks)
                        PregnancyPrefs.setLastNotifiedWeek(applicationContext, babyKey, weeks)
                    }
                }
            }
            return Result.success()
        } catch (e: Exception) {
            Log.e("PregWeekWorker", "Unhandled: ${e.message}")
            return Result.retry()
        }
    }
}
