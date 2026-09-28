package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        UserEntity::class,
        GoalEntity::class,
        TaskEntity::class,
        SkillEntity::class,
        SkillActivityEntity::class,
        ResourceEntity::class,
        EventEntity::class,
        DailyReviewEntity::class,
        WeeklyReviewEntity::class,
        NotificationItemEntity::class,
        ActivityLogEntity::class,
        HabitEntity::class,
        ExperimentEntity::class,
        AchievementEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun achieverDao(): AchieverDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "achiever_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
