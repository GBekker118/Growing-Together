package com.example.growingtogether.notifications

import android.content.Context

object PregnancyPrefs {
    // SharedPreferences of weekly data
    private const val PREFS_NAME = "pregnancy_week_prefs"

    // Creates unique key for each baby's last notified week
    private fun keyForBaby(babyId: String) = "lastWeek_$babyId"

    // Reads the last week a notification was sent for this baby
    fun getLastNotifiedWeek(context: Context, babyId: String): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Returns -1 if no notification has ever been sent
        return prefs.getInt(keyForBaby(babyId), -1)
    }

    // Saves the week number so we don't notify again in the same week
    fun setLastNotifiedWeek(context: Context, babyId: String, week: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(keyForBaby(babyId), week).apply()
    }
}
