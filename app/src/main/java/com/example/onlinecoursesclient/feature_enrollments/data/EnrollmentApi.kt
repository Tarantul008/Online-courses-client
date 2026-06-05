package com.example.onlinecoursesclient.feature_enrollments.data

import com.example.onlinecoursesclient.feature_enrollments.domain.CreateEnrollmentRequest
import com.example.onlinecoursesclient.feature_enrollments.domain.Enrollment
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface EnrollmentApi {

    @POST("enrollments")
    suspend fun createEnrollment(
        @Header("Authorization") token: String,
        @Body request: CreateEnrollmentRequest
    ): Enrollment

    @GET("enrollments/my")
    suspend fun getMyEnrollments(
        @Header("Authorization") token: String
    ): List<Enrollment>

    @DELETE("enrollments/{id}")
    suspend fun deleteEnrollment(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Map<String, String>
}