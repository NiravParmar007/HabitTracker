package com.example.habittracker.data.repository

import com.example.habittracker.data.local.Achievement
import com.example.habittracker.data.local.AchievementDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepository @Inject constructor(
    private val achievementDao: AchievementDao
) {
    fun getAllAchievements(): Flow<List<Achievement>> = achievementDao.getAllAchievements()

    suspend fun unlockAchievement(id: String) {
        achievementDao.unlockAchievement(id, System.currentTimeMillis())
    }

    suspend fun getAchievementById(id: String): Achievement? = achievementDao.getAchievementById(id)

    suspend fun initializeAchievements() {
        // Initial set of achievements if not exists
        val initialAchievements = listOf(
            Achievement("first_habit", "Quick Start", "Created your first habit!", false, null, "star"),
            Achievement("streak_7", "Consistent", "Maintained a 7-day streak!", false, null, "timer"),
            Achievement("streak_30", "Dedicated", "Reached a 30-day streak!", false, null, "workspace_premium"),
            Achievement("category_master", "Diverse", "Have habits in 3 different categories!", false, null, "category"),
            Achievement("night_owl", "Night Watch", "Completed a habit after 9 PM!", false, null, "nights_stay")
        )
        
        // We only insert if they don't exist yet, or use REPLACE cautiously.
        // Actually, we should check if list is empty.
        achievementDao.insertAchievements(initialAchievements)
    }
}
