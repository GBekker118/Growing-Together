package com.example.growingtogether.model

// AddComment model
data class AddComment(
    val username: String,
    val blogID: String,
    val comment: Comment,
)