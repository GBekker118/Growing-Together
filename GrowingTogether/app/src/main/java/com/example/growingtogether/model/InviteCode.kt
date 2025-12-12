package com.example.growingtogether.model

data class InviteCode(
    val inviteCode: String = "",
    val babyID: String = "",
    val senderUsername: String = "",
    val receiverEmail: String = "",
    val createdAt: String = "",
    val expiresAt: String = ""
)