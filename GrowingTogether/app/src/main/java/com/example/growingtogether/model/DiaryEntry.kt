package com.example.growingtogether.model

data class DiaryEntry(
    val id: String,
    val username: String,
    val title: String,
    val content: String,
    val symptoms: String? = null,
    val mood: String? = null,
    val date: String,
    val createdAt: String? = null,
)