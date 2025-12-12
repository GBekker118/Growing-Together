package com.example.growingtogether.model

// Contraction Session Stats model
data class ContractionSessionStats(
    val username: String,
    val sessionId: String,
    val startTime: String,
    val endTime: String?,
    val totalContractions: Int,
    val averageDurationSeconds: Double,
    val averageIntervalSeconds: Double,
    val contractions: List<Contraction>
)