package com.example.growingtogether.notifications

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object PregnancyUtils {
    @RequiresApi(Build.VERSION_CODES.O)
    private val isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")

    // Parse the stored conception ISO string to LocalDate (UTC)
    @RequiresApi(Build.VERSION_CODES.O)
    fun parseConceptionLocalDate(conceptionIso: String): LocalDate {
        val instant = Instant.parse(conceptionIso)
        return instant.atZone(ZoneOffset.UTC).toLocalDate()
    }

    // Calculate expected due date = conception + 280 days
    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateDueDateIsoFromConception(conceptionIso: String): String {
        val conceptionDate = parseConceptionLocalDate(conceptionIso)
        val dueDate = conceptionDate.plusDays(280)
        // Return ISO aligned with your existing format
        return dueDate.atStartOfDay(ZoneOffset.UTC).format(isoFormatter)
    }

    // Calculate weeks elapsed from conception to today (0-40+, negative before)
    @RequiresApi(Build.VERSION_CODES.O)
    fun weeksFromConception(conceptionIso: String): Int {
        val conceptionDate = parseConceptionLocalDate(conceptionIso)
        val today = java.time.LocalDate.now(ZoneOffset.UTC)
        return ChronoUnit.WEEKS.between(conceptionDate, today).toInt()
    }
}
