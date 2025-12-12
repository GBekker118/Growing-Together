package com.example.growingtogether.model

// Contraction Session model
data class ContractionSession(
    val sessionId: String,
    val username: String,
    val contractions: List<Contraction> = emptyList(),
)
