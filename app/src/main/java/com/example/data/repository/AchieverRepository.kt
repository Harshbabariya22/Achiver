package com.example.data.repository

import com.example.data.local.AchieverDao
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
import com.example.data.model.SkillLevel
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.UserEntity
import com.example.data.model.WeeklyReviewEntity
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class AchieverRepository(private val dao: AchieverDao) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun todayDateString(): String = dateFormat.format(Date())

    // ----------------- USER -----------------
    fun getUserFlow(userId: String): Flow<UserEntity?> = dao.getUserFlow(userId)
    suspend fun getUser(userId: String): UserEntity? = dao.getUser(userId)
    suspend fun getUserByEmail(email: String): UserEntity? = dao.getUserByEmail(email)
    suspend fun insertOrUpdateUser(user: UserEntity) = dao.insertUser(user)

    // ----------------- ACTIVITY LOGS -----------------
    fun getActivityLogsFlow(userId: String): Flow<List<ActivityLogEntity>> = dao.getActivityLogsFlow(userId)
    fun getActivityLogsForDateFlow(userId: String, date: String): Flow<List<ActivityLogEntity>> = dao.getActivityLogsForDateFlow(userId, date)
    suspend fun getActivityLogsForDate(userId: String, date: String): List<ActivityLogEntity> = dao.getActivityLogsForDate(userId, date)
    fun getActivityLogsForMonthFlow(userId: String, year: Int, month: Int): Flow<List<ActivityLogEntity>> = dao.getActivityLogsForMonthFlow(userId, year, month)
    suspend fun getActivityLogsForMonth(userId: String, year: Int, month: Int): List<ActivityLogEntity> = dao.getActivityLogsForMonth(userId, year, month)
    fun getActivityLogsForYearFlow(userId: String, year: Int): Flow<List<ActivityLogEntity>> = dao.getActivityLogsForYearFlow(userId, year)
    fun searchActivityLogsFlow(userId: String, query: String): Flow<List<ActivityLogEntity>> = dao.searchActivityLogsFlow(userId, query)
    suspend fun getAllActivityLogs(userId: String): List<ActivityLogEntity> = dao.getAllActivityLogs(userId)
    suspend fun insertActivityLog(log: ActivityLogEntity) = dao.insertActivityLog(log)
    suspend fun insertActivityLogs(logs: List<ActivityLogEntity>) = dao.insertActivityLogs(logs)
    suspend fun deleteActivityLog(log: ActivityLogEntity) = dao.deleteActivityLog(log)

    suspend fun logActivity(
        userId: String,
        activityType: ActivityType,
        entityId: String = "",
        entityType: String = "",
        title: String,
        description: String = "",
        timestamp: Long = System.currentTimeMillis(),
        date: String? = null,
        timeFormatted: String? = null,
        duration: Int = 0,
        status: String = "COMPLETED",
        relatedTaskTitle: String? = null,
        relatedGoalTitle: String? = null,
        relatedSkillTitle: String? = null,
        relatedHabitTitle: String? = null,
        relatedFocusSessionTitle: String? = null,
        notes: String = "",
        metadata: String = "{}"
    ) {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val actualDate = date ?: dateFormat.format(cal.time)
        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        val actualTime = timeFormatted ?: timeFormat.format(cal.time)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)

        val log = ActivityLogEntity(
            userId = userId,
            activityType = activityType.name,
            entityId = entityId,
            entityType = entityType,
            title = title,
            description = description,
            timestamp = timestamp,
            date = actualDate,
            timeFormatted = actualTime,
            year = year,
            month = month,
            week = week,
            dayOfWeek = dayOfWeek,
            duration = duration,
            status = status,
            relatedTaskTitle = relatedTaskTitle,
            relatedGoalTitle = relatedGoalTitle,
            relatedSkillTitle = relatedSkillTitle,
            relatedHabitTitle = relatedHabitTitle,
            relatedFocusSessionTitle = relatedFocusSessionTitle,
            notes = notes,
            metadata = metadata,
            createdAt = System.currentTimeMillis()
        )
        dao.insertActivityLog(log)
    }

    // ----------------- GOALS -----------------
    fun getGoalsFlow(userId: String): Flow<List<GoalEntity>> = dao.getGoalsFlow(userId)
    suspend fun getGoalById(userId: String, goalId: String): GoalEntity? = dao.getGoalById(userId, goalId)
    fun getChildGoalsFlow(parentId: String): Flow<List<GoalEntity>> = dao.getChildGoalsFlow(parentId)
    suspend fun insertGoal(goal: GoalEntity) {
        dao.insertGoal(goal)
        logActivity(
            userId = goal.userId,
            activityType = ActivityType.GOAL_CREATED,
            entityId = goal.id,
            entityType = "GOAL",
            title = goal.title,
            description = goal.description,
            status = "CREATED",
            relatedGoalTitle = goal.title
        )
    }
    suspend fun updateGoal(goal: GoalEntity) {
        dao.updateGoal(goal)
        val isCompleted = goal.status == "COMPLETED" || (goal.manualProgress ?: 0) >= 100
        val actType = if (isCompleted) ActivityType.GOAL_COMPLETED else ActivityType.GOAL_UPDATED
        val statusStr = if (isCompleted) "COMPLETED" else "UPDATED"
        logActivity(
            userId = goal.userId,
            activityType = actType,
            entityId = goal.id,
            entityType = "GOAL",
            title = goal.title,
            description = if (isCompleted) "Goal reached 100% completion" else "Progress updated to ${goal.progress}%",
            status = statusStr,
            relatedGoalTitle = goal.title
        )
    }
    suspend fun deleteGoal(goal: GoalEntity) = dao.deleteGoal(goal)

    suspend fun calculateGoalProgress(userId: String, goalId: String): Int {
        val linkedTasks = dao.getTasksForGoal(userId, goalId)
        val childGoals = dao.getChildGoals(goalId)

        if (linkedTasks.isEmpty() && childGoals.isEmpty()) {
            val goal = dao.getGoalById(userId, goalId)
            return goal?.manualProgress ?: 0
        }

        var totalWeight = 0
        var totalCompleted = 0

        if (linkedTasks.isNotEmpty()) {
            val eligibleTasks = linkedTasks.filter { it.status != TaskStatus.CANCELLED.name }
            if (eligibleTasks.isNotEmpty()) {
                val completedCount = eligibleTasks.count { it.status == TaskStatus.COMPLETED.name }
                val taskPercentage = (completedCount * 100) / eligibleTasks.size
                totalWeight += 1
                totalCompleted += taskPercentage
            }
        }

        if (childGoals.isNotEmpty()) {
            val childAverages = childGoals.map { calculateGoalProgress(userId, it.id) }
            val avg = childAverages.sum() / childGoals.size
            totalWeight += 1
            totalCompleted += avg
        }

        return if (totalWeight > 0) totalCompleted / totalWeight else 0
    }

    // ----------------- TASKS -----------------
    fun getTasksFlow(userId: String): Flow<List<TaskEntity>> = dao.getTasksFlow(userId)
    fun getTasksForDateFlow(userId: String, date: String): Flow<List<TaskEntity>> = dao.getTasksForDateFlow(userId, date)
    fun getTasksForGoalFlow(userId: String, goalId: String): Flow<List<TaskEntity>> = dao.getTasksForGoalFlow(userId, goalId)
    fun getTasksForSkillFlow(userId: String, skillId: String): Flow<List<TaskEntity>> = dao.getTasksForSkillFlow(userId, skillId)
    suspend fun insertTask(task: TaskEntity) {
        dao.insertTask(task)
        val goalTitle = task.goalId?.let { dao.getGoalById(task.userId, it)?.title }
        val skillTitle = task.skillId?.let { dao.getSkillById(it)?.name }
        logActivity(
            userId = task.userId,
            activityType = ActivityType.TASK_CREATED,
            entityId = task.id,
            entityType = "TASK",
            title = task.title,
            description = task.description,
            date = task.scheduledDate,
            timeFormatted = task.startTime,
            duration = task.estimatedDurationMinutes,
            status = "CREATED",
            relatedTaskTitle = task.title,
            relatedGoalTitle = goalTitle,
            relatedSkillTitle = skillTitle,
            notes = task.notes
        )
    }
    suspend fun insertTasks(tasks: List<TaskEntity>) = dao.insertTasks(tasks)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    suspend fun toggleTaskCompletion(task: TaskEntity, isCompleted: Boolean) {
        val newStatus = if (isCompleted) TaskStatus.COMPLETED.name else TaskStatus.NOT_STARTED.name
        val completedAt = if (isCompleted) System.currentTimeMillis() else null
        val updated = task.copy(status = newStatus, completedAt = completedAt, updatedAt = System.currentTimeMillis())
        dao.updateTask(updated)

        // If connected to a skill, update skill progress
        task.skillId?.let { recalculateSkillProgress(it) }

        val goalTitle = task.goalId?.let { dao.getGoalById(task.userId, it)?.title }
        val skillTitle = task.skillId?.let { dao.getSkillById(it)?.name }

        if (isCompleted) {
            logActivity(
                userId = task.userId,
                activityType = ActivityType.TASK_COMPLETED,
                entityId = task.id,
                entityType = "TASK",
                title = task.title,
                description = task.description,
                date = todayDateString(),
                duration = task.estimatedDurationMinutes,
                status = "COMPLETED",
                relatedTaskTitle = task.title,
                relatedGoalTitle = goalTitle,
                relatedSkillTitle = skillTitle,
                notes = task.notes
            )
        } else {
            logActivity(
                userId = task.userId,
                activityType = ActivityType.TASK_UPDATED,
                entityId = task.id,
                entityType = "TASK",
                title = task.title,
                description = "Marked as not completed",
                date = todayDateString(),
                status = "UPDATED",
                relatedTaskTitle = task.title,
                relatedGoalTitle = goalTitle,
                relatedSkillTitle = skillTitle
            )
        }
    }

    suspend fun setTaskStatus(task: TaskEntity, status: TaskStatus) {
        val completedAt = if (status == TaskStatus.COMPLETED) System.currentTimeMillis() else null
        val updated = task.copy(status = status.name, completedAt = completedAt, updatedAt = System.currentTimeMillis())
        dao.updateTask(updated)
        task.skillId?.let { recalculateSkillProgress(it) }

        val goalTitle = task.goalId?.let { dao.getGoalById(task.userId, it)?.title }
        val skillTitle = task.skillId?.let { dao.getSkillById(it)?.name }

        val actType = when (status) {
            TaskStatus.COMPLETED -> ActivityType.TASK_COMPLETED
            TaskStatus.SKIPPED -> ActivityType.TASK_SKIPPED
            TaskStatus.OVERDUE -> ActivityType.TASK_OVERDUE
            else -> ActivityType.TASK_UPDATED
        }
        val statusStr = when (status) {
            TaskStatus.COMPLETED -> "COMPLETED"
            TaskStatus.SKIPPED -> "SKIPPED"
            TaskStatus.OVERDUE -> "OVERDUE"
            else -> "UPDATED"
        }
        logActivity(
            userId = task.userId,
            activityType = actType,
            entityId = task.id,
            entityType = "TASK",
            title = task.title,
            description = task.description,
            date = task.scheduledDate,
            duration = if (status == TaskStatus.SKIPPED) 0 else task.estimatedDurationMinutes,
            status = statusStr,
            relatedTaskTitle = task.title,
            relatedGoalTitle = goalTitle,
            relatedSkillTitle = skillTitle,
            notes = if (status == TaskStatus.SKIPPED) "Skipped by user" else task.notes
        )
    }

    suspend fun rescheduleTask(task: TaskEntity, newDate: String) {
        val oldDate = task.scheduledDate
        val updated = task.copy(
            scheduledDate = newDate,
            status = TaskStatus.NOT_STARTED.name,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateTask(updated)

        val goalTitle = task.goalId?.let { dao.getGoalById(task.userId, it)?.title }
        val skillTitle = task.skillId?.let { dao.getSkillById(it)?.name }

        logActivity(
            userId = task.userId,
            activityType = ActivityType.TASK_RESCHEDULED,
            entityId = task.id,
            entityType = "TASK",
            title = task.title,
            description = "Rescheduled from $oldDate to $newDate",
            date = todayDateString(),
            duration = task.estimatedDurationMinutes,
            status = "RESCHEDULED",
            relatedTaskTitle = task.title,
            relatedGoalTitle = goalTitle,
            relatedSkillTitle = skillTitle,
            notes = "Rescheduled from $oldDate to $newDate"
        )
    }

    // ----------------- SKILLS -----------------
    fun getSkillsFlow(userId: String): Flow<List<SkillEntity>> = dao.getSkillsFlow(userId)
    suspend fun getSkillById(skillId: String): SkillEntity? = dao.getSkillById(skillId)
    suspend fun insertSkill(skill: SkillEntity) {
        dao.insertSkill(skill)
        logActivity(
            userId = skill.userId,
            activityType = ActivityType.SKILL_CREATED,
            entityId = skill.id,
            entityType = "SKILL",
            title = skill.name,
            description = skill.description,
            status = "CREATED",
            relatedSkillTitle = skill.name
        )
    }
    suspend fun updateSkill(skill: SkillEntity) = dao.updateSkill(skill)
    suspend fun deleteSkill(skill: SkillEntity) = dao.deleteSkill(skill)

    // ----------------- SKILL ACTIVITIES -----------------
    fun getSkillActivitiesFlow(skillId: String): Flow<List<SkillActivityEntity>> = dao.getSkillActivitiesFlow(skillId)
    suspend fun insertSkillActivity(activity: SkillActivityEntity) {
        dao.insertSkillActivity(activity)
        recalculateSkillProgress(activity.skillId)
        val skill = dao.getSkillById(activity.skillId)
        if (activity.status == "COMPLETED") {
            skill?.let { s ->
                logActivity(
                    userId = s.userId,
                    activityType = ActivityType.SKILL_ACTIVITY_COMPLETED,
                    entityId = activity.id,
                    entityType = "SKILL_ACTIVITY",
                    title = activity.title,
                    description = activity.description,
                    status = "COMPLETED",
                    relatedSkillTitle = s.name,
                    notes = "Estimated duration: ${activity.estimatedDuration}"
                )
            }
        }
    }
    suspend fun insertSkillActivities(activities: List<SkillActivityEntity>) {
        dao.insertSkillActivities(activities)
        if (activities.isNotEmpty()) {
            recalculateSkillProgress(activities.first().skillId)
        }
    }
    suspend fun updateSkillActivity(activity: SkillActivityEntity) {
        dao.updateSkillActivity(activity)
        recalculateSkillProgress(activity.skillId)
        val skill = dao.getSkillById(activity.skillId)
        if (activity.status == "COMPLETED" && skill != null) {
            logActivity(
                userId = skill.userId,
                activityType = ActivityType.SKILL_ACTIVITY_COMPLETED,
                entityId = activity.id,
                entityType = "SKILL_ACTIVITY",
                title = activity.title,
                description = activity.description,
                status = "COMPLETED",
                relatedSkillTitle = skill.name,
                notes = "Estimated duration: ${activity.estimatedDuration}"
            )
        }
    }
    suspend fun deleteSkillActivity(activity: SkillActivityEntity) {
        dao.deleteSkillActivity(activity)
        recalculateSkillProgress(activity.skillId)
    }

    suspend fun recalculateSkillProgress(skillId: String) {
        val activities = dao.getSkillActivities(skillId)
        val skill = dao.getSkillById(skillId) ?: return
        if (activities.isEmpty()) return

        val completedActivities = activities.count { it.status == "COMPLETED" }
        val newProgress = (completedActivities * 100) / activities.size
        val updatedSkill = skill.copy(
            progress = newProgress,
            status = if (newProgress >= 100) "MASTERED" else "IN_PROGRESS",
            updatedAt = System.currentTimeMillis()
        )
        dao.updateSkill(updatedSkill)
        if (newProgress >= 100) {
            logActivity(
                userId = skill.userId,
                activityType = ActivityType.SKILL_MILESTONE_COMPLETED,
                entityId = skill.id,
                entityType = "SKILL",
                title = "${skill.name} Mastered",
                description = "Completed all learning milestones and reached 100% progress!",
                status = "COMPLETED",
                relatedSkillTitle = skill.name
            )
        }
    }

    // ----------------- RESOURCES -----------------
    fun getResourcesFlow(userId: String): Flow<List<ResourceEntity>> = dao.getResourcesFlow(userId)
    fun getResourcesForSkillFlow(skillId: String): Flow<List<ResourceEntity>> = dao.getResourcesForSkillFlow(skillId)
    fun getResourcesForGoalFlow(goalId: String): Flow<List<ResourceEntity>> = dao.getResourcesForGoalFlow(goalId)
    suspend fun insertResource(resource: ResourceEntity) {
        dao.insertResource(resource)
        val goalTitle = resource.goalId?.let { dao.getGoalById(resource.userId, it)?.title }
        val skillTitle = resource.skillId?.let { dao.getSkillById(it)?.name }
        logActivity(
            userId = resource.userId,
            activityType = ActivityType.RESOURCE_ADDED,
            entityId = resource.id,
            entityType = "RESOURCE",
            title = resource.title,
            description = resource.description,
            status = "CREATED",
            relatedGoalTitle = goalTitle,
            relatedSkillTitle = skillTitle,
            notes = resource.url
        )
    }
    suspend fun updateResource(resource: ResourceEntity) {
        dao.updateResource(resource)
        if (resource.isCompleted) {
            val goalTitle = resource.goalId?.let { dao.getGoalById(resource.userId, it)?.title }
            val skillTitle = resource.skillId?.let { dao.getSkillById(it)?.name }
            logActivity(
                userId = resource.userId,
                activityType = ActivityType.RESOURCE_COMPLETED,
                entityId = resource.id,
                entityType = "RESOURCE",
                title = resource.title,
                description = "Completed resource studying",
                status = "COMPLETED",
                relatedGoalTitle = goalTitle,
                relatedSkillTitle = skillTitle,
                notes = resource.url
            )
        }
    }
    suspend fun deleteResource(resource: ResourceEntity) = dao.deleteResource(resource)

    // ----------------- EVENTS -----------------
    fun getEventsFlow(userId: String): Flow<List<EventEntity>> = dao.getEventsFlow(userId)
    fun getEventsForDateFlow(userId: String, date: String): Flow<List<EventEntity>> = dao.getEventsForDateFlow(userId, date)
    suspend fun insertEvent(event: EventEntity) = dao.insertEvent(event)
    suspend fun updateEvent(event: EventEntity) = dao.updateEvent(event)
    suspend fun deleteEvent(event: EventEntity) = dao.deleteEvent(event)

    // ----------------- REVIEWS -----------------
    fun getDailyReviewsFlow(userId: String): Flow<List<DailyReviewEntity>> = dao.getDailyReviewsFlow(userId)
    suspend fun getDailyReviewForDate(userId: String, date: String): DailyReviewEntity? = dao.getDailyReviewForDate(userId, date)
    suspend fun insertDailyReview(review: DailyReviewEntity) {
        dao.insertDailyReview(review)
        logActivity(
            userId = review.userId,
            activityType = ActivityType.DAILY_REVIEW_COMPLETED,
            entityId = review.id,
            entityType = "REVIEW",
            title = "Daily Evening Reflection",
            description = "What went well: ${review.whatWentWell.take(60)}",
            date = review.date,
            duration = 15,
            status = "COMPLETED",
            notes = "Completed ${review.tasksCompleted} of ${review.totalTasks} tasks (${review.completionRate}%)"
        )
    }

    fun getWeeklyReviewsFlow(userId: String): Flow<List<WeeklyReviewEntity>> = dao.getWeeklyReviewsFlow(userId)
    suspend fun insertWeeklyReview(review: WeeklyReviewEntity) {
        dao.insertWeeklyReview(review)
        logActivity(
            userId = review.userId,
            activityType = ActivityType.WEEKLY_REVIEW_COMPLETED,
            entityId = review.id,
            entityType = "REVIEW",
            title = "Weekly Retrospective & Growth Synthesis",
            description = review.reflection.take(80),
            date = review.weekEnd,
            duration = 30,
            status = "COMPLETED",
            notes = "Week ${review.weekStart} to ${review.weekEnd}: ${review.tasksCompleted}/${review.totalTasks} completed (${review.completionRate}%)"
        )
    }

    // ----------------- NOTIFICATIONS -----------------
    fun getNotificationsFlow(userId: String): Flow<List<NotificationItemEntity>> = dao.getNotificationsFlow(userId)
    suspend fun insertNotification(notification: NotificationItemEntity) = dao.insertNotification(notification)
    suspend fun markAllNotificationsRead(userId: String) = dao.markAllNotificationsRead(userId)
    suspend fun clearNotifications(userId: String) = dao.clearNotifications(userId)

    // ----------------- STREAK CALCULATION -----------------
    suspend fun updateStreak(userId: String) {
        val user = dao.getUser(userId) ?: return
        val today = todayDateString()
        if (user.lastActiveDate == today) return // already counted for today

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = dateFormat.format(cal.time)

        val yesterdayTasks = dao.getTasksForDate(userId, yesterday)
        val completedYesterday = yesterdayTasks.any { it.status == TaskStatus.COMPLETED.name }

        val newStreak = if (user.lastActiveDate == yesterday || completedYesterday) {
            user.currentStreak + 1
        } else {
            1
        }

        dao.updateUser(
            user.copy(
                currentStreak = newStreak,
                lastActiveDate = today,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // ----------------- DEMO DATA SEEDING -----------------
    suspend fun seedDemoData(userId: String) {
        // Clear previous data for this user
        dao.deleteAllGoalsForUser(userId)
        dao.deleteAllTasksForUser(userId)
        dao.deleteAllSkillsForUser(userId)
        dao.deleteAllResourcesForUser(userId)
        dao.deleteAllEventsForUser(userId)
        dao.deleteAllActivityLogsForUser(userId)

        val today = todayDateString()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrow = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -2)
        val yesterday = dateFormat.format(cal.time)

        // 1. Life Vision & Goals Hierarchy
        val lifeGoalId = UUID.randomUUID().toString()
        val annualGoalId = UUID.randomUUID().toString()
        val monthlyGoalId = UUID.randomUUID().toString()
        val weeklyGoalId = UUID.randomUUID().toString()

        val lifeGoal = GoalEntity(
            id = lifeGoalId,
            userId = userId,
            title = "Become a Senior Full Stack Software Architect",
            description = "Master modern web, mobile and cloud architectures to build high impact products.",
            category = "Career",
            goalType = GoalType.LIFE.name,
            startDate = "2026-01-01",
            targetDate = "2028-12-31",
            status = "IN_PROGRESS"
        )
        dao.insertGoal(lifeGoal)

        val annualGoal = GoalEntity(
            id = annualGoalId,
            userId = userId,
            parentGoalId = lifeGoalId,
            title = "Master Full Stack Modern Engineering",
            description = "Build 3 end-to-end production applications and master Kotlin Compose & React.",
            category = "Education",
            goalType = GoalType.ANNUAL.name,
            startDate = "2026-01-01",
            targetDate = "2026-12-31",
            status = "IN_PROGRESS"
        )
        dao.insertGoal(annualGoal)

        val monthlyGoal = GoalEntity(
            id = monthlyGoalId,
            userId = userId,
            parentGoalId = annualGoalId,
            title = "Master Reactive State & Jetpack Compose",
            description = "Complete hands-on projects, study architecture patterns and state flows.",
            category = "Education",
            goalType = GoalType.MONTHLY.name,
            startDate = today,
            targetDate = "2026-10-31",
            status = "IN_PROGRESS"
        )
        dao.insertGoal(monthlyGoal)

        val weeklyGoal = GoalEntity(
            id = weeklyGoalId,
            userId = userId,
            parentGoalId = monthlyGoalId,
            title = "Complete Achiever MVP & Core Data Flow",
            description = "Implement Room database, dashboard, and daily review routines.",
            category = "Career",
            goalType = GoalType.WEEKLY.name,
            startDate = today,
            targetDate = tomorrow,
            status = "IN_PROGRESS"
        )
        dao.insertGoal(weeklyGoal)

        // Health Goal
        val healthGoalId = UUID.randomUUID().toString()
        dao.insertGoal(
            GoalEntity(
                id = healthGoalId,
                userId = userId,
                title = "Peak Physical Energy & Endurance",
                description = "Consistent strength training 4x/week and daily morning movement.",
                category = "Health",
                goalType = GoalType.ANNUAL.name,
                startDate = "2026-01-01",
                targetDate = "2026-12-31",
                status = "IN_PROGRESS"
            )
        )

        // 2. Skills & Activities
        val reactSkillId = UUID.randomUUID().toString()
        val composeSkillId = UUID.randomUUID().toString()
        val sysArchSkillId = UUID.randomUUID().toString()

        dao.insertSkill(
            SkillEntity(
                id = composeSkillId,
                userId = userId,
                name = "Jetpack Compose & Kotlin",
                description = "Modern declarative UI, M3 theming, coroutines, and Room state flow.",
                category = "Technical",
                currentLevel = SkillLevel.INTERMEDIATE.name,
                targetLevel = SkillLevel.EXPERT.name,
                progress = 75,
                startDate = "2026-02-01",
                targetDate = "2026-11-30"
            )
        )

        dao.insertSkill(
            SkillEntity(
                id = reactSkillId,
                userId = userId,
                name = "React & TypeScript",
                description = "Modern component hooks, state machines, and Next.js fullstack ecosystem.",
                category = "Technical",
                currentLevel = SkillLevel.INTERMEDIATE.name,
                targetLevel = SkillLevel.EXPERT.name,
                progress = 60,
                startDate = "2026-01-15",
                targetDate = "2026-10-15"
            )
        )

        dao.insertSkill(
            SkillEntity(
                id = sysArchSkillId,
                userId = userId,
                name = "System Architecture & DB Design",
                description = "High scale relational data models, caching, indexes, and offline sync.",
                category = "Engineering",
                currentLevel = SkillLevel.ELEMENTARY.name,
                targetLevel = SkillLevel.ADVANCED.name,
                progress = 40,
                startDate = "2026-03-01",
                targetDate = "2026-12-31"
            )
        )

        // Skill Activities
        dao.insertSkillActivities(
            listOf(
                SkillActivityEntity(
                    skillId = composeSkillId,
                    title = "Compose State & Recomposition Deep Dive",
                    activityType = "READING",
                    status = "COMPLETED",
                    progress = 100,
                    estimatedDuration = "45 mins"
                ),
                SkillActivityEntity(
                    skillId = composeSkillId,
                    title = "Build Custom Navigation Stack & BackHandler",
                    activityType = "PROJECT",
                    status = "COMPLETED",
                    progress = 100,
                    estimatedDuration = "2 hours"
                ),
                SkillActivityEntity(
                    skillId = composeSkillId,
                    title = "Room Coroutines Flow Reactive Streaming",
                    activityType = "PRACTICE",
                    status = "COMPLETED",
                    progress = 100,
                    estimatedDuration = "1.5 hours"
                ),
                SkillActivityEntity(
                    skillId = composeSkillId,
                    title = "Advanced Canvas Drawing for Custom Charts",
                    activityType = "EXERCISE",
                    status = "TODO",
                    progress = 0,
                    estimatedDuration = "1 hour"
                )
            )
        )

        // 3. Resources
        val resource1Id = UUID.randomUUID().toString()
        dao.insertResource(
            ResourceEntity(
                id = resource1Id,
                userId = userId,
                skillId = composeSkillId,
                goalId = monthlyGoalId,
                title = "Android Jetpack Compose Documentation & M3 Guidelines",
                description = "Official guidelines for Material 3 design tokens, accessibility, and window insets.",
                resourceType = "WEBSITE",
                url = "https://developer.android.com/jetpack/compose"
            )
        )

        dao.insertResource(
            ResourceEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                skillId = reactSkillId,
                goalId = annualGoalId,
                title = "Full Stack Architecture Playbook.pdf",
                description = "Comprehensive guide to microservices, database partitioning, and REST/GraphQL patterns.",
                resourceType = "PDF",
                url = "https://example.com/architecture-playbook.pdf"
            )
        )

        dao.insertResource(
            ResourceEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                skillId = sysArchSkillId,
                goalId = lifeGoalId,
                title = "Designing Data-Intensive Applications",
                description = "Martin Kleppmann's masterwork on storage engines, replication, and distributed consensus.",
                resourceType = "BOOK",
                url = "https://dataintensive.net"
            )
        )

        // 4. Tasks (Today, Yesterday, Upcoming)
        val demoTasks = listOf(
            TaskEntity(
                userId = userId,
                goalId = weeklyGoalId,
                skillId = composeSkillId,
                title = "Study Compose M3 Adaptive Navigation",
                description = "Review responsive layouts for compact, medium, and expanded window sizes.",
                priority = TaskPriority.HIGH.name,
                status = TaskStatus.COMPLETED.name,
                scheduledDate = today,
                startTime = "08:30",
                endTime = "09:30",
                estimatedDurationMinutes = 60,
                completedAt = System.currentTimeMillis() - 7200000,
                notes = "Implemented navigation rail for large screens."
            ),
            TaskEntity(
                userId = userId,
                goalId = weeklyGoalId,
                skillId = composeSkillId,
                title = "Implement Achiever Dashboard KPI Cards",
                description = "Build completion rate, goal progress rings, and streak metrics.",
                priority = TaskPriority.URGENT.name,
                status = TaskStatus.COMPLETED.name,
                scheduledDate = today,
                startTime = "10:00",
                endTime = "11:30",
                estimatedDurationMinutes = 90,
                completedAt = System.currentTimeMillis() - 3600000
            ),
            TaskEntity(
                userId = userId,
                goalId = healthGoalId,
                title = "Gym Session - Core & Strength Conditioning",
                description = "45 minutes high intensity bodyweight & resistance workout.",
                priority = TaskPriority.HIGH.name,
                status = TaskStatus.IN_PROGRESS.name,
                scheduledDate = today,
                startTime = "17:30",
                endTime = "18:30",
                estimatedDurationMinutes = 60
            ),
            TaskEntity(
                userId = userId,
                goalId = lifeGoalId,
                title = "Read 20 pages: Designing Data-Intensive Applications",
                description = "Chapter 4 on Encoding and Evolution of schemas.",
                priority = TaskPriority.MEDIUM.name,
                status = TaskStatus.NOT_STARTED.name,
                scheduledDate = today,
                startTime = "20:00",
                endTime = "20:45",
                estimatedDurationMinutes = 45,
                recurrence = "DAILY"
            ),
            TaskEntity(
                userId = userId,
                title = "Conduct Achiever Daily Reflection & Review",
                description = "Log what went well, challenges faced, and set top 3 priorities for tomorrow.",
                priority = TaskPriority.MEDIUM.name,
                status = TaskStatus.NOT_STARTED.name,
                scheduledDate = today,
                startTime = "21:30",
                endTime = "21:45",
                estimatedDurationMinutes = 15,
                recurrence = "DAILY"
            ),
            // Yesterday's task (demonstrating missed/overdue behavior handling)
            TaskEntity(
                userId = userId,
                goalId = annualGoalId,
                title = "Weekly Financial Review & Budget Update",
                description = "Review bank statement and budget allocation.",
                priority = TaskPriority.LOW.name,
                status = TaskStatus.OVERDUE.name,
                scheduledDate = yesterday,
                startTime = "19:00",
                endTime = "19:30",
                estimatedDurationMinutes = 30
            ),
            // Tomorrow's task
            TaskEntity(
                userId = userId,
                goalId = monthlyGoalId,
                skillId = composeSkillId,
                title = "Connect Room Database with ViewModel StateFlow",
                description = "Wire repository to UI with reactive Flow collection.",
                priority = TaskPriority.HIGH.name,
                status = TaskStatus.NOT_STARTED.name,
                scheduledDate = tomorrow,
                startTime = "09:00",
                endTime = "11:00",
                estimatedDurationMinutes = 120
            )
        )
        dao.insertTasks(demoTasks)

        // 5. Events
        dao.insertEvent(
            EventEntity(
                userId = userId,
                title = "Sprint Architecture Review Sync",
                description = "Review system diagram with lead engineers.",
                date = today,
                startTime = "14:00",
                endTime = "15:00",
                location = "Google Meet",
                reminderMinutes = 10,
                category = "Work"
            )
        )
        dao.insertEvent(
            EventEntity(
                userId = userId,
                title = "Fitness Training & Gym",
                description = "Strength & cardio routine.",
                date = today,
                startTime = "17:30",
                endTime = "18:30",
                location = "Athletic Club",
                reminderMinutes = 15,
                category = "Health"
            )
        )

        // 6. Notifications
        dao.insertNotification(
            NotificationItemEntity(
                userId = userId,
                type = "TASK",
                title = "Upcoming Task: Gym Session",
                message = "Scheduled for 5:30 PM. Stay consistent with your physical endurance goal!"
            )
        )
        dao.insertNotification(
            NotificationItemEntity(
                userId = userId,
                type = "STREAK",
                title = "7-Day Streak Active! 🔥",
                message = "You have maintained momentum 7 days in a row. Great discipline!"
            )
        )

        // 7. HISTORICAL ACTIVITY LOGS
        // Seeded with the exact dates and events specified in user requirements
        val demoActivityLogs = listOf(
            // --- September 21, 2026 (User Request Exact Timeline) ---
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Read 20 Pages",
                description = "Designing Data-Intensive Applications Chapter 3",
                timestamp = parseDateTime("2026-09-21", "07:00"),
                date = "2026-09-21",
                timeFormatted = "7:00 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 2, // Monday
                duration = 30,
                status = "COMPLETED",
                relatedTaskTitle = "Read 20 Pages",
                relatedGoalTitle = "Become a Senior Full Stack Software Architect",
                notes = "Focused study on storage engines"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "React Lesson",
                description = "Mastering Custom Hooks & Render Optimization",
                timestamp = parseDateTime("2026-09-21", "09:00"),
                date = "2026-09-21",
                timeFormatted = "9:00 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 2,
                duration = 45,
                status = "COMPLETED",
                relatedTaskTitle = "React Lesson",
                relatedSkillTitle = "React & TypeScript",
                notes = "Completed lesson with code exercises"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Complete React Project",
                description = "Built real-time dashboard module with typed components",
                timestamp = parseDateTime("2026-09-21", "10:47"),
                date = "2026-09-21",
                timeFormatted = "10:47 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 2,
                duration = 67,
                status = "COMPLETED",
                relatedTaskTitle = "Complete React Project",
                relatedGoalTitle = "Master Full Stack Modern Engineering",
                relatedSkillTitle = "React & TypeScript",
                notes = "Successfully passed all unit and snapshot tests"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.ACHIEVEMENT_UNLOCKED.name,
                entityType = "ACHIEVEMENT",
                title = "7-Day Consistency Master",
                description = "Maintained continuous daily execution for 7 days",
                timestamp = parseDateTime("2026-09-21", "11:00"),
                date = "2026-09-21",
                timeFormatted = "11:00 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 2,
                duration = 0,
                status = "COMPLETED",
                notes = "Milestone achievement unlocked"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_SKIPPED.name,
                entityType = "TASK",
                title = "Exercise",
                description = "Scheduled physical conditioning workout",
                timestamp = parseDateTime("2026-09-21", "18:30"),
                date = "2026-09-21",
                timeFormatted = "6:30 PM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 2,
                duration = 0,
                status = "SKIPPED",
                relatedTaskTitle = "Exercise",
                relatedGoalTitle = "Peak Physical Energy & Endurance",
                notes = "Skipped - active rest day recommended after marathon coding session"
            ),

            // --- Additional React activities for search demonstration ---
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "React Lesson",
                description = "Concurrent mode and Server Components",
                timestamp = parseDateTime("2026-09-27", "09:00"),
                date = "2026-09-27",
                timeFormatted = "9:00 AM",
                year = 2026,
                month = 9,
                week = 40,
                dayOfWeek = 1,
                duration = 45,
                status = "COMPLETED",
                relatedSkillTitle = "React & TypeScript"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "React Practice",
                description = "Hands on state transition exercises",
                timestamp = parseDateTime("2026-09-24", "14:00"),
                date = "2026-09-24",
                timeFormatted = "2:00 PM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 5,
                duration = 60,
                status = "COMPLETED",
                relatedSkillTitle = "React & TypeScript"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "React Project",
                description = "State machine flow implementation",
                timestamp = parseDateTime("2026-09-20", "11:00"),
                date = "2026-09-20",
                timeFormatted = "11:00 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 1,
                duration = 90,
                status = "COMPLETED",
                relatedGoalTitle = "Full Stack Developer",
                relatedSkillTitle = "React & TypeScript"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_SKIPPED.name,
                entityType = "TASK",
                title = "React Lesson",
                description = "React Native fundamentals intro",
                timestamp = parseDateTime("2026-09-18", "15:00"),
                date = "2026-09-18",
                timeFormatted = "3:00 PM",
                year = 2026,
                month = 9,
                week = 38,
                dayOfWeek = 6,
                duration = 0,
                status = "SKIPPED",
                relatedSkillTitle = "React & TypeScript",
                notes = "Skipped"
            ),

            // --- September 26, 2026 (Today) ---
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.HABIT_COMPLETED.name,
                entityType = "HABIT",
                title = "Morning Sunlight & Hydration",
                description = "Early outdoor walk and 500ml water",
                timestamp = parseDateTime("2026-09-26", "07:30"),
                date = "2026-09-26",
                timeFormatted = "7:30 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 7,
                duration = 20,
                status = "COMPLETED",
                relatedHabitTitle = "Daily Morning Movement"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Study Compose M3 Adaptive Navigation",
                description = "Review responsive layouts for compact, medium, and expanded window sizes.",
                timestamp = parseDateTime("2026-09-26", "08:30"),
                date = "2026-09-26",
                timeFormatted = "8:30 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 7,
                duration = 60,
                status = "COMPLETED",
                relatedTaskTitle = "Study Compose M3 Adaptive Navigation",
                relatedSkillTitle = "Jetpack Compose & Kotlin",
                notes = "Implemented navigation rail for large screens."
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Implement Achiever Dashboard KPI Cards",
                description = "Build completion rate, goal progress rings, and streak metrics.",
                timestamp = parseDateTime("2026-09-26", "10:00"),
                date = "2026-09-26",
                timeFormatted = "10:00 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 7,
                duration = 90,
                status = "COMPLETED",
                relatedTaskTitle = "Implement Achiever Dashboard KPI Cards",
                relatedGoalTitle = "Complete Achiever MVP & Core Data Flow"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.FOCUS_SESSION_COMPLETED.name,
                entityType = "FOCUS",
                title = "Deep Focus: M3 Architecture Design",
                description = "Timed distraction-free focus block",
                timestamp = parseDateTime("2026-09-26", "11:45"),
                date = "2026-09-26",
                timeFormatted = "11:45 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 7,
                duration = 25,
                status = "COMPLETED",
                relatedFocusSessionTitle = "Architecture Design"
            ),

            // --- September 25, 2026 (Yesterday) ---
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Compose Coroutines Flow Mastery",
                description = "Reactive stream emission and cold/hot flows",
                timestamp = parseDateTime("2026-09-25", "09:00"),
                date = "2026-09-25",
                timeFormatted = "9:00 AM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 6,
                duration = 60,
                status = "COMPLETED",
                relatedSkillTitle = "Jetpack Compose & Kotlin"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Full Stack API Integration",
                description = "Ktor client endpoints setup",
                timestamp = parseDateTime("2026-09-25", "14:00"),
                date = "2026-09-25",
                timeFormatted = "2:00 PM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 6,
                duration = 75,
                status = "COMPLETED",
                relatedGoalTitle = "Master Full Stack Modern Engineering"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_RESCHEDULED.name,
                entityType = "TASK",
                title = "Weekly Financial Review & Budget Update",
                description = "Rescheduled to upcoming weekend",
                timestamp = parseDateTime("2026-09-25", "19:00"),
                date = "2026-09-25",
                timeFormatted = "7:00 PM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 6,
                duration = 30,
                status = "RESCHEDULED",
                notes = "Rescheduled to allow deep work time"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.DAILY_REVIEW_COMPLETED.name,
                entityType = "REVIEW",
                title = "Daily Evening Reflection",
                description = "Great focus on state flows. Needed earlier rest.",
                timestamp = parseDateTime("2026-09-25", "21:30"),
                date = "2026-09-25",
                timeFormatted = "9:30 PM",
                year = 2026,
                month = 9,
                week = 39,
                dayOfWeek = 6,
                duration = 15,
                status = "COMPLETED",
                notes = "80% completion rate reached"
            ),

            // --- Last Monday (September 14, 2026) ---
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "React Architecture Workshop",
                description = "Micro-frontend modular architecture review",
                timestamp = parseDateTime("2026-09-14", "09:00"),
                date = "2026-09-14",
                timeFormatted = "9:00 AM",
                year = 2026,
                month = 9,
                week = 38,
                dayOfWeek = 2,
                duration = 90,
                status = "COMPLETED",
                relatedGoalTitle = "Master Full Stack Modern Engineering",
                relatedSkillTitle = "React & TypeScript"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "System Database Schema Design",
                description = "Relational schema indexing & migrations plan",
                timestamp = parseDateTime("2026-09-14", "14:30"),
                date = "2026-09-14",
                timeFormatted = "2:30 PM",
                year = 2026,
                month = 9,
                week = 38,
                dayOfWeek = 2,
                duration = 60,
                status = "COMPLETED",
                relatedSkillTitle = "System Architecture & DB Design"
            ),

            // --- Earlier month: January 2026 (For Year View & "How many tasks in January?") ---
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Setup Development Environment",
                description = "Installed Android Studio, Kotlin 2.0 & node tooling",
                timestamp = parseDateTime("2026-01-12", "10:00"),
                date = "2026-01-12",
                timeFormatted = "10:00 AM",
                year = 2026,
                month = 1,
                week = 3,
                dayOfWeek = 2,
                duration = 60,
                status = "COMPLETED",
                relatedGoalTitle = "Master Full Stack Modern Engineering"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Kotlin Fundamentals Crash Course",
                description = "Coroutines, sealed interfaces, and inline value classes",
                timestamp = parseDateTime("2026-01-18", "14:00"),
                date = "2026-01-18",
                timeFormatted = "2:00 PM",
                year = 2026,
                month = 1,
                week = 4,
                dayOfWeek = 1,
                duration = 120,
                status = "COMPLETED",
                relatedSkillTitle = "Jetpack Compose & Kotlin"
            ),
            ActivityLogEntity(
                userId = userId,
                activityType = ActivityType.TASK_COMPLETED.name,
                entityType = "TASK",
                title = "Complete January Milestone Project",
                description = "Shipped first native Compose interactive demo",
                timestamp = parseDateTime("2026-01-25", "16:00"),
                date = "2026-01-25",
                timeFormatted = "4:00 PM",
                year = 2026,
                month = 1,
                week = 5,
                dayOfWeek = 1,
                duration = 90,
                status = "COMPLETED",
                relatedGoalTitle = "Master Full Stack Modern Engineering"
            )
        )
        dao.insertActivityLogs(demoActivityLogs)
        seedDemoHabits(userId)
        seedDefaultAchievements(userId)
    }

    // ----------------- HABITS -----------------
    fun getHabitsFlow(userId: String): Flow<List<HabitEntity>> = dao.getHabitsFlow(userId)
    suspend fun getHabitById(habitId: String): HabitEntity? = dao.getHabitById(habitId)
    suspend fun insertHabit(habit: HabitEntity) {
        dao.insertHabit(habit)
        logActivity(
            userId = habit.userId,
            activityType = ActivityType.HABIT_CREATED,
            entityId = habit.id,
            entityType = "HABIT",
            title = habit.title,
            description = "Started new habit: ${habit.title}",
            status = "CREATED",
            relatedHabitTitle = habit.title
        )
    }
    suspend fun updateHabit(habit: HabitEntity) = dao.updateHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = dao.deleteHabit(habit)

    suspend fun toggleHabit(habit: HabitEntity, date: String) {
        val jsonArray = try {
            JSONArray(habit.completedDatesJson)
        } catch (e: Exception) {
            JSONArray()
        }
        val datesList = mutableListOf<String>()
        for (i in 0 until jsonArray.length()) {
            datesList.add(jsonArray.getString(i))
        }

        val isCompletedToday = datesList.contains(date)
        val newStreak: Int
        val newBest: Int

        if (isCompletedToday) {
            datesList.remove(date)
            newStreak = (habit.currentStreak - 1).coerceAtLeast(0)
            newBest = habit.bestStreak
        } else {
            datesList.add(date)
            newStreak = habit.currentStreak + 1
            newBest = maxOf(newStreak, habit.bestStreak)

            logActivity(
                userId = habit.userId,
                activityType = ActivityType.HABIT_COMPLETED,
                entityId = habit.id,
                entityType = "HABIT",
                title = habit.title,
                description = "Completed habit for today! Current streak: $newStreak days.",
                status = "COMPLETED",
                relatedHabitTitle = habit.title
            )
        }

        val newDatesJson = JSONArray(datesList).toString()
        val updatedHabit = habit.copy(
            completedDatesJson = newDatesJson,
            currentStreak = newStreak,
            bestStreak = newBest,
            lastCompletedDate = if (!isCompletedToday) date else habit.lastCompletedDate
        )
        dao.updateHabit(updatedHabit)
    }

    // ----------------- EXPERIMENTS -----------------
    fun getExperimentsFlow(userId: String): Flow<List<ExperimentEntity>> = dao.getExperimentsFlow(userId)
    suspend fun getExperimentById(experimentId: String): ExperimentEntity? = dao.getExperimentById(experimentId)
    suspend fun insertExperiment(experiment: ExperimentEntity) = dao.insertExperiment(experiment)
    suspend fun updateExperiment(experiment: ExperimentEntity) = dao.updateExperiment(experiment)
    suspend fun deleteExperiment(experiment: ExperimentEntity) = dao.deleteExperiment(experiment)

    suspend fun addObservation(experiment: ExperimentEntity, note: String) {
        val array = try {
            JSONArray(experiment.observationsJson)
        } catch (e: Exception) {
            JSONArray()
        }
        array.put("${dateFormat.format(Date())}: $note")
        val updated = experiment.copy(observationsJson = array.toString())
        dao.updateExperiment(updated)
    }

    suspend fun completeExperiment(experiment: ExperimentEntity, conclusion: String, rating: Int) {
        val updated = experiment.copy(
            status = "COMPLETED",
            conclusion = conclusion,
            rating = rating,
            endDate = dateFormat.format(Date())
        )
        dao.updateExperiment(updated)
    }

    // ----------------- ACHIEVEMENTS -----------------
    fun getAchievementsFlow(userId: String): Flow<List<AchievementEntity>> = dao.getAchievementsFlow(userId)
    suspend fun updateAchievement(achievement: AchievementEntity) = dao.updateAchievement(achievement)

    suspend fun seedDefaultAchievements(userId: String) {
        val defaults = listOf(
            AchievementEntity(
                id = "ach_first_seed",
                userId = userId,
                code = "FIRST_GOAL",
                title = "Plant the Seed",
                description = "Create your first long-term life vision or goal.",
                iconEmoji = "🌱",
                category = "Vision",
                isUnlocked = true,
                progress = 100,
                unlockedAt = System.currentTimeMillis() - 86400000L * 10
            ),
            AchievementEntity(
                id = "ach_streak_7",
                userId = userId,
                code = "STREAK_7",
                title = "Steady Roots",
                description = "Maintain a 7-day action streak.",
                iconEmoji = "🔥",
                category = "Consistency",
                isUnlocked = true,
                progress = 100,
                unlockedAt = System.currentTimeMillis() - 86400000L * 2
            ),
            AchievementEntity(
                id = "ach_deep_focus",
                userId = userId,
                code = "DEEP_FOCUS",
                title = "Deep Flow State",
                description = "Complete 5 dedicated Focus Mode sessions.",
                iconEmoji = "🧘",
                category = "Focus",
                isUnlocked = false,
                progress = 60
            ),
            AchievementEntity(
                id = "ach_skill_mastery",
                userId = userId,
                code = "SKILL_MASTER",
                title = "Mastery in Progress",
                description = "Complete 10 skill activities across any skill lab.",
                iconEmoji = "🧠",
                category = "Skills",
                isUnlocked = false,
                progress = 70
            ),
            AchievementEntity(
                id = "ach_reflection",
                userId = userId,
                code = "REFLECTION",
                title = "Mindful Explorer",
                description = "Submit 3 weekly reviews.",
                iconEmoji = "📖",
                category = "Reflection",
                isUnlocked = false,
                progress = 33
            )
        )
        dao.insertAchievements(defaults)
    }

    suspend fun seedDemoHabits(userId: String) {
        val habits = listOf(
            HabitEntity(
                id = "habit_morning_walk",
                userId = userId,
                title = "Morning Sunlight & Walk",
                description = "15 minutes outdoors upon waking for circadian rhythm",
                category = "Health",
                frequency = "DAILY",
                targetDaysPerWeek = 7,
                currentStreak = 12,
                bestStreak = 18,
                lastCompletedDate = todayDateString(),
                completedDatesJson = "[\"2026-03-24\",\"2026-03-25\",\"2026-03-26\"]",
                iconEmoji = "☀️"
            ),
            HabitEntity(
                id = "habit_reading",
                userId = userId,
                title = "Read 20 Pages",
                description = "System architecture, design, and non-fiction books",
                category = "Education",
                frequency = "DAILY",
                targetDaysPerWeek = 7,
                currentStreak = 8,
                bestStreak = 14,
                lastCompletedDate = todayDateString(),
                completedDatesJson = "[\"2026-03-25\",\"2026-03-26\"]",
                iconEmoji = "📚"
            ),
            HabitEntity(
                id = "habit_deep_work",
                userId = userId,
                title = "Deep Work Block (90m)",
                description = "Single-tasking without phones or social notifications",
                category = "Career",
                frequency = "WEEKDAYS",
                targetDaysPerWeek = 5,
                currentStreak = 5,
                bestStreak = 10,
                lastCompletedDate = todayDateString(),
                completedDatesJson = "[\"2026-03-26\"]",
                iconEmoji = "⚡"
            )
        )
        dao.insertHabits(habits)

        val experiments = listOf(
            ExperimentEntity(
                id = "exp_screen_cutoff",
                userId = userId,
                title = "9:30 PM Screen Cutoff",
                hypothesis = "Turning off screens 60 minutes before bed will improve sleep depth and morning energy.",
                metricToObserve = "Morning energy rating (1-5)",
                durationDays = 14,
                startDate = "2026-03-20",
                endDate = "2026-04-03",
                status = "ACTIVE",
                observationsJson = "[\"Day 1: Read a book instead, fell asleep 20 min faster.\",\"Day 3: Noticeable reduction in eye strain.\"]",
                conclusion = "",
                rating = 4
            )
        )
        dao.insertExperiments(experiments)
    }

    private fun parseDateTime(dateStr: String, timeStr: String): Long {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            sdf.parse("$dateStr $timeStr")?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    suspend fun clearAllData(userId: String) {
        dao.deleteAllGoalsForUser(userId)
        dao.deleteAllTasksForUser(userId)
        dao.deleteAllSkillsForUser(userId)
        dao.deleteAllResourcesForUser(userId)
        dao.deleteAllEventsForUser(userId)
        dao.deleteAllDailyReviewsForUser(userId)
        dao.deleteAllWeeklyReviewsForUser(userId)
        dao.deleteAllActivityLogsForUser(userId)
        dao.deleteAllHabitsForUser(userId)
        dao.deleteAllExperimentsForUser(userId)
        dao.deleteAllAchievementsForUser(userId)
        dao.clearNotifications(userId)
    }
}
