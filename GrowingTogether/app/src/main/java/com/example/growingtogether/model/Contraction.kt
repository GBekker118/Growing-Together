package com.example.growingtogether.model

// Contraction model
data class Contraction(
    val startTime: String,
    val endTime: String? = null,
    val durationSeconds: Double? = null,
    val intervalSincePreviousSeconds: Double? = null
)
