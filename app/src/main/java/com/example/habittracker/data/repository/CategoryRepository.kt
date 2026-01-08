package com.example.habittracker.data.repository

import com.example.habittracker.data.local.Category
import com.example.habittracker.data.local.CategoryDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    private val habitDao: com.example.habittracker.data.local.HabitDao
) {
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()

    suspend fun addCategory(name: String) {
        categoryDao.insertCategory(Category(name = name))
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }
    
    suspend fun isCategoryInUse(categoryName: String): Boolean {
        return habitDao.countHabitsWithCategory(categoryName) > 0
    }
    
    suspend fun initializeDefaultCategories() {
        // Only initialize if database is empty
        if (categoryDao.getCategoryCount() == 0) {
            val defaults = listOf("Health", "Work", "Learning", "Other")
            defaults.forEach { categoryDao.insertCategory(Category(it)) }
        }
    }
}
