package com.example.questlife.data.local

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class QuestLifeRepository(
    private val db: AppDatabase,

) {
    val tasks: Flow<List<TaskEntity>> = db.tasks().observeAll()
    val habits: Flow<List<HabitEntity>> = db.habits().observeAll()
    val familyGoals: Flow<List<FamilyGoalEntity>> = db.familyGoals().observeAll()
    val lifeAreas: Flow<List<LifeAreaEntity>> = db.lifeAreas().observeAll()
    val lifeGoals: Flow<List<LifeGoalEntity>> = db.lifeGoals().observeAll()

    fun habitProgress(date: LocalDate): Flow<List<HabitProgressEntity>> =
        db.habits().observeProgress(date.toString())

    val habitHistory: Flow<List<HabitProgressEntity>> = db.habits().observeHistory()

    suspend fun initialize() {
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
        db.withTransaction {
            val task = db.tasks().find(id)
                ?: throw NoSuchElementException("Task not found: $id")
            if (task.status == "DELETED") return@withTransaction
            check(task.status == "OPEN" || task.status == "COMPLETED") {
                "Unsupported task state: ${task.status}"
            }
            val status = if (completed) "COMPLETED" else "OPEN"
            val completedAt = if (completed) System.currentTimeMillis() else null
            check(db.tasks().setStatus(id, status, completedAt) == 1) {
                "Task changed while completion was being updated"
            }
        }
    }

    suspend fun deleteTask(id: String) {
        db.withTransaction {
            val task = db.tasks().find(id) ?: return@withTransaction
            if (task.status == "DELETED") return@withTransaction
            check(db.tasks().markDeleted(id) == 1) { "Task changed while it was being deleted" }
        }
    }

    suspend fun deleteHabit(id: String) {
        db.withTransaction {
            val habit = db.habits().find(id) ?: return@withTransaction
            if (habit.status != "ACTIVE") return@withTransaction
            check(db.habits().markDeleted(id) == 1) { "Habit changed while it was being deleted" }
            // Keep historical habit progress intact.
        }
    }

    suspend fun addHabit(title: String, inputType: String, target: Int, unit: String) {
        require(title.isNotBlank() && target > 0)
        db.habits().insert(
            HabitEntity(
                UUID.randomUUID().toString(), title.trim(), inputType, target,
                unit, "ACTIVE", System.currentTimeMillis()
            )
        )
    }

    suspend fun setHabitProgress(habitId: String, date: LocalDate, value: Int) {
        db.withTransaction {
            val habit = db.habits().find(habitId)
                ?: throw NoSuchElementException("Habit not found: $habitId")
            require(habit.status == "ACTIVE") { "Habit is not active: $habitId" }
            require(value >= 0) { "Progress must not be negative" }
            db.habits().putProgress(
                HabitProgressEntity(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    localDate = date.toString(),
                    actualValue = value.coerceIn(0, habit.targetValue),
                    updatedAt = System.currentTimeMillis()
                )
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
