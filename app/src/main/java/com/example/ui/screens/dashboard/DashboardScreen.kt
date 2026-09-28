package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityLogEntity
import com.example.data.model.EventEntity
import com.example.data.model.GoalEntity
import com.example.data.model.SkillEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.UserEntity
import com.example.ui.DashboardMetrics
import com.example.ui.components.AchieverLeafLogo
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SoftCard
import com.example.ui.components.TodayFocusCard
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: UserEntity?,
    metrics: DashboardMetrics,
    todayTasks: List<TaskEntity>,
    overdueTasks: List<TaskEntity>,
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    upcomingEvents: List<EventEntity>,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onSkipTask: (TaskEntity) -> Unit,
    onRescheduleTask: (TaskEntity, String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAiPlanner: () -> Unit,
    onOpenAiDailySchedule: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToSkills: () -> Unit,
    onNavigateToInsights: () -> Unit = {},
    onSelectGoal: (String) -> Unit,
    onSelectSkill: (String) -> Unit,
    onQuickAddTask: () -> Unit,
    onStartFocusMode: (taskTitle: String, goalTitle: String?, durationMinutes: Int) -> Unit = { _, _, _ -> },
    recentActivities: List<ActivityLogEntity> = emptyList(),
    onNavigateToActivity: () -> Unit = {},
    onOpenAiCoach: (String?) -> Unit = {},
    onOpenNotifications: () -> Unit = {}
) {
    var showAiCoachSheet by remember { mutableStateOf(false) }

    val displayDate = remember {
        val sdf = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
        sdf.format(Date())
    }

    val goalMap = remember(goals) { goals.associateBy { it.id } }

    val focusTask = remember(todayTasks, overdueTasks) {
        val pendingToday = todayTasks.filter { it.status != TaskStatus.COMPLETED.name }
        pendingToday.firstOrNull { it.priority == TaskPriority.URGENT.name || it.priority == TaskPriority.HIGH.name }
            ?: pendingToday.firstOrNull()
            ?: todayTasks.firstOrNull()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_screen"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. TOP HEADER (Avatar + "Good morning, Alex 👋" + Date + Bell)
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
                        // User Avatar
                        Surface(
                            shape = CircleShape,
                            color = SoftGreen,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (user?.name?.firstOrNull() ?: 'A').toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = DarkGreen
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Good morning,",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Text(
                                text = "${user?.name?.substringBefore(" ") ?: "Alex"} 👋",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                            Text(
                                text = displayDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = SecondaryText
                            )
                        }
                    }

                    // Action buttons: AI Coach button + Notifications bell with unread dot
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // AI Coach Button beside notification icon
                        Surface(
                            shape = CircleShape,
                            color = PaleGreen,
                            border = BorderStroke(1.dp, SoftGreen),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { showAiCoachSheet = true }
                                .testTag("dashboard_ai_coach_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Achiever AI Coach",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Bell icon with subtle unread dot
                        Box {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("dashboard_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = PrimaryText
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SoftCoral)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }
            }

            // 2. DAILY MOMENTUM & OVERVIEW CARD (Replaces direct bulky AI card)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_daily_overview_card"),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = BorderStroke(1.dp, SoftBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = PaleGreen,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("⚡", fontSize = 15.sp)
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Today's Momentum",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = "${metrics.todayCompletedCount} of ${metrics.todayTotalCount.coerceAtLeast(todayTasks.size)} tasks completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = PaleGreen
                            ) {
                                Text(
                                    text = "${metrics.todayCompletionRate}%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        AchieverProgressBar(progress = metrics.todayCompletionRate)

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🔥", fontSize = 14.sp)
                                    Text(
                                        text = "${metrics.currentStreak}d Streak",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryText
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("🎯", fontSize = 14.sp)
                                    Text(
                                        text = "${goals.size} Active Goals",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryText
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PaleGreen.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAiCoachSheet = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "AI Coach",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. TODAY'S FOCUS CARD (Screen 3 in mockup)
            if (focusTask != null) {
                item {
                    TodayFocusCard(
                        taskTitle = focusTask.title,
                        goalTitle = focusTask.goalId?.let { goalMap[it]?.title } ?: "Life Vision Milestone",
                        durationMinutes = focusTask.estimatedDurationMinutes,
                        timeString = focusTask.startTime ?: "10:00 AM",
                        onStartFocus = {
                            onStartFocusMode(
                                focusTask.title,
                                focusTask.goalId?.let { goalMap[it]?.title },
                                focusTask.estimatedDurationMinutes
                            )
                        }
                    )
                }
            }

            // 4. TODAY'S TASKS CHECKLIST (3 of 5 completed, 60% pill)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${metrics.todayCompletedCount} of ${metrics.todayTotalCount.coerceAtLeast(todayTasks.size)} completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = PaleGreen
                            ) {
                                Text(
                                    text = "${metrics.todayCompletionRate}%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (todayTasks.isEmpty()) {
                        EmptyStateView(
                            title = "Your day is clear",
                            message = "Take a breath, or choose one small action that supports your goals.",
                            actionText = "Add Task",
                            onActionClick = onQuickAddTask,
                            iconEmoji = "☀️"
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            todayTasks.forEach { task ->
                                SoftCard(
                                    onClick = { onToggleTask(task, task.status != TaskStatus.COMPLETED.name) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = task.status == TaskStatus.COMPLETED.name,
                                            onCheckedChange = { onToggleTask(task, it) },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = PrimaryGreen,
                                                uncheckedColor = SecondaryText
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = if (task.status == TaskStatus.COMPLETED.name) SecondaryText else PrimaryText,
                                                textDecoration = if (task.status == TaskStatus.COMPLETED.name) TextDecoration.LineThrough else TextDecoration.None
                                            )
                                            Row(
                                                modifier = Modifier.padding(top = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                task.category?.let {
                                                    CategoryBadge(category = it)
                                                }
                                                Text(
                                                    text = "⏱ ${task.estimatedDurationMinutes} min",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SecondaryText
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

            // YOUR RECENT ACTIVITY (Feature requirement)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Your recent activity",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                        }

                        Text(
                            text = "View Full Activity →",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { onNavigateToActivity() }
                                .testTag("button_view_full_activity")
                        )
                    }

                    if (recentActivities.isEmpty()) {
                        SoftCard(onClick = onNavigateToActivity) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Start exploring your chronological timeline",
                                    fontSize = 13.sp,
                                    color = SecondaryText
                                )
                                Text(
                                    text = "Open Activity",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            recentActivities.take(3).forEach { act ->
                                SoftCard(onClick = onNavigateToActivity) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            val (symbol, symBg, symColor) = when (act.status) {
                                                "COMPLETED" -> Triple("✓", PaleGreen, PrimaryGreen)
                                                "SKIPPED" -> Triple("✕", Color(0xFFFBECE9), SoftCoral)
                                                "RESCHEDULED" -> Triple("⟳", SoftYellow, Color(0xFFB07D3E))
                                                else -> Triple("•", WarmCream, SecondaryText)
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = symBg,
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(symbol, fontWeight = FontWeight.Bold, color = symColor, fontSize = 13.sp)
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = act.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = PrimaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${act.date} • ${if (act.duration > 0) "${act.duration} min" else act.status}",
                                                    fontSize = 11.sp,
                                                    color = SecondaryText
                                                )
                                            }
                                        }

                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = SecondaryText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. ACTIVE GOALS (Screen 3 in mockup)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active Goals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onNavigateToGoals() }
                        )
                    }

                    if (goals.isEmpty()) {
                        EmptyStateView(
                            title = "No active goals",
                            message = "Turn your life vision into achievable milestones.",
                            actionText = "Add Goal",
                            onActionClick = onOpenAiPlanner,
                            iconEmoji = "🎯"
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            goals.take(2).forEach { goal ->
                                SoftCard(
                                    onClick = { onSelectGoal(goal.id) }
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color(0xFFFBECE9),
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("🎯", fontSize = 14.sp)
                                                    }
                                                }
                                                Column {
                                                    Text(
                                                        text = goal.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = PrimaryText
                                                    )
                                                    Text(
                                                        text = "${goal.progress}% complete",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SecondaryText
                                                    )
                                                }
                                            }

                                            Icon(
                                                imageVector = Icons.Default.ChevronRight,
                                                contentDescription = "Details",
                                                tint = SecondaryText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        AchieverProgressBar(progress = goal.progress)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. ONE INSIGHT (Screen 3 in mockup)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = PaleGreen),
                    border = BorderStroke(1.dp, SoftGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text("🌱", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "You complete 90% of your learning tasks before noon.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreen
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "You tend to be more consistent with learning tasks in the morning.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = onNavigateToInsights,
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                contentColor = White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        ) {
                            Text(
                                text = "Try This Suggestion",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Bottom breathing space
            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        if (showAiCoachSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAiCoachSheet = false },
                containerColor = White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_coach_card"),
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(containerColor = PaleGreen),
                        border = BorderStroke(1.dp, SoftGreen),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = White,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            AchieverLeafLogo(modifier = Modifier.size(26.dp), tint = PrimaryGreen)
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Achiever Coach 🌱",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = DarkGreen
                                        )
                                        Text(
                                            text = "\"How can I help you today?\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SecondaryText
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        showAiCoachSheet = false
                                        onOpenAiCoach(null)
                                    },
                                    shape = RoundedCornerShape(RadiusLarge),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimaryGreen,
                                        contentColor = White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp).testTag("button_chat_now")
                                ) {
                                    Text("Chat Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val coachActions = listOf(
                                "Plan my day",
                                "Break down my goal",
                                "Build a skill roadmap",
                                "Review my progress"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                coachActions.take(2).forEach { action ->
                                    Surface(
                                        shape = RoundedCornerShape(RadiusMedium),
                                        color = White,
                                        border = BorderStroke(1.dp, SoftBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                showAiCoachSheet = false
                                                onOpenAiCoach(action)
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = action,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = DarkGreen,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                coachActions.drop(2).forEach { action ->
                                    Surface(
                                        shape = RoundedCornerShape(RadiusMedium),
                                        color = White,
                                        border = BorderStroke(1.dp, SoftBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                showAiCoachSheet = false
                                                onOpenAiCoach(action)
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = action,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = DarkGreen,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }
}
