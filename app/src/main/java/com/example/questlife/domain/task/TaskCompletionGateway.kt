package com.example.questlife.domain.task

/**
 * Domain port for the atomic task-completion operation.
 * The implementation owns persistence and reward-ledger transaction boundaries.
 */
interface TaskCompletionGateway {
    suspend fun setCompleted(taskId: String, completed: Boolean)
}

class SetTaskCompletionUseCase(
    private val gateway: TaskCompletionGateway
) {
    suspend operator fun invoke(taskId: String, completed: Boolean) {
        require(taskId.isNotBlank()) { "Task id must not be blank" }
        gateway.setCompleted(taskId, completed)
    }
}
