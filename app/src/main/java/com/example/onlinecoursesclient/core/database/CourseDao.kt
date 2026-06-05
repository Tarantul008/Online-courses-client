package com.example.onlinecoursesclient.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses_cache")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM categories_cache")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Upsert
    suspend fun upsertCourses(courses: List<CourseEntity>)

    @Upsert
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Query("SELECT * FROM courses_cache WHERE id = :id LIMIT 1")
    suspend fun getCourseById(id: Int): CourseEntity?

    @Query("DELETE FROM courses_cache")
    suspend fun clearCourses()

    @Query("DELETE FROM categories_cache")
    suspend fun clearCategories()
}