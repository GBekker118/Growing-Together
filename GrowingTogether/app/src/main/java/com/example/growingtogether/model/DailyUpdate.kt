package com.example.growingtogether.model

import com.google.gson.annotations.SerializedName

data class DailyUpdate(
    val day: Int,
    var message : String
)
