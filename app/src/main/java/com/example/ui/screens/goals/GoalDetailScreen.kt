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
import androidx.compose.foundation.clickable
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.ResourceEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.CategoryBadge
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    goalId: String,
    goals: List<GoalEntity>,
    tasks: List<TaskEntity>,
    resources: List<ResourceEntity>,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onAddChildGoal: (parentId: String, title: String, goalType: GoalType, category: String, targetDate: String, progress: Int, description: String) -> Unit = { _, _, _, _, _, _, _ -> },
    onAddTaskForGoal: (goalId: String, title: String, desc: String, date: String, priority: TaskPriority, durationMinutes: Int) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteGoal: (GoalEntity) -> Unit,
    onUpdateGoal: (GoalEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val colors = AchieverTheme.colors

    var isEditingGoal by remember { mutableStateOf(false) }
    var showAddMilestoneDialog by remember { mutableStateOf(false) }
    var editingMilestone by remember { mutableStateOf<GoalEntity?>(null) }
    var showAddActionDialog by remember { mutableStateOf(false) }
    var editingAction by remember { mutableStateOf<TaskEntity?>(null) }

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = goal?.title ?: "Journey",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("goal_detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    if (goal != null) {
                        IconButton(onClick = { isEditingGoal = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goal",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            onDeleteGoal(goal)
                            onBack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Goal",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
                Text("Goal not found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            // Overview Journey Card
            item {
                SoftCard {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎯", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = goal.goalType.replace("_", " "),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.coral,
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
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (goal.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = goal.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (parentGoal != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "PartOf: ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = parentGoal.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AchieverProgressBar(progress = calculatedProgress, color = colors.coral)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$completedTasksCount of ${linkedTasks.size} actions completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (goal.targetDate.isNotBlank()) "Target: ${goal.targetDate}" else "Continuous",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Visual Vertical Journey Path
            item {
                SoftCard {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "JOURNEY PATH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    OutlinedButton(
                        onClick = { showAddMilestoneDialog = true },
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
                    SoftCard(
                        onClick = { editingMilestone = child }
                    ) {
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
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${child.goalType.replace("_", " ")} · ${child.manualProgress ?: 0}% complete · Target: ${child.targetDate.ifBlank { "Ongoing" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CategoryBadge(category = child.category)
                                IconButton(onClick = { editingMilestone = child }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Milestone", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeleteGoal(child) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Milestone", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                }
                            }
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    OutlinedButton(
                        onClick = { showAddActionDialog = true },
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
                                    checkedColor = colors.emerald,
                                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isDone) FontWeight.Normal else FontWeight.Medium,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${task.scheduledDate} · ${task.priority} Priority · ${task.estimatedDurationMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { editingAction = task }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Action", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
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
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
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
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditingGoal = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    if (showAddMilestoneDialog) {
        MilestoneDetailDialog(
            dialogTitle = "Add Milestone",
            confirmText = "Create Milestone",
            onDismiss = { showAddMilestoneDialog = false },
            onSave = { title, category, gType, targetDate, progress, desc ->
                onAddChildGoal(goalId, title, gType, category, targetDate, progress, desc)
                showAddMilestoneDialog = false
            }
        )
    }

    if (editingMilestone != null) {
        val ms = editingMilestone!!
        val parsedType = try { GoalType.valueOf(ms.goalType) } catch (_: Exception) { GoalType.MONTHLY }
        MilestoneDetailDialog(
            initialTitle = ms.title,
            initialCategory = ms.category,
            initialGoalType = parsedType,
            initialTargetDate = ms.targetDate,
            initialProgress = ms.manualProgress ?: 0,
            initialDescription = ms.description,
            dialogTitle = "Edit Milestone",
            confirmText = "Save Changes",
            onDismiss = { editingMilestone = null },
            onSave = { title, category, gType, targetDate, progress, desc ->
                val updated = ms.copy(
                    title = title.trim(),
                    category = category,
                    goalType = gType.name,
                    targetDate = targetDate.trim(),
                    manualProgress = progress,
                    description = desc.trim(),
                    updatedAt = System.currentTimeMillis()
                )
                onUpdateGoal(updated)
                editingMilestone = null
            }
        )
    }

    if (showAddActionDialog) {
        ActionDetailDialog(
            dialogTitle = "Add Goal Action",
            confirmText = "Create Action",
            onDismiss = { showAddActionDialog = false },
            onSave = { title, desc, date, priority, duration ->
                onAddTaskForGoal(goalId, title, desc, date, priority, duration)
                showAddActionDialog = false
            }
        )
    }

    if (editingAction != null) {
        val act = editingAction!!
        val parsedPriority = try { TaskPriority.valueOf(act.priority) } catch (_: Exception) { TaskPriority.MEDIUM }
        ActionDetailDialog(
            initialTitle = act.title,
            initialDesc = act.description,
            initialDate = act.scheduledDate,
            initialPriority = parsedPriority,
            initialDuration = act.estimatedDurationMinutes,
            dialogTitle = "Edit Goal Action",
            confirmText = "Save Changes",
            onDismiss = { editingAction = null },
            onSave = { title, desc, date, priority, duration ->
                val updated = act.copy(
                    title = title.trim(),
                    description = desc.trim(),
                    scheduledDate = date.trim(),
                    priority = priority.name,
                    estimatedDurationMinutes = duration,
                    updatedAt = System.currentTimeMillis()
                )
                onUpdateGoal(goal!!.copy(updatedAt = System.currentTimeMillis())) // Refresh
                editingAction = null
            }
        )
    }
}

@Composable
fun MilestoneDetailDialog(
    initialTitle: String = "",
    initialCategory: String = "Personal",
    initialGoalType: GoalType = GoalType.MONTHLY,
    initialTargetDate: String = "",
    initialProgress: Int = 0,
    initialDescription: String = "",
    dialogTitle: String = "Add Milestone",
    confirmText: String = "Save Milestone",
    onDismiss: () -> Unit,
    onSave: (title: String, category: String, goalType: GoalType, targetDate: String, progress: Int, description: String) -> Unit
) {
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var title by remember { mutableStateOf(initialTitle) }
    var category by remember { mutableStateOf(initialCategory) }
    var goalType by remember { mutableStateOf(initialGoalType) }
    var targetDate by remember { mutableStateOf(if (initialTargetDate.isNotBlank()) initialTargetDate else todayStr) }
    var progress by remember { mutableStateOf(initialProgress) }
    var description by remember { mutableStateOf(initialDescription) }

    val categories = listOf("Personal", "Career", "Health", "Finance", "Learning", "Mindset")
    val goalTypes = listOf(GoalType.WEEKLY, GoalType.MONTHLY, GoalType.ANNUAL)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(dialogTitle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Milestone Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors()
                )

                Text("Timeframe Type", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    goalTypes.forEach { gt ->
                        val isSelected = (goalType == gt)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { goalType = gt }
                        ) {
                            Text(
                                text = gt.label.replace(" Goal", ""),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = targetDate,
                    onValueChange = { targetDate = it },
                    label = { Text("Target Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                Text("Milestone Progress: $progress%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                androidx.compose.material3.Slider(
                    value = progress.toFloat(),
                    onValueChange = { progress = it.toInt() },
                    valueRange = 0f..100f
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, category, goalType, targetDate, progress, description)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun ActionDetailDialog(
    initialTitle: String = "",
    initialDesc: String = "",
    initialDate: String = "",
    initialPriority: TaskPriority = TaskPriority.MEDIUM,
    initialDuration: Int = 30,
    dialogTitle: String = "Add Goal Action",
    confirmText: String = "Save Action",
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, date: String, priority: TaskPriority, duration: Int) -> Unit
) {
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var title by remember { mutableStateOf(initialTitle) }
    var desc by remember { mutableStateOf(initialDesc) }
    var date by remember { mutableStateOf(if (initialDate.isNotBlank()) initialDate else todayStr) }
    var priority by remember { mutableStateOf(initialPriority) }
    var durationStr by remember { mutableStateOf(initialDuration.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(dialogTitle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Action Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description / Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors()
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Scheduled Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                Text("Priority Level", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.values().forEach { p ->
                        val isSelected = (priority == p)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { priority = p }
                        ) {
                            Text(
                                text = p.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = durationStr,
                    onValueChange = { durationStr = it },
                    label = { Text("Duration (minutes)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val dur = durationStr.toIntOrNull() ?: 30
                        onSave(title, desc, date, priority, dur)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun JourneyNode(
    title: String,
    status: String,
    isCompleted: Boolean,
    isLast: Boolean,
    isGoalSummit: Boolean = false
) {
    val colors = AchieverTheme.colors
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isGoalSummit -> colors.coralContainer
                            isCompleted -> colors.emerald
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isGoalSummit) {
                    Text("🎯", fontSize = 12.sp)
                } else if (isCompleted) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurfaceVariant))
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(30.dp)
                        .background(if (isCompleted) colors.emerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isGoalSummit) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
