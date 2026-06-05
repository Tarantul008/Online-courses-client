package com.example.onlinecoursesclient.feature_courses.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinecoursesclient.core.database.CourseDao
import com.example.onlinecoursesclient.feature_auth.data.AuthRepository
import com.example.onlinecoursesclient.feature_courses.data.CourseRepository
import com.example.onlinecoursesclient.feature_courses.data.SearchHistoryRepository
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CoursesViewModel(
    private val courseRepository: CourseRepository,
    private val enrollmentRepository: EnrollmentRepository,
    private val authRepository: AuthRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private var searchJob: Job? = null

    private val _uiState = MutableStateFlow(
        CoursesUiState(
            isLoading = true,
            searchHistory = searchHistoryRepository.getHistory()
        )
    )

    val uiState: StateFlow<CoursesUiState> = _uiState.asStateFlow()

    init {
        observeCache()
        refreshCourses()
        refreshMyEnrollments()
        loadCurrentUserRole()
    }

    private fun observeCache() {
        viewModelScope.launch {
            combine(
                courseRepository.observeCourses(),
                courseRepository.observeCategories()
            ) { courses, categories ->
                courses to categories
            }.collect { (courses, categories) ->
                _uiState.update {
                    it.copy(
                        courses = courses,
                        categories = categories
                    )
                }
            }
        }
    }

    fun refreshCourses() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    searchErrorMessage = null
                )
            }

            try {
                courseRepository.refreshCoursesAndCategories()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        searchErrorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Ошибка обновления курсов",
                        searchErrorMessage = e.message ?: "Поисковый запрос завершился неудачно"
                    )
                }
            }
        }
    }

    fun retryLastSearch() {
        refreshCourses()
        onSearchQueryChanged(_uiState.value.searchQuery)
    }

    fun onSearchQueryChanged(query: String) {
        searchJob?.cancel()

        _uiState.update {
            it.copy(
                searchQuery = query,
                isSearching = query.isNotBlank(),
                searchErrorMessage = null
            )
        }

        searchJob = viewModelScope.launch {
            delay(350)

            _uiState.update {
                it.copy(isSearching = false)
            }
        }
    }

    fun onSearchFocusChanged(isFocused: Boolean) {
        _uiState.update {
            it.copy(
                isSearchFocused = isFocused,
                searchHistory = searchHistoryRepository.getHistory()
            )
        }
    }

    fun clearSearchQuery() {
        searchJob?.cancel()

        _uiState.update {
            it.copy(
                searchQuery = "",
                isSearching = false,
                searchErrorMessage = null
            )
        }
    }

    fun clearSearchHistory() {
        searchHistoryRepository.clearHistory()

        _uiState.update {
            it.copy(searchHistory = emptyList())
        }
    }

    fun applyHistoryQuery(query: String) {
        onSearchQueryChanged(query)
    }

    fun addCourseToSearchHistory(courseTitle: String) {
        searchHistoryRepository.addToHistory(courseTitle)

        _uiState.update {
            it.copy(searchHistory = searchHistoryRepository.getHistory())
        }
    }

    fun refreshMyEnrollments() {
        viewModelScope.launch {
            try {
                val enrollments = enrollmentRepository.getMyEnrollments()
                val enrolledCourseIds = enrollments.map { it.courseId }

                _uiState.update {
                    it.copy(enrolledCourseIds = enrolledCourseIds)
                }
            } catch (_: Exception) {
                // Не ломаем список курсов.
            }
        }
    }

    fun loadCurrentUserRole() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(currentUserRole = "USER")
            }

            try {
                val user = authRepository.getMe()

                _uiState.update {
                    it.copy(currentUserRole = user.role)
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(currentUserRole = "USER")
                }
            }
        }
    }

    fun loadCourses() {
        refreshCourses()
        refreshMyEnrollments()
    }

    fun selectCategory(categoryId: Int?) {
        _uiState.update {
            it.copy(selectedCategoryId = categoryId)
        }
    }

    fun enrollToCourse(
        courseId: Int,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    enrollingCourseIds = it.enrollingCourseIds + courseId
                )
            }

            try {
                enrollmentRepository.enrollToCourse(courseId)

                _uiState.update {
                    it.copy(
                        enrolledCourseIds = it.enrolledCourseIds + courseId
                    )
                }

                onResult("Вы записались на курс")
            } catch (e: Exception) {
                onResult(e.message ?: "Ошибка записи на курс")
            } finally {
                _uiState.update {
                    it.copy(
                        enrollingCourseIds = it.enrollingCourseIds - courseId
                    )
                }
            }
        }
    }
}