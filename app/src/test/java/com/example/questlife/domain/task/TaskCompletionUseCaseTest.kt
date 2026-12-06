package com.example.questlife.domain.task

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TaskCompletionUseCaseTest {
    @Test fun delegatesValidCompletionCommand() = runBlocking {
        val gateway = RecordingGateway()
        SetTaskCompletionUseCase(gateway)("task-1", true)

        assertEquals("task-1", gateway.taskId)
        assertEquals(true, gateway.completed)
    }

    @Test fun rejectsBlankTaskIdBeforePersistence() {
        val gateway = RecordingGateway()
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { SetTaskCompletionUseCase(gateway)(" ", true) }
        }
        assertEquals(null, gateway.taskId)
    }

    private class RecordingGateway : TaskCompletionGateway {
        var taskId: String? = null
        var completed: Boolean? = null

        override suspend fun setCompleted(taskId: String, completed: Boolean) {
            this.taskId = taskId
            this.completed = completed
        }
    }
}
