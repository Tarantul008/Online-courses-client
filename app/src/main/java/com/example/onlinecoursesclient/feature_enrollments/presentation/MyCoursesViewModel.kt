package com.example.onlinecoursesclient.feature_enrollments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class MyCoursesViewModel @Inject constructor(
    private val repository: EnrollmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyCoursesUiState(isLoading = true))
    val uiState: StateFlow<MyCoursesUiState> = _uiState.asStateFlow()

    init {
        loadEnrollments()
    }

    fun loadEnrollments() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val enrollments = repository.getMyEnrollments()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        enrollments = enrollments,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Ошибка загрузки записей"
                    )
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
                repository.deleteEnrollment(enrollmentId)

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