package com.example.onlinecoursesclient.feature_courses.presentation

import com.example.onlinecoursesclient.feature_courses.domain.Course

data class CourseDetailUiState(
    val isLoading: Boolean = false,
    val course: Course? = null,
    val errorMessage: String? = null,
    val isEnrolling: Boolean = false
)