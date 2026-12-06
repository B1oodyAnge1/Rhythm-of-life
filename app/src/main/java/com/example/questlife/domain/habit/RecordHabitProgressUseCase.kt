package com.example.questlife.domain.habit

import com.example.questlife.domain.XpMath
import java.time.LocalDate

/**
 * periodId is opaque to Domain. The current MVP supplies the local date as its
 * period key; a future schedule model may supply a different stable identifier.
 */
data class HabitProgressCommand(
    val habitId: String,
    val periodId: String,
    val localDate: LocalDate,
    val actualValue: Int,
    val targetValue: Int,
    val fullPeriodRewardUnits: Long
)

interface HabitProgressGateway {
    suspend fun recordProgress(command: HabitProgressCommand, targetRewardUnits: Long)
}

class RecordHabitProgressUseCase(
    private val gateway: HabitProgressGateway
) {
    suspend operator fun invoke(command: HabitProgressCommand) {
        require(command.habitId.isNotBlank()) { "Habit id must not be blank" }
        require(command.periodId.isNotBlank()) { "Period id must not be blank" }
        require(command.actualValue >= 0) { "Progress must not be negative" }
        require(command.targetValue > 0) { "Target must be positive" }
        require(command.fullPeriodRewardUnits >= 0) { "Reward must not be negative" }

        val targetRewardUnits = XpMath.proportional(
            fullRewardUnits = command.fullPeriodRewardUnits,
            progress = command.actualValue,
            target = command.targetValue
        )
        gateway.recordProgress(command, targetRewardUnits)
    }
}
