package com.example.onlinecoursesclient.feature_courses.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.onlinecoursesclient.ui.theme.OnlineCoursesClientTheme
import org.junit.Rule
import org.junit.Test

class SearchBlockTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchField_whenEmpty_showsPlaceholderAndNoClearButton() {
        composeRule.setContent {
            OnlineCoursesClientTheme {
                SearchBlock(
                    query = "",
                    history = emptyList(),
                    shouldShowHistory = false,
                    isSearching = false,
                    onQueryChanged = {},
                    onFocusChanged = {},
                    onClearClick = {},
                    onHistoryClick = {},
                    onClearHistoryClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Поиск курсов").assertIsDisplayed()
        composeRule.onNodeWithTag("clear_search_button").assertDoesNotExist()
    }

    @Test
    fun clearButton_whenClicked_clearsSearchText() {
        var query = "Kotlin"

        composeRule.setContent {
            OnlineCoursesClientTheme {
                SearchBlock(
                    query = query,
                    history = emptyList(),
                    shouldShowHistory = false,
                    isSearching = false,
                    onQueryChanged = { query = it },
                    onFocusChanged = {},
                    onClearClick = { query = "" },
                    onHistoryClick = {},
                    onClearHistoryClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("clear_search_button").performClick()

        composeRule.runOnIdle {
            assert(query.isEmpty())
        }
    }

    @Test
    fun searchHistory_whenShouldShowHistoryTrue_displaysHistoryItems() {
        composeRule.setContent {
            OnlineCoursesClientTheme {
                SearchBlock(
                    query = "",
                    history = listOf("Kotlin", "Android"),
                    shouldShowHistory = true,
                    isSearching = false,
                    onQueryChanged = {},
                    onFocusChanged = {},
                    onClearClick = {},
                    onHistoryClick = {},
                    onClearHistoryClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("search_history_block").assertIsDisplayed()
        composeRule.onNodeWithText("Kotlin").assertIsDisplayed()
        composeRule.onNodeWithText("Android").assertIsDisplayed()
        composeRule.onNodeWithText("Очистить историю").assertIsDisplayed()
    }

    @Test
    fun progressBar_whenSearching_displaysProgress() {
        composeRule.setContent {
            OnlineCoursesClientTheme {
                SearchBlock(
                    query = "Kotlin",
                    history = emptyList(),
                    shouldShowHistory = false,
                    isSearching = true,
                    onQueryChanged = {},
                    onFocusChanged = {},
                    onClearClick = {},
                    onHistoryClick = {},
                    onClearHistoryClick = {}
                )
            }
        }

        composeRule.onNodeWithTag("search_progress").assertIsDisplayed()
    }
}