package com.example.onlinecoursesclient.core.database

import com.example.onlinecoursesclient.feature_courses.domain.Category
import com.example.onlinecoursesclient.feature_courses.domain.Course

fun CourseEntity.toDomain(): Course {
    return Course(
        id = id,
        title = title,
        description = description,
        durationHours = durationHours,
        price = price,
        categoryId = categoryId,
        enrollmentCount = enrollmentCount
    )
}

fun Course.toEntity(): CourseEntity {
    return CourseEntity(
        id = id,
        title = title,
        description = description,
        durationHours = durationHours,
        price = price,
        categoryId = categoryId,
        enrollmentCount = enrollmentCount
    )
}

fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name
    )
}