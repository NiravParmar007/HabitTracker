package com.example.habittracker.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.local.Habit
import com.example.habittracker.data.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.habittracker.data.repository.AchievementRepository
import com.example.habittracker.notifications.ReminderManager
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val achievementRepository: AchievementRepository,
    private val reminderManager: ReminderManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    // Use a UI State object to combine Habits with their "Today" status
    
    // Simplification for MVP: We just expose habits and a separate map of completions? 
    // Or better: Combine them.
    
    data class HabitUiState(
        val habit: Habit,
        val isCompletedToday: Boolean,
        val streak: Int = 0,
        val last7Days: List<Boolean> = emptyList(), // Index 0 = Today, Index 6 = 6 days ago
        val completedDates: Set<LocalDate> = emptySet()
    )
    
    val uiState: StateFlow<List<HabitUiState>> = combine(
        _habits,
        repository.getCompletionsForDate(LocalDate.now()),
        repository.getAllCompletions()
    ) { habits, todayCompletions, allCompletions ->
        val todayCompletedIds = todayCompletions.map { it.habitId }.toSet()
        val completionsByHabit = allCompletions.groupBy { it.habitId }

        habits.map { habit ->
            val habitCompletions = completionsByHabit[habit.id] ?: emptyList()
            val parsedDates = habitCompletions.mapNotNull { 
                try { LocalDate.parse(it.date) } catch (e: Exception) { null } 
            }
            
            val streak = calculateStreak(parsedDates)
            val history = calculateLast7Days(parsedDates)
            val completedDatesSet = parsedDates.toSet()

            HabitUiState(
                habit = habit,
                isCompletedToday = habit.id in todayCompletedIds,
                streak = streak,
                last7Days = history,
                completedDates = completedDatesSet
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    data class StatsUiState(
        val totalCompleted: Int = 0,
        val totalGoal: Int = 0, // Habits * Days in Month
        val totalLeft: Int = 0,
        val completionRate: Float = 0f,
        val dailyCompletions: List<Int> = emptyList() // List of counts for graph (index = day - 1)
    )

    val statsState: StateFlow<StatsUiState> = combine(
        _habits,
        repository.getAllCompletions()
    ) { habits, allCompletions ->
        val today = LocalDate.now()
        val currentMonth = today.monthValue
        val currentYear = today.year
        val daysInMonth = today.lengthOfMonth()
        
        // Filter for current month's completions
        val currentMonthCompletions = allCompletions.filter {
            try {
                val date = LocalDate.parse(it.date)
                date.monthValue == currentMonth && date.year == currentYear
            } catch (e: Exception) { false }
        }

        val totalHabits = habits.size
        // Goal is slightly dynamic: If habits are added mid-month, should we count previous days?
        // Simple approach: Total Active Habits * Total Days in Month (Excel style usually implies static goal)
        // OR: Current Habits * Days Past?
        // Let's stick to Excel Interpretation: A fixed block. Current Habits * Days in Month.
        val totalGoal = totalHabits * daysInMonth
        val totalCompleted = currentMonthCompletions.size
        val totalLeft = totalGoal - totalCompleted
        
        // Daily Counts for Graph
        // Create an array of size daysInMonth
        val dailyCounts = MutableList(daysInMonth) { 0 }
        currentMonthCompletions.forEach {
            try {
                val date = LocalDate.parse(it.date)
                val dayIndex = date.dayOfMonth - 1
                if (dayIndex in 0 until daysInMonth) {
                    dailyCounts[dayIndex]++
                }
            } catch (e: Exception) { /* ignore */ }
        }

        StatsUiState(
            totalCompleted = totalCompleted,
            totalGoal = totalGoal,
            totalLeft = if (totalLeft < 0) 0 else totalLeft,
            completionRate = if (totalGoal > 0) totalCompleted.toFloat() / totalGoal else 0f,
            dailyCompletions = dailyCounts
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    private fun calculateLast7Days(dates: List<LocalDate>): List<Boolean> {
        val today = LocalDate.now()
        val datesSet = dates.toHashSet()
        return (0..6).map { i ->
            datesSet.contains(today.minusDays(i.toLong()))
        }
    }

    private fun calculateStreak(dates: List<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        
        // Use Set for O(1) lookup
        val datesSet = dates.toHashSet()
        val today = LocalDate.now()
        
        var currentStreak = 0
        // Start checking from Today. 
        // If Today is completed, we count it.
        // If Today is NOT completed, but Yesterday IS, we start counting from Yesterday.
        // If neither, streak is 0.
        
        var dateToCheck = if (datesSet.contains(today)) today else today.minusDays(1)
        
        while (datesSet.contains(dateToCheck)) {
            currentStreak++
            dateToCheck = dateToCheck.minusDays(1)
        }
        
        return currentStreak
    }

    init {
        loadHabits()
        viewModelScope.launch {
            achievementRepository.initializeAchievements()
        }
    }

    private fun loadHabits() {
        viewModelScope.launch {
            repository.getAllHabits().collectLatest {
                _habits.value = it
            }
        }
    }
    
    fun toggleHabit(habit: Habit, isCompleted: Boolean) { // Keep for ref compatibility if needed, using Today
        toggleHabitCompletion(habit.id, LocalDate.now(), isCompleted)
    }

    fun toggleHabitCompletion(habitId: Int, date: LocalDate, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleCompletion(habitId, date, isCompleted)
            if (isCompleted) {
                checkAchievements()
            }
        }
    }
    
    private suspend fun checkAchievements() {
        // Simple logic for milestones
        // 1. First Habit
        achievementRepository.unlockAchievement("first_habit")
        
        // 2. Streaks
        uiState.value.forEach { state ->
            if (state.streak >= 7) achievementRepository.unlockAchievement("streak_7")
            if (state.streak >= 30) achievementRepository.unlockAchievement("streak_30")
        }
        
        // 3. Category Master (3+ categories)
        val categories = _habits.value.map { it.category }.distinct()
        if (categories.size >= 3) achievementRepository.unlockAchievement("category_master")
        
        // 4. Night Owl (if completed after 9 PM)
        if (LocalTime.now().hour >= 21) achievementRepository.unlockAchievement("night_owl")
    }

    fun addHabit(name: String, category: String, hour: Int? = null, minute: Int? = null) {
        viewModelScope.launch {
            val id = repository.addHabit(name, category, hour, minute)
            if (hour != null && minute != null) {
                val newHabit = repository.getHabitById(id.toInt())
                newHabit?.let { reminderManager.scheduleReminder(it) }
            }
        }
    }

    fun updateHabit(habitId: Int, name: String, category: String, hour: Int? = null, minute: Int? = null) {
        viewModelScope.launch {
            val habit = Habit(id = habitId, name = name, category = category, reminderHour = hour, reminderMinute = minute)
            repository.updateHabit(habit)
            if (hour != null && minute != null) {
                reminderManager.scheduleReminder(habit)
            } else {
                reminderManager.cancelReminder(habitId)
            }
        }
    }

    fun deleteHabit(habitId: Int) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }

    suspend fun getHabitById(id: Int): Habit? {
        return repository.getHabitById(id)
    }

    fun importData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Open from assets
                val inputStream = context.assets.open("habit_tracker.csv")
                // Hardcoding Year/Month for the provided file context (Jan 2026?)
                // File says "YEAR 2026", "MONTH JANUARY".
                repository.importFromCsv(inputStream, 2026, 1) // January 2026
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
