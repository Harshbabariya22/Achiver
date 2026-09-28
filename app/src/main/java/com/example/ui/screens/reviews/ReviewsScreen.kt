package com.example.ui.screens.reviews

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyReviewEntity
import com.example.data.model.TaskEntity
import com.example.data.model.WeeklyReviewEntity
import com.example.ui.DashboardMetrics
import com.example.ui.components.AchieverProgressRing
import com.example.ui.components.SereneMountainLandscape
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReviewsScreen(
    metrics: DashboardMetrics,
    todayTasks: List<TaskEntity>,
    dailyReviews: List<DailyReviewEntity>,
    weeklyReviews: List<WeeklyReviewEntity>,
    onSubmitDailyReview: (whatWentWell: String, whatWasDifficult: String, tomorrowNotes: String) -> Unit,
    onSubmitWeeklyReview: (reflection: String) -> Unit,
    onOpenNotifications: () -> Unit = {}
) {
    val colors = AchieverTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) }

    val displayDate = remember {
        val sdf = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
        sdf.format(Date())
    }

    var wentWell by remember { mutableStateOf("") }
    var difficult by remember { mutableStateOf("") }
    var carryForward by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    val completedCount = if (metrics.todayCompletedCount > 0) metrics.todayCompletedCount else todayTasks.count { it.status == "COMPLETED" }.coerceAtLeast(1)
    val totalCount = if (metrics.todayTotalCount > 0) metrics.todayTotalCount else todayTasks.size.coerceAtLeast(1)
    val rate = (completedCount * 100 / totalCount.coerceAtLeast(1)).coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("reviews_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header: Coral sun + "Daily Review" + Date + Bell
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.coralContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🌅", fontSize = 22.sp)
                            }
                        }

                        Column {
                            Text(
                                text = "Daily Review",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = displayDate,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("reviews_notifications_button")
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // 2. Banner Card with landscape illustration: "You completed X of Y tasks" + Progress Ring
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        // Illustrated Upper Part
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            SereneMountainLandscape(modifier = Modifier.fillMaxSize())
                        }

                        // Bottom Text & Circular Progress Ring
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Today's completion",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$completedCount of $totalCount tasks done",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            AchieverProgressRing(progress = rate, size = 56, strokeWidth = 5, color = colors.green)
                        }
                    }
                }
            }

            // 3. Question 1: What went well today?
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "What went well today?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = wentWell,
                        onValueChange = { wentWell = it },
                        placeholder = { Text("Wins, progress, positive moments...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .testTag("review_went_well_input"),
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = calmTextFieldColors()
                    )
                }
            }

            // 4. Question 2: What was difficult?
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "What was difficult?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = difficult,
                        onValueChange = { difficult = it },
                        placeholder = { Text("Distractions, blockers, friction points...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .testTag("review_difficult_input"),
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = calmTextFieldColors()
                    )
                }
            }

            // 5. Question 3: What should I carry forward?
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "What should I carry forward?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = carryForward,
                        onValueChange = { carryForward = it },
                        placeholder = { Text("Tomorrow's single most important focus...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .testTag("review_carry_forward_input"),
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = calmTextFieldColors()
                    )
                }
            }

            // 6. Action Button: [ Complete Review ]
            item {
                Button(
                    onClick = {
                        onSubmitDailyReview(wentWell, difficult, carryForward)
                        isSubmitted = true
                    },
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.coral,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("complete_review_btn")
                ) {
                    Text(
                        text = if (isSubmitted) "Review Completed ✓" else "Complete Review",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
