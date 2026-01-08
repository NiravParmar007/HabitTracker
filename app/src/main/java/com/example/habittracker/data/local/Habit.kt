package com.example.habittracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Other", // Default category
    val goal: Int = 0,
    val completedCount: Int = 0,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null
)
