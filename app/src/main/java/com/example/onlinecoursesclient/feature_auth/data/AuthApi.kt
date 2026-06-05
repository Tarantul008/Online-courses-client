package com.example.onlinecoursesclient.feature_auth.data

import com.example.onlinecoursesclient.feature_auth.domain.UpdateProfileRequest
import com.example.onlinecoursesclient.feature_auth.domain.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {

    @POST("users/sync")
    suspend fun syncUser(
        @Header("Authorization") token: String
    ): User

    @GET("users/me")
    suspend fun getMe(
        @Header("Authorization") token: String
    ): User

    @PUT("users/profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body request: UpdateProfileRequest
    ): User
}