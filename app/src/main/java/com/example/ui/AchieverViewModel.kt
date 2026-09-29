package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.ThemeMode
import com.example.ai.AchieverAiService
import com.example.ai.AiCoachMessage
import com.example.ai.AiDailyScheduleItem
import com.example.ai.AiGoalPlan
import com.example.ai.AiSkillRoadmapItem
import com.example.data.local.AppDatabase
import com.example.data.model.AchievementEntity
import com.example.data.model.ActivityLogEntity
import com.example.data.model.ActivityType
import com.example.data.model.DailyReviewEntity
import com.example.data.model.EventEntity
import com.example.data.model.ExperimentEntity
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.HabitEntity
import com.example.data.model.NotificationItemEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.SkillActivityEntity
import com.example.data.model.SkillEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.UserEntity
import com.example.data.model.WeeklyReviewEntity
import com.example.data.repository.AchieverRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class AppScreen {
    object Dashboard : AppScreen()
    object Tasks : AppScreen()
    object Calendar : AppScreen()
    object Goals : AppScreen()
    data class GoalDetail(val goalId: String) : AppScreen()
    object Skills : AppScreen()
    data class SkillDetail(val skillId: String) : AppScreen()
    object Habits : AppScreen()
    data class HabitDetail(val habitId: String) : AppScreen()
    object AiCoach : AppScreen()
    object Experiments : AppScreen()
    object Achievements : AppScreen()
    object Notifications : AppScreen()
    object Resources : AppScreen()
    object Insights : AppScreen()
    object Reviews : AppScreen()
    object Profile : AppScreen()
    object Settings : AppScreen()
    data class Activity(val initialDate: String? = null) : AppScreen()
    data class FocusMode(
        val taskTitle: String = "React Practice",
        val goalTitle: String? = "Full Stack Developer",
        val durationMinutes: Int = 25
    ) : AppScreen()
}

enum class ActivityViewMode {
    DAY, WEEK, MONTH, YEAR
}

enum class QuickAddType {
    NONE, TASK, GOAL, SKILL, HABIT, RESOURCE, EVENT
}

data class DashboardMetrics(
    val todayCompletedCount: Int = 0,
    val todayTotalCount: Int = 0,
    val todayCompletionRate: Int = 0,
    val currentStreak: Int = 1,
    val activeGoalsCount: Int = 0,
    val avgGoalProgress: Int = 0,
    val overdueTasksCount: Int = 0
)

class AchieverViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = AchieverRepository(db.achieverDao())
    val aiService = AchieverAiService()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // ----------------- THEME PREFERENCE -----------------
    private val themePrefs = application.getSharedPreferences("achiever_theme_prefs", Context.MODE_PRIVATE)
    private val _themeMode = MutableStateFlow(
        when (themePrefs.getString("theme_mode", "SYSTEM")) {
            "LIGHT" -> ThemeMode.LIGHT
            "DARK" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        themePrefs.edit().putString("theme_mode", mode.name).apply()
    }

    // ----------------- USER SESSION -----------------
    private val appPrefs = application.getSharedPreferences("achiever_app_prefs", Context.MODE_PRIVATE)
    private val _currentUserId = MutableStateFlow("user_alex")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _isAuthenticated = MutableStateFlow(appPrefs.getBoolean("onboarding_completed", false))
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId.flatMapLatest { userId ->
        repository.getUserFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ----------------- NAVIGATION -----------------
    private val _screenStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Dashboard))
    val currentScreen: StateFlow<AppScreen> = _screenStack.map { it.lastOrNull() ?: AppScreen.Dashboard }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppScreen.Dashboard)

    fun navigateTo(screen: AppScreen) {
        val currentList = _screenStack.value.toMutableList()
        // Prevent duplicate consecutive screens
        if (currentList.lastOrNull() != screen) {
            currentList.add(screen)
            _screenStack.value = currentList
        }
    }

    fun navigateBack(): Boolean {
        val currentList = _screenStack.value.toMutableList()
        if (currentList.size > 1) {
            currentList.removeAt(currentList.lastIndex)
            _screenStack.value = currentList
            return true
        }
        return false
    }

    // ----------------- DATA FLOWS -----------------
    val goals: StateFlow<List<GoalEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getGoalsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getTasksFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<SkillEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getSkillsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val resources: StateFlow<List<ResourceEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getResourcesFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<EventEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getEventsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyReviews: StateFlow<List<DailyReviewEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getDailyReviewsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyReviews: StateFlow<List<WeeklyReviewEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getWeeklyReviewsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationItemEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getNotificationsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getHabitsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val experiments: StateFlow<List<ExperimentEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getExperimentsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getAchievementsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Coach Chat
    private val _aiCoachMessages = MutableStateFlow<List<AiCoachMessage>>(
        listOf(
            AiCoachMessage(
                sender = "COACH",
                text = "Welcome to Achiever Coach 🌱! How can I help support your natural growth today?",
                suggestedActions = listOf("Plan my day", "Break down my goal", "Build a skill roadmap", "Review my progress")
            )
        )
    )
    val aiCoachMessages: StateFlow<List<AiCoachMessage>> = _aiCoachMessages.asStateFlow()

    private val _isAiCoachTyping = MutableStateFlow(false)
    val isAiCoachTyping: StateFlow<Boolean> = _isAiCoachTyping.asStateFlow()

    val activityLogs: StateFlow<List<ActivityLogEntity>> = _currentUserId.flatMapLatest { userId ->
        repository.getActivityLogsFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Activity View State
    private val _activityViewMode = MutableStateFlow(ActivityViewMode.DAY)
    val activityViewMode: StateFlow<ActivityViewMode> = _activityViewMode.asStateFlow()

    private val _selectedActivityDate = MutableStateFlow("2026-09-21")
    val selectedActivityDate: StateFlow<String> = _selectedActivityDate.asStateFlow()

    private val _activitySearchQuery = MutableStateFlow("")
    val activitySearchQuery: StateFlow<String> = _activitySearchQuery.asStateFlow()

    private val _activityCategoryFilter = MutableStateFlow("All")
    val activityCategoryFilter: StateFlow<String> = _activityCategoryFilter.asStateFlow()

    private val _activityStatusFilter = MutableStateFlow("All")
    val activityStatusFilter: StateFlow<String> = _activityStatusFilter.asStateFlow()

    private val _selectedActivityDetail = MutableStateFlow<ActivityLogEntity?>(null)
    val selectedActivityDetail: StateFlow<ActivityLogEntity?> = _selectedActivityDetail.asStateFlow()

    // AI Historical QA
    private val _aiHistoricalAnswer = MutableStateFlow<String?>(null)
    val aiHistoricalAnswer: StateFlow<String?> = _aiHistoricalAnswer.asStateFlow()

    private val _isAiHistoryLoading = MutableStateFlow(false)
    val isAiHistoryLoading: StateFlow<Boolean> = _isAiHistoryLoading.asStateFlow()

    // Filtered / Derived Flows
    val todayDate: String get() = repository.todayDateString()

    val todayTasks: StateFlow<List<TaskEntity>> = combine(tasks, _currentUserId) { taskList, _ ->
        val today = todayDate
        taskList.filter { it.scheduledDate == today }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val overdueTasks: StateFlow<List<TaskEntity>> = combine(tasks, _currentUserId) { taskList, _ ->
        val today = todayDate
        taskList.filter {
            (it.status == TaskStatus.OVERDUE.name) ||
                    (it.scheduledDate < today && it.status != TaskStatus.COMPLETED.name && it.status != TaskStatus.CANCELLED.name)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(todayTasks, goals, overdueTasks, currentUser) { tTasks, gList, oTasks, user ->
        val eligibleTasks = tTasks.filter { it.status != TaskStatus.CANCELLED.name }
        val completedCount = eligibleTasks.count { it.status == TaskStatus.COMPLETED.name }
        val totalCount = eligibleTasks.size
        val rate = if (totalCount > 0) (completedCount * 100) / totalCount else 0

        val avgGoal = if (gList.isNotEmpty()) gList.sumOf { it.manualProgress ?: 50 } / gList.size else 0

        DashboardMetrics(
            todayCompletedCount = completedCount,
            todayTotalCount = totalCount,
            todayCompletionRate = rate,
            currentStreak = user?.currentStreak ?: 1,
            activeGoalsCount = gList.size,
            avgGoalProgress = avgGoal,
            overdueTasksCount = oTasks.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    // ----------------- UI DIALOGS / SHEETS -----------------
    private val _quickAddState = MutableStateFlow(QuickAddType.NONE)
    val quickAddState: StateFlow<QuickAddType> = _quickAddState.asStateFlow()

    private val _showQuickAddPicker = MutableStateFlow(false)
    val showQuickAddPicker: StateFlow<Boolean> = _showQuickAddPicker.asStateFlow()

    fun openQuickAddPicker() {
        _showQuickAddPicker.value = true
    }

    fun closeQuickAddPicker() {
        _showQuickAddPicker.value = false
    }

    // Section-specific add dialog triggers
    private val _showAddTaskDialog = MutableStateFlow(false)
    val showAddTaskDialog: StateFlow<Boolean> = _showAddTaskDialog.asStateFlow()

    private val _showAddGoalDialog = MutableStateFlow(false)
    val showAddGoalDialog: StateFlow<Boolean> = _showAddGoalDialog.asStateFlow()

    private val _showAddSkillDialog = MutableStateFlow(false)
    val showAddSkillDialog: StateFlow<Boolean> = _showAddSkillDialog.asStateFlow()

    private val _showAddResourceDialog = MutableStateFlow(false)
    val showAddResourceDialog: StateFlow<Boolean> = _showAddResourceDialog.asStateFlow()

    private val _showAddHabitDialog = MutableStateFlow(false)
    val showAddHabitDialog: StateFlow<Boolean> = _showAddHabitDialog.asStateFlow()

    private val _showAddActivityDialog = MutableStateFlow(false)
    val showAddActivityDialog: StateFlow<Boolean> = _showAddActivityDialog.asStateFlow()

    fun openAddTask() {
        _showQuickAddPicker.value = false
        navigateTo(AppScreen.Tasks)
        _showAddTaskDialog.value = true
    }
    fun closeAddTask() { _showAddTaskDialog.value = false }

    fun openAddGoal() {
        _showQuickAddPicker.value = false
        navigateTo(AppScreen.Goals)
        _showAddGoalDialog.value = true
    }
    fun closeAddGoal() { _showAddGoalDialog.value = false }

    fun openAddSkill() {
        _showQuickAddPicker.value = false
        navigateTo(AppScreen.Skills)
        _showAddSkillDialog.value = true
    }
    fun closeAddSkill() { _showAddSkillDialog.value = false }

    fun openAddResource() {
        _showQuickAddPicker.value = false
        navigateTo(AppScreen.Resources)
        _showAddResourceDialog.value = true
    }
    fun closeAddResource() { _showAddResourceDialog.value = false }

    fun openAddHabit() {
        _showQuickAddPicker.value = false
        navigateTo(AppScreen.Habits)
        _showAddHabitDialog.value = true
    }
    fun closeAddHabit() { _showAddHabitDialog.value = false }

    fun openAddActivity() {
        _showQuickAddPicker.value = false
        navigateTo(AppScreen.Activity())
        _showAddActivityDialog.value = true
    }
    fun closeAddActivity() { _showAddActivityDialog.value = false }

    fun openQuickAdd(type: QuickAddType) {
        _quickAddState.value = type
    }

    fun closeQuickAdd() {
        _quickAddState.value = QuickAddType.NONE
    }

    // Global Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    fun openSearch() { _isSearchOpen.value = true }
    fun closeSearch() {
        _isSearchOpen.value = false
        _searchQuery.value = ""
    }
    fun setSearchQuery(query: String) { _searchQuery.value = query }

    // AI Features States
    private val _aiGoalPlan = MutableStateFlow<AiGoalPlan?>(null)
    val aiGoalPlan: StateFlow<AiGoalPlan?> = _aiGoalPlan.asStateFlow()

    private val _aiDailyPlan = MutableStateFlow<List<AiDailyScheduleItem>>(emptyList())
    val aiDailyPlan: StateFlow<List<AiDailyScheduleItem>> = _aiDailyPlan.asStateFlow()

    private val _aiSkillRoadmap = MutableStateFlow<List<AiSkillRoadmapItem>>(emptyList())
    val aiSkillRoadmap: StateFlow<List<AiSkillRoadmapItem>> = _aiSkillRoadmap.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    init {
        // Initial setup for fresh application start (no demo data)
        viewModelScope.launch {
            val user = repository.getUser(_currentUserId.value)
            if (user == null) {
                val newUser = UserEntity(
                    id = _currentUserId.value,
                    name = "My Profile",
                    email = "user@achiever.app",
                    dateOfBirth = "",
                    timezone = "",
                    isOnboarded = false,
                    focusAreas = "",
                    currentStreak = 0
                )
                repository.insertOrUpdateUser(newUser)
            }
        }
    }

    // ----------------- ACTIVITY ACTIONS -----------------
    fun setActivityViewMode(mode: ActivityViewMode) { _activityViewMode.value = mode }
    fun setSelectedActivityDate(date: String) { _selectedActivityDate.value = date }
    fun setActivitySearchQuery(query: String) { _activitySearchQuery.value = query }
    fun setActivityCategoryFilter(filter: String) { _activityCategoryFilter.value = filter }
    fun setActivityStatusFilter(filter: String) { _activityStatusFilter.value = filter }
    fun selectActivityDetail(log: ActivityLogEntity?) { _selectedActivityDetail.value = log }

    fun askAiHistoricalQuestion(question: String) {
        viewModelScope.launch {
            _isAiHistoryLoading.value = true
            try {
                val allLogs = repository.getAllActivityLogs(_currentUserId.value)
                val answer = aiService.answerHistoricalQuestion(question, todayDate, allLogs)
                _aiHistoricalAnswer.value = answer
            } finally {
                _isAiHistoryLoading.value = false
            }
        }
    }

    fun dismissAiHistoricalAnswer() {
        _aiHistoricalAnswer.value = null
    }

    fun logFocusSessionCompleted(taskTitle: String, goalTitle: String?, durationMinutes: Int) {
        viewModelScope.launch {
            repository.logActivity(
                userId = _currentUserId.value,
                activityType = ActivityType.FOCUS_SESSION_COMPLETED,
                entityType = "FOCUS",
                title = "Focus: $taskTitle",
                description = "Timed focus session completed ($durationMinutes minutes)",
                duration = durationMinutes,
                status = "COMPLETED",
                relatedTaskTitle = taskTitle,
                relatedGoalTitle = goalTitle,
                relatedFocusSessionTitle = taskTitle
            )
        }
    }

    // ----------------- AUTHENTICATION -----------------
    fun signIn(email: String, name: String = "Achiever User") {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _currentUserId.value = existing.id
            } else {
                val newId = UUID.randomUUID().toString()
                val user = UserEntity(
                    id = newId,
                    name = name.ifBlank { email.substringBefore("@") },
                    email = email,
                    isOnboarded = true,
                    currentStreak = 1
                )
                repository.insertOrUpdateUser(user)
                _currentUserId.value = newId
            }
            _isAuthenticated.value = true
            appPrefs.edit().putBoolean("onboarding_completed", true).apply()
        }
    }

    fun completeOnboarding(name: String, focusAreas: List<String>, firstGoalTitle: String, targetDate: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value
            val user = repository.getUser(userId) ?: UserEntity(id = userId, name = name, email = "user@achiever.app")
            val updatedUser = user.copy(
                name = name,
                focusAreas = focusAreas.joinToString(","),
                isOnboarded = true
            )
            repository.insertOrUpdateUser(updatedUser)

            if (firstGoalTitle.isNotBlank()) {
                val goal = GoalEntity(
                    userId = userId,
                    title = firstGoalTitle,
                    category = focusAreas.firstOrNull() ?: "Career",
                    goalType = GoalType.ANNUAL.name,
                    startDate = todayDate,
                    targetDate = targetDate.ifBlank { "2027-12-31" }
                )
                repository.insertGoal(goal)
            }
            _isAuthenticated.value = true
            appPrefs.edit().putBoolean("onboarding_completed", true).apply()
        }
    }

    fun signOut() {
        _isAuthenticated.value = false
        appPrefs.edit().putBoolean("onboarding_completed", false).apply()
    }

    fun updateUserProfile(name: String, email: String, visionStatement: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value
            val user = repository.getUser(userId)
            if (user != null) {
                val updated = user.copy(
                    name = name.trim(),
                    email = email.trim(),
                    focusAreas = visionStatement.trim(),
                    updatedAt = System.currentTimeMillis()
                )
                repository.insertOrUpdateUser(updated)
            }
        }
    }

    // ----------------- TASK ACTIONS -----------------
    fun toggleTaskComplete(task: TaskEntity, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task, completed)
            if (completed) {
                repository.updateStreak(_currentUserId.value)
            }
        }
    }

    fun setTaskStatus(task: TaskEntity, status: TaskStatus) {
        viewModelScope.launch {
            repository.setTaskStatus(task, status)
            if (status == TaskStatus.COMPLETED) {
                repository.updateStreak(_currentUserId.value)
            }
        }
    }

    fun rescheduleTask(task: TaskEntity, newDate: String) {
        viewModelScope.launch {
            repository.rescheduleTask(task, newDate)
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun createTask(
        title: String,
        description: String = "",
        scheduledDate: String = todayDate,
        startTime: String? = null,
        endTime: String? = null,
        priority: TaskPriority = TaskPriority.MEDIUM,
        goalId: String? = null,
        skillId: String? = null,
        estimatedDurationMinutes: Int = 30,
        recurrence: String = "NONE",
        notes: String = "",
        taskType: String = "Deep Work"
    ) {
        viewModelScope.launch {
            val task = TaskEntity(
                userId = _currentUserId.value,
                title = title.trim(),
                description = description.trim(),
                scheduledDate = scheduledDate,
                startTime = startTime,
                endTime = endTime,
                priority = priority.name,
                status = TaskStatus.NOT_STARTED.name,
                goalId = goalId,
                skillId = skillId,
                estimatedDurationMinutes = estimatedDurationMinutes,
                recurrence = recurrence,
                notes = notes,
                taskType = taskType
            )
            repository.insertTask(task)
            closeQuickAdd()
            closeAddTask()
        }
    }

    fun logCustomActivity(
        title: String,
        category: String,
        durationMinutes: Int,
        energyLevel: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.logActivity(
                userId = _currentUserId.value,
                activityType = ActivityType.FOCUS_SESSION_COMPLETED,
                entityType = "ACTIVITY",
                title = title.trim(),
                description = "Logged $durationMinutes min $category activity (Energy: $energyLevel/5)",
                duration = durationMinutes,
                status = "COMPLETED",
                notes = notes.trim()
            )
            closeAddActivity()
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun deleteTasks(tasksList: List<TaskEntity>) {
        viewModelScope.launch {
            tasksList.forEach { repository.deleteTask(it) }
        }
    }

    fun createEvent(
        title: String,
        description: String = "",
        date: String = todayDate,
        startTime: String = "",
        endTime: String = "",
        category: String = "Meeting"
    ) {
        viewModelScope.launch {
            val event = EventEntity(
                userId = _currentUserId.value,
                title = title.trim(),
                description = description.trim(),
                date = date,
                startTime = startTime,
                endTime = endTime,
                category = category
            )
            repository.insertEvent(event)
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }

    fun deleteEvents(eventsList: List<EventEntity>) {
        viewModelScope.launch {
            eventsList.forEach { repository.deleteEvent(it) }
        }
    }

    // ----------------- GOAL ACTIONS -----------------
    fun createGoal(
        title: String,
        description: String = "",
        category: String = "Career",
        goalType: GoalType = GoalType.ANNUAL,
        parentGoalId: String? = null,
        startDate: String = todayDate,
        targetDate: String = ""
    ) {
        viewModelScope.launch {
            val goal = GoalEntity(
                userId = _currentUserId.value,
                parentGoalId = parentGoalId,
                title = title.trim(),
                description = description.trim(),
                category = category,
                goalType = goalType.name,
                startDate = startDate,
                targetDate = targetDate,
                status = "IN_PROGRESS",
                manualProgress = 0
            )
            repository.insertGoal(goal)
            closeQuickAdd()
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.updateGoal(goal)
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    // ----------------- SKILL ACTIONS -----------------
    fun createSkill(
        name: String,
        description: String = "",
        category: String = "Technical",
        currentLevel: String = "Beginner",
        targetLevel: String = "Advanced"
    ) {
        viewModelScope.launch {
            val skill = SkillEntity(
                userId = _currentUserId.value,
                name = name.trim(),
                description = description.trim(),
                category = category,
                currentLevel = currentLevel,
                targetLevel = targetLevel,
                progress = 0,
                startDate = todayDate
            )
            repository.insertSkill(skill)
            closeQuickAdd()
        }
    }

    fun deleteSkill(skill: SkillEntity) {
        viewModelScope.launch {
            repository.deleteSkill(skill)
        }
    }

    fun updateSkill(skill: SkillEntity) {
        viewModelScope.launch {
            repository.updateSkill(skill)
        }
    }

    private fun parseDurationMinutes(durationStr: String): Int {
        val lower = durationStr.lowercase()
        return when {
            lower.contains("min") -> lower.filter { it.isDigit() }.toIntOrNull() ?: 30
            lower.contains("hour") || lower.contains("hr") -> {
                val num = lower.filter { it.isDigit() || it == '.' }.toIntOrNull() ?: 1
                num * 60
            }
            else -> 30
        }
    }

    fun addSkillActivity(skillId: String, title: String, activityType: String = "PRACTICE", estimatedDuration: String = "1 hour") {
        viewModelScope.launch {
            val activity = SkillActivityEntity(
                skillId = skillId,
                title = title.trim(),
                activityType = activityType,
                status = "TODO",
                progress = 0,
                estimatedDuration = estimatedDuration
            )
            repository.insertSkillActivity(activity)

            // Auto-create associated task for today's schedule
            val skill = repository.getSkillById(skillId)
            val skillName = skill?.name ?: "Skill"

            val task = TaskEntity(
                userId = _currentUserId.value,
                title = "${title.trim()} ($skillName)",
                description = "Skill Learning Activity ($activityType) - $estimatedDuration",
                scheduledDate = todayDate,
                priority = TaskPriority.MEDIUM.name,
                status = TaskStatus.NOT_STARTED.name,
                skillId = skillId,
                estimatedDurationMinutes = parseDurationMinutes(estimatedDuration),
                taskType = "Skill Practice"
            )
            repository.insertTask(task)
        }
    }

    fun toggleSkillActivity(activity: SkillActivityEntity, isCompleted: Boolean) {
        viewModelScope.launch {
            val newStatus = if (isCompleted) "COMPLETED" else "TODO"
            val newProgress = if (isCompleted) 100 else 0
            val updated = activity.copy(status = newStatus, progress = newProgress, updatedAt = System.currentTimeMillis())
            repository.updateSkillActivity(updated)
        }
    }

    fun deleteSkillActivity(activity: SkillActivityEntity) {
        viewModelScope.launch {
            repository.deleteSkillActivity(activity)
        }
    }

    fun updateSkillActivity(activity: SkillActivityEntity, title: String, activityType: String, estimatedDuration: String) {
        viewModelScope.launch {
            val updated = activity.copy(
                title = title.trim(),
                activityType = activityType,
                estimatedDuration = estimatedDuration,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateSkillActivity(updated)
        }
    }

    // ----------------- RESOURCE ACTIONS -----------------
    fun createResource(
        title: String,
        description: String = "",
        resourceType: String = "WEBSITE",
        url: String = "",
        skillId: String? = null,
        goalId: String? = null
    ) {
        viewModelScope.launch {
            val resource = ResourceEntity(
                userId = _currentUserId.value,
                skillId = skillId,
                goalId = goalId,
                title = title.trim(),
                description = description.trim(),
                resourceType = resourceType,
                url = url.trim()
            )
            repository.insertResource(resource)
            closeQuickAdd()
        }
    }

    fun toggleResourceCompleted(resource: ResourceEntity) {
        viewModelScope.launch {
            val updated = resource.copy(isCompleted = !resource.isCompleted, updatedAt = System.currentTimeMillis())
            repository.updateResource(updated)
        }
    }

    fun deleteResource(resource: ResourceEntity) {
        viewModelScope.launch {
            repository.deleteResource(resource)
        }
    }

    fun updateResource(resource: ResourceEntity) {
        viewModelScope.launch {
            repository.updateResource(resource)
        }
    }

    // ----------------- EVENT ACTIONS -----------------
    fun createEvent(
        title: String,
        description: String = "",
        date: String = todayDate,
        startTime: String = "10:00",
        endTime: String = "11:00",
        location: String = "",
        category: String = "Meeting"
    ) {
        viewModelScope.launch {
            val event = EventEntity(
                userId = _currentUserId.value,
                title = title.trim(),
                description = description.trim(),
                date = date,
                startTime = startTime,
                endTime = endTime,
                location = location.trim(),
                category = category
            )
            repository.insertEvent(event)
            closeQuickAdd()
        }
    }

    // ----------------- REVIEW ACTIONS -----------------
    fun submitDailyReview(whatWentWell: String, whatWasDifficult: String, tomorrowNotes: String) {
        viewModelScope.launch {
            val metrics = dashboardMetrics.value
            val review = DailyReviewEntity(
                userId = _currentUserId.value,
                date = todayDate,
                whatWentWell = whatWentWell.trim(),
                whatWasDifficult = whatWasDifficult.trim(),
                tomorrowNotes = tomorrowNotes.trim(),
                completionRate = metrics.todayCompletionRate,
                tasksCompleted = metrics.todayCompletedCount,
                totalTasks = metrics.todayTotalCount
            )
            repository.insertDailyReview(review)
            repository.updateStreak(_currentUserId.value)
        }
    }

    fun submitWeeklyReview(reflection: String) {
        viewModelScope.launch {
            val allT = tasks.value
            val eligible = allT.filter { it.status != TaskStatus.CANCELLED.name }
            val completed = eligible.count { it.status == TaskStatus.COMPLETED.name }
            val rate = if (eligible.isNotEmpty()) (completed * 100) / eligible.size else 0

            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            val weekStart = dateFormat.format(cal.time)
            cal.add(Calendar.DAY_OF_WEEK, 6)
            val weekEnd = dateFormat.format(cal.time)

            val review = WeeklyReviewEntity(
                userId = _currentUserId.value,
                weekStart = weekStart,
                weekEnd = weekEnd,
                reflection = reflection.trim(),
                tasksCompleted = completed,
                totalTasks = eligible.size,
                completionRate = rate
            )
            repository.insertWeeklyReview(review)
        }
    }

    // ----------------- AI ACTIONS -----------------
    fun requestAiGoalBreakdown(vision: String, months: Int, category: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                val plan = aiService.generateGoalBreakdown(vision, months, category)
                _aiGoalPlan.value = plan
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun acceptAiGoalPlan(plan: AiGoalPlan, category: String) {
        viewModelScope.launch {
            val userId = _currentUserId.value
            // 1. Life Goal
            val lifeGoalId = UUID.randomUUID().toString()
            val lifeGoal = GoalEntity(
                id = lifeGoalId,
                userId = userId,
                title = plan.lifeGoalTitle,
                description = plan.rationale,
                category = category,
                goalType = GoalType.LIFE.name,
                startDate = todayDate,
                targetDate = "2028-12-31"
            )
            repository.insertGoal(lifeGoal)

            // 2. Annual Goal
            val annualGoalId = UUID.randomUUID().toString()
            val annualGoal = GoalEntity(
                id = annualGoalId,
                userId = userId,
                parentGoalId = lifeGoalId,
                title = plan.annualGoalTitle,
                category = category,
                goalType = GoalType.ANNUAL.name,
                startDate = todayDate,
                targetDate = "2026-12-31"
            )
            repository.insertGoal(annualGoal)

            // 3. First monthly milestone as child
            val monthlyGoalId = UUID.randomUUID().toString()
            val firstMonthly = plan.monthlyMilestones.firstOrNull() ?: "Foundation Milestone"
            val monthlyGoal = GoalEntity(
                id = monthlyGoalId,
                userId = userId,
                parentGoalId = annualGoalId,
                title = firstMonthly,
                category = category,
                goalType = GoalType.MONTHLY.name,
                startDate = todayDate,
                targetDate = "2026-10-31"
            )
            repository.insertGoal(monthlyGoal)

            // 4. Create approved daily tasks
            val newTasks = plan.suggestedDailyTasks.mapIndexed { index, taskTitle ->
                TaskEntity(
                    userId = userId,
                    goalId = monthlyGoalId,
                    title = taskTitle,
                    priority = if (index == 0) TaskPriority.HIGH.name else TaskPriority.MEDIUM.name,
                    scheduledDate = todayDate,
                    estimatedDurationMinutes = 45
                )
            }
            repository.insertTasks(newTasks)

            _aiGoalPlan.value = null
        }
    }

    fun dismissAiGoalPlan() {
        _aiGoalPlan.value = null
    }

    fun requestAiDailySchedule() {
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                val schedule = aiService.generateDailyPlan(todayTasks.value, overdueTasks.value, goals.value)
                _aiDailyPlan.value = schedule
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun dismissAiDailyPlan() {
        _aiDailyPlan.value = emptyList()
    }

    fun requestAiSkillRoadmap(skillName: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                val roadmap = aiService.generateSkillRoadmap(skillName)
                _aiSkillRoadmap.value = roadmap
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun acceptAiSkillRoadmap(skillId: String, items: List<AiSkillRoadmapItem>) {
        viewModelScope.launch {
            val skill = repository.getSkillById(skillId)
            val skillName = skill?.name ?: "Skill"

            val activities = items.map { item ->
                SkillActivityEntity(
                    skillId = skillId,
                    title = item.stepTitle,
                    description = item.description,
                    activityType = item.activityType,
                    status = "TODO",
                    progress = 0,
                    estimatedDuration = "${item.estimatedHours} hours"
                )
            }
            repository.insertSkillActivities(activities)

            items.forEach { item ->
                val task = TaskEntity(
                    userId = _currentUserId.value,
                    title = "${item.stepTitle} ($skillName)",
                    description = item.description,
                    scheduledDate = todayDate,
                    priority = TaskPriority.MEDIUM.name,
                    status = TaskStatus.NOT_STARTED.name,
                    skillId = skillId,
                    estimatedDurationMinutes = item.estimatedHours * 60,
                    taskType = "Skill Practice"
                )
                repository.insertTask(task)
            }

            _aiSkillRoadmap.value = emptyList()
        }
    }

    fun dismissAiSkillRoadmap() {
        _aiSkillRoadmap.value = emptyList()
    }

    // ----------------- AI COACH -----------------
    fun sendAiCoachMessage(prompt: String) {
        val userMsg = AiCoachMessage(sender = "USER", text = prompt)
        _aiCoachMessages.value = _aiCoachMessages.value + userMsg
        viewModelScope.launch {
            _isAiCoachTyping.value = true
            val response = aiService.respondToCoachPrompt(
                userPrompt = prompt,
                todayTasks = todayTasks.value,
                activeGoals = goals.value,
                skills = skills.value,
                recentActivities = activityLogs.value
            )
            _aiCoachMessages.value = _aiCoachMessages.value + response
            _isAiCoachTyping.value = false
        }
    }

    fun openAiCoach(initialPrompt: String? = null) {
        navigateTo(AppScreen.AiCoach)
        if (!initialPrompt.isNullOrBlank()) {
            sendAiCoachMessage(initialPrompt)
        }
    }

    // ----------------- HABITS -----------------
    fun createHabit(
        title: String,
        desc: String = "",
        category: String = "Health",
        frequency: String = "DAILY",
        targetDays: Int = 7,
        emoji: String = "🌱"
    ) {
        viewModelScope.launch {
            val habit = HabitEntity(
                userId = _currentUserId.value,
                title = title,
                description = desc,
                category = category,
                frequency = frequency,
                targetDaysPerWeek = targetDays,
                iconEmoji = emoji
            )
            repository.insertHabit(habit)
        }
    }

    fun toggleHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.toggleHabit(habit, todayDate)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit)
        }
    }

    // ----------------- EXPERIMENTS -----------------
    fun createExperiment(
        title: String,
        hypothesis: String,
        metric: String,
        durationDays: Int = 14
    ) {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            val start = dateFormat.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, durationDays)
            val end = dateFormat.format(cal.time)
            val exp = ExperimentEntity(
                userId = _currentUserId.value,
                title = title,
                hypothesis = hypothesis,
                metricToObserve = metric,
                durationDays = durationDays,
                startDate = start,
                endDate = end
            )
            repository.insertExperiment(exp)
        }
    }

    fun addExperimentObservation(experiment: ExperimentEntity, note: String) {
        viewModelScope.launch {
            repository.addObservation(experiment, note)
        }
    }

    fun completeExperiment(experiment: ExperimentEntity, conclusion: String, rating: Int) {
        viewModelScope.launch {
            repository.completeExperiment(experiment, conclusion, rating)
        }
    }

    fun deleteExperiment(experiment: ExperimentEntity) {
        viewModelScope.launch {
            repository.deleteExperiment(experiment)
        }
    }

    fun updateExperimentObservations(experiment: ExperimentEntity, newObservationsJson: String) {
        viewModelScope.launch {
            val updated = experiment.copy(observationsJson = newObservationsJson)
            repository.updateExperiment(updated)
        }
    }

    fun deleteExperiments(experiments: List<ExperimentEntity>) {
        viewModelScope.launch {
            experiments.forEach { repository.deleteExperiment(it) }
        }
    }

    // ----------------- NOTIFICATIONS -----------------
    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead(_currentUserId.value)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications(_currentUserId.value)
        }
    }

    fun triggerReminder(type: String, title: String, message: String) {
        viewModelScope.launch {
            repository.insertNotification(
                NotificationItemEntity(
                    userId = _currentUserId.value,
                    type = type,
                    title = title,
                    message = message,
                    scheduledAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun triggerMorningReminder() {
        triggerReminder(
            type = "MORNING",
            title = "☀️ Morning Hustle Kick-off",
            message = "Start your hustle! Review today's priorities, lock in your daily goals, and step into greatness."
        )
    }

    fun triggerEveningReminder() {
        triggerReminder(
            type = "EVENING",
            title = "🌙 Evening Task Completion Alert",
            message = "Evening check-in: Review your pending tasks and complete remaining action items before tonight."
        )
    }

    fun triggerEndOfDayReminder() {
        triggerReminder(
            type = "PLANNING",
            title = "📝 End of Day Planning & Review",
            message = "Plan tomorrow's task list and write your daily reflection to maintain unstoppable momentum."
        )
    }

    fun triggerIntradayNudge() {
        triggerReminder(
            type = "NUDGE",
            title = "⚡ Intraday Focus Nudge",
            message = "Stay on track! Check your task queue, take a breath, and complete your active focus blocks."
        )
    }

    // ----------------- DEMO / DATA MANAGEMENT -----------------
    fun resetDemoData() {
        viewModelScope.launch {
            repository.seedDemoData(_currentUserId.value)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData(_currentUserId.value)
        }
    }

    fun deleteGoals(goals: List<GoalEntity>) {
        viewModelScope.launch {
            goals.forEach { repository.deleteGoal(it) }
        }
    }

    fun deleteHabits(habits: List<HabitEntity>) {
        viewModelScope.launch {
            habits.forEach { repository.deleteHabit(it) }
        }
    }

    fun deleteSkills(skills: List<SkillEntity>) {
        viewModelScope.launch {
            skills.forEach { repository.deleteSkill(it) }
        }
    }

    fun deleteResources(resources: List<ResourceEntity>) {
        viewModelScope.launch {
            resources.forEach { repository.deleteResource(it) }
        }
    }

    fun deleteSkillActivities(activities: List<SkillActivityEntity>) {
        viewModelScope.launch {
            activities.forEach { repository.deleteSkillActivity(it) }
        }
    }

    fun deleteActivityLogs(logs: List<ActivityLogEntity>) {
        viewModelScope.launch {
            logs.forEach { repository.deleteActivityLog(it) }
        }
    }
}
