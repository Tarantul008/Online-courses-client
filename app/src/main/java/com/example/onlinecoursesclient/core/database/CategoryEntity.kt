package com.example.onlinecoursesclient.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories_cache")
data class CategoryEntity(
    @PrimaryKey val id: Int,
    val name: String
)