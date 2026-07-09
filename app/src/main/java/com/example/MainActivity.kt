package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.AppDatabase
import com.example.data.repository.AppRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VaznatViewModel
import com.example.ui.viewmodel.VaznatViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppRepository(
            userProfileDao = database.userProfileDao(),
            weightLogDao = database.weightLogDao(),
            foodLogDao = database.foodLogDao(),
            waterLogDao = database.waterLogDao(),
            exerciseLogDao = database.exerciseLogDao()
        )

        // Instantiate ViewModel with factory
        val viewModel: VaznatViewModel by viewModels {
            VaznatViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                val profile by viewModel.userProfile.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (profile == null) {
                        // Show Onboarding & target calculation screen first
                        OnboardingScreen(viewModel = viewModel) {
                            // Onboarding complete callback
                        }
                    } else {
                        // Main Tabbed Interface
                        MainContainer(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MainContainer(viewModel: VaznatViewModel) {
    var activeTab by remember { mutableStateOf("home") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Card(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = activeTab == "home" || activeTab.startsWith("search_"),
                        onClick = { activeTab = "home" },
                        icon = { 
                            Icon(
                                imageVector = if (activeTab == "home") Icons.Default.Home else Icons.Default.Home, 
                                contentDescription = "خانه"
                            ) 
                        },
                        label = { 
                            Text(
                                text = "داشبورد", 
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("tab_home")
                    )
                    NavigationBarItem(
                        selected = activeTab == "exercises",
                        onClick = { activeTab = "exercises" },
                        icon = { 
                            Icon(
                                imageVector = Icons.Default.DirectionsRun, 
                                contentDescription = "ورزش"
                            ) 
                        },
                        label = { 
                            Text(
                                text = "فعالیت‌ها", 
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.secondary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("tab_exercises")
                    )
                    NavigationBarItem(
                        selected = activeTab == "weight",
                        onClick = { activeTab = "weight" },
                        icon = { 
                            Icon(
                                imageVector = Icons.Default.MonitorWeight, 
                                contentDescription = "ثبت وزن"
                            ) 
                        },
                        label = { 
                            Text(
                                text = "نمودار وزن", 
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("tab_weight")
                    )
                    NavigationBarItem(
                        selected = activeTab == "ai",
                        onClick = { activeTab = "ai" },
                        icon = { 
                            Icon(
                                imageVector = Icons.Default.SupportAgent, 
                                contentDescription = "مشاور هوشمند"
                            ) 
                        },
                        label = { 
                            Text(
                                text = "مربی مجهز", 
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            ) 
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("tab_ai")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "home" -> HomeScreen(viewModel = viewModel) { mealType ->
                    activeTab = "search_$mealType"
                }
                "exercises" -> ExerciseScreen(viewModel = viewModel)
                "weight" -> WeightTrackerScreen(viewModel = viewModel)
                "ai" -> DietAiScreen(viewModel = viewModel)

                // Sub-screens (overlays inside the container for search flows)
                "search_breakfast" -> FoodSearchScreen(viewModel = viewModel, mealType = "breakfast") {
                    activeTab = "home"
                }
                "search_lunch" -> FoodSearchScreen(viewModel = viewModel, mealType = "lunch") {
                    activeTab = "home"
                }
                "search_dinner" -> FoodSearchScreen(viewModel = viewModel, mealType = "dinner") {
                    activeTab = "home"
                }
                "search_snack" -> FoodSearchScreen(viewModel = viewModel, mealType = "snack") {
                    activeTab = "home"
                }
            }
        }
    }
}
