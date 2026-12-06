package com.example.questlife.domain.quest

/**
 * Domain port for the current Quest MVP completion/reversal operation.
 * Persistence and reward reconciliation are owned by the adapter.
 */
interface QuestCompletionGateway {
    suspend fun setCompleted(questId: String, completed: Boolean)
}

class SetQuestCompletionUseCase(
    private val gateway: QuestCompletionGateway
) {
    suspend operator fun invoke(questId: String, completed: Boolean) {
        require(questId.isNotBlank()) { "Quest id must not be blank" }
        gateway.setCompleted(questId, completed)
    }
}
