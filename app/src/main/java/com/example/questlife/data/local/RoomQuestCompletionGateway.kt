package com.example.questlife.data.local

import androidx.room.withTransaction
import com.example.questlife.domain.quest.QuestCompletionGateway

/**
 * Atomic Room adapter for the current accepted-quest MVP lifecycle.
 * Quest state and its XP ledger adjustment commit or roll back together.
 */
internal class RoomQuestCompletionGateway(
    private val db: AppDatabase,
    private val userId: String
) : QuestCompletionGateway {
    private val rewards = RoomXpRewardGateway(db, userId)

    override suspend fun setCompleted(questId: String, completed: Boolean) {
        db.withTransaction {
            val quest = db.quests().find(questId)
                ?: throw NoSuchElementException("Quest not found: $questId")

            check(quest.status == "ACTIVE" || quest.status == "COMPLETED") {
                "Unsupported quest state: ${quest.status}"
            }

            val targetStatus = if (completed) "COMPLETED" else "ACTIVE"
            val completedAt = if (completed) {
                quest.completedAt ?: System.currentTimeMillis()
            } else {
                null
            }

            if (quest.status != targetStatus || quest.completedAt != completedAt) {
                val updated = db.quests().setStatus(questId, targetStatus, completedAt)
                check(updated == 1) { "Quest changed while completion was being saved" }
            }

            rewards.reconcile(
                sourceType = "QUEST",
                sourceId = questId,
                targetUnits = if (completed) quest.rewardXpUnits else 0L
            )
        }
    }
}
