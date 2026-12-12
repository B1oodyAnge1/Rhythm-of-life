package com.example.questlife.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        HabitProgressEntity::class,
        QuestEntity::class,
        FamilyGoalEntity::class,
        XpLedgerEntity::class,
        LifeAreaEntity::class,
        LifeGoalEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao
    abstract fun tasks(): TaskDao
    abstract fun habits(): HabitDao
    abstract fun quests(): QuestDao
    abstract fun familyGoals(): FamilyGoalDao
    abstract fun xpLedger(): XpLedgerDao
    abstract fun lifeAreas(): LifeAreaDao
    abstract fun lifeGoals(): LifeGoalDao
}
