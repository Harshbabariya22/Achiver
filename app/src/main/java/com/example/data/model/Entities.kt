package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "user_default",
    val name: String,
    val email: String,
    val dateOfBirth: String = "",
    val profileImage: String = "",
    val timezone: String = "UTC",
    val isOnboarded: Boolean = false,
    val focusAreas: String = "Career,Personal Growth,Health",
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "09:00",
    val currentStreak: Int = 1,
    val lastActiveDate: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class GoalType(val label: String, val levelOrder: Int) {
    LIFE("Life Vision", 1),
    ANNUAL("Annual Goal", 2),
    MONTHLY("Monthly Goal", 3),
    WEEKLY("Weekly Goal", 4),
    DAILY("Daily Goal", 5)
}

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val parentGoalId: String? = null,
    val title: String,
    val description: String = "",
    val category: String = "Career",
    val goalType: String = GoalType.ANNUAL.name,
    val startDate: String = "",
    val targetDate: String = "",
    val status: String = "IN_PROGRESS", // NOT_STARTED, IN_PROGRESS, COMPLETED, ON_HOLD, CANCELLED
    val manualProgress: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val progress: Int
        get() = manualProgress ?: 0
}

enum class TaskPriority {
    LOW, MEDIUM, HIGH, URGENT
}

enum class TaskStatus {
    NOT_STARTED, IN_PROGRESS, COMPLETED, SKIPPED, CANCELLED, OVERDUE
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val goalId: String? = null,
    val skillId: String? = null,
    val title: String,
    val description: String = "",
    val taskType: String = "DAILY_ACTION",
    val priority: String = TaskPriority.MEDIUM.name,
    val status: String = TaskStatus.NOT_STARTED.name,
    val scheduledDate: String, // yyyy-MM-dd
    val startTime: String? = null, // "10:00"
    val endTime: String? = null, // "11:00"
    val estimatedDurationMinutes: Int = 30,
    val recurrence: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val notes: String = "",
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val category: String
        get() = if (taskType == "DAILY_ACTION") "Learning" else taskType
}

enum class SkillLevel {
    BEGINNER, ELEMENTARY, INTERMEDIATE, ADVANCED, EXPERT
}

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String,
    val description: String = "",
    val category: String = "Technical",
    val currentLevel: String = SkillLevel.BEGINNER.name,
    val targetLevel: String = SkillLevel.ADVANCED.name,
    val progress: Int = 0, // 0 - 100
    val startDate: String = "",
    val targetDate: String = "",
    val status: String = "IN_PROGRESS", // IN_PROGRESS, MASTERED, PAUSED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skill_activities")
data class SkillActivityEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val skillId: String,
    val title: String,
    val description: String = "",
    val activityType: String = "PRACTICE", // READING, WATCHING, PRACTICE, PROJECT, EXERCISE, ASSESSMENT, COURSE, OTHER
    val status: String = "TODO", // TODO, IN_PROGRESS, COMPLETED
    val progress: Int = 0,
    val targetDate: String = "",
    val estimatedDuration: String = "1 hour",
    val resourceId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val skillId: String? = null,
    val goalId: String? = null,
    val title: String,
    val description: String = "",
    val resourceType: String = "WEBSITE", // BOOK, PDF, VIDEO, WEBSITE, ARTICLE, COURSE, DOCUMENT, LINK, OTHER
    val url: String = "",
    val filePath: String? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String = "",
    val date: String, // yyyy-MM-dd
    val startTime: String = "10:00",
    val endTime: String = "11:00",
    val location: String = "",
    val reminderMinutes: Int = 15,
    val category: String = "Meeting",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_reviews")
data class DailyReviewEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val date: String, // yyyy-MM-dd
    val whatWentWell: String = "",
    val whatWasDifficult: String = "",
    val tomorrowNotes: String = "",
    val completionRate: Int = 0,
    val tasksCompleted: Int = 0,
    val totalTasks: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_reviews")
