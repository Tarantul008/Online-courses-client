package com.example.onlinecoursesclient.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses_cache")
data class CourseEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val durationHours: Int,
    val price: String,
    val categoryId: Int,
    val enrollmentCount: Int
)