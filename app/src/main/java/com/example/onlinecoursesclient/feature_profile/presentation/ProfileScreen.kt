package com.example.onlinecoursesclient.feature_profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.onlinecoursesclient.OnlineCoursesApplication
import com.example.onlinecoursesclient.feature_auth.domain.User
import com.example.onlinecoursesclient.feature_enrollments.domain.Enrollment
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit
) {

    val app = LocalContext.current.applicationContext as OnlineCoursesApplication

    val viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(app.container)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                navigationIcon = {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Назад")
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
                LoadingProfile(paddingValues)
            }

            uiState.errorMessage != null -> {
                ErrorProfile(
                    paddingValues = paddingValues,
                    message = uiState.errorMessage ?: "Ошибка",
                    onRetry = { viewModel.loadProfile() }
                )
            }

            else -> {
                ProfileContent(
                    paddingValues = paddingValues,
                    uiState = uiState,
                    onSaveProfile = { firstName, lastName ->
                        viewModel.updateProfile(
                            firstName = firstName,
                            lastName = lastName
                        ) { message ->
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    },
                    onDeleteEnrollment = { enrollmentId ->
                        viewModel.deleteEnrollment(enrollmentId) { message ->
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
private fun LoadingProfile(
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Text(
            text = "Загрузка профиля...",
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun ErrorProfile(
    paddingValues: PaddingValues,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(24.dp),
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
private fun ProfileContent(
    paddingValues: PaddingValues,
    uiState: ProfileUiState,
    onSaveProfile: (String, String) -> Unit,
    onDeleteEnrollment: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            UserInfoCard(
                user = uiState.user,
                isSaving = uiState.isSavingProfile,
                onSaveProfile = onSaveProfile
            )
        }

        item {
            Text(
                text = "Мои курсы",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (uiState.enrollments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Вы пока не записаны ни на один курс",
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.enrollments) { enrollment ->
                ProfileEnrollmentCard(
                    enrollment = enrollment,
                    isDeleting = uiState.deletingEnrollmentIds.contains(enrollment.id),
                    onDeleteClick = {
                        onDeleteEnrollment(enrollment.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun UserInfoCard(
    user: User?,
    isSaving: Boolean,
    onSaveProfile: (String, String) -> Unit
) {
    var firstName by remember(user?.firstName) {
        mutableStateOf(user?.firstName ?: "")
    }

    var lastName by remember(user?.lastName) {
        mutableStateOf(user?.lastName ?: "")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Данные пользователя",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Email:",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 20.dp)
            )

            Text(
                text = user?.email ?: "Не указана",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Имя") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Фамилия") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                singleLine = true
            )

            Button(
                onClick = {
                    onSaveProfile(firstName, lastName)
                },
                enabled = !isSaving && firstName.isNotBlank() && lastName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text(
                    if (isSaving) {
                        "Сохранение..."
                    } else {
                        "Сохранить профиль"
                    }
                )
            }
        }
    }
}

@Composable
private fun ProfileEnrollmentCard(
    enrollment: Enrollment,
    isDeleting: Boolean,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = enrollment.courseTitle,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Дата записи: ${enrollment.enrolledAt}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onDeleteClick,
                    enabled = !isDeleting
                ) {
                    Text(
                        if (isDeleting) {
                            "Отмена..."
                        } else {
                            "Отменить запись"
                        }
                    )
                }
            }
        }
    }
}