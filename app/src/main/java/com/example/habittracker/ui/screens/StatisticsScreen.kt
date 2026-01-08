package com.example.habittracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habittracker.R
import com.example.habittracker.ui.theme.MainGradient
import com.example.habittracker.ui.theme.OceanPrimary
import com.example.habittracker.ui.theme.OceanSecondary
import com.example.habittracker.ui.theme.OceanAccent
import com.example.habittracker.ui.viewmodel.HabitViewModel
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onBack: () -> Unit,
    viewModel: HabitViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val statsState by viewModel.statsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_statistics)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Overview Cards (Excel Style)
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.overview_daily_progress), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Glowing Circular Progress
                            Box(contentAlignment = Alignment.Center) {
                                // Subtle Glow Layer
                                androidx.compose.material3.CircularProgressIndicator(
                                    progress = statsState.completionRate,
                                    modifier = Modifier.size(90.dp),
                                    strokeWidth = 10.dp,
                                    color = OceanPrimary.copy(alpha = 0.2f),
                                    trackColor = Color.Transparent
                                )
                                // Main Progress
                                androidx.compose.material3.CircularProgressIndicator(
                                    progress = statsState.completionRate,
                                    modifier = Modifier.size(80.dp),
                                    strokeWidth = 8.dp,
                                    color = OceanPrimary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Text(
                                    text = "${(statsState.completionRate * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            // Stats Column
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatRow(stringResource(R.string.label_completed), statsState.totalCompleted.toString(), OceanPrimary)
                                StatRow(stringResource(R.string.label_goal), statsState.totalGoal.toString(), OceanSecondary)
                                StatRow(stringResource(R.string.label_left), statsState.totalLeft.toString(), OceanAccent)
                            }
                        }
                    }
                }
            }

            // 2. Daily Graph (Area Chart)
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.title_daily_graph), style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Custom Area Chart
                        if (statsState.dailyCompletions.isNotEmpty()) {
                            DailyAreaChart(
                                data = statsState.dailyCompletions,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                            )
                        } else {
                            Text(stringResource(R.string.no_data_available), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            
            // 3. Weekly Breakdown Header
            item {
                 Text(stringResource(R.string.title_weekly_breakdown), style = MaterialTheme.typography.titleLarge)
            }

            // Existing Weekly Bar Charts
            items(uiState) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = item.habit.name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.last_7_days),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // 7-Day Bar Chart
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            item.last7Days.forEachIndexed { index, completed ->
                                val dateName = LocalDate.now().minusDays(index.toLong())
                                    .dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                                
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(if (completed) 40.dp else 4.dp)
                                            .background(
                                                if (completed) MaterialTheme.colorScheme.primary 
                                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                                shape = MaterialTheme.shapes.small
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = dateName.take(1),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, shape = androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun DailyAreaChart(
    data: List<Int>,
    modifier: Modifier = Modifier
) {
    val primaryColor = OceanPrimary
    val secondaryColor = OceanSecondary
    
    androidx.compose.foundation.Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas
        
        val maxVal = data.maxOrNull()?.toFloat() ?: 1f
        val yMax = if (maxVal == 0f) 1f else maxVal * 1.2f // Add some headroom
        
        val width = size.width
        val height = size.height
        val stepX = width / (data.size - 1)
        
        val path = Path()
        val fillPath = Path()
        
        // Initial point
        val startX = 0f
        val startY = height - (data[0] / yMax * height)
        path.moveTo(startX, startY)
        
        // Use Bezier curves for smooth look
        for (i in 0 until data.size - 1) {
            val currX = i * stepX
            val currY = height - (data[i] / yMax * height)
            val nextX = (i + 1) * stepX
            val nextY = height - (data[i + 1] / yMax * height)
            
            val controlX1 = currX + stepX / 2
            val controlY1 = currY
            val controlX2 = nextX - stepX / 2
            val controlY2 = nextY
            
            path.cubicTo(controlX1, controlY1, controlX2, controlY2, nextX, nextY)
        }
        
        fillPath.addPath(path)
        fillPath.lineTo(width, height)
        fillPath.lineTo(0f, height)
        fillPath.close()
        
        // 1. Draw Fill Gradient
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    primaryColor.copy(alpha = 0.4f),
                    primaryColor.copy(alpha = 0.0f)
                )
            )
        )
        
        // 2. Draw Main Path (Bezier Line)
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(listOf(primaryColor, secondaryColor)),
            style = Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        
        // 3. Draw dots on peaks? (Optional for extra "wow")
        // No, keep it clean.
    }
}
