package com.example.growingtogether.model

// Event data class
data class Event(
    val eventID: String? = null,
    val username: String? = null,
    val title: String? = null,
    val description: String? = null,
    val date: String? = null,
    val time: String? = null,
    val category: String? = null
)