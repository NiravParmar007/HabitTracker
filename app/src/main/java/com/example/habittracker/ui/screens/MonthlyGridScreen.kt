package com.example.habittracker.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.habittracker.ui.theme.OceanAccent
import com.example.habittracker.ui.theme.OceanPrimary
import com.example.habittracker.ui.theme.OceanSecondary
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habittracker.R
import com.example.habittracker.ui.viewmodel.HabitViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyGridScreen(
    onBack: () -> Unit,
    viewModel: HabitViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val daysInMonth = 31 // Simplified for now, should ideally be dynamic based on selected month
    val horizontalScrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_monthly_grid)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Header Row: Days
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Spacer for Habit Name column
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .padding(end = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = stringResource(R.string.habits_header),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Days Header (Scrollable)
                Row(
                    modifier = Modifier.horizontalScroll(horizontalScrollState)
                ) {
                    (1..daysInMonth).forEach { day ->
                        Text(
                            text = "$day",
                            modifier = Modifier.width(36.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Habits Rows
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Habit Name (Fixed)
                        Text(
                            text = item.habit.name,
                            modifier = Modifier.width(150.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1
                        )

                        // Checkboxes (Scrollable synced with header)
                        // Note: To sync scrolling perfectly we'd need a single Scrollable layout or nested scrolling logic.
                        // For simplicity in this iteration, we make each row scrollable independently or wrap content.
                        // Ideally, we want the whole right side to scroll together.
                        // Approach: Use the SAME scrolling state for the header and the content area? 
                        // LazyColumn doesn't support generic horizontal scrolling of content easily without nesting.
                        // Let's use a simple implementation: The header scrolls, and EACH row scrolls. 
                        // Users can scroll strictly horizontally to see days.
                        // BETTER UX: Pass the state to every row. Compose allows sharing scroll state!
                        
                        Row(
                            modifier = Modifier.horizontalScroll(horizontalScrollState)
                        ) {
                            (1..daysInMonth).forEach { day ->
                                val today = LocalDate.now()
                                val date = try {
                                    LocalDate.of(today.year, today.month, day)
                                } catch (e: Exception) {
                                    null
                                }
                                
                                if (date != null) {
                                    val isCompleted = item.completedDates.contains(date)
                                    val isToday = date == today
                                    
                                    Box(
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .size(28.dp)
                                            .background(
                                                if (isCompleted) Brush.linearGradient(listOf(OceanAccent, OceanPrimary))
                                                else Brush.linearGradient(listOf(Color.Gray.copy(alpha = 0.1f), Color.Gray.copy(alpha = 0.05f))),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .border(
                                                width = if (isToday) 2.dp else 0.dp,
                                                color = if (isToday) OceanPrimary else Color.Transparent,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .clickable {
                                                viewModel.toggleHabitCompletion(item.habit.id, date, !isCompleted)
                                            }
                                    )
                                } else {
                                     Spacer(modifier = Modifier.size(36.dp))
                                }
                            }
                        }
                    }
                    Divider(thickness = 0.5.dp)
                }
            }
        }
    }
}
