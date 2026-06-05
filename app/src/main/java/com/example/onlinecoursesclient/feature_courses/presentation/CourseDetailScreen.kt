package com.example.onlinecoursesclient.feature_courses.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.onlinecoursesclient.OnlineCoursesApplication
import com.example.onlinecoursesclient.feature_courses.domain.Course
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    courseId: Int,
    onBack: () -> Unit,
    onOpenMyCourses: () -> Unit
) {
    val app = LocalContext.current.applicationContext as OnlineCoursesApplication

    val viewModel: CourseDetailViewModel = viewModel(
        factory = CourseDetailViewModelFactory(app.container)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(courseId) {
        viewModel.loadCourse(courseId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали курса") },
                navigationIcon = {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Назад")
                    }
                },
                actions = {
                    OutlinedButton(
                        onClick = onOpenMyCourses,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Мои курсы")
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                LoadingContent(paddingValues)
            }

            uiState.errorMessage != null -> {
                ErrorContent(
                    paddingValues = paddingValues,
                    message = uiState.errorMessage ?: "Ошибка",
                    onRetry = {
                        viewModel.loadCourse(courseId)
                    }
                )
            }

            uiState.course != null -> {
                CourseDetailContent(
                    paddingValues = paddingValues,
                    course = uiState.course!!,
                    isEnrolling = uiState.isEnrolling,
                    onEnrollClick = {
                        viewModel.enrollToCourse(uiState.course!!.id) { message ->
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LoadingContent(
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Text(
            text = "Загрузка курса...",
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun ErrorContent(
    paddingValues: PaddingValues,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ошибка",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = message,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Повторить")
        }
    }
}

@Composable
private fun CourseDetailContent(
    paddingValues: PaddingValues,
    course: Course,
    isEnrolling: Boolean,
    onEnrollClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Text(
                    text = "Длительность: ${course.durationHours} ч.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 20.dp)
                )

                Text(
                    text = "Записалось студентов: ${course.enrollmentCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = if (course.price == "0.00") {
                        "Стоимость: бесплатно"
                    } else {
                        "Стоимость: ${course.price} ₽"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Button(
                    onClick = onEnrollClick,
                    enabled = !isEnrolling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    Text(
                        if (isEnrolling) {
                            "Запись..."
                        } else {
                            "Записаться на курс"
                        }
                    )
                }
            }
        }
    }
}