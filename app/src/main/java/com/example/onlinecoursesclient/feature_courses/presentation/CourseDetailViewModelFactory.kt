package com.example.onlinecoursesclient.feature_courses.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.onlinecoursesclient.di.AppContainer

class CourseDetailViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CourseDetailViewModel(
            courseRepository = container.courseRepository,
            enrollmentRepository = container.enrollmentRepository
        ) as T
    }
}