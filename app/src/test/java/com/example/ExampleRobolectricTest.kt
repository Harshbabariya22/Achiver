package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import com.example.data.model.UserEntity
import com.example.data.repository.AchieverRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: AchieverRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = AchieverRepository(db.achieverDao())
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun read_string_from_context() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Achiever", appName)
    }

    @Test
    fun test_user_creation_and_goal_linkage() = runBlocking {
        val userId = "test_user_1"
        val user = UserEntity(
            id = userId,
            name = "Test Achiever",
            email = "test@achiever.app",
            currentStreak = 3
        )
        repository.insertOrUpdateUser(user)

        val retrievedUser = repository.getUser(userId)
        assertNotNull(retrievedUser)
        assertEquals("Test Achiever", retrievedUser?.name)

        // Create Life Goal
        val goalId = UUID.randomUUID().toString()
        val goal = GoalEntity(
            id = goalId,
            userId = userId,
            title = "Become a Staff Software Engineer",
            category = "Career",
            goalType = GoalType.LIFE.name
        )
        repository.insertGoal(goal)

        val retrievedGoal = repository.getGoalById(userId, goalId)
        assertNotNull(retrievedGoal)
        assertEquals("Become a Staff Software Engineer", retrievedGoal?.title)

        // Create 2 Tasks linked to this goal
        val task1 = TaskEntity(
            userId = userId,
            goalId = goalId,
            title = "Study System Design",
            priority = TaskPriority.HIGH.name,
            status = TaskStatus.COMPLETED.name,
            scheduledDate = "2026-09-27"
        )
        val task2 = TaskEntity(
            userId = userId,
            goalId = goalId,
            title = "Build Distributed Cache",
            priority = TaskPriority.URGENT.name,
            status = TaskStatus.NOT_STARTED.name,
            scheduledDate = "2026-09-27"
        )
        repository.insertTask(task1)
        repository.insertTask(task2)

        // Check calculated progress: 1 of 2 completed = 50%
        val progress = repository.calculateGoalProgress(userId, goalId)
        assertEquals(50, progress)
    }

    @Test
    fun test_seed_demo_data() = runBlocking {
        val userId = "demo_user"
        repository.seedDemoData(userId)

        val goals = db.achieverDao().getChildGoals("none") // check db operations work smoothly
        val tasks = db.achieverDao().getTasksForDate(userId, repository.todayDateString())
        assertTrue("Tasks should be seeded for today", tasks.isNotEmpty())
    }

    @Test
    fun test_multi_user_data_isolation_security() = runBlocking {
        val userA = "user_alpha"
        val userB = "user_beta"

        // Create Task and Goal for User A
        val taskA = TaskEntity(
            userId = userA,
            title = "Alpha Private Task",
            scheduledDate = "2026-09-27"
        )
        val goalA = GoalEntity(
            userId = userA,
            title = "Alpha Private Goal",
            category = "Career",
            goalType = GoalType.LIFE.name
        )
        repository.insertTask(taskA)
        repository.insertGoal(goalA)

        // Attempt retrieval using User B
        val retrievedGoalByB = repository.getGoalById(userId = userB, goalId = goalA.id)
        org.junit.Assert.assertNull("User B must NOT access User A's goal", retrievedGoalByB)

        val retrievedTaskByB = db.achieverDao().getTaskById(userId = userB, taskId = taskA.id)
        org.junit.Assert.assertNull("User B must NOT access User A's task", retrievedTaskByB)

        // Verify User A can fetch it
        val retrievedGoalByA = repository.getGoalById(userId = userA, goalId = goalA.id)
        assertNotNull(retrievedGoalByA)
        assertEquals("Alpha Private Goal", retrievedGoalByA?.title)
    }

    @Test
    fun test_habit_streak_and_toggle() = runBlocking {
        val userId = "habit_tester"
        val habit = com.example.data.model.HabitEntity(
            userId = userId,
            title = "Morning Meditation",
            category = "Health",
            frequency = "DAILY",
            currentStreak = 2,
            bestStreak = 5,
            completedDatesJson = "[\"2026-09-25\", \"2026-09-26\"]"
        )
        repository.insertHabit(habit)

        // Toggle completion for today 2026-09-27
        repository.toggleHabit(habit, "2026-09-27")

        val updated = db.achieverDao().getHabitById(userId, habit.id)
        assertNotNull(updated)
        assertEquals("Streak should increment to 3", 3, updated?.currentStreak)
        assertEquals(5, updated?.bestStreak)
        assertTrue(updated?.completedDatesJson?.contains("2026-09-27") == true)
    }
}
