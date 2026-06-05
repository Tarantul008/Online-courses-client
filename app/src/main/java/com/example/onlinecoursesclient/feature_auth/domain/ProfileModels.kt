package com.example.onlinecoursesclient.feature_auth.domain

data class UpdateProfileRequest(
    val firstName: String,
    val lastName: String,
    val role: String? = null
)