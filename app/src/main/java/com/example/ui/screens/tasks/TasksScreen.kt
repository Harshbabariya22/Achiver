package com.example.ui.screens.tasks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import com.example.ui.components.AnimatedStaggeredCard
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.SkillEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MindfulTimeManagementDialog
import com.example.ui.components.PriorityBadge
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
import com.example.ui.theme.WarmCream
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    todayDate: String,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onSetStatus: (TaskEntity, TaskStatus) -> Unit,
    onReschedule: (TaskEntity, String) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit = {},
    onAddTask: () -> Unit,
    onAddSimpleTask: (String) -> Unit = {},
    onOpenCalendar: () -> Unit = {}
) {
    // Tabs: TODAY, UPCOMING, COMPLETED, ALL
    var selectedFilter by remember { mutableStateOf("TODAY") }
    var simpleTaskInput by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf("DEFAULT") } // DEFAULT, PRIORITY, TIME, ALPHA

    // Menus
    var showCalendarMenu by remember { mutableStateOf(false) }
    var showMoreOptionsMenu by remember { mutableStateOf(false) }
    var activeTaskMenuId by remember { mutableStateOf<String?>(null) }

    // Edit and Reschedule dialog states
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var reschedulingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var timeManagementAlert by remember { mutableStateOf<Pair<String, String>?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val displayDate = remember {
        val sdf = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
        sdf.format(Date())
    }

    val tomorrowDate = remember(todayDate) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val cal = Calendar.getInstance()
            sdf.parse(todayDate)?.let { cal.time = it }
            cal.add(Calendar.DAY_OF_YEAR, 1)
            sdf.format(cal.time)
        } catch (e: Exception) {
            "2026-09-28"
        }
    }

    var selectedSpecificDate by remember { mutableStateOf<String?>(null) }

    // Filter tasks
    val filteredTasks = remember(tasks, selectedFilter, todayDate, selectedSpecificDate, sortMode) {
        val baseList = when (selectedFilter) {
            "TODAY" -> {
                val targetDate = selectedSpecificDate ?: todayDate
                tasks.filter { it.scheduledDate == targetDate }
            }
            "UPCOMING" -> tasks.filter { it.scheduledDate > todayDate }
            "COMPLETED" -> tasks.filter { it.status == TaskStatus.COMPLETED.name }
            "ALL" -> tasks
            else -> tasks
        }

        when (sortMode) {
            "PRIORITY" -> baseList.sortedBy { task ->
                when (task.priority.uppercase()) {
                    "URGENT" -> 0
                    "HIGH" -> 1
                    "MEDIUM" -> 2
                    "LOW" -> 3
                    else -> 4
                }
            }
            "TIME" -> baseList.sortedBy { it.startTime ?: "99:99" }
            "ALPHA" -> baseList.sortedBy { it.title.lowercase() }
            else -> baseList
        }
    }

    val goalMap = remember(goals) { goals.associateBy { it.id } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("tasks_screen")
        ) {
            // 1. Top Bar: "Tasks" + working Calendar, Check-All, and 3-Dots Options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tasks",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    if (selectedSpecificDate != null && selectedFilter == "TODAY") {
                        Text(
                            text = "Showing date: $selectedSpecificDate",
                            fontSize = 11.sp,
                            color = PrimaryGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // SEPARATE ADD TASK BUTTON (Cleanly in header, non-overlapping)
                    Button(
                        onClick = onAddTask,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreen, contentColor = White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                        modifier = Modifier.testTag("tasks_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Task", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    // CALENDAR ICON: Working date picker / view selector
                    Box {
                        IconButton(
                            onClick = { showCalendarMenu = true },
                            modifier = Modifier.testTag("tasks_calendar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Calendar options",
                                tint = if (selectedSpecificDate != null) PrimaryGreen else PrimaryText
                            )
                        }
                        DropdownMenu(
                            expanded = showCalendarMenu,
                            onDismissRequest = { showCalendarMenu = false },
                            modifier = Modifier.background(White)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Open Full Calendar") },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    showCalendarMenu = false
                                    onOpenCalendar()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Today's Tasks") },
                                leadingIcon = {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    showCalendarMenu = false
                                    selectedFilter = "TODAY"
                                    selectedSpecificDate = null
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Tomorrow's Tasks") },
                                leadingIcon = {
                                    Icon(Icons.Default.EditCalendar, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    showCalendarMenu = false
                                    selectedFilter = "TODAY"
                                    selectedSpecificDate = tomorrowDate
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("All Upcoming Tasks") },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    showCalendarMenu = false
                                    selectedFilter = "UPCOMING"
                                    selectedSpecificDate = null
                                }
                            )
                        }
                    }

                    // TWO TICKS (DoneAll): Complete all active tasks in current view
                    IconButton(
                        onClick = {
                            val pending = filteredTasks.filter { it.status != TaskStatus.COMPLETED.name }
                            if (pending.isNotEmpty()) {
                                pending.forEach { onSetStatus(it, TaskStatus.COMPLETED) }
                                scope.launch {
                                    snackbarHostState.showSnackbar("Marked ${pending.size} tasks as completed")
                                }
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar("All tasks in view are already completed")
                                }
                            }
                        },
                        modifier = Modifier.testTag("tasks_done_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Complete all",
                            tint = if (filteredTasks.isNotEmpty() && filteredTasks.all { it.status == TaskStatus.COMPLETED.name })
                                PrimaryGreen else PrimaryText
                        )
                    }

                    // 3 DOTS (MoreVert): Working sorting and batch operations
                    Box {
                        IconButton(
                            onClick = { showMoreOptionsMenu = true },
                            modifier = Modifier.testTag("tasks_more_options_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Task options",
                                tint = PrimaryText
                            )
                        }
                        DropdownMenu(
                            expanded = showMoreOptionsMenu,
                            onDismissRequest = { showMoreOptionsMenu = false },
                            modifier = Modifier.background(White)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sort by Priority (Urgent first)") },
                                leadingIcon = {
                                    Icon(Icons.Default.Sort, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    sortMode = "PRIORITY"
                                    showMoreOptionsMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by Time / Schedule") },
                                leadingIcon = {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    sortMode = "TIME"
                                    showMoreOptionsMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sort Alphabetically") },
                                leadingIcon = {
                                    Icon(Icons.Default.Sort, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    sortMode = "ALPHA"
                                    showMoreOptionsMenu = false
                                }
                            )
                            if (sortMode != "DEFAULT") {
                                DropdownMenuItem(
                                    text = { Text("Reset to Default Order") },
                                    onClick = {
                                        sortMode = "DEFAULT"
                                        showMoreOptionsMenu = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Add Detailed Task") },
                                leadingIcon = {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryGreen)
                                },
                                onClick = {
                                    showMoreOptionsMenu = false
                                    onAddTask()
                                }
                            )
                            val completedInView = filteredTasks.filter { it.status == TaskStatus.COMPLETED.name }
                            if (completedInView.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Clear Completed (${completedInView.size})") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = SoftCoral)
                                    },
                                    onClick = {
                                        showMoreOptionsMenu = false
                                        completedInView.forEach { onDeleteTask(it) }
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Cleared ${completedInView.size} completed tasks")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 2. Filter Tabs: [Today] [Upcoming] [Completed] [All]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "TODAY" to "Today",
                    "UPCOMING" to "Upcoming",
                    "COMPLETED" to "Completed",
                    "ALL" to "All"
                ).forEach { (key, label) ->
                    val isSelected = selectedFilter == key
                    Surface(
                        shape = RoundedCornerShape(RadiusLarge),
                        color = if (isSelected) DarkGreen else White,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) DarkGreen else SoftBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(RadiusLarge))
                            .clickable {
                                selectedFilter = key
                                if (key != "TODAY") selectedSpecificDate = null
                            }
                            .testTag("tasks_filter_$key")
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) White else PrimaryText,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Header Counter & Inline To-Do Input Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText
                )
                Text(
                    text = "${filteredTasks.count { it.status == TaskStatus.COMPLETED.name }}/${filteredTasks.size} done",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Inline Simple To-Do Input Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(RadiusLarge),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (simpleTaskInput.isEmpty()) {
                            Text(
                                text = "Simply add a to-do task...",
                                fontSize = 13.sp,
                                color = SecondaryText
                            )
                        }
                        BasicTextField(
                            value = simpleTaskInput,
                            onValueChange = { simpleTaskInput = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontSize = 13.sp,
                                color = PrimaryText,
                                fontWeight = FontWeight.Normal
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                if (simpleTaskInput.isNotBlank()) {
                                    onAddSimpleTask(simpleTaskInput.trim())
                                    simpleTaskInput = ""
                                }
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_simple_todo")
                        )
                    }

                    if (simpleTaskInput.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = PrimaryGreen,
                            modifier = Modifier
                                .clip(RoundedCornerShape(RadiusSmall))
                                .clickable {
                                    onAddSimpleTask(simpleTaskInput.trim())
                                    simpleTaskInput = ""
                                }
                                .testTag("button_submit_simple_todo")
                        ) {
                            Text(
                                text = "Add",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Task List with functional item menus
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = when (selectedFilter) {
                            "TODAY" -> "Your day is clear"
                            "UPCOMING" -> "No upcoming tasks"
                            "COMPLETED" -> "No completed tasks yet"
                            else -> "No tasks found"
                        },
                        message = "Add one meaningful action that supports your goals.",
                        actionText = "Add Task",
                        onActionClick = onAddTask,
                        iconEmoji = "☀️"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        val isDone = task.status == TaskStatus.COMPLETED.name
                        val linkedGoal = task.goalId?.let { goalMap[it] }

                        SoftCard(
                            onClick = { onToggleTask(task, !isDone) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isDone,
                                    onCheckedChange = { onToggleTask(task, it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = PrimaryGreen,
                                        uncheckedColor = SecondaryText
                                    )
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isDone) SecondaryText else PrimaryText,
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )

                                    // Category, Priority, Linked Goal
                                    Row(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        task.category?.let {
                                            CategoryBadge(category = it)
                                        }

                                        if (task.priority.uppercase() == TaskPriority.URGENT.name || task.priority.uppercase() == TaskPriority.HIGH.name) {
                                            PriorityBadge(priority = task.priority)
                                        }

                                        if (linkedGoal != null) {
                                            Text(
                                                text = "🎯 ${linkedGoal.title}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SecondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // Time and Duration + 3 Dots action for task
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        if (!task.startTime.isNullOrBlank()) {
                                            Text(
                                                text = task.startTime,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SecondaryText
                                            )
                                        }
                                        Text(
                                            text = "${task.estimatedDurationMinutes}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SecondaryText
                                        )
                                    }

                                    // Individual Task 3-Dots Action Menu
                                    Box {
                                        IconButton(
                                            onClick = { activeTaskMenuId = task.id },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreVert,
                                                contentDescription = "Task actions",
                                                tint = SecondaryText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        DropdownMenu(
                                            expanded = activeTaskMenuId == task.id,
                                            onDismissRequest = { activeTaskMenuId = null },
                                            modifier = Modifier.background(White)
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Edit Task") },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Edit, contentDescription = null, tint = PrimaryGreen)
                                                },
                                                onClick = {
                                                    activeTaskMenuId = null
                                                    editingTask = task
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Reschedule to Today") },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = PrimaryGreen)
                                                },
                                                onClick = {
                                                    activeTaskMenuId = null
                                                    onReschedule(task, todayDate)
                                                    timeManagementAlert = Pair(task.title, todayDate)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Reschedule to Tomorrow") },
                                                leadingIcon = {
                                                    Icon(Icons.Default.EditCalendar, contentDescription = null, tint = PrimaryGreen)
                                                },
                                                onClick = {
                                                    activeTaskMenuId = null
                                                    onReschedule(task, tomorrowDate)
                                                    timeManagementAlert = Pair(task.title, tomorrowDate)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Pick Reschedule Date...") },
                                                leadingIcon = {
                                                    Icon(Icons.Default.DateRange, contentDescription = null, tint = PrimaryGreen)
                                                },
                                                onClick = {
                                                    activeTaskMenuId = null
                                                    reschedulingTask = task
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(if (isDone) "Mark Incomplete" else "Mark Completed") },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryGreen)
                                                },
                                                onClick = {
                                                    activeTaskMenuId = null
                                                    onToggleTask(task, !isDone)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Delete Task") },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Delete, contentDescription = null, tint = SoftCoral)
                                                },
                                                onClick = {
                                                    activeTaskMenuId = null
                                                    onDeleteTask(task)
                                                }
                                            )
                                        }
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
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 70.dp)
        )
    }

    // ============================================================
    // 1. MINDFUL TIME MANAGEMENT POPUP
    // Shown whenever user reschedules a task
    // ============================================================
    timeManagementAlert?.let { (taskTitle, targetDate) ->
        MindfulTimeManagementDialog(
            taskTitle = taskTitle,
            rescheduledDate = targetDate,
            onDismiss = { timeManagementAlert = null }
        )
    }

    // ============================================================
    // 2. PICK RESCHEDULE DATE POPUP
    // ============================================================
    reschedulingTask?.let { task ->
        var customDateInput by remember { mutableStateOf(task.scheduledDate) }

        AlertDialog(
            onDismissRequest = { reschedulingTask = null },
            containerColor = White,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Reschedule Task", fontWeight = FontWeight.Bold, color = PrimaryText)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Choose a new target date for \"${task.title}\":",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )

                    // Quick Date Preset Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = PaleGreen,
                            border = BorderStroke(1.dp, PrimaryGreen),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(RadiusSmall))
                                .clickable { customDateInput = todayDate }
                        ) {
                            Text("Today", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGreen, modifier = Modifier.padding(vertical = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }

                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = WarmCream,
                            border = BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(RadiusSmall))
                                .clickable { customDateInput = tomorrowDate }
                        ) {
                            Text("Tomorrow", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryText, modifier = Modifier.padding(vertical = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }

                    OutlinedTextField(
                        value = customDateInput,
                        onValueChange = { customDateInput = it },
                        label = { Text("Scheduled Date (YYYY-MM-DD)") },
                        placeholder = { Text("e.g. 2026-09-30") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newDate = customDateInput.trim().ifBlank { tomorrowDate }
                        onReschedule(task, newDate)
                        reschedulingTask = null
                        timeManagementAlert = Pair(task.title, newDate)
                    },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen, contentColor = White)
                ) {
                    Text("Confirm Date", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reschedulingTask = null }) {
                    Text("Cancel", color = SecondaryText)
                }
            }
        )
    }

    // ============================================================
    // 3. EDIT TASK DIALOG
    // Complete editing for title, notes, date, duration, priority, category
    // ============================================================
    editingTask?.let { task ->
        var editTitle by remember { mutableStateOf(task.title) }
        var editNotes by remember { mutableStateOf(task.notes) }
        var editDate by remember { mutableStateOf(task.scheduledDate) }
        var editTime by remember { mutableStateOf(task.startTime ?: "") }
        var editDuration by remember { mutableStateOf(task.estimatedDurationMinutes.toString()) }
        var editPriority by remember { mutableStateOf(task.priority) }
        var editCategory by remember { mutableStateOf(task.category ?: "Career") }

        AlertDialog(
            onDismissRequest = { editingTask = null },
            containerColor = White,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Edit Task", fontWeight = FontWeight.Bold, color = PrimaryText)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Task Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = editDate,
                        onValueChange = { editDate = it },
                        label = { Text("Target Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editTime,
                            onValueChange = { editTime = it },
                            label = { Text("Time (e.g. 09:00 AM)") },
                            modifier = Modifier.weight(1f),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editDuration,
                            onValueChange = { editDuration = it },
                            label = { Text("Duration (mins)") },
                            modifier = Modifier.weight(1f),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )
                    }

                    // Priority Selector
                    Column {
                        Text("Priority", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("LOW" to "Low", "MEDIUM" to "Medium", "HIGH" to "High", "URGENT" to "Urgent").forEach { (priKey, priLabel) ->
                                val isSelected = editPriority.equals(priKey, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(RadiusSmall),
                                    color = if (isSelected) PaleGreen else WarmCream,
                                    border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else SoftBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(RadiusSmall))
                                        .clickable { editPriority = priKey }
                                ) {
                                    Text(
                                        text = priLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) DarkGreen else SecondaryText,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = { Text("Notes / Description") },
                        placeholder = { Text("Context, steps, or resources needed") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        maxLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitle.isNotBlank()) {
                            val isDateChanged = editDate.trim() != task.scheduledDate
                            val updatedTask = task.copy(
                                title = editTitle.trim(),
                                notes = editNotes.trim(),
                                scheduledDate = editDate.trim().ifBlank { task.scheduledDate },
                                startTime = editTime.trim().ifBlank { null },
                                estimatedDurationMinutes = editDuration.toIntOrNull() ?: task.estimatedDurationMinutes,
                                priority = editPriority,
                                taskType = editCategory,
                                updatedAt = System.currentTimeMillis()
                            )
                            onUpdateTask(updatedTask)
                            editingTask = null

                            // If date changed, prompt mindful time management reminder
                            if (isDateChanged) {
                                timeManagementAlert = Pair(updatedTask.title, updatedTask.scheduledDate)
                            }
                        }
                    },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen, contentColor = White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTask = null }) {
                    Text("Cancel", color = SecondaryText)
                }
            }
        )
    }
}
