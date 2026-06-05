package com.example.onlinecoursesclient.feature_courses.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.onlinecoursesclient.di.AppContainer

class CoursesViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CoursesViewModel(
            courseRepository = container.courseRepository,
            enrollmentRepository = container.enrollmentRepository,
            authRepository = container.authRepository,
            searchHistoryRepository = container.searchHistoryRepository
        ) as T
    }
}