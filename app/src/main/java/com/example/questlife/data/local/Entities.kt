package com.example.questlife.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tasks", indices = [Index("dueDate"), Index("status")])
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dueDate: String?,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val completedAt: Long?
)

@Entity(tableName = "habits", indices = [Index("status")])
data class HabitEntity(
    @PrimaryKey val id: String,
    val title: String,
    val inputType: String,
    val targetValue: Int,
    val unitLabel: String,
    val status: String,
    val createdAt: Long,
    @Deprecated("Legacy database compatibility only; not used by application logic")
    val fullPeriodRewardUnits: Long = 0L
)

@Entity(
    tableName = "habit_progress",
    foreignKeys = [ForeignKey(entity = HabitEntity::class, parentColumns = ["id"], childColumns = ["habitId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["habitId", "localDate"], unique = true)]
)
data class HabitProgressEntity(
    @PrimaryKey val id: String,
    val habitId: String,
    val localDate: String,
    val actualValue: Int,
    val updatedAt: Long
)

@Entity(tableName = "family_goals", indices = [Index("status")])
data class FamilyGoalEntity(
    @PrimaryKey val id: String,
    val title: String,
    val targetValue: Int,
    val currentValue: Int,
    val status: String,
    val createdAt: Long
)


@Entity(tableName = "life_areas", indices = [Index("sortOrder")])
data class LifeAreaEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: String,
    val sortOrder: Int,
    val createdAt: Long
)

@Entity(
    tableName = "life_goals",
    foreignKeys = [ForeignKey(entity = LifeAreaEntity::class, parentColumns = ["id"], childColumns = ["areaId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index("areaId"), Index("status")]
)
data class LifeGoalEntity(
    @PrimaryKey val id: String,
    val areaId: String,
    val title: String,
    val targetValue: Int,
    val currentValue: Int,
    val status: String,
    val createdAt: Long,
    val deadline: String?
)
