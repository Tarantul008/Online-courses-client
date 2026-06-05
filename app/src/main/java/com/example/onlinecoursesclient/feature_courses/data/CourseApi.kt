package com.example.onlinecoursesclient.feature_courses.data

import com.example.onlinecoursesclient.feature_courses.domain.Category
import com.example.onlinecoursesclient.feature_courses.domain.Course
import retrofit2.http.GET
import retrofit2.http.Path
import com.example.onlinecoursesclient.feature_courses.domain.CreateCourseRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface CourseApi {

    @GET("courses")
    suspend fun getCourses(): List<Course>

    @GET("courses/{id}")
    suspend fun getCourseById(
        @Path("id") id: Int
    ): Course

    @GET("categories")
    suspend fun getCategories(): List<Category>

    @POST("courses")
    suspend fun createCourse(
        @Header("Authorization") token: String,
        @Body request: CreateCourseRequest
    ): Course
}