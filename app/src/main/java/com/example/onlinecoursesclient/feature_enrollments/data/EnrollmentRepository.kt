package com.example.onlinecoursesclient.feature_enrollments.data

import com.example.onlinecoursesclient.feature_enrollments.domain.CreateEnrollmentRequest
import com.example.onlinecoursesclient.feature_enrollments.domain.Enrollment
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class EnrollmentRepository(
    private val firebaseAuth: FirebaseAuth,
    private val enrollmentApi: EnrollmentApi
){

    private suspend fun getBearerToken(): String {
        val user = firebaseAuth.currentUser
            ?: error("User is not authorized")

        val token = user.getIdToken(false).await().token
            ?: error("Firebase token is null")

        return "Bearer $token"
    }

    suspend fun enrollToCourse(courseId: Int): Enrollment {
        return enrollmentApi.createEnrollment(
            token = getBearerToken(),
            request = CreateEnrollmentRequest(courseId = courseId)
        )
    }

    suspend fun getMyEnrollments(): List<Enrollment> {
        return enrollmentApi.getMyEnrollments(
            token = getBearerToken()
        )
    }

    suspend fun deleteEnrollment(id: Int) {
        enrollmentApi.deleteEnrollment(
            token = getBearerToken(),
            id = id
        )
    }
}