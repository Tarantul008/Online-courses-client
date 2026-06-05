package com.example.onlinecoursesclient.feature_courses.presentation

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.onlinecoursesclient.OnlineCoursesApplication
import com.example.onlinecoursesclient.core.network.RetrofitClient
import com.example.onlinecoursesclient.feature_courses.domain.Category
import com.example.onlinecoursesclient.feature_courses.domain.CreateCourseRequest
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseScreen(
    onBack: () -> Unit,
    onCourseCreated: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var durationHours by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            categories = RetrofitClient.courseApi.getCategories()
            selectedCategoryId = categories.firstOrNull()?.id
        } catch (e: Exception) {
            errorMessage = e.message ?: "Ошибка загрузки категорий"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Добавить курс") },
                navigationIcon = {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название курса") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = durationHours,
                onValueChange = { durationHours = it },
                label = { Text("Длительность, часов") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Цена") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                text = "Категория",
                style = MaterialTheme.typography.titleSmall
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { selectedCategoryId = category.id },
                        label = { Text(category.name) }
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        isSaving = true
                        errorMessage = null

                        try {
                            val firebaseUser = FirebaseAuth.getInstance().currentUser
                                ?: error("Пользователь не авторизован")

                            val token = firebaseUser.getIdToken(false).await().token
                                ?: error("Firebase token is null")

                            RetrofitClient.courseApi.createCourse(
                                token = "Bearer $token",
                                request = CreateCourseRequest(
                                    title = title.trim(),
                                    description = description.trim(),
                                    durationHours = durationHours.toInt(),
                                    price = price.trim(),
                                    categoryId = selectedCategoryId ?: error("Категория не выбрана")
                                )
                            )

                            onCourseCreated()
                        } catch (e: Exception) {
                            errorMessage = e.message ?: "Ошибка создания курса"
                        } finally {
                            isSaving = false
                        }
                    }
                },
                enabled = !isSaving &&
                        title.isNotBlank() &&
                        description.isNotBlank() &&
                        durationHours.toIntOrNull() != null &&
                        price.toBigDecimalOrNull() != null &&
                        selectedCategoryId != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isSaving) "Сохранение..." else "Добавить курс")
            }
        }
    }
}