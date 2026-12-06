package com.example.questlife.domain.quest

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuestCompletionUseCaseTest {
    @Test fun delegatesValidCompletionCommand() = runBlocking {
        val gateway = RecordingGateway()
        SetQuestCompletionUseCase(gateway)("quest-1", true)

        assertEquals("quest-1", gateway.questId)
        assertEquals(true, gateway.completed)
    }

    @Test fun rejectsBlankQuestIdBeforePersistence() {
        val gateway = RecordingGateway()
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { SetQuestCompletionUseCase(gateway)(" ", true) }
        }
        assertEquals(null, gateway.questId)
    }

    private class RecordingGateway : QuestCompletionGateway {
        var questId: String? = null
        var completed: Boolean? = null

        override suspend fun setCompleted(questId: String, completed: Boolean) {
            this.questId = questId
            this.completed = completed
        }
    }
}
