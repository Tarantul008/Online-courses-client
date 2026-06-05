package com.example.onlinecoursesclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.onlinecoursesclient.feature_auth.presentation.LoginScreen
import com.example.onlinecoursesclient.feature_courses.presentation.CourseDetailScreen
import com.example.onlinecoursesclient.feature_courses.presentation.CoursesScreen
import com.example.onlinecoursesclient.feature_courses.presentation.AddCourseScreen
import com.example.onlinecoursesclient.ui.theme.OnlineCoursesClientTheme
import com.example.onlinecoursesclient.feature_profile.presentation.ProfileScreen
import com.example.onlinecoursesclient.feature_auth.presentation.RegisterScreen
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.saveable.rememberSaveable

class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val app = application as OnlineCoursesApplication
            val authRepository = app.container.authRepository

            var userSessionKey by remember {
                mutableStateOf(FirebaseAuth.getInstance().currentUser?.uid ?: "guest")
            }

            var isDarkTheme by rememberSaveable {
                mutableStateOf(false)
            }

            OnlineCoursesClientTheme(
                darkTheme = isDarkTheme
            ) {
                var isLoggedIn by remember {
                    mutableStateOf(authRepository.isLoggedIn())
                }

                var currentScreen by remember {
                    mutableStateOf("courses")
                }

                var selectedCourseId by remember {
                    mutableIntStateOf(0)
                }

                var authScreen by remember {
                    mutableStateOf("login")
                }

                if (!isLoggedIn) {
                    when (authScreen) {
                        "login" -> {
                            LoginScreen(
                                onLoginSuccess = {
                                    userSessionKey = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
                                    isLoggedIn = true
                                    currentScreen = "courses"
                                },
                                onOpenRegister = {
                                    authScreen = "register"
                                },
                                authRepository = authRepository
                            )
                        }

                        "register" -> {
                            RegisterScreen(
                                onRegisterSuccess = {
                                    userSessionKey = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
                                    isLoggedIn = true
                                    currentScreen = "courses"
                                    authScreen = "login"
                                },
                                onBackToLogin = {
                                    authScreen = "login"
                                },
                                authRepository = authRepository
                            )
                        }

                    }
                } else {
                    when (currentScreen) {
                        "courses" -> {
                            CoursesScreen(
                                isDarkTheme = isDarkTheme,
                                onThemeChanged = { isDarkTheme = it },
                                userSessionKey = userSessionKey,
                                onOpenCourseDetails = { courseId ->
                                    selectedCourseId = courseId
                                    currentScreen = "course_detail"
                                },
                                onOpenProfile = {
                                    currentScreen = "profile"
                                },
                                onLogout = {
                                    authRepository.logout()
                                    userSessionKey = "guest_${System.currentTimeMillis()}"
                                    isLoggedIn = false
                                    currentScreen = "courses"
                                    selectedCourseId = 0
                                    authScreen = "login"
                                },
                                onOpenAddCourse = {
                                    currentScreen = "add_course"
                                }
                            )
                        }

                        "course_detail" -> {
                            CourseDetailScreen(
                                courseId = selectedCourseId,
                                onBack = {
                                    currentScreen = "courses"
                                },
                                onOpenMyCourses = {
                                    currentScreen = "profile"
                                }
                            )
                        }

                        "profile" -> {
                            ProfileScreen(
                                onBack = {
                                    currentScreen = "courses"
                                }
                            )
                        }

                        "add_course" -> {
                            AddCourseScreen(
                                onBack = {
                                    currentScreen = "courses"
                                },
                                onCourseCreated = {
                                    currentScreen = "courses"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}