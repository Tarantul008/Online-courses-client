package com.example.onlinecoursesclient.feature_auth.domain

data class User(
    val id: Int,
    val firebaseUid: String,
    val email: String,
    val firstName: String?,
    val lastName: String?,
    val role: String
)