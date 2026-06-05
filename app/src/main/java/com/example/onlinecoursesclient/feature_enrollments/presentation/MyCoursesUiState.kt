package com.example.onlinecoursesclient.feature_enrollments.presentation

import com.example.onlinecoursesclient.feature_enrollments.domain.Enrollment

data class MyCoursesUiState(
    val isLoading: Boolean = false,
    val enrollments: List<Enrollment> = emptyList(),
    val errorMessage: String? = null,
    val deletingEnrollmentIds: List<Int> = emptyList()
)