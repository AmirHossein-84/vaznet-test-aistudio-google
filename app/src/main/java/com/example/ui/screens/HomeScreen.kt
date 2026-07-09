package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FoodLog
import com.example.ui.viewmodel.VaznatViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: VaznatViewModel,
    onNavigateToSearch: (String) -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val foodLogs by viewModel.foodLogs.collectAsStateWithLifecycle()
    val waterLog by viewModel.waterLog.collectAsStateWithLifecycle()
    val exerciseLogs by viewModel.exerciseLogs.collectAsStateWithLifecycle()

    val calorieTarget = profile?.dailyCalorieTarget ?: 2000

    // Calorie stats calculations
    val consumedCalories = foodLogs.sumOf { it.calories }
    val burnedCalories = exerciseLogs.sumOf { it.burnedCalories }
    val netCalories = consumedCalories - burnedCalories
    val remainingCalories = (calorieTarget - netCalories).coerceAtLeast(0)

    val waterCount = waterLog?.glassesCount ?: 0

    // Group food logs by meal type
    val breakfastLogs = foodLogs.filter { it.mealType == "breakfast" }
    val lunchLogs = foodLogs.filter { it.mealType == "lunch" }
    val dinnerLogs = foodLogs.filter { it.mealType == "dinner" }
    val snackLogs = foodLogs.filter { it.mealType == "snack" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Date Selector Panel
        item {
            DateSelectorPanel(selectedDate = selectedDate) { newDate ->
                viewModel.selectDate(newDate)
            }
        }

        // 2. Calorie Counter Ring Panel (Cerefs style circular indicator)
        item {
            CalorieRingCard(
                target = calorieTarget,
                consumed = consumedCalories,
                burned = burnedCalories,
                remaining = remainingCalories
            )
        }

        // 3. Water Tracker Panel (آب‌شمار)
        item {
            WaterTrackerCard(
                waterCount = waterCount,
                onAddWater = { viewModel.addWaterGlass() },
                onRemoveWater = { viewModel.removeWaterGlass() }
            )
        }

        // 4. Breakfast section
        item {
            MealSectionHeader("صبحانه 🍳", breakfastLogs.sumOf { it.calories }) {
                onNavigateToSearch("breakfast")
            }
        }
        if (breakfastLogs.isEmpty()) {
            item { EmptyMealPlaceholder() }
        } else {
            items(breakfastLogs) { log ->
                FoodLogItem(log, Color(0xFF10B981)) { viewModel.deleteFoodLog(log.id) }
            }
        }

        // 5. Lunch section
        item {
            MealSectionHeader("ناهار 🍛", lunchLogs.sumOf { it.calories }) {
                onNavigateToSearch("lunch")
            }
        }
        if (lunchLogs.isEmpty()) {
            item { EmptyMealPlaceholder() }
        } else {
            items(lunchLogs) { log ->
                FoodLogItem(log, Color(0xFFF59E0B)) { viewModel.deleteFoodLog(log.id) }
            }
        }

        // 6. Dinner section
        item {
            MealSectionHeader("شام 🥗", dinnerLogs.sumOf { it.calories }) {
                onNavigateToSearch("dinner")
            }
        }
        if (dinnerLogs.isEmpty()) {
            item { EmptyMealPlaceholder() }
        } else {
            items(dinnerLogs) { log ->
                FoodLogItem(log, Color(0xFF3B82F6)) { viewModel.deleteFoodLog(log.id) }
            }
        }

        // 7. Snack section
        item {
            MealSectionHeader("میان‌وعده 🍎", snackLogs.sumOf { it.calories }) {
                onNavigateToSearch("snack")
            }
        }
        if (snackLogs.isEmpty()) {
            item { EmptyMealPlaceholder() }
        } else {
            items(snackLogs) { log ->
                FoodLogItem(log, Color(0xFFEC4899)) { viewModel.deleteFoodLog(log.id) }
            }
        }
    }
}

