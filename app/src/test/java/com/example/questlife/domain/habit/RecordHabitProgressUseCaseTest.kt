package com.example.questlife.domain.habit

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class RecordHabitProgressUseCaseTest {
    @Test fun calculatesPartialRewardAndPassesOpaquePeriodId() = runBlocking {
        val gateway = RecordingGateway()
        val command = command(actualValue = 5)

        RecordHabitProgressUseCase(gateway)(command)

        assertEquals(command, gateway.command)
        assertEquals(500L, gateway.targetRewardUnits)
    }

    @Test fun rewardIsCappedAtFullPeriodTargetButProgressIsPreserved() = runBlocking {
        val gateway = RecordingGateway()
        val command = command(actualValue = 15)

        RecordHabitProgressUseCase(gateway)(command)

        assertEquals(15, gateway.command?.actualValue)
        assertEquals(1_000L, gateway.targetRewardUnits)
    }

    @Test fun reducingProgressCalculatesLowerRewardTarget() = runBlocking {
        val gateway = RecordingGateway()

        RecordHabitProgressUseCase(gateway)(command(actualValue = 8))
        RecordHabitProgressUseCase(gateway)(command(actualValue = 3))

        assertEquals(300L, gateway.targetRewardUnits)
        assertEquals(2, gateway.calls)
    }

    @Test fun rejectsInvalidCommandBeforeCallingGateway() {
        val gateway = RecordingGateway()
        val invalid = command(actualValue = -1)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { RecordHabitProgressUseCase(gateway)(invalid) }
        }
        assertEquals(null, gateway.command)
    }

    private fun command(actualValue: Int) = HabitProgressCommand(
        habitId = "habit-1",
        periodId = "opaque-period-key",
        localDate = LocalDate.of(2026, 12, 7),
        actualValue = actualValue,
        targetValue = 10,
        fullPeriodRewardUnits = 1_000L
    )

    private class RecordingGateway : HabitProgressGateway {
        var command: HabitProgressCommand? = null
        var targetRewardUnits: Long? = null
        var calls = 0

        override suspend fun recordProgress(
            command: HabitProgressCommand,
            targetRewardUnits: Long
        ) {
            this.command = command
            this.targetRewardUnits = targetRewardUnits
            calls++
        }
    }
}