data class WeeklyReviewEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val weekStart: String, // yyyy-MM-dd
    val weekEnd: String, // yyyy-MM-dd
    val reflection: String = "",
    val tasksCompleted: Int = 0,
    val totalTasks: Int = 0,
    val completionRate: Int = 0,
    val dailyRatesJson: String = "[0,0,0,0,0,0,0]",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val type: String, // TASK, GOAL, EVENT, REVIEW, STREAK
    val title: String,
    val message: String,
    val scheduledAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ActivityType(val label: String, val category: String) {
    TASK_CREATED("Task Created", "Tasks"),
    TASK_COMPLETED("Task Completed", "Tasks"),
    TASK_SKIPPED("Task Skipped", "Tasks"),
    TASK_RESCHEDULED("Task Rescheduled", "Tasks"),
    TASK_OVERDUE("Task Overdue", "Tasks"),
    TASK_UPDATED("Task Updated", "Tasks"),

    GOAL_CREATED("Goal Created", "Goals"),
    GOAL_UPDATED("Goal Updated", "Goals"),
    GOAL_MILESTONE_COMPLETED("Goal Milestone Completed", "Goals"),
    GOAL_COMPLETED("Goal Completed", "Goals"),

    SKILL_CREATED("Skill Created", "Skills"),
    SKILL_ACTIVITY_COMPLETED("Skill Activity Completed", "Skills"),
    SKILL_MILESTONE_COMPLETED("Skill Milestone Completed", "Skills"),

    HABIT_CREATED("Habit Created", "Habits"),
    HABIT_COMPLETED("Habit Completed", "Habits"),
    HABIT_STREAK_UPDATED("Habit Streak Updated", "Habits"),

    FOCUS_SESSION_STARTED("Focus Session Started", "Focus"),
    FOCUS_SESSION_COMPLETED("Focus Session Completed", "Focus"),

    RESOURCE_ADDED("Resource Added", "Resources"),
    RESOURCE_COMPLETED("Resource Completed", "Resources"),

    DAILY_REVIEW_COMPLETED("Daily Review Completed", "Reviews"),
    WEEKLY_REVIEW_COMPLETED("Weekly Review Completed", "Reviews"),

    ACHIEVEMENT_UNLOCKED("Achievement Unlocked", "Achievements")
}

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val activityType: String, // Corresponds to ActivityType enum name
    val entityId: String = "",
    val entityType: String = "", // TASK, GOAL, SKILL, HABIT, FOCUS, RESOURCE, REVIEW, ACHIEVEMENT
    val title: String,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val date: String, // yyyy-MM-dd
    val timeFormatted: String = "", // e.g. "09:00 AM", "10:47 AM"
    val year: Int,
    val month: Int, // 1 - 12
    val week: Int, // 1 - 53
    val dayOfWeek: Int, // 1 (Sunday) to 7 (Saturday)
    val duration: Int = 0, // duration in minutes
    val status: String = "COMPLETED", // COMPLETED, SKIPPED, OVERDUE, RESCHEDULED, CREATED, UPDATED
    val relatedTaskTitle: String? = null,
    val relatedGoalTitle: String? = null,
    val relatedSkillTitle: String? = null,
    val relatedHabitTitle: String? = null,
    val relatedFocusSessionTitle: String? = null,
    val notes: String = "",
    val metadata: String = "{}",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String = "",
    val category: String = "Health",
    val frequency: String = "DAILY", // DAILY, WEEKDAYS, WEEKLY
    val targetDaysPerWeek: Int = 7,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastCompletedDate: String = "",
    val completedDatesJson: String = "[]", // list of yyyy-MM-dd strings
    val iconEmoji: String = "🌱",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "experiments")
data class ExperimentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val hypothesis: String,
    val metricToObserve: String = "",
    val durationDays: Int = 14,
    val startDate: String = "",
    val endDate: String = "",
    val status: String = "ACTIVE", // ACTIVE, COMPLETED, CANCELLED
    val observationsJson: String = "[]", // list of string notes
    val conclusion: String = "",
    val rating: Int = 0, // 1 to 5
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val code: String,
    val title: String,
    val description: String,
    val iconEmoji: String = "🏆",
    val category: String = "Growth",
    val isUnlocked: Boolean = false,
    val progress: Int = 0, // 0 - 100
    val unlockedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
