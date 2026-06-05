package com.example.onlinecoursesclient.feature_enrollments.domain

data class CreateEnrollmentRequest(
    val courseId: Int
)

data class Enrollment(
    val id: Int,
    val userId: Int,
    val courseId: Int,
    val courseTitle: String,
    val enrolledAt: String
)