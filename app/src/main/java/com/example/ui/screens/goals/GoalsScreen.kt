package com.example.ui.screens.goals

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.TaskEntity
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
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

import com.example.ui.theme.AchieverTheme

@Composable
fun GoalsScreen(
    goals: List<GoalEntity>,
    tasks: List<TaskEntity>,
    onSelectGoal: (String) -> Unit,
    onAddGoal: () -> Unit,
    onOpenAiPlanner: () -> Unit,
    onUpdateGoal: (GoalEntity) -> Unit = {},
    onDeleteGoals: (List<GoalEntity>) -> Unit = {}
) {
    val colors = AchieverTheme.colors
    var isMultiSelectMode by remember { mutableStateOf(false) }
    var selectedGoalIds by remember { mutableStateOf(setOf<String>()) }
    // Tabs: Active, Completed, Paused
    var selectedTab by remember { mutableStateOf("ACTIVE") }
    var selectedTimeframeFilter by remember { mutableStateOf("ALL") }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }

    val filteredGoals = remember(goals, selectedTab, selectedTimeframeFilter) {
        goals.filter { goal ->
            val matchesTab = when (selectedTab) {
                "ACTIVE" -> goal.status == "ACTIVE" || goal.status == "IN_PROGRESS" || goal.progress < 100
                "COMPLETED" -> goal.status == "COMPLETED" || goal.progress >= 100
                "PAUSED" -> goal.status == "PAUSED"
                else -> true
            }
            val matchesTimeframe = when (selectedTimeframeFilter) {
                "WEEKLY" -> goal.goalType.equals("WEEKLY", ignoreCase = true)
                "MONTHLY" -> goal.goalType.equals("MONTHLY", ignoreCase = true)
                "ANNUAL" -> goal.goalType.equals("ANNUAL", ignoreCase = true)
                "LIFE" -> goal.goalType.equals("LIFE", ignoreCase = true)
                else -> true
            }
            matchesTab && matchesTimeframe
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("goals_screen")
        ) {
            // 1. Top Header: "Goals"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Goals",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Track your long-term milestones and vision",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            isMultiSelectMode = !isMultiSelectMode
                            if (!isMultiSelectMode) selectedGoalIds = emptySet()
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(if (isMultiSelectMode) "Cancel" else "Select", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onAddGoal,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.coral, contentColor = Color.White),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("goals_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Goal", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }

            // 2. Tabs: [Active] [Completed] [Paused]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ACTIVE" to "Active",
                    "COMPLETED" to "Completed",
                    "PAUSED" to "Paused"
                ).forEach { (key, label) ->
                    val isSelected = selectedTab == key
                    Surface(
                        shape = RoundedCornerShape(RadiusLarge),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        shadowElevation = if (isSelected) 1.dp else 0.dp,
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(RadiusLarge))
                            .clickable { selectedTab = key }
                            .testTag("goals_tab_$key")
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timeframe Filter Row (Weekly, Monthly, Annual, Life)
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    listOf(
                        "ALL" to "All Timeframes",
                        "WEEKLY" to "Weekly",
                        "MONTHLY" to "Monthly",
                        "ANNUAL" to "Annual",
                        "LIFE" to "Life Vision"
                    )
                ) { (tfKey, tfLabel) ->
                    val isTfSelected = selectedTimeframeFilter == tfKey
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isTfSelected) colors.coralContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (isTfSelected) colors.coral else Color.Transparent),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedTimeframeFilter = tfKey }
                    ) {
                        Text(
                            text = tfLabel,
                            fontSize = 12.sp,
                            fontWeight = if (isTfSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isTfSelected) colors.coral else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Goal List
            if (filteredGoals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = "Your next achievement starts here",
                        message = "Define an ambition and let Achiever help you take the first step.",
                        actionText = "Create Goal",
                        onActionClick = onAddGoal,
                        iconEmoji = "🎯"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredGoals, key = { it.id }) { goal ->
                        val childTasks = remember(tasks, goal.id) { tasks.filter { it.goalId == goal.id } }
                        val completedCount = childTasks.count { it.status == "COMPLETED" }
                        val isSelected = selectedGoalIds.contains(goal.id)

                        SoftCard(
                            onClick = {
                                if (isMultiSelectMode) {
                                    selectedGoalIds = if (isSelected) selectedGoalIds - goal.id else selectedGoalIds + goal.id
                                } else {
                                    onSelectGoal(goal.id)
                                }
                            }
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                // Header: Target Icon, Goal Title, Progress
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (isMultiSelectMode) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    selectedGoalIds = if (checked) selectedGoalIds + goal.id else selectedGoalIds - goal.id
                                                }
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.coralContainer,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("🎯", fontSize = 16.sp)
                                            }
                                        }

                                        Column {
                                            Text(
                                                text = goal.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${goal.progress}% complete",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { editingGoal = goal },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Goal",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Details",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Expressive Coral Progress Bar
                                AchieverProgressBar(progress = goal.progress, color = colors.coral)

                                Spacer(modifier = Modifier.height(8.dp))

                                // Target date
                                Text(
                                    text = "Target: ${goal.targetDate.ifBlank { "Ongoing" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Current Milestone Sub-Card (from Screen 5)
                                Spacer(modifier = Modifier.height(14.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(RadiusMedium),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.gold)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Current Milestone",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.gold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = goal.description.ifBlank { "Fundamentals & Core Actions" },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$completedCount of ${childTasks.size.coerceAtLeast(1)} tasks",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Button(
                                            onClick = { onSelectGoal(goal.id) },
                                            shape = RoundedCornerShape(RadiusLarge),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("Continue", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // ============================================================
    // EDIT GOAL DIALOG
    // Allows updating title, description, target date, and progress
    // ============================================================
    editingGoal?.let { goal ->
        var editTitle by remember { mutableStateOf(goal.title) }
        var editDesc by remember { mutableStateOf(goal.description) }
        var editTargetDate by remember { mutableStateOf(goal.targetDate ?: "") }
        var editCategory by remember { mutableStateOf(goal.category) }
        var editProgress by remember { mutableStateOf(goal.progress.toString()) }

        AlertDialog(
            onDismissRequest = { editingGoal = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Edit Goal", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Goal Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editTargetDate,
                        onValueChange = { editTargetDate = it },
                        label = { Text("Target Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editProgress,
                        onValueChange = { editProgress = it },
                        label = { Text("Progress Percentage (0 - 100)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Description & Milestones") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitle.isNotBlank()) {
                            val parsedProgress = editProgress.toIntOrNull()?.coerceIn(0, 100) ?: goal.progress
                            val updated = goal.copy(
                                title = editTitle.trim(),
                                description = editDesc.trim(),
                                targetDate = editTargetDate.trim(),
                                category = editCategory,
                                manualProgress = parsedProgress,
                                status = if (parsedProgress >= 100) "COMPLETED" else "ACTIVE",
                                updatedAt = System.currentTimeMillis()
                            )
                            onUpdateGoal(updated)
                            editingGoal = null
                        }
                    },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingGoal = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (isMultiSelectMode && selectedGoalIds.isNotEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(RadiusLarge),
                color = MaterialTheme.colorScheme.errorContainer,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedGoalIds.size} goals selected",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(
                        onClick = {
                            val itemsToDelete = goals.filter { selectedGoalIds.contains(it.id) }
                            onDeleteGoals(itemsToDelete)
                            selectedGoalIds = emptySet()
                            isMultiSelectMode = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Selected")
                    }
                }
            }
        }
    }
}
