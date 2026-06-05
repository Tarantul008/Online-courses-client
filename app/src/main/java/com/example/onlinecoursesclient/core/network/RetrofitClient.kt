package com.example.onlinecoursesclient.core.network

import com.example.onlinecoursesclient.feature_auth.data.AuthApi
import com.example.onlinecoursesclient.feature_courses.data.CourseApi
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val courseApi: CourseApi = retrofit.create(CourseApi::class.java)
    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val enrollmentApi: EnrollmentApi = retrofit.create(EnrollmentApi::class.java)
}