package com.example.habittracker.data.repository

import com.example.habittracker.data.csv.HabitImporter
import com.example.habittracker.data.local.Habit
import com.example.habittracker.data.local.HabitCompletion
import com.example.habittracker.data.local.HabitDao
import kotlinx.coroutines.flow.Flow
import java.io.InputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val importer: HabitImporter
) {
    fun getAllHabits(): Flow<List<Habit>> = habitDao.getAllHabits()
    
    fun getCompletionsForDate(date: LocalDate): Flow<List<HabitCompletion>> {
        return habitDao.getCompletionsForDate(date.toString())
    }

    fun getAllCompletions(): Flow<List<HabitCompletion>> = habitDao.getAllCompletions()
    
    suspend fun toggleCompletion(habitId: Int, date: LocalDate, isCompleted: Boolean) {
        habitDao.insertCompletion(
            HabitCompletion(habitId, date.toString(), isCompleted)
        )
    }

    suspend fun addHabit(name: String, category: String, hour: Int? = null, minute: Int? = null): Long {
        return habitDao.insertHabit(Habit(name = name, category = category, reminderHour = hour, reminderMinute = minute))
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
    }

    suspend fun deleteHabit(habitId: Int) {
        val habit = habitDao.getHabitById(habitId)
        if (habit != null) {
            habitDao.deleteCompletionsByHabitId(habitId)
            habitDao.deleteHabit(habit)
        }
    }

    suspend fun getHabitById(id: Int): Habit? {
        return habitDao.getHabitById(id)
    }

    suspend fun importFromCsv(inputStream: InputStream, year: Int, month: Int) {
        // Clear existing for a clean import? Or append? The user wants "Import".
        // Let's assume clear all for this MVP or simple logic.
        // But maybe safer to just add.
        
        val habitsWithDays = importer.importData(inputStream)
        
        for ((habit, days) in habitsWithDays) {
            // Check if habit exists by name
            val existingHabit = habitDao.getHabitByName(habit.name)
            val habitId = if (existingHabit != null) {
                existingHabit.id
            } else {
                habitDao.insertHabit(habit).toInt()
            }
            
            for (day in days) {
                // Construct date
                // Handle invalid dates (e.g. Feb 30)
                try {
                    val date = LocalDate.of(year, month, day)
                    habitDao.insertCompletion(
                        HabitCompletion(
                            habitId = habitId,
                            date = date.toString(),
                            isCompleted = true
                        )
                    )
                } catch (e: Exception) {
                    // Ignore invalid dates
                }
            }
        }
    }
}
