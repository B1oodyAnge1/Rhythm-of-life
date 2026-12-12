package com.example.questlife.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val createdAt: Long
)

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
    val fullPeriodRewardUnits: Long,
    val status: String,
    val createdAt: Long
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

@Entity(tableName = "quests", indices = [Index("status")])
data class QuestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val rewardXpUnits: Long,
    val status: String,
    val createdAt: Long,
    val completedAt: Long?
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

@Entity(
    tableName = "xp_ledger",
    foreignKeys = [ForeignKey(entity = UserProfileEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["idempotencyKey"], unique = true), Index(value = ["sourceType", "sourceId"]), Index(value = ["userId"]) ]
)
data class XpLedgerEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val sourceType: String,
    val sourceId: String,
    val xpUnits: Long,
    val transactionType: String,
    val idempotencyKey: String,
    val policyVersion: Int,
    val calculationSnapshot: String,
    val occurredAt: Long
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