@Composable
fun DateSelectorPanel(
    selectedDate: String,
    onDateChanged: (String) -> Unit
) {
    val sdfInput = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    val displayDate = remember(selectedDate) {
        try {
            val date = sdfInput.parse(selectedDate)
            val todayStr = sdfInput.format(Date())
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayStr = sdfInput.format(calendar.time)

            when (selectedDate) {
                todayStr -> "امروز"
                yesterdayStr -> "دیروز"
                else -> {
                    val friendlySdf = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault())
                    friendlySdf.format(date ?: Date())
                }
            }
        } catch (e: Exception) {
            selectedDate
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    val cal = Calendar.getInstance()
                    cal.time = sdfInput.parse(selectedDate) ?: Date()
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                    onDateChanged(sdfInput.format(cal.time))
                },
                modifier = Modifier.testTag("prev_date_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "روز قبل",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = displayDate,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    val cal = Calendar.getInstance()
                    cal.time = sdfInput.parse(selectedDate) ?: Date()
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    onDateChanged(sdfInput.format(cal.time))
                },
                modifier = Modifier.testTag("next_date_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "روز بعد",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun CalorieRingCard(
    target: Int,
    consumed: Int,
    burned: Int,
    remaining: Int
) {
    val progressFloat by animateFloatAsState(
        targetValue = if (target > 0) (consumed.toFloat() / target.toFloat()).coerceAtMost(1f) else 0f,
        label = "consumed_progress"
    )

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Consumed Calories (Left side)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "مصرف شده",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$consumed",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "کیلوکالری",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }

                // Central Dynamic Progress Ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(144.dp)
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)

                    Canvas(modifier = Modifier.size(124.dp)) {
                        // Background track
                        drawCircle(
                            color = trackColor,
                            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Main progress arc (Gradient)
                        val sweepAngle = progressFloat * 360f
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.7f),
                                    primaryColor,
                                    primaryColor
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Burned calories indicator (Subtle inner offset arc if burned calories exist)
                        val burnedSweep = if (target > 0) {
                            (burned.toFloat() / target.toFloat() * 360f).coerceAtMost(360f)
                        } else 0f

                        if (burnedSweep > 0f) {
                            drawArc(
                                color = secondaryColor,
                                startAngle = -90f + sweepAngle,
                                sweepAngle = -burnedSweep,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$remaining",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "باقی‌مانده",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                // Target Calories (Right side)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "هدف روزانه",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$target",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "کیلوکالری",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }

            // Burned Banner (if active)
            AnimatedVisibility(
                visible = burned > 0,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f))
                        .padding(vertical = 10.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "امروز با سوزاندن $burned کیلوکالری ورزشی، حد مجاز کالری شما افزایش یافت!",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun WaterTrackerCard(
    waterCount: Int,
    onAddWater: () -> Unit,
    onRemoveWater: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive water adjustment controls (Left)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onRemoveWater,
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "کاهش آب",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = "$waterCount لیوان",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF0284C7)
                    )

                    IconButton(
                        onClick = onAddWater,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF0284C7).copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "افزایش آب",
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Header / Section Label (Right)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "آب‌شمار روزانه 💧",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // High-fidelity responsive row of glass trackers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (i in 1..8) {
                    val isFilled = i <= waterCount
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) Color(0xFF0284C7).copy(alpha = 0.12f)
                                else Color.Transparent
                            )
                            .clickable {
                                if (isFilled) onRemoveWater() else onAddWater()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = "لیوان $i",
                            tint = if (isFilled) Color(0xFF0284C7) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MealSectionHeader(
    title: String,
    totalCalories: Int,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Quick Food Add & Calorie Count
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledIconButton(
                onClick = onAddClick,
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "افزایش غذا",
                    modifier = Modifier.size(18.dp)
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "$totalCalories ک‌کالری",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Meal Title
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun EmptyMealPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.05f), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "هنوز غذایی ثبت نشده است. دکمه + را بزنید",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Icon(
                imageVector = Icons.Default.AddCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun FoodLogItem(
    log: FoodLog,
    mealIndicatorColor: Color,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Action: Delete Button
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "حذف غذا",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Center / Right content: Food Name, Portions, Calories
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Calorie metric (Left)
                Text(
                    text = "${log.calories} ک‌کالری",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Food and Serving detail (Right)
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = log.foodName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${log.portionSize} ${log.portionUnit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right
                    )
                }
            }

            // Decorative Vertical Meal Indicator Line on the far right
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(mealIndicatorColor)
            )
        }
    }
}
