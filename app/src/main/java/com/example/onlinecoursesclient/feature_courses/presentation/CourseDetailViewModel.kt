package com.example.onlinecoursesclient.feature_courses.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinecoursesclient.core.database.CourseDao
import com.example.onlinecoursesclient.feature_courses.data.CourseRepository
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CourseDetailViewModel(
    private val courseRepository: CourseRepository,
    private val enrollmentRepository: EnrollmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CourseDetailUiState())
    val uiState: StateFlow<CourseDetailUiState> = _uiState.asStateFlow()

    fun loadCourse(courseId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val course = courseRepository.getCourseById(courseId)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        course = course,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Ошибка загрузки курса"
                    )
                }
            }
        }
    }

    fun enrollToCourse(
        courseId: Int,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isEnrolling = true)
            }

            try {
                enrollmentRepository.enrollToCourse(courseId)
                onResult("Вы записались на курс")
            } catch (e: Exception) {
                onResult(e.message ?: "Ошибка записи на курс")
            } finally {
                _uiState.update {
                    it.copy(isEnrolling = false)
                }
            }
        }
    }
}