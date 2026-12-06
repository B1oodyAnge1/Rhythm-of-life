package com.example.questlife.data.local

import androidx.room.withTransaction
import com.example.questlife.domain.XpMath
import com.example.questlife.domain.MvpRewardPolicy
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class QuestLifeRepository(
    private val db: AppDatabase,
    private val userId: String = "local-user"
) {
    val tasks: Flow<List<TaskEntity>> = db.tasks().observeAll()
    val habits: Flow<List<HabitEntity>> = db.habits().observeAll()
    val quests: Flow<List<QuestEntity>> = db.quests().observeAll()
    val familyGoals: Flow<List<FamilyGoalEntity>> = db.familyGoals().observeAll()
    val profile: Flow<UserProfileEntity?> = db.profiles().observe()
    val totalXp: Flow<Long> = db.xpLedger().observeTotal(userId)

    fun habitProgress(date: LocalDate): Flow<List<HabitProgressEntity>> =
        db.habits().observeProgress(date.toString())

    val habitHistory: Flow<List<HabitProgressEntity>> = db.habits().observeHistory()

    suspend fun initialize() {
        db.profiles().insert(UserProfileEntity(userId, "Игрок", System.currentTimeMillis()))
    }

    suspend fun addTask(title: String, dueDate: LocalDate?, priority: String) {
        require(title.isNotBlank())
        db.tasks().insert(
            TaskEntity(
                UUID.randomUUID().toString(), title.trim(), dueDate?.toString(),
                priority, "OPEN", System.currentTimeMillis(), null
            )
        )
    }

    suspend fun setTaskCompleted(id: String, completed: Boolean) {
        db.withTransaction {
            val task = db.tasks().find(id) ?: return@withTransaction
            val now = System.currentTimeMillis()
            db.tasks().setStatus(id, if (completed) "COMPLETED" else "OPEN", if (completed) now else null)
            reconcileXp(
                sourceType = "TASK",
                sourceId = id,
                targetUnits = if (completed) MvpRewardPolicy.TASK_XP_UNITS else 0L
            )
        }
    }

    suspend fun addHabit(title: String, inputType: String, target: Int, unit: String) {
        require(title.isNotBlank() && target > 0)
        db.habits().insert(
            HabitEntity(
                UUID.randomUUID().toString(), title.trim(), inputType, target,
                unit, MvpRewardPolicy.HABIT_FULL_PERIOD_XP_UNITS,
                "ACTIVE", System.currentTimeMillis()
            )
        )
    }

    suspend fun setHabitProgress(habitId: String, date: LocalDate, value: Int) {
        db.withTransaction {
            val habit = db.habits().find(habitId) ?: return@withTransaction
            val safeValue = value.coerceAtLeast(0)
            val key = "$habitId:$date"
            db.habits().putProgress(
                HabitProgressEntity(
                    id = key, habitId = habitId, localDate = date.toString(),
                    actualValue = safeValue, updatedAt = System.currentTimeMillis()
                )
            )
            reconcileXp(
                sourceType = "HABIT_PERIOD",
                sourceId = key,
                targetUnits = XpMath.proportional(habit.fullPeriodRewardUnits, safeValue, habit.targetValue)
            )
        }
    }

    suspend fun addQuest(title: String, rewardXp: Long) {
        require(title.isNotBlank() && rewardXp > 0)
        db.quests().insert(
            QuestEntity(
                UUID.randomUUID().toString(), title.trim(),
                Math.multiplyExact(rewardXp, XpMath.UNITS_PER_XP), "ACTIVE",
                System.currentTimeMillis(), null
            )
        )
    }

    suspend fun completeQuest(id: String, completed: Boolean) {
        db.withTransaction {
            val quest = db.quests().find(id) ?: return@withTransaction
            db.quests().setStatus(
                id, if (completed) "COMPLETED" else "ACTIVE",
                if (completed) System.currentTimeMillis() else null
            )
            reconcileXp(
                sourceType = "QUEST",
                sourceId = id,
                targetUnits = if (completed) quest.rewardXpUnits else 0L
            )
        }
    }

    suspend fun addFamilyGoal(title: String, target: Int) {
        require(title.isNotBlank() && target > 0)
        db.familyGoals().insert(
            FamilyGoalEntity(
                UUID.randomUUID().toString(), title.trim(), target, 0,
                "ACTIVE", System.currentTimeMillis()
            )
        )
    }

    suspend fun incrementFamilyGoal(id: String) {
        db.withTransaction {
            // Read-modify-write is performed from a fresh query to avoid stale UI values.
            val goal = db.familyGoals().find(id) ?: return@withTransaction
            val next = (goal.currentValue + 1).coerceAtMost(goal.targetValue)
            db.familyGoals().updateProgress(id, next, if (next >= goal.targetValue) "PENDING_CONFIRMATION" else "ACTIVE")
        }
    }

    suspend fun confirmFamilyGoalCompletion(id: String) {
        db.withTransaction {
            val goal = db.familyGoals().find(id) ?: return@withTransaction
            if (goal.status == "PENDING_CONFIRMATION" && goal.currentValue >= goal.targetValue) {
                db.familyGoals().updateProgress(id, goal.currentValue, "COMPLETED")
            }
        }
    }

    private suspend fun reconcileXp(sourceType: String, sourceId: String, targetUnits: Long) {
        val current = db.xpLedger().netForSource(userId, sourceType, sourceId)
        val delta = targetUnits - current
        if (delta == 0L) return
        db.xpLedger().append(
            XpLedgerEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                sourceType = sourceType,
                sourceId = sourceId,
                xpUnits = delta,
                transactionType = if (delta > 0) "CREDIT" else "COMPENSATION",
                idempotencyKey = UUID.randomUUID().toString(),
                policyVersion = MvpRewardPolicy.VERSION,
                calculationSnapshot = """{"sourceType":"$sourceType","sourceId":"$sourceId","targetUnits":$targetUnits}""",
                occurredAt = System.currentTimeMillis()
            )
        )
    }
}
