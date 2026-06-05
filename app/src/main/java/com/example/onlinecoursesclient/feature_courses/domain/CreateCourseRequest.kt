package com.example.onlinecoursesclient.feature_courses.domain

data class CreateCourseRequest(
    val title: String,
    val description: String,
    val durationHours: Int,
    val price: String,
    val categoryId: Int
)