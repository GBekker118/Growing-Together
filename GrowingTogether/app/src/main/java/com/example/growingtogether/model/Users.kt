package com.example.growingtogether.model

// User model
data class Users(
    val username: String,
    val email: String,
    val password: String,
    val relations: String,
    val firstName: String,
    val lastName: String,
    val weight: Float? = null
)