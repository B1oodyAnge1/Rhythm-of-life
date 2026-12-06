package com.example.questlife.data.local

import androidx.room.withTransaction
import com.example.questlife.domain.habit.HabitProgressCommand
import com.example.questlife.domain.habit.HabitProgressGateway

/**
 * Persists the current MVP habit progress and its reward target atomically.
 * The adapter treats periodId as opaque; it does not define scheduling rules.
 */
internal class RoomHabitProgressGateway(
    private val db: AppDatabase,
    userId: String
) : HabitProgressGateway {
    private val rewards = RoomXpRewardGateway(db, userId)

    override suspend fun recordProgress(
        command: HabitProgressCommand,
        targetRewardUnits: Long
    ) {
        db.withTransaction {
            val habit = db.habits().find(command.habitId)
                ?: throw NoSuchElementException("Habit not found: ${command.habitId}")

            check(habit.targetValue == command.targetValue) {
                "Habit target changed while progress was being recorded"
            }
            check(habit.fullPeriodRewardUnits == command.fullPeriodRewardUnits) {
                "Habit reward policy changed while progress was being recorded"
            }

            val sourceId = "${command.habitId}:${command.periodId}"
            db.habits().putProgress(
                HabitProgressEntity(
                    id = sourceId,
                    habitId = command.habitId,
                    localDate = command.localDate.toString(),
                    actualValue = command.actualValue,
                    updatedAt = System.currentTimeMillis()
                )
            )
            rewards.reconcile(
                sourceType = "HABIT_PERIOD",
                sourceId = sourceId,
                targetUnits = targetRewardUnits
            )
        }
    }
}
