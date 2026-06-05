package com.example.onlinecoursesclient.feature_courses.domain

data class Course(
    val id: Int,
    val title: String,
    val description: String,
    val durationHours: Int,
    val price: String,
    val categoryId: Int,
    val enrollmentCount: Int
)