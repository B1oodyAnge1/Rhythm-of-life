package com.example.questlife.data.local

import androidx.room.withTransaction
import com.example.questlife.domain.MvpRewardPolicy
import com.example.questlife.domain.XpMath
import com.example.questlife.domain.habit.HabitProgressCommand
import com.example.questlife.domain.habit.RecordHabitProgressUseCase
import com.example.questlife.domain.quest.SetQuestCompletionUseCase
import com.example.questlife.domain.task.SetTaskCompletionUseCase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class QuestLifeRepository(
    private val db: AppDatabase,
    private val userId: String = "local-user",
    private val setTaskCompletion: SetTaskCompletionUseCase =
        SetTaskCompletionUseCase(RoomTaskCompletionGateway(db, userId)),
    private val setQuestCompletion: SetQuestCompletionUseCase =
        SetQuestCompletionUseCase(RoomQuestCompletionGateway(db, userId)),
    private val recordHabitProgress: RecordHabitProgressUseCase =
        RecordHabitProgressUseCase(RoomHabitProgressGateway(db, userId))
) {
    val tasks: Flow<List<TaskEntity>> = db.tasks().observeAll()
    val habits: Flow<List<HabitEntity>> = db.habits().observeAll()
    val quests: Flow<List<QuestEntity>> = db.quests().observeAll()
    val familyGoals: Flow<List<FamilyGoalEntity>> = db.familyGoals().observeAll()
    val profile: Flow<UserProfileEntity?> = db.profiles().observe()
    val totalXp: Flow<Long> = db.xpLedger().observeTotal(userId)
    val lifeAreas: Flow<List<LifeAreaEntity>> = db.lifeAreas().observeAll()
    val lifeGoals: Flow<List<LifeGoalEntity>> = db.lifeGoals().observeAll()

    fun habitProgress(date: LocalDate): Flow<List<HabitProgressEntity>> =
        db.habits().observeProgress(date.toString())

    val habitHistory: Flow<List<HabitProgressEntity>> = db.habits().observeHistory()

    suspend fun initialize() {
        db.profiles().insert(UserProfileEntity(userId, "Игрок", System.currentTimeMillis()))
        if (db.lifeAreas().count() == 0) {
            val now = System.currentTimeMillis()
            listOf(
                "Здоровье" to "#4CAF50",
                "Развитие" to "#2196F3",
                "Отношения" to "#E91E63",
                "Карьера" to "#FF9800",
                "Финансы" to "#9C27B0",
                "Отдых" to "#00ACC1"
            ).forEachIndexed { index, (name, color) ->
                db.lifeAreas().insert(LifeAreaEntity(UUID.randomUUID().toString(), name, color, index, now))
            }
        }
    }

    suspend fun addLifeArea(name: String, colorHex: String = "#287D76") {
        require(name.isNotBlank())
        db.lifeAreas().insert(
            LifeAreaEntity(UUID.randomUUID().toString(), name.trim(), colorHex,
                db.lifeAreas().count(), System.currentTimeMillis())
        )
    }

    suspend fun addLifeGoal(areaId: String, title: String, targetValue: Int, deadline: LocalDate? = null) {
        require(title.isNotBlank() && targetValue > 0)
        db.lifeGoals().insert(
            LifeGoalEntity(UUID.randomUUID().toString(), areaId, title.trim(), targetValue, 0,
                "ACTIVE", System.currentTimeMillis(), deadline?.toString())
        )
    }

    suspend fun incrementLifeGoal(id: String) {
        db.withTransaction {
            val goal = db.lifeGoals().find(id) ?: return@withTransaction
            if (goal.status != "ACTIVE") return@withTransaction
            val next = (goal.currentValue + 1).coerceAtMost(goal.targetValue)
            val status = if (next >= goal.targetValue) "COMPLETED" else "ACTIVE"
            check(db.lifeGoals().updateProgress(id, next, status) == 1) {
                "Life goal changed while progress was being updated"
            }
        }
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
        setTaskCompletion(id, completed)
    }

    suspend fun deleteTask(id: String) {
        db.withTransaction {
            val task = db.tasks().find(id) ?: return@withTransaction
            if (task.status == "DELETED") return@withTransaction
            check(db.tasks().markDeleted(id) == 1) { "Task changed while it was being deleted" }
            RoomXpRewardGateway(db, userId).reconcile(
                sourceType = "TASK",
                sourceId = id,
                targetUnits = 0L
            )
        }
    }

    suspend fun deleteHabit(id: String) {
        db.withTransaction {
            val habit = db.habits().find(id) ?: return@withTransaction
            if (habit.status != "ACTIVE") return@withTransaction
            check(db.habits().markDeleted(id) == 1) { "Habit changed while it was being deleted" }
            // Keep historical progress and earned XP ledger entries intact.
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
        val habit = db.habits().find(habitId)
            ?: throw NoSuchElementException("Habit not found: $habitId")

        recordHabitProgress(
            HabitProgressCommand(
                habitId = habitId,
                // Compatibility key for the current daily MVP only.
                // OPEN-301 must be resolved before this becomes a universal period model.
                periodId = date.toString(),
                localDate = date,
                actualValue = value,
                targetValue = habit.targetValue,
                fullPeriodRewardUnits = habit.fullPeriodRewardUnits
            )
        )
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
        setQuestCompletion(id, completed)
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
            val goal = db.familyGoals().find(id) ?: return@withTransaction
            val next = if (goal.currentValue >= goal.targetValue) {
                goal.targetValue
            } else {
                goal.currentValue + 1
            }
            val nextStatus = if (next >= goal.targetValue) "PENDING_CONFIRMATION" else "ACTIVE"
            db.familyGoals().updateProgress(id, next, nextStatus)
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
}
