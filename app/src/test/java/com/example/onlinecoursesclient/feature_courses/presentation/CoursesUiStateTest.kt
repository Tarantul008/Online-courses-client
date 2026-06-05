package com.example.onlinecoursesclient.feature_courses.presentation

import com.example.onlinecoursesclient.feature_courses.domain.Course
import org.junit.Assert.assertEquals
import org.junit.Test

class CoursesUiStateTest {

    private val courses = listOf(
        Course(
            id = 1,
            title = "Основы Kotlin",
            description = "Курс для начинающих Android-разработчиков",
            durationHours = 16,
            price = "0.00",
            categoryId = 1,
            enrollmentCount = 3
        ),
        Course(
            id = 2,
            title = "Android-разработка с Jetpack Compose",
            description = "Создание современных Android-приложений",
            durationHours = 28,
            price = "4990.00",
            categoryId = 1,
            enrollmentCount = 5
        ),
        Course(
            id = 3,
            title = "UI/UX дизайн",
            description = "Проектирование мобильных интерфейсов",
            durationHours = 20,
            price = "3490.00",
            categoryId = 2,
            enrollmentCount = 2
        )
    )

    @Test
    fun filteredCourses_whenSearchQueryMatchesTitle_returnsMatchingCourses() {
        val state = CoursesUiState(
            courses = courses,
            searchQuery = "Kotlin"
        )

        val result = state.filteredCourses

        assertEquals(1, result.size)
        assertEquals("Основы Kotlin", result.first().title)
    }

    @Test
    fun filteredCourses_whenSearchQueryMatchesDescription_returnsMatchingCourses() {
        val state = CoursesUiState(
            courses = courses,
            searchQuery = "интерфейсов"
        )

        val result = state.filteredCourses

        assertEquals(1, result.size)
        assertEquals("UI/UX дизайн", result.first().title)
    }

    @Test
    fun filteredCourses_whenCategorySelected_returnsOnlyCoursesFromCategory() {
        val state = CoursesUiState(
            courses = courses,
            selectedCategoryId = 2
        )

        val result = state.filteredCourses

        assertEquals(1, result.size)
        assertEquals(3, result.first().id)
    }

    @Test
    fun filteredCourses_whenCourseAlreadyEnrolled_hidesCourseFromAvailableCourses() {
        val state = CoursesUiState(
            courses = courses,
            enrolledCourseIds = listOf(1)
        )

        val result = state.filteredCourses

        assertEquals(2, result.size)
        assertEquals(listOf(2, 3), result.map { it.id })
    }

    @Test
    fun shouldShowSearchHistory_whenFocusedAndQueryEmptyAndHistoryNotEmpty_returnsTrue() {
        val state = CoursesUiState(
            isSearchFocused = true,
            searchQuery = "",
            searchHistory = listOf("Kotlin", "Android")
        )

        assertEquals(true, state.shouldShowSearchHistory)
    }

    @Test
    fun shouldShowSearchHistory_whenQueryNotEmpty_returnsFalse() {
        val state = CoursesUiState(
            isSearchFocused = true,
            searchQuery = "Kotlin",
            searchHistory = listOf("Kotlin", "Android")
        )

        assertEquals(false, state.shouldShowSearchHistory)
    }
}