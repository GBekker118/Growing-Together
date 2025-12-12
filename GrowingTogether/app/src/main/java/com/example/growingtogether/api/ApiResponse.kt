package com.example.growingtogether.api

import com.example.growingtogether.model.DiaryEntry

data class DiaryEntriesResponse(
    val message: String,
    val entries: List<DiaryEntry>
)

data class DiaryEntryResponse(
    val message: String,
    val entry: DiaryEntry
)

data class GenericResponse(
    val message: String
)