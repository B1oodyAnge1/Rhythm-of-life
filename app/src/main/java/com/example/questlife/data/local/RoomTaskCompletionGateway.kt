package com.example.questlife.data.local

import androidx.room.withTransaction
import com.example.questlife.domain.MvpRewardPolicy
import com.example.questlife.domain.task.TaskCompletionGateway

/**
 * Atomic Room adapter for the Task completion use case.
 * Task state and its XP ledger adjustment commit or roll back together.
 */
internal class RoomTaskCompletionGateway(
    private val db: AppDatabase,
    private val userId: String
) : TaskCompletionGateway {
    private val rewards = RoomXpRewardGateway(db, userId)

    override suspend fun setCompleted(taskId: String, completed: Boolean) {
        db.withTransaction {
            val task = db.tasks().find(taskId)
                ?: throw NoSuchElementException("Task not found: $taskId")

            val targetStatus = if (completed) "COMPLETED" else "OPEN"
            val completedAt = if (completed) {
                task.completedAt ?: System.currentTimeMillis()
            } else {
                null
            }

            if (task.status != targetStatus || task.completedAt != completedAt) {
                val updated = db.tasks().setStatus(taskId, targetStatus, completedAt)
                check(updated == 1) { "Task changed while completion was being saved" }
            }

            rewards.reconcile(
                sourceType = "TASK",
                sourceId = taskId,
                targetUnits = if (completed) MvpRewardPolicy.TASK_XP_UNITS else 0L
            )
        }
    }
}
