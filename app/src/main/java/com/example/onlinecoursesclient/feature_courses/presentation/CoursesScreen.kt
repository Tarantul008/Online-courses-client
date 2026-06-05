package com.example.onlinecoursesclient.feature_courses.presentation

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.onlinecoursesclient.feature_courses.domain.Course
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import com.example.onlinecoursesclient.feature_courses.domain.Category
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.onlinecoursesclient.OnlineCoursesApplication
import androidx.compose.ui.platform.testTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(
    isDarkTheme: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    userSessionKey: String,
    onOpenMyCourses: () -> Unit = {},
    onOpenCourseDetails: (Int) -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenAddCourse: () -> Unit = {},
    onLogout: () -> Unit = {}
) {

    val app = LocalContext.current.applicationContext as OnlineCoursesApplication

    val viewModel: CoursesViewModel = viewModel(
        key = "CoursesViewModel_$userSessionKey",
        factory = CoursesViewModelFactory(app.container)
    )

    LaunchedEffect(userSessionKey) {
        viewModel.loadCurrentUserRole()
        viewModel.refreshMyEnrollments()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Онлайн-курсы") },
                actions = {
                    OutlinedButton(
                        onClick = onOpenProfile,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Профиль")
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Загрузка курсов...",
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }

            uiState.errorMessage != null -> {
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
                        text = uiState.errorMessage ?: "",
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    Button(
                        onClick = { viewModel.loadCourses() },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Повторить")
                    }
                }
            }

            uiState.courses.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Курсы пока не найдены")
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    CategoryFilterRow(
                        categories = uiState.categories,
                        selectedCategoryId = uiState.selectedCategoryId,
                        onCategorySelected = { categoryId ->
                            viewModel.selectCategory(categoryId)
                        }
                    )

                    CoursesActionsPanel(
                        isDarkTheme = isDarkTheme,
                        isCreator = uiState.currentUserRole == "CREATOR",
                        onThemeChanged = onThemeChanged,
                        onOpenAddCourse = onOpenAddCourse,
                        onLogout = onLogout
                    )

                    SearchBlock(
                        query = uiState.searchQuery,
                        history = uiState.searchHistory,
                        shouldShowHistory = uiState.shouldShowSearchHistory,
                        isSearching = uiState.isSearching,
                        onQueryChanged = viewModel::onSearchQueryChanged,
                        onFocusChanged = viewModel::onSearchFocusChanged,
                        onClearClick = viewModel::clearSearchQuery,
                        onHistoryClick = viewModel::applyHistoryQuery,
                        onClearHistoryClick = viewModel::clearSearchHistory
                    )

                    when {
                        uiState.searchErrorMessage != null -> {
                            SearchErrorPlaceholder(
                                message = uiState.searchErrorMessage ?: "Ошибка поиска",
                                onRefreshClick = {
                                    viewModel.retryLastSearch()
                                }
                            )
                        }

                        uiState.filteredCourses.isEmpty() -> {
                            EmptySearchPlaceholder(
                                hasQuery = uiState.searchQuery.isNotBlank()
                            )
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(uiState.filteredCourses) { course ->
                                    CourseCard(
                                        course = course,
                                        isEnrolling = uiState.enrollingCourseIds.contains(course.id),
                                        onCourseClick = {
                                            viewModel.addCourseToSearchHistory(course.title)
                                            onOpenCourseDetails(course.id)
                                        },
                                        onEnrollClick = {
                                            viewModel.enrollToCourse(course.id) { message ->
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
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: Course,
    isEnrolling: Boolean,
    onCourseClick: () -> Unit,
    onEnrollClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onCourseClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = course.description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "Длительность: ${course.durationHours} ч.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 12.dp)
            )

            Text(
                text = if (course.price == "0.00") "Бесплатно" else "Цена: ${course.price} ₽",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Нажмите для деталей",
                    style = MaterialTheme.typography.bodySmall
                )

                Button(
                    onClick = onEnrollClick,
                    enabled = !isEnrolling
                ) {
                    Text(
                        if (isEnrolling) {
                            "Запись..."
                        } else {
                            "Записаться"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    categories: List<Category>,
    selectedCategoryId: Int?,
    onCategorySelected: (Int?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedCategoryId == null,
            onClick = { onCategorySelected(null) },
            label = { Text("Все") }
        )

        categories.forEach { category ->
            FilterChip(
                selected = selectedCategoryId == category.id,
                onClick = { onCategorySelected(category.id) },
                label = { Text(category.name) }
            )
        }
    }
}

@Composable
fun SearchBlock(
    query: String,
    history: List<String>,
    shouldShowHistory: Boolean,
    isSearching: Boolean,
    onQueryChanged: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onClearClick: () -> Unit,
    onHistoryClick: (String) -> Unit,
    onClearHistoryClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_field")
                .onFocusChanged { focusState ->
                    onFocusChanged(focusState.isFocused)
                },
            singleLine = true,
            placeholder = {
                Text("Поиск курсов")
            },
            trailingIcon = {
                if (query.isNotBlank()) {
                    Text(
                        text = "Очистить",
                        modifier = Modifier
                            .testTag("clear_search_button")
                            .clickable {
                                onClearClick()
                                focusManager.clearFocus()
                            }
                            .padding(8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                }
            )
        )

        if (isSearching) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("search_progress")
            )
        }

        if (shouldShowHistory) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("search_history_block"),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "История поиска",
                        style = MaterialTheme.typography.titleSmall
                    )

                    history.forEach { historyItem ->
                        Text(
                            text = historyItem,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onHistoryClick(historyItem)
                                    focusManager.clearFocus()
                                }
                                .padding(vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = {
                            onClearHistoryClick()
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("clear_history_button")
                    ) {
                        Text("Очистить историю")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchPlaceholder(
    hasQuery: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (hasQuery) {
                "По вашему запросу ничего не найдено"
            } else {
                "Курсы пока не найдены"
            },
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun SearchErrorPlaceholder(
    message: String,
    onRefreshClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Не удалось выполнить поиск",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = message,
            modifier = Modifier.padding(top = 8.dp)
        )

        Button(
            onClick = onRefreshClick,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Обновить")
        }
    }
}

@Composable
private fun CoursesActionsPanel(
    isDarkTheme: Boolean,
    isCreator: Boolean,
    onThemeChanged: (Boolean) -> Unit,
    onOpenAddCourse: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Тёмная тема",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    androidx.compose.material3.Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onThemeChanged
                    )
                }

                if (isCreator) {
                    Button(
                        onClick = onOpenAddCourse,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Добавить курс")
                    }
                }

                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Выйти из аккаунта")
                }
            }
        }
    }
}