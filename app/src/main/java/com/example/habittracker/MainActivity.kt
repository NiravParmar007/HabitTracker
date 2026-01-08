package com.example.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.habittracker.ui.theme.HabitTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val preferencesRepository = remember {
                com.example.habittracker.data.preferences.UserPreferencesRepository(context)
            }
            
            val appTheme by preferencesRepository.appTheme.collectAsState(initial = "SYSTEM")
            val appLanguage by preferencesRepository.appLanguage.collectAsState(initial = "SYSTEM")
            
            // Apply language
            LaunchedEffect(appLanguage) {
                val locale = when (appLanguage) {
                    "EN" -> java.util.Locale.ENGLISH
                    "GU" -> java.util.Locale("gu")
                    else -> java.util.Locale.getDefault()
                }
                val config = context.resources.configuration
                config.setLocale(locale)
                context.resources.updateConfiguration(config, context.resources.displayMetrics)
            }
            
            // Determine dark theme
            val systemDarkTheme = isSystemInDarkTheme()
            val darkTheme = when (appTheme) {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemDarkTheme
            }
            
            HabitTrackerTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            com.example.habittracker.ui.screens.HomeScreen(
                                onAddHabit = {
                                    navController.navigate("add_edit_habit")
                                },
                                onStatsClick = {
                                    navController.navigate("statistics")
                                },
                                onGridClick = {
                                    navController.navigate("grid")
                                },
                                onSettingsClick = {
                                    navController.navigate("settings")
                                },
                                onEditHabit = { habitId ->
                                    navController.navigate("add_edit_habit?habitId=$habitId")
                                },
                                onAchievementClick = {
                                    navController.navigate("achievements")
                                }
                            )
                        }
                        composable(
                            route = "add_edit_habit?habitId={habitId}",
                            arguments = listOf(
                                androidx.navigation.navArgument("habitId") {
                                    type = androidx.navigation.NavType.IntType
                                    defaultValue = -1
                                }
                            )
                        ) { backStackEntry ->
                            val habitId = backStackEntry.arguments?.getInt("habitId") ?: -1
                            com.example.habittracker.ui.screens.AddHabitScreen(
                                habitId = if (habitId == -1) null else habitId,
                                onSave = {
                                    navController.popBackStack()
                                },
                                onCancel = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("statistics") {
                            com.example.habittracker.ui.screens.StatisticsScreen(
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("grid") {
                            com.example.habittracker.ui.screens.MonthlyGridScreen(
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("settings") {
                            com.example.habittracker.ui.screens.SettingsScreen(
                                onBack = {
                                    navController.popBackStack()
                                },
                                onManageCategories = {
                                    navController.navigate("manage_categories")
                                }
                            )
                        }
                        composable("manage_categories") {
                            com.example.habittracker.ui.screens.ManageCategoriesScreen(
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("achievements") {
                            com.example.habittracker.ui.screens.AchievementsScreen(
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    HabitTrackerTheme {
        Greeting("Android")
    }
}
