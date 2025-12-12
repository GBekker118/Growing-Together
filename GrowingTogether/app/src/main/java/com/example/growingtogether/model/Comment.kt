package com.example.growingtogether.model

// Comment model
data class Comment(
    val commentID: String,
    val message: String,
    val author: String,
    val datePosted: String,
    val blogID: String,
)