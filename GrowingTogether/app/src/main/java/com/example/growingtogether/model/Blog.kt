package com.example.growingtogether.model

// Blog model
data class Blog(
    val blogID: String,
    val blogTitle: String,
    val blogContent: String,
    val blogImage: String,
    val likes: Int? = 0,
    val comments: Int? = 0,
    val datePublished: String,
    val username: String
)