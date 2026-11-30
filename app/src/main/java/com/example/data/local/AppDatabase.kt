package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.LifeOsDao
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.DecisionEntity
import com.example.data.local.entity.DigitalResourceEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.MoneyAccountEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrganizerDocumentEntity
import com.example.data.local.entity.OrganizerFolderEntity
import com.example.data.local.entity.ReflectionEntity
import com.example.data.local.entity.RoutineEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.SkillEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserSettingsEntity

@Database(
    entities = [
        GoalEntity::class,
        TaskEntity::class,
        RoutineEntity::class,
        SkillEntity::class,
        MoneyAccountEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        DecisionEntity::class,
        ReflectionEntity::class,
        DigitalResourceEntity::class,
        ChatMessageEntity::class,
        NoteEntity::class,
        OrganizerFolderEntity::class,
        OrganizerDocumentEntity::class,
        UserSettingsEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lifeOsDao(): LifeOsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "life_os_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
