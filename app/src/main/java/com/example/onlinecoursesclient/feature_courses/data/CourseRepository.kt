package com.example.onlinecoursesclient.feature_courses.data

import com.example.onlinecoursesclient.core.database.CourseDao
import com.example.onlinecoursesclient.core.database.toDomain
import com.example.onlinecoursesclient.core.database.toEntity
import com.example.onlinecoursesclient.feature_courses.domain.Category
import com.example.onlinecoursesclient.feature_courses.domain.Course
import com.example.onlinecoursesclient.feature_courses.domain.CreateCourseRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CourseRepository(
    private val courseDao: CourseDao,
    private val courseApi: CourseApi
){

    fun observeCourses(): Flow<List<Course>> {
        return courseDao.observeCourses()
            .map { entities -> entities.map { it.toDomain() } }
    }

    fun observeCategories(): Flow<List<Category>> {
        return courseDao.observeCategories()
            .map { entities -> entities.map { it.toDomain() } }
    }

    suspend fun refreshCoursesAndCategories() {
        val courses = courseApi.getCourses()
        val categories = courseApi.getCategories()

        courseDao.upsertCourses(courses.map { it.toEntity() })
        courseDao.upsertCategories(categories.map { it.toEntity() })
    }

    suspend fun getCourseById(id: Int): Course {
        val cachedCourse = courseDao.getCourseById(id)?.toDomain()

        return cachedCourse ?: courseApi.getCourseById(id)
    }

    suspend fun createCourse(
        token: String,
        request: CreateCourseRequest
    ): Course {
        val createdCourse = courseApi.createCourse(
            token = token,
            request = request
        )

        refreshCoursesAndCategories()

        return createdCourse
    }
}