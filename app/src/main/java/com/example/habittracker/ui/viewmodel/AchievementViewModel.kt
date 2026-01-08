package com.example.habittracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.habittracker.data.local.Achievement
import com.example.habittracker.data.repository.AchievementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class AchievementViewModel @Inject constructor(
    private val repository: AchievementRepository
) : ViewModel() {
    val achievements: Flow<List<Achievement>> = repository.getAllAchievements()
}
