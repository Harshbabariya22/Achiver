package com.example.ui.screens.goals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskStatus
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.CalmSkyBlue
import com.example.ui.theme.DeepCharcoalText
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NaturalSuccess
import com.example.ui.theme.SageGreenLight
import com.example.ui.theme.SageGreenPrimary
import com.example.ui.theme.WarmIvoryBackground
import com.example.ui.theme.WarmLinenVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    goalId: String,
    goals: List<GoalEntity>,
    tasks: List<TaskEntity>,
    resources: List<ResourceEntity>,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onAddChildGoal: (parentId: String) -> Unit,
    onAddTaskForGoal: (goalId: String) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onUpdateGoal: (GoalEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var isEditingGoal by remember { mutableStateOf(false) }

    val goal = goals.find { it.id == goalId }
    val parentGoal = goal?.parentGoalId?.let { pId -> goals.find { it.id == pId } }
    val childGoals = remember(goals, goalId) { goals.filter { it.parentGoalId == goalId } }
    val linkedTasks = remember(tasks, goalId) { tasks.filter { it.goalId == goalId } }
    val linkedResources = remember(resources, goalId) { resources.filter { it.goalId == goalId } }

    val completedTasksCount = linkedTasks.count { it.status == TaskStatus.COMPLETED.name }
    val calculatedProgress = remember(linkedTasks, childGoals) {
        val totalCount = linkedTasks.size
        if (totalCount > 0) {
            (completedTasksCount * 100) / totalCount
        } else if (childGoals.isNotEmpty()) {
            childGoals.sumOf { it.manualProgress ?: 50 } / childGoals.size
        } else {
            goal?.manualProgress ?: 0
        }
    }

    Scaffold(
        containerColor = WarmIvoryBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = goal?.title ?: "Journey",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepCharcoalText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("goal_detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepCharcoalText
                        )
                    }
                },
                actions = {
                    if (goal != null) {
                        IconButton(onClick = { isEditingGoal = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goal",
                                tint = SageGreenPrimary
                            )
                        }
                        IconButton(onClick = {
                            onDeleteGoal(goal)
                            onBack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Goal",
                                tint = MutedSlateText
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WarmIvoryBackground)
            )
        }
    ) { innerPadding ->
        if (goal == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Goal not found.", color = MutedSlateText)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Overview Journey Card (Section 16)
            item {
                SoftCard {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌱", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = goal.goalType.replace("_", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SageGreenPrimary,
                                    letterSpacing = 1.sp
                                )
                            }
                            CategoryBadge(category = goal.category)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepCharcoalText
                        )

                        if (goal.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = goal.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlateText
                            )
                        }

                        if (parentGoal != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "PartOf: ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlateText
                                )
                                Text(
                                    text = parentGoal.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SageGreenPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AchieverProgressBar(progress = calculatedProgress)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$completedTasksCount of ${linkedTasks.size} actions completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateText
                            )
                            Text(
                                text = if (goal.targetDate.isNotBlank()) "Target: ${goal.targetDate}" else "Continuous",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlateText
                            )
                        }
                    }
                }
            }

            // Section 17: Visual Vertical Journey Path
            item {
                SoftCard {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "JOURNEY PATH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MutedSlateText,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Path nodes
                        JourneyNode(
                            title = "Inception & Vision",
                            status = "Done",
                            isCompleted = true,
                            isLast = childGoals.isEmpty() && linkedTasks.isEmpty()
                        )

                        childGoals.forEachIndexed { index, child ->
                            val isDone = (child.manualProgress ?: 0) >= 100
                            val isLast = index == childGoals.lastIndex && linkedTasks.isEmpty()
                            JourneyNode(
                                title = child.title,
                                status = if (isDone) "Completed" else "Milestone",
                                isCompleted = isDone,
                                isLast = isLast
                            )
                        }

                        JourneyNode(
                            title = goal.title,
                            status = "Destination",
                            isCompleted = calculatedProgress >= 100,
                            isLast = true,
                            isGoalSummit = true
                        )
                    }
                }
            }

            // Child Milestones Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MILESTONES (${childGoals.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MutedSlateText,
                        letterSpacing = 1.sp
                    )
                    OutlinedButton(
                        onClick = { onAddChildGoal(goalId) },
                        modifier = Modifier.testTag("add_child_goal_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Milestone", fontSize = 12.sp)
                    }
                }
            }

            if (childGoals.isNotEmpty()) {
                items(childGoals) { child ->
                    SoftCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = child.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepCharcoalText
                                )
                                Text(
                                    text = "${child.goalType} · ${child.manualProgress ?: 50}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlateText
                                )
                            }
                            CategoryBadge(category = child.category)
                        }
                    }
                }
            }

            // Linked Actions Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DAILY ACTIONS (${linkedTasks.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MutedSlateText,
                        letterSpacing = 1.sp
                    )
                    OutlinedButton(
                        onClick = { onAddTaskForGoal(goalId) },
                        modifier = Modifier.testTag("add_goal_task_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Action", fontSize = 12.sp)
                    }
                }
            }

            if (linkedTasks.isNotEmpty()) {
                items(linkedTasks) { task ->
                    val isDone = task.status == TaskStatus.COMPLETED.name
                    SoftCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { onToggleTask(task, it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = NaturalSuccess,
                                    uncheckedColor = MutedSlateText
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isDone) FontWeight.Normal else FontWeight.Medium,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (isDone) MutedSlateText else DeepCharcoalText
                                )
                                Text(
                                    text = "${task.scheduledDate} · ${task.estimatedDurationMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlateText
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    if (isEditingGoal && goal != null) {
        var editTitle by remember { mutableStateOf(goal.title) }
        var editDesc by remember { mutableStateOf(goal.description) }
        var editCategory by remember { mutableStateOf(goal.category ?: "Career") }
        var editTargetDate by remember { mutableStateOf(goal.targetDate) }
        var editStatus by remember { mutableStateOf(goal.status) }

        AlertDialog(
            onDismissRequest = { isEditingGoal = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text("Edit Goal", fontWeight = FontWeight.Bold, color = DeepCharcoalText)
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
                        value = editCategory,
                        onValueChange = { editCategory = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Description & Vision") },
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
                            val updated = goal.copy(
                                title = editTitle.trim(),
                                description = editDesc.trim(),
                                category = editCategory.trim(),
                                targetDate = editTargetDate.trim(),
                                status = editStatus,
                                updatedAt = System.currentTimeMillis()
                            )
                            onUpdateGoal(updated)
                            isEditingGoal = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreenPrimary, contentColor = Color.White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditingGoal = false }) {
                    Text("Cancel", color = MutedSlateText)
                }
            }
        )
    }
}

@Composable
fun JourneyNode(
    title: String,
    status: String,
    isCompleted: Boolean,
    isLast: Boolean,
    isGoalSummit: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isGoalSummit -> SageGreenLight
                            isCompleted -> NaturalSuccess
                            else -> WarmLinenVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isGoalSummit) {
                    Text("🎯", fontSize = 12.sp)
                } else if (isCompleted) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MutedSlateText))
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(30.dp)
                        .background(if (isCompleted) NaturalSuccess.copy(alpha = 0.5f) else WarmLinenVariant)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isGoalSummit) FontWeight.Bold else FontWeight.Medium,
                color = DeepCharcoalText
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlateText
            )
        }
    }
}
