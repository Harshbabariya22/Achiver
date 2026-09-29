package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AchievementEntity
import com.example.data.model.ActivityLogEntity
import com.example.data.model.DailyReviewEntity
import com.example.data.model.EventEntity
import com.example.data.model.ExperimentEntity
import com.example.data.model.GoalEntity
import com.example.data.model.HabitEntity
import com.example.data.model.NotificationItemEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.SkillActivityEntity
import com.example.data.model.SkillEntity
import com.example.data.model.TaskEntity
import com.example.data.model.UserEntity
import com.example.data.model.WeeklyReviewEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchieverDao {

    // ----------------- USER -----------------
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserFlow(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    // ----------------- GOALS -----------------
    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY createdAt DESC")
    fun getGoalsFlow(userId: String): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND id = :goalId LIMIT 1")
    suspend fun getGoalById(userId: String, goalId: String): GoalEntity?

    @Query("SELECT * FROM goals WHERE parentGoalId = :parentId")
    fun getChildGoalsFlow(parentId: String): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE parentGoalId = :parentId")
    suspend fun getChildGoals(parentId: String): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    // ----------------- TASKS -----------------
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY scheduledDate ASC, startTime ASC")
    fun getTasksFlow(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND scheduledDate = :date ORDER BY priority DESC, startTime ASC")
    fun getTasksForDateFlow(userId: String, date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND scheduledDate = :date")
    suspend fun getTasksForDate(userId: String, date: String): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND goalId = :goalId")
    fun getTasksForGoalFlow(userId: String, goalId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND goalId = :goalId")
    suspend fun getTasksForGoal(userId: String, goalId: String): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND skillId = :skillId")
    fun getTasksForSkillFlow(userId: String, skillId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE userId = :userId AND id = :taskId LIMIT 1")
    suspend fun getTaskById(userId: String, taskId: String): TaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    // ----------------- SKILLS -----------------
    @Query("SELECT * FROM skills WHERE userId = :userId ORDER BY progress DESC")
    fun getSkillsFlow(userId: String): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills WHERE id = :skillId LIMIT 1")
    suspend fun getSkillById(skillId: String): SkillEntity?

    @Query("SELECT * FROM skills WHERE userId = :userId AND id = :skillId LIMIT 1")
    suspend fun getSkillById(userId: String, skillId: String): SkillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity)

    @Update
    suspend fun updateSkill(skill: SkillEntity)

    @Delete
    suspend fun deleteSkill(skill: SkillEntity)

    // ----------------- SKILL ACTIVITIES -----------------
    @Query("SELECT * FROM skill_activities WHERE skillId = :skillId ORDER BY createdAt ASC")
    fun getSkillActivitiesFlow(skillId: String): Flow<List<SkillActivityEntity>>

    @Query("SELECT * FROM skill_activities WHERE skillId = :skillId")
    suspend fun getSkillActivities(skillId: String): List<SkillActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillActivity(activity: SkillActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkillActivities(activities: List<SkillActivityEntity>)

    @Update
    suspend fun updateSkillActivity(activity: SkillActivityEntity)

    @Delete
    suspend fun deleteSkillActivity(activity: SkillActivityEntity)

    // ----------------- RESOURCES -----------------
    @Query("SELECT * FROM resources WHERE userId = :userId ORDER BY createdAt DESC")
    fun getResourcesFlow(userId: String): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE skillId = :skillId")
    fun getResourcesForSkillFlow(skillId: String): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE goalId = :goalId")
    fun getResourcesForGoalFlow(goalId: String): Flow<List<ResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity)

    @Update
    suspend fun updateResource(resource: ResourceEntity)

    @Delete
    suspend fun deleteResource(resource: ResourceEntity)

    // ----------------- EVENTS -----------------
    @Query("SELECT * FROM events WHERE userId = :userId ORDER BY date ASC, startTime ASC")
    fun getEventsFlow(userId: String): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE userId = :userId AND date = :date ORDER BY startTime ASC")
    fun getEventsForDateFlow(userId: String, date: String): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Delete
    suspend fun deleteEvent(event: EventEntity)

    // ----------------- DAILY REVIEWS -----------------
    @Query("SELECT * FROM daily_reviews WHERE userId = :userId ORDER BY date DESC")
    fun getDailyReviewsFlow(userId: String): Flow<List<DailyReviewEntity>>

    @Query("SELECT * FROM daily_reviews WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getDailyReviewForDate(userId: String, date: String): DailyReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyReview(review: DailyReviewEntity)

    // ----------------- WEEKLY REVIEWS -----------------
    @Query("SELECT * FROM weekly_reviews WHERE userId = :userId ORDER BY weekStart DESC")
    fun getWeeklyReviewsFlow(userId: String): Flow<List<WeeklyReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyReview(review: WeeklyReviewEntity)

    // ----------------- NOTIFICATIONS -----------------
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY scheduledAt DESC")
    fun getNotificationsFlow(userId: String): Flow<List<NotificationItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItemEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    @Query("DELETE FROM notifications WHERE userId = :userId")
    suspend fun clearNotifications(userId: String)

    // ----------------- DEMO / TESTING WIPE -----------------
    @Query("DELETE FROM goals WHERE userId = :userId")
    suspend fun deleteAllGoalsForUser(userId: String)

    @Query("DELETE FROM tasks WHERE userId = :userId")
    suspend fun deleteAllTasksForUser(userId: String)

    @Query("DELETE FROM skills WHERE userId = :userId")
    suspend fun deleteAllSkillsForUser(userId: String)

    @Query("DELETE FROM resources WHERE userId = :userId")
    suspend fun deleteAllResourcesForUser(userId: String)

    @Query("DELETE FROM events WHERE userId = :userId")
    suspend fun deleteAllEventsForUser(userId: String)

    @Query("DELETE FROM daily_reviews WHERE userId = :userId")
    suspend fun deleteAllDailyReviewsForUser(userId: String)

    @Query("DELETE FROM weekly_reviews WHERE userId = :userId")
    suspend fun deleteAllWeeklyReviewsForUser(userId: String)

    // ----------------- ACTIVITY LOGS -----------------
    @Query("SELECT * FROM activity_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun getActivityLogsFlow(userId: String): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND date = :date ORDER BY timestamp ASC")
    fun getActivityLogsForDateFlow(userId: String, date: String): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND date = :date ORDER BY timestamp ASC")
    suspend fun getActivityLogsForDate(userId: String, date: String): List<ActivityLogEntity>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND year = :year AND month = :month ORDER BY timestamp DESC")
    fun getActivityLogsForMonthFlow(userId: String, year: Int, month: Int): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND year = :year AND month = :month ORDER BY timestamp DESC")
    suspend fun getActivityLogsForMonth(userId: String, year: Int, month: Int): List<ActivityLogEntity>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND year = :year ORDER BY timestamp DESC")
    fun getActivityLogsForYearFlow(userId: String, year: Int): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR relatedTaskTitle LIKE '%' || :query || '%' OR relatedGoalTitle LIKE '%' || :query || '%' OR relatedSkillTitle LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    fun searchActivityLogsFlow(userId: String, query: String): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_logs WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAllActivityLogs(userId: String): List<ActivityLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLogs(logs: List<ActivityLogEntity>)

    @Delete
    suspend fun deleteActivityLog(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs WHERE userId = :userId")
    suspend fun deleteAllActivityLogsForUser(userId: String)

    // ----------------- HABITS -----------------
    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY currentStreak DESC, createdAt DESC")
    fun getHabitsFlow(userId: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :habitId LIMIT 1")
    suspend fun getHabitById(habitId: String): HabitEntity?

    @Query("SELECT * FROM habits WHERE userId = :userId AND id = :habitId LIMIT 1")
    suspend fun getHabitById(userId: String, habitId: String): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("DELETE FROM habits WHERE userId = :userId")
    suspend fun deleteAllHabitsForUser(userId: String)

    // ----------------- EXPERIMENTS -----------------
    @Query("SELECT * FROM experiments WHERE userId = :userId ORDER BY createdAt DESC")
    fun getExperimentsFlow(userId: String): Flow<List<ExperimentEntity>>

    @Query("SELECT * FROM experiments WHERE id = :experimentId LIMIT 1")
    suspend fun getExperimentById(experimentId: String): ExperimentEntity?

    @Query("SELECT * FROM experiments WHERE userId = :userId AND id = :experimentId LIMIT 1")
    suspend fun getExperimentById(userId: String, experimentId: String): ExperimentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperiment(experiment: ExperimentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExperiments(experiments: List<ExperimentEntity>)

    @Update
    suspend fun updateExperiment(experiment: ExperimentEntity)

    @Delete
    suspend fun deleteExperiment(experiment: ExperimentEntity)

    @Query("DELETE FROM experiments WHERE userId = :userId")
    suspend fun deleteAllExperimentsForUser(userId: String)

    // ----------------- ACHIEVEMENTS -----------------
    @Query("SELECT * FROM achievements WHERE userId = :userId ORDER BY isUnlocked DESC, progress DESC")
    fun getAchievementsFlow(userId: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    @Query("DELETE FROM achievements WHERE userId = :userId")
    suspend fun deleteAllAchievementsForUser(userId: String)
}
