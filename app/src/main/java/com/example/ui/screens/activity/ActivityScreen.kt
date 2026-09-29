package com.example.ui.screens.activity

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityLogEntity
import com.example.ui.ActivityViewMode
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SoftCard
import com.example.ui.theme.CalmSkyBlue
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
import com.example.ui.theme.SoftSky
import com.example.ui.theme.SoftSunrise
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    activityLogs: List<ActivityLogEntity>,
    viewMode: ActivityViewMode,
    selectedDate: String, // yyyy-MM-dd
    searchQuery: String,
    categoryFilter: String,
    statusFilter: String,
    selectedDetail: ActivityLogEntity?,
    aiAnswer: String?,
    isAiLoading: Boolean,
    onLogActivity: () -> Unit = {},
    onViewModeChange: (ActivityViewMode) -> Unit,
    onSelectDate: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onSelectActivityDetail: (ActivityLogEntity?) -> Unit,
    onAskAiQuestion: (String) -> Unit,
    onDismissAiAnswer: () -> Unit
) {
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showAiCoachDialog by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val displayDateHeader = remember(selectedDate) {
        try {
            val date = dateFormat.parse(selectedDate)
            val sdf = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
            sdf.format(date ?: Date())
        } catch (e: Exception) {
            selectedDate
        }
    }

    val selectedCalendar = remember(selectedDate) {
        val cal = Calendar.getInstance()
        try {
            dateFormat.parse(selectedDate)?.let { cal.time = it }
        } catch (_: Exception) {}
        cal
    }
    val currentYear = selectedCalendar.get(Calendar.YEAR)
    val currentMonth = selectedCalendar.get(Calendar.MONTH) + 1

    // Category options
    val categoryOptions = listOf(
        "All", "Tasks", "Goals", "Skills", "Habits", "Focus", "Reviews", "Resources", "Achievements"
    )

    // Status options
    val statusOptions = listOf(
        "All", "Completed", "Skipped", "Overdue", "Rescheduled", "Created", "Updated"
    )

    // Filtered logs
    val filteredLogs = remember(activityLogs, searchQuery, categoryFilter, statusFilter, viewMode, selectedDate) {
        activityLogs.filter { log ->
            // Search query filter
            val matchesSearch = if (searchQuery.isBlank()) true else {
                log.title.contains(searchQuery, ignoreCase = true) ||
                log.description.contains(searchQuery, ignoreCase = true) ||
                (log.relatedTaskTitle?.contains(searchQuery, ignoreCase = true) == true) ||
                (log.relatedGoalTitle?.contains(searchQuery, ignoreCase = true) == true) ||
                (log.relatedSkillTitle?.contains(searchQuery, ignoreCase = true) == true) ||
                log.notes.contains(searchQuery, ignoreCase = true)
            }

            // Category filter
            val matchesCategory = if (categoryFilter == "All") true else {
                when (categoryFilter) {
                    "Tasks" -> log.entityType == "TASK" || log.activityType.startsWith("TASK_")
                    "Goals" -> log.entityType == "GOAL" || log.activityType.startsWith("GOAL_")
                    "Skills" -> log.entityType == "SKILL" || log.entityType == "SKILL_ACTIVITY" || log.activityType.startsWith("SKILL_")
                    "Habits" -> log.entityType == "HABIT" || log.activityType.startsWith("HABIT_")
                    "Focus" -> log.entityType == "FOCUS" || log.activityType.startsWith("FOCUS_")
                    "Reviews" -> log.entityType == "REVIEW" || log.activityType.contains("REVIEW")
                    "Resources" -> log.entityType == "RESOURCE" || log.activityType.startsWith("RESOURCE_")
                    "Achievements" -> log.entityType == "ACHIEVEMENT" || log.activityType.startsWith("ACHIEVEMENT_")
                    else -> true
                }
            }

            // Status filter
            val matchesStatus = if (statusFilter == "All") true else {
                log.status.equals(statusFilter, ignoreCase = true)
            }

            // When searching, search globally regardless of selected view date
            if (searchQuery.isNotBlank()) {
                matchesSearch && matchesCategory && matchesStatus
            } else {
                // When not searching, apply view mode date filter
                val matchesDate = when (viewMode) {
                    ActivityViewMode.DAY -> log.date == selectedDate
                    ActivityViewMode.WEEK -> {
                        // All dates in the same week
                        val logCal = Calendar.getInstance().apply { timeInMillis = log.timestamp }
                        logCal.get(Calendar.WEEK_OF_YEAR) == selectedCalendar.get(Calendar.WEEK_OF_YEAR) &&
                                logCal.get(Calendar.YEAR) == selectedCalendar.get(Calendar.YEAR)
                    }
                    ActivityViewMode.MONTH -> {
                        log.year == currentYear && log.month == currentMonth
                    }
                    ActivityViewMode.YEAR -> {
                        log.year == currentYear
                    }
                }
                matchesDate && matchesSearch && matchesCategory && matchesStatus
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. PAGE HEADER
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Activity",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Your journey, day by day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Separate Log Activity button (Clean in header, non-disturbing)
                            Button(
                                onClick = onLogActivity,
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DarkGreen,
                                    contentColor = White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("button_log_activity_header")
                            ) {
                                Icon(
                                    Icons.Default.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Log Activity", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }

                            // AI Coach Button
                            Button(
                                onClick = { showAiCoachDialog = true },
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PaleGreen,
                                    contentColor = DarkGreen
                                ),
                                border = BorderStroke(1.dp, SoftGreen),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("button_ask_ai_history")
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = PrimaryGreen
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ask AI About History", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 2. SEARCH BAR
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("activity_search_input"),
                    placeholder = {
                        Text(
                            text = "Search all activities (e.g. \"React\", \"Compose\", \"Exercise\")...",
                            fontSize = 14.sp,
                            color = SecondaryText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = SecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = SecondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = White,
                        unfocusedContainerColor = White,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = SoftBorder
                    )
                )
            }

            // 3. VIEW MODE TABS (Day, Week, Month, Year)
            item {
                val tabModes = listOf(
                    ActivityViewMode.DAY to "Day",
                    ActivityViewMode.WEEK to "Week",
                    ActivityViewMode.MONTH to "Month",
                    ActivityViewMode.YEAR to "Year"
                )
                val selectedTabIndex = tabModes.indexOfFirst { it.first == viewMode }.coerceAtLeast(0)

                Card(
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.Transparent,
                        contentColor = PrimaryGreen,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = PrimaryGreen,
                                height = 3.dp
                            )
                        },
                        divider = {}
                    ) {
                        tabModes.forEachIndexed { index, (mode, label) ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { onViewModeChange(mode) },
                                text = {
                                    Text(
                                        text = label,
                                        fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedTabIndex == index) PrimaryGreen else SecondaryText,
                                        fontSize = 14.sp
                                    )
                                },
                                modifier = Modifier
                                    .padding(vertical = 10.dp)
                                    .testTag("tab_${label.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 4. DATE NAVIGATION BAR & CALENDAR SELECTOR
            item {
                Card(
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply {
                                    dateFormat.parse(selectedDate)?.let { time = it }
                                }
                                when (viewMode) {
                                    ActivityViewMode.DAY -> cal.add(Calendar.DAY_OF_YEAR, -1)
                                    ActivityViewMode.WEEK -> cal.add(Calendar.WEEK_OF_YEAR, -1)
                                    ActivityViewMode.MONTH -> cal.add(Calendar.MONTH, -1)
                                    ActivityViewMode.YEAR -> cal.add(Calendar.YEAR, -1)
                                }
                                onSelectDate(dateFormat.format(cal.time))
                            },
                            modifier = Modifier.size(40.dp).testTag("button_prev_date")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Date Label
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showDatePickerDialog = true }
                                .padding(horizontal = 4.dp)
                        ) {
                            val titleText = when (viewMode) {
                                ActivityViewMode.DAY -> displayDateHeader
                                ActivityViewMode.WEEK -> {
                                    val startCal = Calendar.getInstance().apply {
                                        dateFormat.parse(selectedDate)?.let { time = it }
                                        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                                    }
                                    val endCal = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_WEEK, 6) }
                                    val displayFmt = SimpleDateFormat("MMM d", Locale.getDefault())
                                    "Week of ${displayFmt.format(startCal.time)} – ${displayFmt.format(endCal.time)}, ${startCal.get(Calendar.YEAR)}"
                                }
                                ActivityViewMode.MONTH -> {
                                    val monthFmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                                    monthFmt.format(selectedCalendar.time)
                                }
                                ActivityViewMode.YEAR -> "Year ${selectedCalendar.get(Calendar.YEAR)}"
                            }

                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap to pick date",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showDatePickerDialog = true },
                                modifier = Modifier.size(40.dp).testTag("button_open_date_picker")
                            ) {
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    contentDescription = "Pick Date",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        dateFormat.parse(selectedDate)?.let { time = it }
                                    }
                                    when (viewMode) {
                                        ActivityViewMode.DAY -> cal.add(Calendar.DAY_OF_YEAR, 1)
                                        ActivityViewMode.WEEK -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                                        ActivityViewMode.MONTH -> cal.add(Calendar.MONTH, 1)
                                        ActivityViewMode.YEAR -> cal.add(Calendar.YEAR, 1)
                                    }
                                    onSelectDate(dateFormat.format(cal.time))
                                },
                                modifier = Modifier.size(40.dp).testTag("button_next_date")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Next",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. FILTERS (Category & Status Chips)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Category Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(categoryOptions) { cat ->
                            val isSelected = cat == categoryFilter
                            FilterChip(
                                selected = isSelected,
                                onClick = { onCategoryFilterChange(cat) },
                                label = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("filter_category_${cat.lowercase()}")
                            )
                        }
                    }

                    // Status Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(statusOptions) { status ->
                            val isSelected = status == statusFilter
                            FilterChip(
                                selected = isSelected,
                                onClick = { onStatusFilterChange(status) },
                                label = {
                                    Text(
                                        text = status,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("filter_status_${status.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 6. MAIN CONTENT BY VIEW MODE
            if (searchQuery.isNotBlank()) {
                // Search Results Header
                item {
                    Text(
                        text = "Search Results for \"$searchQuery\" (${filteredLogs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                }

                if (filteredLogs.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No matching activities",
                            message = "No recorded history matches \"$searchQuery\". Try checking the spelling or selecting another filter.",
                            actionText = "Clear Search",
                            onActionClick = { onSearchQueryChange("") },
                            iconEmoji = "🔍"
                        )
                    }
                } else {
                    // Group search results by date
                    val grouped = filteredLogs.groupBy { it.date }
                    grouped.forEach { (dateStr, logsForDate) ->
                        item {
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(logsForDate) { log ->
                            TimelineActivityCard(
                                log = log,
                                onClick = { onSelectActivityDetail(log) }
                            )
                        }
                    }
                }
            } else {
                when (viewMode) {
                    ActivityViewMode.DAY -> {
                        item {
                            Text(
                                text = "Timeline (${filteredLogs.size} events)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                        }

                        if (filteredLogs.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "No activity on this date",
                                    message = "No actions or milestones were recorded on $displayDateHeader.",
                                    actionText = "Go to September 21, 2026",
                                    onActionClick = { onSelectDate("2026-09-21") },
                                    iconEmoji = "📜"
                                )
                            }
                        } else {
                            val sortedDayLogs = filteredLogs.sortedBy { it.timestamp }
                            items(sortedDayLogs) { log ->
                                TimelineActivityCard(
                                    log = log,
                                    onClick = { onSelectActivityDetail(log) }
                                )
                            }
                        }
                    }

                    ActivityViewMode.WEEK -> {
                        item {
                            WeekSummaryCard(
                                weekLogs = filteredLogs,
                                selectedCalendar = selectedCalendar,
                                onSelectDate = {
                                    onSelectDate(it)
                                    onViewModeChange(ActivityViewMode.DAY)
                                }
                            )
                        }

                        item {
                            Text(
                                text = "Week Events (${filteredLogs.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                        }

                        if (filteredLogs.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "No activities this week",
                                    message = "No activity logs recorded for this week range.",
                                    actionText = "Go to Current Week",
                                    onActionClick = { onSelectDate("2026-09-21") },
                                    iconEmoji = "📅"
                                )
                            }
                        } else {
                            val groupedByDate = filteredLogs.groupBy { it.date }.toSortedMap()
                            groupedByDate.forEach { (dateStr, logs) ->
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp, bottom = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = dateStr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryGreen
                                        )
                                        Text(
                                            text = "View Day →",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DarkGreen,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.clickable {
                                                onSelectDate(dateStr)
                                                onViewModeChange(ActivityViewMode.DAY)
                                            }
                                        )
                                    }
                                }
                                items(logs) { log ->
                                    TimelineActivityCard(
                                        log = log,
                                        onClick = { onSelectActivityDetail(log) }
                                    )
                                }
                            }
                        }
                    }

                    ActivityViewMode.MONTH -> {
                        item {
                            MonthOverviewCard(
                                monthLogs = filteredLogs,
                                currentYear = currentYear,
                                currentMonth = currentMonth,
                                onSelectDate = {
                                    onSelectDate(it)
                                    onViewModeChange(ActivityViewMode.DAY)
                                }
                            )
                        }

                        item {
                            Text(
                                text = "Month Highlights (${filteredLogs.size} events)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                        }

                        val sortedMonthLogs = filteredLogs.sortedByDescending { it.timestamp }
                        items(sortedMonthLogs) { log ->
                            TimelineActivityCard(
                                log = log,
                                onClick = { onSelectActivityDetail(log) }
                            )
                        }
                    }

                    ActivityViewMode.YEAR -> {
                        item {
                            YearOverviewSection(
                                allLogs = activityLogs,
                                year = currentYear,
                                onSelectMonth = { month ->
                                    val dateStr = String.format(Locale.getDefault(), "%04d-%02d-01", currentYear, month)
                                    onSelectDate(dateStr)
                                    onViewModeChange(ActivityViewMode.MONTH)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // 7. ACTIVITY DETAIL DIALOG
    if (selectedDetail != null) {
        ActivityDetailDialog(
            log = selectedDetail,
            onDismiss = { onSelectActivityDetail(null) }
        )
    }

    // 8. DATE PICKER DIALOG
    if (showDatePickerDialog) {
        DatePickerModal(
            currentDate = selectedDate,
            onDateSelected = { date ->
                onSelectDate(date)
                showDatePickerDialog = false
            },
            onDismiss = { showDatePickerDialog = false }
        )
    }

    // 9. AI HISTORICAL COACH DIALOG
    if (showAiCoachDialog) {
        AiHistoricalCoachDialog(
            answer = aiAnswer,
            isLoading = isAiLoading,
            onAsk = { q -> onAskAiQuestion(q) },
            onDismiss = {
                onDismissAiAnswer()
                showAiCoachDialog = false
            }
        )
    }
}

/**
 * Single Timeline Activity Card in chronological view
 */
@Composable
fun TimelineActivityCard(
    log: ActivityLogEntity,
    onClick: () -> Unit
) {
    SoftCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("activity_card_${log.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Icon Circle
            val (iconEmoji, iconBg, iconColor) = when (log.status) {
                "COMPLETED" -> Triple("✓", PaleGreen, PrimaryGreen)
                "SKIPPED" -> Triple("✕", Color(0xFFFBECE9), SoftCoral)
                "RESCHEDULED" -> Triple("⟳", SoftYellow, Color(0xFFB07D3E))
                "OVERDUE" -> Triple("!", Color(0xFFFBECE9), SoftCoral)
                "CREATED" -> Triple("+", SoftSky, CalmSkyBlue)
                else -> Triple("•", WarmCream, SecondaryText)
            }

            Surface(
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = iconEmoji,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = iconColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Main Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (log.timeFormatted.isNotEmpty()) {
                        Text(
                            text = log.timeFormatted,
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Metadata Chips Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Category Badge or Entity Tag
                    val categoryTag = log.relatedSkillTitle
                        ?: log.relatedGoalTitle
                        ?: log.entityType.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
                    CategoryBadge(category = categoryTag)

                    if (log.duration > 0) {
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = PaleGreen,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "${log.duration} min",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (log.status != "COMPLETED") {
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = when (log.status) {
                                "SKIPPED" -> Color(0xFFFBECE9)
                                "RESCHEDULED" -> SoftYellow
                                else -> WarmCream
                            }
                        ) {
                            Text(
                                text = log.status.replaceFirstChar { it.uppercase() },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when (log.status) {
                                    "SKIPPED" -> SoftCoral
                                    "RESCHEDULED" -> Color(0xFFB07D3E)
                                    else -> SecondaryText
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Week Summary Card with 7-Day Day Selector Strip
 */
@Composable
fun WeekSummaryCard(
    weekLogs: List<ActivityLogEntity>,
    selectedCalendar: Calendar,
    onSelectDate: (String) -> Unit
) {
    val completedCount = weekLogs.count { it.status == "COMPLETED" }
    val skippedCount = weekLogs.count { it.status == "SKIPPED" }
    val focusMinutes = weekLogs.filter { it.status == "COMPLETED" }.sumOf { it.duration }

    Card(
        shape = RoundedCornerShape(RadiusLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Weekly Activity Pulse",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                MetricItem(label = "Completed", value = "$completedCount", color = PrimaryGreen)
                MetricItem(label = "Skipped", value = "$skippedCount", color = SoftCoral)
                MetricItem(label = "Focus Time", value = "${focusMinutes}m", color = DarkGreen)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7-day strip (Mon to Sun)
            val daysOfWeek = remember(selectedCalendar) {
                val startCal = Calendar.getInstance().apply {
                    time = selectedCalendar.time
                    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                }
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
                val numFmt = SimpleDateFormat("d", Locale.getDefault())

                (0..6).map { i ->
                    val dayCal = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_WEEK, i) }
                    Triple(
                        dayFmt.format(dayCal.time),
                        numFmt.format(dayCal.time),
                        fmt.format(dayCal.time)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                daysOfWeek.forEach { (dayName, dayNum, fullDate) ->
                    val dayLogs = weekLogs.filter { it.date == fullDate }
                    val hasCompleted = dayLogs.any { it.status == "COMPLETED" }
                    val hasSkipped = dayLogs.any { it.status == "SKIPPED" }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(RadiusSmall))
                            .clickable { onSelectDate(fullDate) }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                    ) {
                        Text(text = dayName, fontSize = 11.sp, color = SecondaryText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (hasCompleted) PaleGreen else WarmCream,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = dayNum,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasCompleted) DarkGreen else PrimaryText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Dot indicator
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasCompleted) PrimaryGreen
                                    else if (hasSkipped) SoftCoral
                                    else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Month Overview Card containing the exact requested metrics:
 * - Tasks planned
 * - Tasks completed
 * - Completion percentage
 * - Focus time
 * - Learning sessions
 * - Goals progressed
 * - Habits completed
 * Plus interactive calendar grid allowing tapping any date to open that date's timeline!
 */
@Composable
fun MonthOverviewCard(
    monthLogs: List<ActivityLogEntity>,
    currentYear: Int,
    currentMonth: Int,
    onSelectDate: (String) -> Unit
) {
    val tasksPlanned = monthLogs.count { it.entityType == "TASK" || it.activityType.startsWith("TASK_") }
    val tasksCompleted = monthLogs.count { it.activityType == "TASK_COMPLETED" }
    val completionPercentage = if (tasksPlanned > 0) (tasksCompleted * 100) / tasksPlanned else 0
    val focusMinutes = monthLogs.filter { it.status == "COMPLETED" }.sumOf { it.duration }
    val learningSessions = monthLogs.count {
        it.entityType == "SKILL_ACTIVITY" || it.activityType.contains("SKILL") ||
        (it.relatedSkillTitle != null && it.status == "COMPLETED")
    }
    val goalsProgressed = monthLogs.count {
        it.entityType == "GOAL" || it.activityType.startsWith("GOAL_") || it.relatedGoalTitle != null
    }
    val habitsCompleted = monthLogs.count {
        it.entityType == "HABIT" || it.activityType.contains("HABIT")
    }

    Card(
        shape = RoundedCornerShape(RadiusLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Monthly Accomplishment Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 7 Required KPIs Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox(title = "Tasks Planned", value = "$tasksPlanned", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MetricBox(title = "Tasks Completed", value = "$tasksCompleted", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MetricBox(title = "Completion %", value = "$completionPercentage%", modifier = Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox(title = "Focus Time", value = "${focusMinutes}m", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MetricBox(title = "Learning Sessions", value = "$learningSessions", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MetricBox(title = "Goals Progressed", value = "$goalsProgressed", modifier = Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricBox(title = "Habits Completed", value = "$habitsCompleted", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MetricBox(title = "Total Events", value = "${monthLogs.size}", modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    MetricBox(title = "Month Active Days", value = "${monthLogs.map { it.date }.distinct().size}", modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Month Calendar Days Grid
            Text(
                text = "Tap any date to open its timeline:",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Days 1..31 mini grid
            val daysInMonth = remember(currentYear, currentMonth) {
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, currentYear)
                    set(Calendar.MONTH, currentMonth - 1)
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            }

            val dayList = (1..daysInMonth).toList()

            // 7-column grid
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                dayList.chunked(7).forEach { weekChunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekChunk.forEach { dayNum ->
                            val dateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", currentYear, currentMonth, dayNum)
                            val dayLogs = monthLogs.filter { it.date == dateStr }
                            val hasCompleted = dayLogs.any { it.status == "COMPLETED" }
                            val hasActivity = dayLogs.isNotEmpty()

                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (hasCompleted) PaleGreen else if (hasActivity) SoftYellow else WarmCream,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { onSelectDate(dateStr) }
                                    .testTag("month_grid_day_$dayNum")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            fontSize = 11.sp,
                                            fontWeight = if (hasActivity) FontWeight.Bold else FontWeight.Normal,
                                            color = if (hasCompleted) DarkGreen else PrimaryText
                                        )
                                        if (hasActivity) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(if (hasCompleted) PrimaryGreen else SoftCoral)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        // Fill extra spacing if last week chunk is less than 7 days
                        repeat(7 - weekChunk.size) {
                            Spacer(modifier = Modifier.size(38.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Year Overview Section with cards for each month allowing:
 * Year → Month → Date → Activity → Activity Detail
 */
@Composable
fun YearOverviewSection(
    allLogs: List<ActivityLogEntity>,
    year: Int,
    onSelectMonth: (Int) -> Unit
) {
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Year $year Historical Summaries",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryText
        )

        monthNames.forEachIndexed { index, name ->
            val monthNum = index + 1
            val logsForMonth = allLogs.filter { it.year == year && it.month == monthNum }
            val completedCount = logsForMonth.count { it.status == "COMPLETED" }
            val totalTime = logsForMonth.filter { it.status == "COMPLETED" }.sumOf { it.duration }

            SoftCard(
                onClick = { onSelectMonth(monthNum) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("year_month_card_$name")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = if (logsForMonth.isNotEmpty()) PaleGreen else WarmCream,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (logsForMonth.isNotEmpty()) DarkGreen else SecondaryText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                            Text(
                                text = if (logsForMonth.isNotEmpty()) {
                                    "$completedCount completed • ${totalTime}m recorded focus"
                                } else {
                                    "No activities recorded"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(RadiusSmall),
                            color = if (logsForMonth.isNotEmpty()) SoftGreen else WarmCream
                        ) {
                            Text(
                                text = "${logsForMonth.size} events",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Month",
                            tint = SecondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Metric Box helper
 */
@Composable
fun MetricBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = com.example.ui.theme.AchieverTheme.colors
    Surface(
        shape = RoundedCornerShape(RadiusSmall),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.green
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 11.sp, color = SecondaryText)
    }
}

/**
 * Activity Detail Modal Dialog
 */
@Composable
fun ActivityDetailDialog(
    log: ActivityLogEntity,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activity Detail",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Title & Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(RadiusSmall),
                        color = when (log.status) {
                            "COMPLETED" -> PaleGreen
                            "SKIPPED" -> Color(0xFFFBECE9)
                            "RESCHEDULED" -> SoftYellow
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Text(
                            text = log.status,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (log.status) {
                                "COMPLETED" -> PrimaryGreen
                                "SKIPPED" -> SoftCoral
                                "RESCHEDULED" -> Color(0xFFB07D3E)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                if (log.description.isNotEmpty()) {
                    Text(
                        text = log.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Detail Attributes Table
                DetailRow(label = "Activity Type", value = log.activityType)
                DetailRow(label = "Date", value = log.date)
                if (log.timeFormatted.isNotEmpty()) {
                    DetailRow(label = "Time", value = log.timeFormatted)
                }
                DetailRow(label = "Duration", value = "${log.duration} minutes")
                if (!log.relatedTaskTitle.isNullOrEmpty()) {
                    DetailRow(label = "Related Task", value = log.relatedTaskTitle)
                }
                if (!log.relatedGoalTitle.isNullOrEmpty()) {
                    DetailRow(label = "Related Goal", value = log.relatedGoalTitle)
                }
                if (!log.relatedSkillTitle.isNullOrEmpty()) {
                    DetailRow(label = "Related Skill", value = log.relatedSkillTitle)
                }
                if (!log.relatedHabitTitle.isNullOrEmpty()) {
                    DetailRow(label = "Related Habit", value = log.relatedHabitTitle)
                }
                if (!log.relatedFocusSessionTitle.isNullOrEmpty()) {
                    DetailRow(label = "Related Focus", value = log.relatedFocusSessionTitle)
                }
                if (log.notes.isNotEmpty()) {
                    DetailRow(label = "Notes", value = log.notes)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("button_close_activity_detail")
            ) {
                Text("Done")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge)
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.widthIn(max = 110.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Date Picker Modal with Quick Date Shortcuts
 */
@Composable
fun DatePickerModal(
    currentDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var year by remember {
        val y = try { currentDate.substring(0, 4).toInt() } catch (_: Exception) { 2026 }
        mutableIntStateOf(y)
    }
    var month by remember {
        val m = try { currentDate.substring(5, 7).toInt() } catch (_: Exception) { 9 }
        mutableIntStateOf(m)
    }
    var day by remember {
        val d = try { currentDate.substring(8, 10).toInt() } catch (_: Exception) { 21 }
        mutableIntStateOf(d)
    }

    val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayCal = Calendar.getInstance()
    val todayStr = dateFormat.format(todayCal.time)

    val yestCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val yestStr = dateFormat.format(yestCal.time)

    val weekAgoCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
    val weekAgoStr = dateFormat.format(weekAgoCal.time)

    val quickDates = listOf(
        "Today" to todayStr,
        "Yesterday" to yestStr,
        "7 Days Ago" to weekAgoStr,
        "Sep 21, 2026" to "2026-09-21"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Select Activity History Date",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Quick Select:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Quick buttons
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickDates) { (label, dateVal) ->
                        val isSelected = (currentDate == dateVal)
                        Button(
                            onClick = {
                                onDateSelected(dateVal)
                            },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Pick Custom Date:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Pickers for Year, Month, Day
                Surface(
                    shape = RoundedCornerShape(RadiusMedium),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Month Selector
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Month", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (month > 1) month-- else month = 12 }, modifier = Modifier.size(32.dp)) {
                                    Text("◀", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                                Text(
                                    text = monthNames[(month - 1).coerceIn(0, 11)],
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(onClick = { if (month < 12) month++ else month = 1 }, modifier = Modifier.size(32.dp)) {
                                    Text("▶", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                            }
                        }

                        // Day Selector
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Day", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (day > 1) day-- else day = 31 }, modifier = Modifier.size(32.dp)) {
                                    Text("◀", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                                Text(
                                    text = String.format(Locale.getDefault(), "%02d", day),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(onClick = { if (day < 31) day++ else day = 1 }, modifier = Modifier.size(32.dp)) {
                                    Text("▶", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                            }
                        }

                        // Year Selector
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Year", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (year > 2020) year-- }, modifier = Modifier.size(32.dp)) {
                                    Text("◀", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                                }
                                Text(
                                    text = "$year",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(onClick = { if (year < 2030) year++ }, modifier = Modifier.size(32.dp)) {
                                    Text("▶", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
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
                    val formatted = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, day)
                    onDateSelected(formatted)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(RadiusMedium),
                modifier = Modifier.testTag("button_confirm_date_picker")
            ) {
                Text("Show History for Selected Date", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge)
    )
}

/**
 * AI Historical Coach Dialog
 */
@Composable
fun AiHistoricalCoachDialog(
    answer: String?,
    isLoading: Boolean,
    onAsk: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var queryText by remember { mutableStateOf("") }

    val presetQuestions = listOf(
        "What did I do yesterday?",
        "What did I complete last Monday?",
        "How many React sessions did I complete this month?",
        "What goals did I work on last week?",
        "How many tasks did I complete in January?",
        "What tasks did I skip or reschedule?"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Activity Coach",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ask any question about your past accomplishments. Responses are strictly grounded in your recorded Activity logs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Preset Question Chips
                Text(
                    text = "Quick Questions:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presetQuestions) { q ->
                        Button(
                            onClick = {
                                queryText = q
                                onAsk(q)
                            },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(q, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Query text input
                OutlinedTextField(
                    value = queryText,
                    onValueChange = { queryText = it },
                    placeholder = { Text("Or type your question...", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusMedium),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                )

                if (isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Analyzing historical records...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else if (answer != null) {
                    Card(
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🌱", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Coach Insight",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = answer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (queryText.isNotBlank()) {
                        onAsk(queryText)
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("button_submit_ai_question")
            ) {
                Text("Ask Question")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge)
    )
}
