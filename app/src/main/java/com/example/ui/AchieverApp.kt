package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalType
import com.example.data.model.SkillEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.ui.components.AiDailyScheduleSheet
import com.example.ui.components.AiGoalBreakdownSheet
import com.example.ui.components.GlobalSearchSheet
import com.example.ui.components.QuickAddSheet
import com.example.ui.components.QuickAddTypeSelectionSheet
import com.example.ui.components.DetailedAddTaskDialog
import com.example.ui.components.DetailedAddGoalDialog
import com.example.ui.components.DetailedAddSkillDialog
import com.example.ui.components.DetailedAddActivityDialog
import com.example.ui.components.DetailedAddHabitDialog
import com.example.ui.components.StoragePermissionDialog
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Science
import com.example.ui.screens.achievements.AchievementsScreen
import com.example.ui.screens.activity.ActivityScreen
import com.example.ui.screens.aicoach.AiCoachScreen
import com.example.ui.screens.analytics.AnalyticsScreen
import com.example.ui.screens.auth.AuthScreen
import com.example.ui.screens.auth.AppSecurityUnlockScreen
import com.example.ui.screens.calendar.CalendarScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.experiments.ExperimentsScreen
import com.example.ui.screens.focus.FocusModeScreen
import com.example.ui.screens.goals.GoalDetailScreen
import com.example.ui.screens.goals.GoalsScreen
import com.example.ui.screens.habits.HabitDetailScreen
import com.example.ui.screens.habits.HabitsScreen
import com.example.ui.screens.notifications.NotificationsScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.resources.ResourcesScreen
import com.example.ui.screens.reviews.ReviewsScreen
import com.example.ui.screens.skills.SkillDetailScreen
import com.example.ui.screens.skills.SkillLabScreen
import com.example.ui.screens.tasks.TasksScreen
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PrimaryGreen

