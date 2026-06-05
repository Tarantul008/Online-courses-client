package com.example.onlinecoursesclient.di

import android.content.Context
import androidx.room.Room
import com.example.onlinecoursesclient.core.database.AppDatabase
import com.example.onlinecoursesclient.core.database.CourseDao
import com.example.onlinecoursesclient.core.network.ApiConfig
import com.example.onlinecoursesclient.feature_auth.data.AuthApi
import com.example.onlinecoursesclient.feature_auth.data.AuthRepository
import com.example.onlinecoursesclient.feature_courses.data.CourseApi
import com.example.onlinecoursesclient.feature_courses.data.CourseRepository
import com.example.onlinecoursesclient.feature_courses.data.SearchHistoryRepository
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentApi
import com.example.onlinecoursesclient.feature_enrollments.data.EnrollmentRepository
import com.google.firebase.auth.FirebaseAuth
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(
    context: Context
) {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(ApiConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "online_courses_database"
    )
        .fallbackToDestructiveMigration()
        .build()

    val courseDao: CourseDao = database.courseDao()

    val courseApi: CourseApi = retrofit.create(CourseApi::class.java)
    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val enrollmentApi: EnrollmentApi = retrofit.create(EnrollmentApi::class.java)

    val searchHistoryRepository = SearchHistoryRepository(context.applicationContext)

    val authRepository = AuthRepository(
        firebaseAuth = firebaseAuth,
        authApi = authApi
    )

    val enrollmentRepository = EnrollmentRepository(
        firebaseAuth = firebaseAuth,
        enrollmentApi = enrollmentApi
    )

    val courseRepository = CourseRepository(
        courseDao = courseDao,
        courseApi = courseApi
    )
}