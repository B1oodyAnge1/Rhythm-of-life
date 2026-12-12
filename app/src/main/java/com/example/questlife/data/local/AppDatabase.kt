package com.example.questlife.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        HabitEntity::class,
        HabitProgressEntity::class,
        FamilyGoalEntity::class,
        LifeAreaEntity::class,
        LifeGoalEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tasks(): TaskDao
    abstract fun habits(): HabitDao
    abstract fun familyGoals(): FamilyGoalDao
    abstract fun lifeAreas(): LifeAreaDao
    abstract fun lifeGoals(): LifeGoalDao
}