@Composable
fun AchieverApp(viewModel: AchieverViewModel) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()

    // Runtime permission for notifications when entering home page
    val context = androidx.compose.ui.platform.LocalContext.current
    val appPrefs = remember { context.getSharedPreferences("achiever_app_prefs", android.content.Context.MODE_PRIVATE) }
    var showStorageDialog by remember { mutableStateOf(!appPrefs.getBoolean("storage_dialog_shown", false)) }

    if (showStorageDialog) {
        StoragePermissionDialog(
            onDismiss = {
                appPrefs.edit().putBoolean("storage_dialog_shown", true).apply()
                showStorageDialog = false
            },
            onGrant = {
                appPrefs.edit().putBoolean("storage_dialog_shown", true).apply()
                showStorageDialog = false
            }
        )
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ -> }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Data streams
    val goals by viewModel.goals.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val todayTasks by viewModel.todayTasks.collectAsState()
    val overdueTasks by viewModel.overdueTasks.collectAsState()
    val skills by viewModel.skills.collectAsState()
    val resources by viewModel.resources.collectAsState()
    val events by viewModel.events.collectAsState()
    val dailyReviews by viewModel.dailyReviews.collectAsState()
    val weeklyReviews by viewModel.weeklyReviews.collectAsState()
    val metrics by viewModel.dashboardMetrics.collectAsState()
    val habits by viewModel.habits.collectAsState()
    val experiments by viewModel.experiments.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val aiCoachMessages by viewModel.aiCoachMessages.collectAsState()
    val isAiCoachTyping by viewModel.isAiCoachTyping.collectAsState()
    val activityLogs by viewModel.activityLogs.collectAsState()
    val activityViewMode by viewModel.activityViewMode.collectAsState()
    val selectedActivityDate by viewModel.selectedActivityDate.collectAsState()
    val activitySearchQuery by viewModel.activitySearchQuery.collectAsState()
    val activityCategoryFilter by viewModel.activityCategoryFilter.collectAsState()
    val activityStatusFilter by viewModel.activityStatusFilter.collectAsState()
    val selectedActivityDetail by viewModel.selectedActivityDetail.collectAsState()
    val aiHistoricalAnswer by viewModel.aiHistoricalAnswer.collectAsState()
    val isAiHistoryLoading by viewModel.isAiHistoryLoading.collectAsState()

    // Dialog & AI States
    val quickAddState by viewModel.quickAddState.collectAsState()
    val showQuickAddPicker by viewModel.showQuickAddPicker.collectAsState()
    val showAddTaskDialog by viewModel.showAddTaskDialog.collectAsState()
    val showAddGoalDialog by viewModel.showAddGoalDialog.collectAsState()
    val showAddSkillDialog by viewModel.showAddSkillDialog.collectAsState()
    val showAddResourceDialog by viewModel.showAddResourceDialog.collectAsState()
    val showAddHabitDialog by viewModel.showAddHabitDialog.collectAsState()
    val showAddActivityDialog by viewModel.showAddActivityDialog.collectAsState()
    val isSearchOpen by viewModel.isSearchOpen.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val aiGoalPlan by viewModel.aiGoalPlan.collectAsState()
    val aiDailyPlan by viewModel.aiDailyPlan.collectAsState()
    val aiSkillRoadmap by viewModel.aiSkillRoadmap.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    var showAiGoalSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val configuration = LocalConfiguration.current
    val isTabletOrExpanded = configuration.screenWidthDp >= 600

    var isUnlocked by remember { mutableStateOf(false) }

    if (!isAuthenticated) {
        AuthScreen(
            onSignIn = { email, name -> viewModel.signIn(email, name) },
            onCompleteOnboarding = { name, areas, firstGoal, date ->
                viewModel.completeOnboarding(name, areas, firstGoal, date)
                isUnlocked = true
            }
        )
        return
    }

    if (!isUnlocked) {
        AppSecurityUnlockScreen(
            onUnlocked = { isUnlocked = true }
        )
        return
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButtonPosition = FabPosition.End,
        floatingActionButton = {
            // ONLY on Home (Dashboard) screen on right side!
            if (currentScreen is AppScreen.Dashboard) {
                FloatingActionButton(
                    onClick = { viewModel.openQuickAddPicker() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("home_quick_add_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Quick Add", modifier = Modifier.size(28.dp))
                }
            }
        },
        bottomBar = {
            if (!isTabletOrExpanded && currentScreen !is AppScreen.FocusMode) {
                Box {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        NavigationBarItem(
                            selected = currentScreen is AppScreen.Dashboard,
                            onClick = { viewModel.navigateTo(AppScreen.Dashboard) },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { NavItemLabel("Home") },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_dashboard")
                        )
                        NavigationBarItem(
                            selected = currentScreen is AppScreen.Tasks,
                            onClick = { viewModel.navigateTo(AppScreen.Tasks) },
                            icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Tasks") },
                            label = { NavItemLabel("Tasks") },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_tasks")
                        )
                        NavigationBarItem(
                            selected = currentScreen is AppScreen.Goals || currentScreen is AppScreen.GoalDetail,
                            onClick = { viewModel.navigateTo(AppScreen.Goals) },
                            icon = { Icon(Icons.Default.Flag, contentDescription = "Goals") },
                            label = { NavItemLabel("Goals") },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_goals")
                        )
                        NavigationBarItem(
                            selected = currentScreen is AppScreen.Skills || currentScreen is AppScreen.SkillDetail,
                            onClick = { viewModel.navigateTo(AppScreen.Skills) },
                            icon = { Icon(Icons.Default.Psychology, contentDescription = "Skills") },
                            label = { NavItemLabel("Skills") },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_skills")
                        )
                        NavigationBarItem(
                            selected = currentScreen is AppScreen.Resources,
                            onClick = { viewModel.navigateTo(AppScreen.Resources) },
                            icon = { Icon(Icons.Default.Book, contentDescription = "Resources") },
                            label = { NavItemLabel("Resources") },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_resources")
                        )
                        NavigationBarItem(
                            selected = currentScreen is AppScreen.Calendar ||
                                    currentScreen is AppScreen.Insights || currentScreen is AppScreen.Reviews ||
                                    currentScreen is AppScreen.Profile || currentScreen is AppScreen.Activity ||
                                    currentScreen is AppScreen.Habits || currentScreen is AppScreen.AiCoach,
                            onClick = { showMoreMenu = true },
                            icon = { Icon(Icons.Default.Menu, contentDescription = "Menu") },
                            label = { NavItemLabel("Menu") },
                            alwaysShowLabel = true,
                            modifier = Modifier.testTag("nav_item_menu")
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentSize(Alignment.BottomEnd)
                            .align(Alignment.BottomEnd)
                    ) {
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surface)
                                .align(Alignment.BottomEnd)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Achiever Coach", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.AiCoach)
                                },
                                leadingIcon = { Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier.testTag("nav_item_more_aicoach")
                            )
                            DropdownMenuItem(
                                text = { Text("Habits & Consistency", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Habits)
                                },
                                leadingIcon = { Icon(Icons.Default.Repeat, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier.testTag("nav_item_more_habits")
                            )
                            DropdownMenuItem(
                                text = { Text("Growth Experiments", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Experiments)
                                },
                                leadingIcon = { Icon(Icons.Default.Science, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier.testTag("nav_item_more_experiments")
                            )
                            DropdownMenuItem(
                                text = { Text("Achievements", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Achievements)
                                },
                                leadingIcon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier.testTag("nav_item_more_achievements")
                            )
                            DropdownMenuItem(
                                text = { Text("Activity & History", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Activity())
                                },
                                leadingIcon = { Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier.testTag("nav_item_more_activity")
                            )
                            DropdownMenuItem(
                                text = { Text("Calendar", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Calendar)
                                },
                                leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )

                            DropdownMenuItem(
                                text = { Text("Insights & Analytics", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Insights)
                                },
                                leadingIcon = { Icon(Icons.Default.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text("Daily & Weekly Reviews", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Reviews)
                                },
                                leadingIcon = { Icon(Icons.Default.RateReview, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                            DropdownMenuItem(
                                text = { Text("Profile & Settings", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.navigateTo(AppScreen.Profile)
                                },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Navigation Rail for Tablets / Wide Screens
            if (isTabletOrExpanded) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight()
                ) {
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Dashboard,
                        onClick = { viewModel.navigateTo(AppScreen.Dashboard) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { NavItemLabel("Home") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Tasks,
                        onClick = { viewModel.navigateTo(AppScreen.Tasks) },
                        icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Tasks") },
                        label = { NavItemLabel("Tasks") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Goals || currentScreen is AppScreen.GoalDetail,
                        onClick = { viewModel.navigateTo(AppScreen.Goals) },
                        icon = { Icon(Icons.Default.Flag, contentDescription = "Goals") },
                        label = { NavItemLabel("Goals") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Skills || currentScreen is AppScreen.SkillDetail,
                        onClick = { viewModel.navigateTo(AppScreen.Skills) },
                        icon = { Icon(Icons.Default.Psychology, contentDescription = "Skills") },
                        label = { NavItemLabel("Skills") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Habits || currentScreen is AppScreen.HabitDetail,
                        onClick = { viewModel.navigateTo(AppScreen.Habits) },
                        icon = { Icon(Icons.Default.Repeat, contentDescription = "Habits") },
                        label = { NavItemLabel("Habits") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.AiCoach,
                        onClick = { viewModel.navigateTo(AppScreen.AiCoach) },
                        icon = { Icon(Icons.Default.Psychology, contentDescription = "Coach") },
                        label = { NavItemLabel("Coach") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Calendar,
                        onClick = { viewModel.navigateTo(AppScreen.Calendar) },
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar") },
                        label = { NavItemLabel("Calendar") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Activity,
                        onClick = { viewModel.navigateTo(AppScreen.Activity()) },
                        icon = { Icon(Icons.Default.History, contentDescription = "Activity") },
                        label = { NavItemLabel("Activity") },
                        modifier = Modifier.testTag("rail_item_activity")
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Experiments,
                        onClick = { viewModel.navigateTo(AppScreen.Experiments) },
                        icon = { Icon(Icons.Default.Science, contentDescription = "Experiments") },
                        label = { NavItemLabel("Experiments") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Achievements,
                        onClick = { viewModel.navigateTo(AppScreen.Achievements) },
                        icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Achievements") },
                        label = { NavItemLabel("Badges") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Resources,
                        onClick = { viewModel.navigateTo(AppScreen.Resources) },
                        icon = { Icon(Icons.Default.Book, contentDescription = "Resources") },
                        label = { NavItemLabel("Resources") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Insights,
                        onClick = { viewModel.navigateTo(AppScreen.Insights) },
                        icon = { Icon(Icons.Default.Insights, contentDescription = "Insights") },
                        label = { NavItemLabel("Insights") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Reviews,
                        onClick = { viewModel.navigateTo(AppScreen.Reviews) },
                        icon = { Icon(Icons.Default.RateReview, contentDescription = "Reviews") },
                        label = { NavItemLabel("Reviews") }
                    )
                    NavigationRailItem(
                        selected = currentScreen is AppScreen.Profile,
                        onClick = { viewModel.navigateTo(AppScreen.Profile) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { NavItemLabel("Profile") }
                    )
                }
            }

            // Main Screen Body with Smooth Transition Effects
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                         scaleIn(initialScale = 0.96f, animationSpec = tween(240, easing = FastOutSlowInEasing)))
                            .togetherWith(
                                fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)) +
                                scaleOut(targetScale = 1.02f, animationSpec = tween(180, easing = FastOutSlowInEasing))
                            ).using(SizeTransform(clip = false))
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                    is AppScreen.Dashboard -> {
                        DashboardScreen(
                            user = currentUser,
                            metrics = metrics,
                            todayTasks = todayTasks,
                            overdueTasks = overdueTasks,
                            goals = goals,
                            skills = skills,
                            upcomingEvents = events,
                            onToggleTask = { task, done -> viewModel.toggleTaskComplete(task, done) },
                            onSkipTask = { task -> viewModel.setTaskStatus(task, TaskStatus.SKIPPED) },
                            onRescheduleTask = { task, newDate -> viewModel.rescheduleTask(task, newDate) },
                            onOpenSearch = { viewModel.openSearch() },
                            onOpenAiPlanner = { showAiGoalSheet = true },
                            onOpenAiDailySchedule = { viewModel.requestAiDailySchedule() },
                            onNavigateToGoals = { viewModel.navigateTo(AppScreen.Goals) },
                            onNavigateToTasks = { viewModel.navigateTo(AppScreen.Tasks) },
                            onNavigateToSkills = { viewModel.navigateTo(AppScreen.Skills) },
                            onNavigateToInsights = { viewModel.navigateTo(AppScreen.Insights) },
                            onSelectGoal = { goalId -> viewModel.navigateTo(AppScreen.GoalDetail(goalId)) },
                            onSelectSkill = { skillId -> viewModel.navigateTo(AppScreen.SkillDetail(skillId)) },
                            onQuickAddTask = { viewModel.openQuickAdd(QuickAddType.TASK) },
                            onStartFocusMode = { taskTitle, goalTitle, duration ->
                                viewModel.navigateTo(AppScreen.FocusMode(taskTitle, goalTitle, duration))
                            },
                            recentActivities = activityLogs.sortedByDescending { it.timestamp },
                            onNavigateToActivity = { viewModel.navigateTo(AppScreen.Activity()) },
                            onOpenAiCoach = { prompt -> viewModel.openAiCoach(prompt) },
                            onOpenNotifications = { viewModel.navigateTo(AppScreen.Notifications) }
                        )
                    }

                    is AppScreen.Tasks -> {
                        TasksScreen(
                            tasks = tasks,
                            goals = goals,
                            skills = skills,
                            todayDate = viewModel.todayDate,
                            onToggleTask = { task, done -> viewModel.toggleTaskComplete(task, done) },
                            onSetStatus = { task, status -> viewModel.setTaskStatus(task, status) },
                            onReschedule = { task, newDate -> viewModel.rescheduleTask(task, newDate) },
                            onDeleteTask = { task -> viewModel.deleteTask(task) },
                            onDeleteTasks = { ts -> viewModel.deleteTasks(ts) },
                            onUpdateTask = { task -> viewModel.updateTask(task) },
                            onAddTask = { viewModel.openAddTask() },
                            onAddSimpleTask = { title ->
                                viewModel.createTask(title = title, scheduledDate = viewModel.todayDate)
                            },
                            onOpenCalendar = { viewModel.navigateTo(AppScreen.Calendar) }
                        )
                    }

                    is AppScreen.Goals -> {
                        GoalsScreen(
                            goals = goals,
                            tasks = tasks,
                            onSelectGoal = { goalId -> viewModel.navigateTo(AppScreen.GoalDetail(goalId)) },
                            onAddGoal = { viewModel.openAddGoal() },
                            onOpenAiPlanner = { showAiGoalSheet = true },
                            onUpdateGoal = { g -> viewModel.updateGoal(g) },
                            onDeleteGoals = { gs -> viewModel.deleteGoals(gs) }
                        )
                    }

                    is AppScreen.GoalDetail -> {
                        GoalDetailScreen(
                            goalId = screen.goalId,
                            goals = goals,
                            tasks = tasks,
                            resources = resources,
                            onToggleTask = { task, done -> viewModel.toggleTaskComplete(task, done) },
                            onAddChildGoal = { parentId, title, goalType, category, targetDate, progress, description ->
                                viewModel.createGoal(
                                    title = title,
                                    description = description,
                                    category = category,
                                    goalType = goalType,
                                    parentGoalId = parentId,
                                    targetDate = targetDate
                                )
                            },
                            onAddTaskForGoal = { goalId, title, desc, date, priority, duration ->
                                viewModel.createTask(
                                    title = title,
                                    description = desc,
                                    scheduledDate = date,
                                    priority = priority,
                                    goalId = goalId,
                                    estimatedDurationMinutes = duration
                                )
                            },
                            onDeleteGoal = { g -> viewModel.deleteGoal(g) },
                            onUpdateGoal = { g -> viewModel.updateGoal(g) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.Skills -> {
                        SkillLabScreen(
                            skills = skills,
                            onSelectSkill = { skillId -> viewModel.navigateTo(AppScreen.SkillDetail(skillId)) },
                            onAddSkill = { viewModel.openAddSkill() },
                            onUpdateSkill = { s -> viewModel.updateSkill(s) }
                        )
                    }

                    is AppScreen.SkillDetail -> {
                        val activities by viewModel.repository.getSkillActivitiesFlow(screen.skillId)
                            .collectAsState(initial = emptyList())

                        SkillDetailScreen(
                            skillId = screen.skillId,
                            skills = skills,
                            resources = resources,
                            skillActivities = activities,
                            aiRoadmapItems = aiSkillRoadmap,
                            isAiLoading = isAiLoading,
                            onToggleActivity = { act, done -> viewModel.toggleSkillActivity(act, done) },
                            onAddActivity = { sId, title, type, dur -> viewModel.addSkillActivity(sId, title, type, dur) },
                            onUpdateActivity = { act, t, type, dur -> viewModel.updateSkillActivity(act, t, type, dur) },
                            onDeleteActivity = { act -> viewModel.deleteSkillActivity(act) },
                            onRequestAiRoadmap = { sName -> viewModel.requestAiSkillRoadmap(sName) },
                            onAcceptAiRoadmap = { sId, items -> viewModel.acceptAiSkillRoadmap(sId, items) },
                            onDismissAiRoadmap = { viewModel.dismissAiSkillRoadmap() },
                            onDeleteSkill = { s -> viewModel.deleteSkill(s) },
                            onUpdateSkill = { s -> viewModel.updateSkill(s) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.Resources -> {
                        ResourcesScreen(
                            resources = resources,
                            goals = goals,
                            skills = skills,
                            initialOpenAdd = showAddResourceDialog,
                            onToggleCompleted = { res -> viewModel.toggleResourceCompleted(res) },
                            onUpdateResource = { res -> viewModel.updateResource(res) },
                            onDeleteResource = { res -> viewModel.deleteResource(res) },
                            onAddResource = { title, desc, type, url, goalId, skillId ->
                                viewModel.createResource(title, desc, type, url, skillId, goalId)
                                viewModel.closeAddResource()
                            }
                        )
                    }

                    is AppScreen.Calendar -> {
                        CalendarScreen(
                            tasks = tasks,
                            events = events,
                            habits = habits,
                            activityLogs = activityLogs,
                            todayDate = viewModel.todayDate,
                            onToggleTask = { task, done -> viewModel.toggleTaskComplete(task, done) },
                            onAddTaskForDate = { date -> viewModel.createTask(title = "Scheduled Action", scheduledDate = date) },
                            onAddEventForDate = { date -> viewModel.createEvent(title = "Calendar Event", date = date) },
                            onSaveTask = { title, desc, date, priority, duration ->
                                viewModel.createTask(
                                    title = title,
                                    description = desc,
                                    scheduledDate = date,
                                    priority = try { TaskPriority.valueOf(priority.uppercase()) } catch (_: Exception) { TaskPriority.MEDIUM },
                                    estimatedDurationMinutes = duration
                                )
                            },
                            onSaveEvent = { title, desc, date, time, category ->
                                viewModel.createEvent(
                                    title = title,
                                    description = desc,
                                    date = date,
                                    startTime = time,
                                    category = category
                                )
                            },
                            onSaveHabit = { title, iconEmoji, category ->
                                viewModel.createHabit(
                                    title = title,
                                    emoji = iconEmoji,
                                    category = category
                                )
                            },
                            onDeleteTask = { t -> viewModel.deleteTask(t) },
                            onDeleteEvent = { e -> viewModel.deleteEvent(e) },
                            onDeleteTasks = { ts -> viewModel.deleteTasks(ts) },
                            onDeleteEvents = { es -> viewModel.deleteEvents(es) }
                        )
                    }

                    is AppScreen.Insights -> {
                        AnalyticsScreen(
                            user = currentUser,
                            tasks = tasks,
                            goals = goals,
                            skills = skills,
                            habits = habits,
                            activityLogs = activityLogs,
                            todayDate = viewModel.todayDate
                        )
                    }

                    is AppScreen.Reviews -> {
                        ReviewsScreen(
                            metrics = metrics,
                            todayTasks = todayTasks,
                            dailyReviews = dailyReviews,
                            weeklyReviews = weeklyReviews,
                            onSubmitDailyReview = { wentWell, diff, notes ->
                                viewModel.submitDailyReview(wentWell, diff, notes)
                            },
                            onSubmitWeeklyReview = { reflection ->
                                viewModel.submitWeeklyReview(reflection)
                            },
                            onOpenNotifications = { viewModel.navigateTo(AppScreen.Notifications) }
                        )
                    }

                    is AppScreen.Profile, is AppScreen.Settings -> {
                        ProfileScreen(
                            user = currentUser,
                            onSeedDemoData = { viewModel.resetDemoData() },
                            onClearAllData = { viewModel.clearAllData() },
                            onSignOut = { viewModel.signOut() },
                            onOpenCalendar = { viewModel.navigateTo(AppScreen.Calendar) },
                            onUpdateProfile = { name, email, vision -> viewModel.updateUserProfile(name, email, vision) }
                        )
                    }

                    is AppScreen.Activity -> {
                        ActivityScreen(
                            activityLogs = activityLogs,
                            viewMode = activityViewMode,
                            selectedDate = screen.initialDate ?: selectedActivityDate,
                            searchQuery = activitySearchQuery,
                            categoryFilter = activityCategoryFilter,
                            statusFilter = activityStatusFilter,
                            selectedDetail = selectedActivityDetail,
                            aiAnswer = aiHistoricalAnswer,
                            isAiLoading = isAiHistoryLoading,
                            onLogActivity = { viewModel.openAddActivity() },
                            onViewModeChange = { viewModel.setActivityViewMode(it) },
                            onSelectDate = { viewModel.setSelectedActivityDate(it) },
                            onSearchQueryChange = { viewModel.setActivitySearchQuery(it) },
                            onCategoryFilterChange = { viewModel.setActivityCategoryFilter(it) },
                            onStatusFilterChange = { viewModel.setActivityStatusFilter(it) },
                            onSelectActivityDetail = { viewModel.selectActivityDetail(it) },
                            onAskAiQuestion = { viewModel.askAiHistoricalQuestion(it) },
                            onDismissAiAnswer = { viewModel.dismissAiHistoricalAnswer() }
                        )
                    }

                    is AppScreen.FocusMode -> {
                        FocusModeScreen(
                            taskTitle = screen.taskTitle,
                            goalTitle = screen.goalTitle,
                            durationMinutes = screen.durationMinutes,
                            onComplete = {
                                viewModel.logFocusSessionCompleted(screen.taskTitle, screen.goalTitle, screen.durationMinutes)
                                viewModel.navigateTo(AppScreen.Dashboard)
                            },
                            onExit = {
                                viewModel.navigateBack()
                            }
                        )
                    }

                    is AppScreen.AiCoach -> {
                        AiCoachScreen(
                            messages = aiCoachMessages,
                            isTyping = isAiCoachTyping,
                            onSendMessage = { viewModel.sendAiCoachMessage(it) },
                            onQuickActionClick = { action ->
                                when (action) {
                                    "Generate Hourly Schedule" -> viewModel.requestAiDailySchedule()
                                    "Prioritize Today's Tasks" -> viewModel.navigateTo(AppScreen.Tasks)
                                    "Open Daily Review" -> viewModel.navigateTo(AppScreen.Reviews)
                                    "Add Milestone Sub-Goal", "Generate Daily Actions" -> showAiGoalSheet = true
                                    "Build Skill Roadmap" -> viewModel.navigateTo(AppScreen.Skills)
                                    "Complete Today's Focus" -> viewModel.navigateTo(AppScreen.Dashboard)
                                    "Write Daily Review" -> viewModel.navigateTo(AppScreen.Reviews)
                                    "View Analytics" -> viewModel.navigateTo(AppScreen.Insights)
                                    "Start 25m Focus Mode" -> viewModel.navigateTo(AppScreen.FocusMode())
                                    "View All Tasks" -> viewModel.navigateTo(AppScreen.Tasks)
                                    else -> viewModel.sendAiCoachMessage(action)
                                }
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.Habits -> {
                        HabitsScreen(
                            habits = habits,
                            todayDate = viewModel.todayDate,
                            onToggleHabit = { viewModel.toggleHabit(it) },
                            onSelectHabit = { habitId -> viewModel.navigateTo(AppScreen.HabitDetail(habitId)) },
                            onAddHabit = { viewModel.openAddHabit() },
                            onBack = { viewModel.navigateBack() },
                            onUpdateHabit = { h -> viewModel.updateHabit(h) }
                        )
                    }

                    is AppScreen.HabitDetail -> {
                        HabitDetailScreen(
                            habitId = screen.habitId,
                            habits = habits,
                            todayDate = viewModel.todayDate,
                            onToggleHabit = { viewModel.toggleHabit(it) },
                            onDeleteHabit = { viewModel.deleteHabit(it) },
                            onBack = { viewModel.navigateBack() },
                            onUpdateHabit = { h -> viewModel.updateHabit(h) }
                        )
                    }

                    is AppScreen.Experiments -> {
                        ExperimentsScreen(
                            experiments = experiments,
                            onCreateExperiment = { title, hyp, metric, dur ->
                                viewModel.createExperiment(title, hyp, metric, dur)
                            },
                            onAddObservation = { exp, note -> viewModel.addExperimentObservation(exp, note) },
                            onCompleteExperiment = { exp, conc, rat -> viewModel.completeExperiment(exp, conc, rat) },
                            onDeleteExperiment = { viewModel.deleteExperiment(it) },
                            onUpdateObservation = { exp, newJson -> viewModel.updateExperimentObservations(exp, newJson) },
                            onDeleteExperiments = { exps -> viewModel.deleteExperiments(exps) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.Achievements -> {
                        AchievementsScreen(
                            achievements = achievements,
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    is AppScreen.Notifications -> {
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                            onClearAll = { viewModel.clearNotifications() },
                            onTriggerMorning = { viewModel.triggerMorningReminder() },
                            onTriggerEvening = { viewModel.triggerEveningReminder() },
                            onTriggerEndOfDay = { viewModel.triggerEndOfDayReminder() },
                            onTriggerNudge = { viewModel.triggerIntradayNudge() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                }
            }
        }
    }
}

    // Home Quick Add Type Selection Modal (Displays 6 clean type selection cards)
    if (showQuickAddPicker) {
        QuickAddTypeSelectionSheet(
            onDismiss = { viewModel.closeQuickAddPicker() },
            onSelectTask = { viewModel.openAddTask() },
            onSelectGoal = { viewModel.openAddGoal() },
            onSelectSkill = { viewModel.openAddSkill() },
            onSelectResource = { viewModel.openAddResource() },
            onSelectHabit = { viewModel.openAddHabit() },
            onSelectActivity = { viewModel.openAddActivity() }
        )
    }

    // Section-specific Detailed Add Dialogs (Tasks, Goals, Skills, Activity, Habits)
    if (showAddTaskDialog) {
        DetailedAddTaskDialog(
            todayDate = viewModel.todayDate,
            goals = goals,
            skills = skills,
            onDismiss = { viewModel.closeAddTask() },
            onSaveTask = { title, desc, date, time, duration, priority, goalId, skillId, category ->
                viewModel.createTask(
                    title = title,
                    description = desc,
                    scheduledDate = date,
                    startTime = time,
                    priority = priority,
                    goalId = goalId,
                    skillId = skillId,
                    estimatedDurationMinutes = duration,
                    taskType = category
                )
            }
        )
    }

    if (showAddGoalDialog) {
        DetailedAddGoalDialog(
            todayDate = viewModel.todayDate,
            onDismiss = { viewModel.closeAddGoal() },
            onSaveGoal = { title, desc, category, type, targetDate ->
                viewModel.createGoal(
                    title = title,
                    description = desc,
                    category = category,
                    goalType = type,
                    parentGoalId = null,
                    targetDate = targetDate
                )
            }
        )
    }

    if (showAddSkillDialog) {
        DetailedAddSkillDialog(
            onDismiss = { viewModel.closeAddSkill() },
            onSaveSkill = { name, desc, category, targetLevel ->
                viewModel.createSkill(
                    name = name,
                    description = desc,
                    category = category,
                    targetLevel = targetLevel
                )
            }
        )
    }

    if (showAddResourceDialog) {
        com.example.ui.screens.resources.ResourceEditOrAddDialog(
            resource = null,
            goals = goals,
            skills = skills,
            onDismiss = { viewModel.closeAddResource() },
            onSave = { title, desc, type, url, goalId, skillId ->
                viewModel.createResource(title, desc, type, url, skillId, goalId)
                viewModel.closeAddResource()
            }
        )
    }

    if (showAddActivityDialog) {
        DetailedAddActivityDialog(
            todayDate = viewModel.todayDate,
            onDismiss = { viewModel.closeAddActivity() },
            onSaveActivity = { title, category, durationMins, energyLevel, notes ->
                viewModel.logCustomActivity(
                    title = title,
                    category = category,
                    durationMinutes = durationMins,
                    energyLevel = energyLevel,
                    notes = notes
                )
            }
        )
    }

    if (showAddHabitDialog) {
        DetailedAddHabitDialog(
            onDismiss = { viewModel.closeAddHabit() },
            onSaveHabit = { title, desc, cat, freq, days, emoji ->
                viewModel.createHabit(title, desc, cat, freq, days, emoji)
                viewModel.closeAddHabit()
            }
        )
    }

    // Quick Add Modal Sheet (Fallback/Direct)
    if (quickAddState != QuickAddType.NONE) {
        QuickAddSheet(
            initialType = quickAddState,
            goals = goals,
            skills = skills,
            todayDate = viewModel.todayDate,
            onDismiss = { viewModel.closeQuickAdd() },
            onCreateTask = { title, desc, date, time, priority, goalId, skillId ->
                viewModel.createTask(
                    title = title,
                    description = desc,
                    scheduledDate = date,
                    startTime = time,
                    priority = priority,
                    goalId = goalId,
                    skillId = skillId
                )
            },
            onCreateGoal = { title, desc, cat, type, parentId, date ->
                viewModel.createGoal(
                    title = title,
                    description = desc,
                    category = cat,
                    goalType = type,
                    parentGoalId = parentId,
                    targetDate = date
                )
            },
            onCreateSkill = { name, desc, cat, lvl ->
                viewModel.createSkill(name, desc, cat, lvl)
            },
            onCreateResource = { title, desc, type, url, goalId, skillId ->
                viewModel.createResource(title, desc, type, url, skillId, goalId)
            },
            onCreateEvent = { title, desc, date, start, end, loc ->
                viewModel.createEvent(title, desc, date, start, end, loc)
            },
            onCreateHabit = { title, desc, cat, freq, days, emoji ->
                viewModel.createHabit(title, desc, cat, freq, days, emoji)
            }
        )
    }

    // Global Search Modal Sheet
    if (isSearchOpen) {
        GlobalSearchSheet(
            query = searchQuery,
            onQueryChange = { viewModel.setSearchQuery(it) },
            tasks = tasks,
            goals = goals,
            skills = skills,
            resources = resources,
            events = events,
            onSelectGoal = { goalId -> viewModel.navigateTo(AppScreen.GoalDetail(goalId)) },
            onSelectSkill = { skillId -> viewModel.navigateTo(AppScreen.SkillDetail(skillId)) },
            onDismiss = { viewModel.closeSearch() }
        )
    }

    // AI Goal Breakdown Sheet
    if (showAiGoalSheet) {
        AiGoalBreakdownSheet(
            isLoading = isAiLoading,
            plan = aiGoalPlan,
            onGenerate = { vision, months, cat ->
                viewModel.requestAiGoalBreakdown(vision, months, cat)
            },
            onAccept = { plan, cat ->
                viewModel.acceptAiGoalPlan(plan, cat)
                showAiGoalSheet = false
            },
            onDismiss = {
                showAiGoalSheet = false
                viewModel.dismissAiGoalPlan()
            }
        )
    }

    // AI Daily Schedule Sheet
    if (aiDailyPlan.isNotEmpty()) {
        AiDailyScheduleSheet(
            schedule = aiDailyPlan,
            isLoading = isAiLoading,
            onDismiss = { viewModel.dismissAiDailyPlan() }
        )
    }
}

@Composable
private fun NavItemLabel(text: String) {
    Text(
        text = text,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.3).sp
        )
    )
}
