package com.example.habittracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Habit::class, HabitCompletion::class, Category::class, Achievement::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    abstract fun categoryDao(): CategoryDao
    abstract fun achievementDao(): AchievementDao
}
