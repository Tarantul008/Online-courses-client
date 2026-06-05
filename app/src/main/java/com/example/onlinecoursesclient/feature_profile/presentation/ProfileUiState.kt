package com.example.onlinecoursesclient.feature_profile.presentation

import com.example.onlinecoursesclient.feature_auth.domain.User
import com.example.onlinecoursesclient.feature_enrollments.domain.Enrollment

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val enrollments: List<Enrollment> = emptyList(),
    val errorMessage: String? = null,
    val isSavingProfile: Boolean = false,
    val deletingEnrollmentIds: List<Int> = emptyList()
)