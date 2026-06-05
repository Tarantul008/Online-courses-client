package com.example.onlinecoursesclient.feature_courses.presentation

import com.example.onlinecoursesclient.feature_courses.domain.Category
import com.example.onlinecoursesclient.feature_courses.domain.Course

data class CoursesUiState(
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,

    val courses: List<Course> = emptyList(),
    val categories: List<Category> = emptyList(),
    val enrolledCourseIds: List<Int> = emptyList(),

    val selectedCategoryId: Int? = null,

    val searchQuery: String = "",
    val searchHistory: List<String> = emptyList(),
    val isSearchFocused: Boolean = false,
    val searchErrorMessage: String? = null,

    val currentUserRole: String = "USER",
    val errorMessage: String? = null,
    val enrollingCourseIds: List<Int> = emptyList()
) {
    private val availableCourses: List<Course>
        get() = courses.filter { course ->
            course.id !in enrolledCourseIds
        }

    private val categoryFilteredCourses: List<Course>
        get() = if (selectedCategoryId == null) {
            availableCourses
        } else {
            availableCourses.filter { it.categoryId == selectedCategoryId }
        }

    val filteredCourses: List<Course>
        get() {
            val query = searchQuery.trim()

            if (query.isBlank()) {
                return categoryFilteredCourses
            }

            return categoryFilteredCourses.filter { course ->
                course.title.contains(query, ignoreCase = true) ||
                        course.description.contains(query, ignoreCase = true)
            }
        }

    val shouldShowSearchHistory: Boolean
        get() = isSearchFocused &&
                searchQuery.isBlank() &&
                searchHistory.isNotEmpty()
}