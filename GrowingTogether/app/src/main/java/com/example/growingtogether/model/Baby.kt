package com.example.growingtogether.model

// Baby model
data class Baby(
    val babyID: String,
    val name: String?,
    val gender: String,
    val conceptionDate: String,
    val expectedDate: String?,
    val babyWeight: Float? = null,
    val length: Float? = null,
    val username: String
)