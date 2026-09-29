package com.example.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityLogEntity
import com.example.data.model.EventEntity
import com.example.data.model.HabitEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskStatus
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(
    tasks: List<TaskEntity>,
    events: List<EventEntity>,
    habits: List<HabitEntity> = emptyList(),
    activityLogs: List<ActivityLogEntity> = emptyList(),
    todayDate: String,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onAddTaskForDate: (String) -> Unit,
    onAddEventForDate: (String) -> Unit,
    onSaveTask: (title: String, desc: String, date: String, priority: String, duration: Int) -> Unit = { _, _, _, _, _ -> },
    onSaveEvent: (title: String, desc: String, date: String, time: String, category: String) -> Unit = { _, _, _, _, _ -> },
    onSaveHabit: (title: String, iconEmoji: String, category: String) -> Unit = { _, _, _ -> },
    onDeleteTask: (TaskEntity) -> Unit = {},
    onDeleteEvent: (EventEntity) -> Unit = {},
    onDeleteTasks: (List<TaskEntity>) -> Unit = {},
    onDeleteEvents: (List<EventEntity>) -> Unit = {}
) {
    val colors = AchieverTheme.colors
    val sdfDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val sdfMonthYear = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val sdfDisplayDate = remember { SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()) }

    var selectedDateStr by remember { mutableStateOf(todayDate) }
    var calendarMonthOffset by remember { mutableIntStateOf(0) }
    var selectedCalendarView by remember { mutableStateOf("MONTH") } // MONTH, WEEK
    var activityFilter by remember { mutableStateOf("ALL") } // ALL, TASKS, EVENTS, HABITS

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    var selectedTaskIds by remember { mutableStateOf(setOf<String>()) }
    var selectedEventIds by remember { mutableStateOf(setOf<String>()) }

    // Selected Date Calendar object
    val selectedCal = remember(selectedDateStr) {
        Calendar.getInstance().apply {
            try {
                time = sdfDate.parse(selectedDateStr) ?: time
            } catch (_: Exception) {}
        }
    }

    // Active displayed Month Calendar object
    val activeMonthCal = remember(calendarMonthOffset) {
        Calendar.getInstance().apply {
            add(Calendar.MONTH, calendarMonthOffset)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    val monthYearText = remember(activeMonthCal) {
        sdfMonthYear.format(activeMonthCal.time)
    }

    // Selected Date Activities
    val dayTasks = remember(tasks, selectedDateStr) {
        tasks.filter { it.scheduledDate == selectedDateStr }
    }
    val dayEvents = remember(events, selectedDateStr) {
        events.filter { it.date == selectedDateStr }
    }
    val dayHabits = remember(habits, selectedDateStr) {
        habits.filter { it.completedDatesJson.contains("\"$selectedDateStr\"") }
    }

    val totalDayActivities = dayTasks.size + dayEvents.size + dayHabits.size

    // Precalculate activity dates for dot indicators
    val taskDatesSet = remember(tasks) { tasks.mapNotNull { it.scheduledDate }.toSet() }
    val eventDatesSet = remember(events) { events.map { it.date }.toSet() }
    val habitDatesSet = remember(habits) {
        val dates = mutableSetOf<String>()
        habits.forEach { habit ->
            val matches = Regex("\"(\\d{4}-\\d{2}-\\d{2})\"").findAll(habit.completedDatesJson)
            matches.forEach { dates.add(it.groupValues[1]) }
        }
        dates
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("calendar_screen")
        ) {
            // 1. TOP HEADER: "Calendar & Planning"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calendar",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Plan focus, schedule milestones & review history",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // "Today" Button to jump immediately to current date
                Surface(
                    shape = RoundedCornerShape(RadiusMedium),
                    color = colors.blueContainer,
                    border = BorderStroke(1.dp, colors.blue.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(RadiusMedium))
                        .clickable {
                            selectedDateStr = todayDate
                            calendarMonthOffset = 0
                        }
                        .testTag("calendar_today_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Today,
                            contentDescription = null,
                            tint = colors.blue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Today",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = colors.blue
                        )
                    }
                }
            }

            // 2. CALENDAR CONTROLS & THEME CONTAINER
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .pointerInput(selectedCalendarView, calendarMonthOffset, selectedDateStr) {
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { totalDrag = 0f },
                            onDragEnd = {
                                if (totalDrag < -40f) {
                                    if (selectedCalendarView == "MONTH") {
                                        calendarMonthOffset++
                                    } else {
                                        try {
                                            val c = Calendar.getInstance().apply { time = sdfDate.parse(selectedDateStr) ?: time }
                                            c.add(Calendar.DAY_OF_MONTH, 7)
                                            selectedDateStr = sdfDate.format(c.time)
                                        } catch (_: Exception) {}
                                    }
                                } else if (totalDrag > 40f) {
                                    if (selectedCalendarView == "MONTH") {
                                        calendarMonthOffset--
                                    } else {
                                        try {
                                            val c = Calendar.getInstance().apply { time = sdfDate.parse(selectedDateStr) ?: time }
                                            c.add(Calendar.DAY_OF_MONTH, -7)
                                            selectedDateStr = sdfDate.format(c.time)
                                        } catch (_: Exception) {}
                                    }
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                totalDrag += dragAmount
                            }
                        )
                    },
                shape = RoundedCornerShape(RadiusLarge),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Month Navigation Header: [ < ] Month Year [ > ] + View Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { calendarMonthOffset-- },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.ChevronLeft,
                                    contentDescription = "Previous Month",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = monthYearText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { calendarMonthOffset++ },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = "Next Month",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // View mode selector chips (Month / Week)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("MONTH" to "Month", "WEEK" to "Week").forEach { (viewKey, viewLabel) ->
                                val isSelected = selectedCalendarView == viewKey
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) colors.blue else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedCalendarView = viewKey }
                                ) {
                                    Text(
                                        text = viewLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (selectedCalendarView == "MONTH") {
                        // Days of week header: Mon Tue Wed Thu Fri Sat Sun
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLabel ->
                                Text(
                                    text = dayLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Dynamic Month Calendar Grid
                        val daysInMonth = remember(activeMonthCal) {
                            val c = activeMonthCal.clone() as Calendar
                            val maxDays = c.getActualMaximum(Calendar.DAY_OF_MONTH)
                            c.set(Calendar.DAY_OF_MONTH, 1)
                            val firstDayOfWeek = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
                            Triple(firstDayOfWeek, maxDays, c)
                        }

                        val (firstDayOffset, totalDays, baseCal) = daysInMonth
                        val totalSlots = ((firstDayOffset + totalDays + 6) / 7) * 7

                        for (week in 0 until (totalSlots / 7)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                for (dayCol in 0..6) {
                                    val slotIndex = week * 7 + dayCol
                                    val dayNum = slotIndex - firstDayOffset + 1

                                    if (dayNum in 1..totalDays) {
                                        val dayCal = (baseCal.clone() as Calendar).apply {
                                            set(Calendar.DAY_OF_MONTH, dayNum)
                                        }
                                        val dateString = sdfDate.format(dayCal.time)
                                        val isSelected = dateString == selectedDateStr
                                        val isToday = dateString == todayDate
                                        val hasTasks = taskDatesSet.contains(dateString)
                                        val hasEvents = eventDatesSet.contains(dateString)
                                        val hasHabits = habitDatesSet.contains(dateString)

                                        CalendarDayCell(
                                            dayNumber = dayNum,
                                            isSelected = isSelected,
                                            isToday = isToday,
                                            hasTasks = hasTasks,
                                            hasEvents = hasEvents,
                                            hasHabits = hasHabits,
                                            modifier = Modifier.weight(1f),
                                            onClick = { selectedDateStr = dateString }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // WEEK VIEW STRIP
                        val weekDays = remember(selectedDateStr) {
                            val c = (selectedCal.clone() as Calendar).apply {
                                val dayOfWeek = (get(Calendar.DAY_OF_WEEK) + 5) % 7
                                add(Calendar.DAY_OF_MONTH, -dayOfWeek)
                            }
                            (0..6).map {
                                val dateStr = sdfDate.format(c.time)
                                val dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(c.time)
                                val dayNum = c.get(Calendar.DAY_OF_MONTH)
                                c.add(Calendar.DAY_OF_MONTH, 1)
                                Triple(dateStr, dayName, dayNum)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            weekDays.forEach { (dateStr, dayName, dayNum) ->
                                val isSelected = dateStr == selectedDateStr
                                val isToday = dateStr == todayDate
                                val hasTasks = taskDatesSet.contains(dateStr)
                                val hasEvents = eventDatesSet.contains(dateStr)
                                val hasHabits = habitDatesSet.contains(dateStr)

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(RadiusMedium))
                                        .clickable { selectedDateStr = dateStr }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = dayName,
                                        fontSize = 11.sp,
                                        color = if (isSelected) colors.blue else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isSelected -> colors.blue
                                            isToday -> colors.blueContainer
                                            else -> Color.Transparent
                                        },
                                        border = if (isToday && !isSelected) BorderStroke(1.dp, colors.blue) else null,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$dayNum",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isSelected -> Color.White
                                                    isToday -> colors.blue
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        if (hasTasks) Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(colors.blue))
                                        if (hasEvents) Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(colors.aqua))
                                        if (hasHabits) Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(colors.peach))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. SELECTED DAY ACTIVITY SECTION (Header & Filter Chips)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val headerDate = remember(selectedDateStr) {
                            try {
                                val d = sdfDate.parse(selectedDateStr)
                                if (selectedDateStr == todayDate) "Today's Activities" else sdfDisplayDate.format(d ?: java.util.Date())
                            } catch (_: Exception) {
                                selectedDateStr
                            }
                        }
                        Text(
                            text = headerDate,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (totalDayActivities == 0) "No activities planned" else "$totalDayActivities active items scheduled",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Add Quick Activity Actions for this day
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val totalSelected = selectedTaskIds.size + selectedEventIds.size
                        if (totalSelected > 0) {
                            Button(
                                onClick = {
                                    val tasksToDelete = tasks.filter { selectedTaskIds.contains(it.id) }
                                    val eventsToDelete = events.filter { selectedEventIds.contains(it.id) }
                                    if (tasksToDelete.isNotEmpty()) onDeleteTasks(tasksToDelete)
                                    if (eventsToDelete.isNotEmpty()) onDeleteEvents(eventsToDelete)
                                    selectedTaskIds = emptySet()
                                    selectedEventIds = emptySet()
                                },
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Delete ($totalSelected)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = colors.blueContainer,
                            border = BorderStroke(1.dp, colors.blue.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { showAddTaskDialog = true }
                                .testTag("cal_add_task_day")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Add, contentDescription = "Add Task", tint = colors.blue, modifier = Modifier.size(18.dp))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.skyContainer,
                            border = BorderStroke(1.dp, colors.sky.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { showAddEventDialog = true }
                                .testTag("cal_add_event_day")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Event, contentDescription = "Add Event", tint = colors.sky, modifier = Modifier.size(16.dp))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.coralContainer,
                            border = BorderStroke(1.dp, colors.coral.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { showAddHabitDialog = true }
                                .testTag("cal_add_habit_day")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🌱", fontSize = 14.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Activity type filter chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ALL" to "All", "TASKS" to "Tasks", "EVENTS" to "Events", "HABITS" to "Habits").forEach { (fKey, fLabel) ->
                        val isSelected = activityFilter == fKey
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) colors.blue else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) colors.blue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activityFilter = fKey }
                        ) {
                            Text(
                                text = fLabel,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. DAY ACTIVITIES LIST
            val filteredDayTasks = if (activityFilter == "ALL" || activityFilter == "TASKS") dayTasks else emptyList()
            val filteredDayEvents = if (activityFilter == "ALL" || activityFilter == "EVENTS") dayEvents else emptyList()
            val filteredDayHabits = if (activityFilter == "ALL" || activityFilter == "HABITS") dayHabits else emptyList()

            val hasAnyItems = filteredDayTasks.isNotEmpty() || filteredDayEvents.isNotEmpty() || filteredDayHabits.isNotEmpty()

            if (!hasAnyItems) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🗓", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Clear day",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Nothing scheduled for this date. Plan a task or milestone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onAddTaskForDate(selectedDateStr) },
                                shape = RoundedCornerShape(RadiusMedium),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.blue, contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Task", fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredDayTasks.isNotEmpty()) {
                        item {
                            Text(
                                text = "Tasks (${filteredDayTasks.size})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.green,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(filteredDayTasks, key = { it.id }) { task ->
                            val isCompleted = task.status == TaskStatus.COMPLETED.name
                            val isSelected = selectedTaskIds.contains(task.id)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedTaskIds = if (isSelected) selectedTaskIds - task.id else selectedTaskIds + task.id
                                    },
                                shape = RoundedCornerShape(RadiusMedium),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, if (isSelected) colors.blue else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = isCompleted,
                                            onCheckedChange = { onToggleTask(task, it) },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = colors.green,
                                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Column {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!task.startTime.isNullOrBlank()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(task.startTime, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = colors.blueContainer
                                        ) {
                                            Text(
                                                text = task.priority,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.blue,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onDeleteTask(task) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                androidx.compose.material.icons.Icons.Default.Delete,
                                                contentDescription = "Delete Task",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (filteredDayEvents.isNotEmpty()) {
                        item {
                            Text(
                                text = "Events (${filteredDayEvents.size})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.sky,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                            )
                        }
                        items(filteredDayEvents, key = { it.id }) { event ->
                            val isSelected = selectedEventIds.contains(event.id)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedEventIds = if (isSelected) selectedEventIds - event.id else selectedEventIds + event.id
                                    },
                                shape = RoundedCornerShape(RadiusMedium),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) colors.skyContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, if (isSelected) colors.sky else colors.sky.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.skyContainer,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.Event, contentDescription = null, tint = colors.sky, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = event.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${event.startTime.ifBlank { "All Day" }} · ${event.category}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onDeleteEvent(event) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            androidx.compose.material.icons.Icons.Default.Delete,
                                            contentDescription = "Delete Event",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (filteredDayHabits.isNotEmpty()) {
                        item {
                            Text(
                                text = "Habits Completed (${filteredDayHabits.size})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.coral,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                            )
                        }
                        items(filteredDayHabits, key = { it.id }) { habit ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(RadiusMedium),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, colors.coral.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.coralContainer,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(habit.iconEmoji, fontSize = 16.sp)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = habit.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Completed · ${habit.currentStreak}d streak",
                                            fontSize = 11.sp,
                                            color = colors.coral
                                        )
                                    }
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = colors.coral,
                                        modifier = Modifier.size(18.dp)
                                    )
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

    if (showAddTaskDialog) {
        CalendarAddTaskDialog(
            scheduledDate = selectedDateStr,
            onDismiss = { showAddTaskDialog = false },
            onSave = { title: String, desc: String, priority: String, duration: Int ->
                onSaveTask(title, desc, selectedDateStr, priority, duration)
                showAddTaskDialog = false
            }
        )
    }

    if (showAddEventDialog) {
        CalendarAddEventDialog(
            eventDate = selectedDateStr,
            onDismiss = { showAddEventDialog = false },
            onSave = { title: String, desc: String, time: String, category: String ->
                onSaveEvent(title, desc, selectedDateStr, time, category)
                showAddEventDialog = false
            }
        )
    }

    if (showAddHabitDialog) {
        CalendarAddHabitDialog(
            onDismiss = { showAddHabitDialog = false },
            onSave = { title: String, iconEmoji: String, category: String ->
                onSaveHabit(title, iconEmoji, category)
                showAddHabitDialog = false
            }
        )
    }
}
}

@Composable
fun CalendarDayCell(
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    hasTasks: Boolean,
    hasEvents: Boolean,
    hasHabits: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = AchieverTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .clickable { onClick() }
            .padding(2.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = when {
                isSelected -> colors.blue
                isToday -> colors.blueContainer
                else -> Color.Transparent
            },
            border = if (isToday && !isSelected) BorderStroke(1.dp, colors.blue) else null,
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "$dayNumber",
                    fontSize = 12.sp,
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isSelected -> Color.White
                        isToday -> colors.blue
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        // Tiny Activity dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.height(4.dp)
        ) {
            if (hasTasks) {
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else colors.green)
                )
            }
            if (hasEvents) {
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else colors.sky)
                )
            }
            if (hasHabits) {
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else colors.coral)
                )
            }
        }
    }
}

@Composable
fun CalendarAddTaskDialog(
    scheduledDate: String,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, priority: String, durationMinutes: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("MEDIUM") }
    var durationStr by remember { mutableStateOf("30") }

    val priorities = listOf("HIGH", "MEDIUM", "LOW")

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge),
        title = {
            Text("Add Task for $scheduledDate", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                androidx.compose.material3.OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description / Details (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Priority Level", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    priorities.forEach { p ->
                        val isSelected = (priority == p)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { priority = p }
                        ) {
                            Text(
                                text = p,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                androidx.compose.material3.OutlinedTextField(
                    value = durationStr,
                    onValueChange = { durationStr = it },
                    label = { Text("Duration (minutes)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val dur = durationStr.toIntOrNull() ?: 30
                        onSave(title.trim(), desc.trim(), priority, dur)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Create Task")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CalendarAddEventDialog(
    eventDate: String,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, startTime: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("09:00 AM") }
    var category by remember { mutableStateOf("Meeting") }

    val categories = listOf("Meeting", "Milestone", "Workshop", "Personal", "Review")

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge),
        title = {
            Text("Add Event for $eventDate", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                androidx.compose.material3.OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description / Location") },
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.material3.OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time (e.g. 10:00 AM)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.take(3).forEach { cat ->
                        val isSelected = (category == cat)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title.trim(), desc.trim(), startTime.trim(), category)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Create Event")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CalendarAddHabitDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, iconEmoji: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🌱") }
    var selectedCategory by remember { mutableStateOf("Health") }

    val emojis = listOf("🌱", "🏃", "📚", "💧", "🧘", "⚡", "🎯", "🎨")
    val categories = listOf("Health", "Mindset", "Learning", "Career")

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge),
        title = {
            Text("Add Habit Ritual", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit Title (e.g. Read 20 mins)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text("Select Icon", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojis.forEach { emoji ->
                        val isSel = (selectedEmoji == emoji)
                        Surface(
                            shape = CircleShape,
                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSel) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable { selectedEmoji = emoji }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 16.sp)
                            }
                        }
                    }
                }
                Text("Category", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        val isSel = (selectedCategory == cat)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title.trim(), selectedEmoji, selectedCategory)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Create Habit")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
