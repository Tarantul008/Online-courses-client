package com.example.onlinecoursesclient.feature_profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinecoursesclient.feature_auth.data.AuthRepository
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val enrollmentRepository: EnrollmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val userDeferred = async { authRepository.getMe() }
                val enrollmentsDeferred = async { enrollmentRepository.getMyEnrollments() }

                val user = userDeferred.await()
                val enrollments = enrollmentsDeferred.await()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        user = user,
                        enrollments = enrollments,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Ошибка загрузки профиля"
                    )
                }
            }
        }
    }

    fun updateProfile(
        firstName: String,
        lastName: String,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSavingProfile = true)
            }

            try {
                val updatedUser = authRepository.updateProfile(
                    firstName = firstName.trim(),
                    lastName = lastName.trim()
                )

                _uiState.update {
                    it.copy(user = updatedUser)
                }

                onResult("Профиль обновлён")
            } catch (e: Exception) {
                onResult(e.message ?: "Ошибка сохранения профиля")
            } finally {
                _uiState.update {
                    it.copy(isSavingProfile = false)
                }
            }
        }
    }

    fun deleteEnrollment(
        enrollmentId: Int,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    deletingEnrollmentIds = it.deletingEnrollmentIds + enrollmentId
                )
            }

            try {
                enrollmentRepository.deleteEnrollment(enrollmentId)

                _uiState.update {
                    it.copy(
                        enrollments = it.enrollments.filter { enrollment ->
                            enrollment.id != enrollmentId
                        }
                    )
                }

                onResult("Запись отменена")
            } catch (e: Exception) {
                onResult(e.message ?: "Ошибка отмены записи")
            } finally {
                _uiState.update {
                    it.copy(
                        deletingEnrollmentIds = it.deletingEnrollmentIds - enrollmentId
                    )
                }
            }
        }
    }
}