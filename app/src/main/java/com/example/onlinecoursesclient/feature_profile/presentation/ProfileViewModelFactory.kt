package com.example.onlinecoursesclient.feature_profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.onlinecoursesclient.di.AppContainer

class ProfileViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(
            authRepository = container.authRepository,
            enrollmentRepository = container.enrollmentRepository
        ) as T
    }
}