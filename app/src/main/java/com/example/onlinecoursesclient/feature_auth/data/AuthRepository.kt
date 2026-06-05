package com.example.onlinecoursesclient.feature_auth.data

import com.example.onlinecoursesclient.feature_auth.domain.UpdateProfileRequest
import com.example.onlinecoursesclient.feature_auth.domain.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val authApi: AuthApi
){

    suspend fun login(
        email: String,
        password: String
    ): User {
        val authResult = firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()

        val firebaseUser = authResult.user
            ?: error("Firebase user is null")

        val idToken = firebaseUser
            .getIdToken(true)
            .await()
            .token
            ?: error("Firebase ID token is null")

        return authApi.syncUser(
            token = "Bearer $idToken"
        )
    }

    suspend fun getMe(): User {
        return authApi.getMe(
            token = getBearerToken()
        )
    }

    suspend fun updateProfile(
        firstName: String,
        lastName: String
    ): User {
        return authApi.updateProfile(
            token = getBearerToken(),
            request = UpdateProfileRequest(
                firstName = firstName,
                lastName = lastName
            )
        )
    }

    private suspend fun getBearerToken(): String {
        val user = firebaseAuth.currentUser
            ?: error("User is not authorized")

        val token = user
            .getIdToken(false)
            .await()
            .token
            ?: error("Firebase token is null")

        return "Bearer $token"
    }

    fun isLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    fun logout() {
        firebaseAuth.signOut()
    }

    suspend fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        role: String
    ): User {
        val authResult = firebaseAuth
            .createUserWithEmailAndPassword(email, password)
            .await()

        val firebaseUser = authResult.user
            ?: error("Firebase user is null")

        val idToken = firebaseUser
            .getIdToken(true)
            .await()
            .token
            ?: error("Firebase ID token is null")

        authApi.syncUser(
            token = "Bearer $idToken"
        )

        return authApi.updateProfile(
            token = "Bearer $idToken",
            request = UpdateProfileRequest(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                role = role
            )
        )
    }
}