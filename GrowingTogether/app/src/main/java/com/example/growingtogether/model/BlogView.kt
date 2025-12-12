package com.example.growingtogether.model

import com.google.gson.annotations.SerializedName

// BlogView model
data class BlogView(
    @SerializedName("blog") val Blog: Blog,
    @SerializedName("comments") val Comments: List<Comment>
)
