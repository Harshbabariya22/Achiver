package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.SkillEntity
import com.example.data.model.TaskPriority
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall

// ==========================================
// 1. DETAILED ADD TASK DIALOG
// ==========================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailedAddTaskDialog(
    todayDate: String,
    goals: List<GoalEntity> = emptyList(),
    skills: List<SkillEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSaveTask: (
        title: String,
        desc: String,
        date: String,
        startTime: String?,
        durationMins: Int,
        priority: TaskPriority,
        goalId: String?,
        skillId: String?,
        category: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var scheduledDate by remember { mutableStateOf(todayDate) }
    var startTime by remember { mutableStateOf("09:00 AM") }
    var durationMinutes by remember { mutableIntStateOf(30) }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var category by remember { mutableStateOf("Deep Work") }
    var selectedGoalId by remember { mutableStateOf<String?>(null) }
    var selectedSkillId by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Deep Work", "Learning", "Health", "Admin", "Creative", "Personal")
    val durationPresets = listOf(15, 25, 45, 60, 90)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "New Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title *") },
                    placeholder = { Text("e.g. Finish Jetpack Compose Redesign") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_input_title"),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                // Date Selection Chips
                Column {
                    Text("Scheduled Date", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = if (scheduledDate == todayDate) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (scheduledDate == todayDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(RadiusSmall))
                                .clickable { scheduledDate = todayDate }
                        ) {
                            Text(
                                text = "Today",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (scheduledDate == todayDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = if (scheduledDate != todayDate) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (scheduledDate != todayDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(RadiusSmall))
                                .clickable {
                                    scheduledDate = "2026-09-29"
                                }
                        ) {
                            Text(
                                text = if (scheduledDate == todayDate) "Tomorrow" else scheduledDate,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (scheduledDate != todayDate) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Time & Duration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time") },
                        modifier = Modifier.weight(1f),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = durationMinutes.toString(),
                        onValueChange = { durationMinutes = it.toIntOrNull() ?: 30 },
                        label = { Text("Duration (mins)") },
                        modifier = Modifier.weight(1f),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                }

                // Duration presets
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    durationPresets.forEach { mins ->
                        val isSelected = durationMinutes == mins
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(RadiusSmall))
                                .clickable { durationMinutes = mins }
                        ) {
                            Text(
                                text = "${mins}m",
                                fontSize = 11.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Priority Selector
                Column {
                    Text("Priority", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            TaskPriority.LOW to "Low",
                            TaskPriority.MEDIUM to "Medium",
                            TaskPriority.HIGH to "High",
                            TaskPriority.URGENT to "Urgent"
                        ).forEach { (p, label) ->
                            val isSelected = priority == p
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { priority = p }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Category Chips
                Column {
                    Text("Category / Focus Tag", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { category = cat }
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Details") },
                    placeholder = { Text("Action steps, checklist items, links...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveTask(
                            title.trim(),
                            notes.trim(),
                            scheduledDate.trim().ifBlank { todayDate },
                            startTime.trim().ifBlank { null },
                            durationMinutes,
                            priority,
                            selectedGoalId,
                            selectedSkillId,
                            category
                        )
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("task_confirm_save_button")
            ) {
                Text("Create Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ==========================================
// 2. DETAILED ADD GOAL DIALOG
// ==========================================
@Composable
fun DetailedAddGoalDialog(
    todayDate: String,
    onDismiss: () -> Unit,
    onSaveGoal: (
        title: String,
        desc: String,
        category: String,
        type: GoalType,
        targetDate: String
    ) -> Unit
) {
    val colors = AchieverTheme.colors
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Career") }
    var goalType by remember { mutableStateOf(GoalType.ANNUAL) }
    var targetDate by remember { mutableStateOf("2026-12-31") }

    val categories = listOf("Career", "Health", "Wealth", "Learning", "Habits", "Personal")
    val goalTypes = listOf(
        GoalType.LIFE to "Life Vision",
        GoalType.ANNUAL to "Annual Goal",
        GoalType.MONTHLY to "Monthly Target",
        GoalType.WEEKLY to "Weekly Sprint"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "New Goal",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Title *") },
                    placeholder = { Text("e.g. Master Full-Stack Architecture") },
                    modifier = Modifier.fillMaxWidth().testTag("goal_input_title"),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                // Category Chips
                Column {
                    Text("Category", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) colors.coral else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { category = cat }
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Goal Horizon Type
                Column {
                    Text("Horizon / Timeframe", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        goalTypes.forEach { (type, label) ->
                            val isSelected = goalType == type
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) colors.coralContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) colors.coral else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { goalType = type }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.coral else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it },
                    label = { Text("Target Completion Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Why & Success Milestones") },
                    placeholder = { Text("What will success feel like? Key milestone phases...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveGoal(title.trim(), description.trim(), category, goalType, targetDate.trim())
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.coral,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("goal_confirm_save_button")
            ) {
                Text("Create Goal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ==========================================
// 3. DETAILED ADD SKILL DIALOG
// ==========================================
@Composable
fun DetailedAddSkillDialog(
    onDismiss: () -> Unit,
    onSaveSkill: (
        name: String,
        desc: String,
        category: String,
        targetLevel: String
    ) -> Unit
) {
    val colors = AchieverTheme.colors
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Technical") }
    var targetLevel by remember { mutableStateOf("Advanced") }
    var weeklyHours by remember { mutableStateOf("5") }

    val categories = listOf("Technical", "Mindset", "Creative", "Health", "Language", "Leadership")
    val levels = listOf("Beginner", "Intermediate", "Advanced", "Mastery")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "New Skill Lab",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Skill Name *") },
                    placeholder = { Text("e.g. Jetpack Compose UI") },
                    modifier = Modifier.fillMaxWidth().testTag("skill_input_name"),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                // Category Chips
                Column {
                    Text("Domain", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) colors.purple else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { category = cat }
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Target Level
                Column {
                    Text("Target Level", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        levels.forEach { lvl ->
                            val isSelected = targetLevel == lvl
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) colors.purpleContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) colors.purple else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { targetLevel = lvl }
                            ) {
                                Text(
                                    text = lvl,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.purple else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = weeklyHours,
                    onValueChange = { weeklyHours = it },
                    label = { Text("Target Practice Hours / Week") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Roadmap & Learning Topics") },
                    placeholder = { Text("Key concepts, courses, books or projects...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val fullNotes = if (description.isNotBlank()) {
                            "$description | Target: $weeklyHours hrs/wk"
                        } else {
                            "Target: $weeklyHours hrs/wk"
                        }
                        onSaveSkill(name.trim(), fullNotes, category, targetLevel)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.purple,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("skill_confirm_save_button")
            ) {
                Text("Create Skill", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ==========================================
// 4. DETAILED ADD ACTIVITY / JOURNAL DIALOG
// ==========================================
@Composable
fun DetailedAddActivityDialog(
    todayDate: String,
    onDismiss: () -> Unit,
    onSaveActivity: (
        title: String,
        category: String,
        durationMins: Int,
        energyLevel: Int,
        notes: String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Focus") }
    var durationMinutes by remember { mutableIntStateOf(30) }
    var energyLevel by remember { mutableIntStateOf(4) }
    var notes by remember { mutableStateOf("") }

    val categories = listOf("Focus", "Deep Work", "Learning", "Exercise", "Habit", "Creative", "Review")
    val durationPresets = listOf(15, 25, 45, 60, 90, 120)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Log Activity",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title *") },
                    placeholder = { Text("e.g. Morning 45m Deep Architecture Session") },
                    modifier = Modifier.fillMaxWidth().testTag("activity_input_title"),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                // Category Chips
                Column {
                    Text("Category", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { category = cat }
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Duration
                Column {
                    Text("Duration: ${durationMinutes} minutes", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        durationPresets.forEach { mins ->
                            val isSelected = durationMinutes == mins
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { durationMinutes = mins }
                            ) {
                                Text(
                                    text = "${mins}m",
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Energy / Mood rating (1-5)
                Column {
                    Text("Energy / Focus Rating (1-5)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { star ->
                            val isSelected = energyLevel == star
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { energyLevel = star }
                            ) {
                                Text(
                                    text = "★ $star",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Reflection & Takeaways") },
                    placeholder = { Text("What did you accomplish? Any breakthroughs?") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveActivity(title.trim(), category, durationMinutes, energyLevel, notes.trim())
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("activity_confirm_save_button")
            ) {
                Text("Log Activity", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ============================================================
// 5. DETAILED ADD HABIT DIALOG
// ============================================================
@Composable
fun DetailedAddHabitDialog(
    onDismiss: () -> Unit,
    onSaveHabit: (title: String, description: String, category: String, frequency: String, targetDays: Int, emoji: String) -> Unit
) {
    val colors = AchieverTheme.colors
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Health") }
    var frequency by remember { mutableStateOf("DAILY") }
    var targetDays by remember { mutableStateOf(7) }
    var emoji by remember { mutableStateOf("🌱") }

    val categories = listOf("Health", "Personal Growth", "Mindfulness", "Learning", "Career")
    val emojis = listOf("🌱", "💧", "🧘", "📚", "🏃", "⚡", "🎯", "☀️", "🍎", "🔥")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Create Habit & Ritual", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Surface(
                    shape = CircleShape,
                    color = colors.peachContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 20.sp)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit Title *") },
                    placeholder = { Text("e.g. Morning 20m Walk, Read Book") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("habit_title_input"),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Cue / Routine trigger") },
                    placeholder = { Text("e.g. Immediately after brewing coffee") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                // Category selection
                Column {
                    Text("Category", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) colors.peach else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) colors.peach else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { category = cat }
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Frequency selection
                Column {
                    Text("Frequency", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("DAILY" to "Daily", "WEEKDAYS" to "Weekdays", "WEEKLY" to "Weekly").forEach { (fKey, fLabel) ->
                            val isSelected = frequency == fKey
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) colors.peachContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) colors.peach else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable {
                                        frequency = fKey
                                        targetDays = when (fKey) {
                                            "DAILY" -> 7
                                            "WEEKDAYS" -> 5
                                            else -> 3
                                        }
                                    }
                            ) {
                                Text(
                                    text = fLabel,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.peach else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Emoji Picker
                Column {
                    Text("Icon Emoji", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        emojis.forEach { e ->
                            val isSelected = emoji == e
                            Surface(
                                shape = CircleShape,
                                color = if (isSelected) colors.peachContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) colors.peach else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { emoji = e }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(e, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveHabit(title.trim(), description.trim(), category, frequency, targetDays, emoji)
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.peach,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("habit_confirm_save_button")
            ) {
                Text("Create Habit", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}
