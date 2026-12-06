package com.example.questlife.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressionTest {
    @Test fun firstLevelThresholdIsOneHundredXp() {
        assertEquals(1, Progression.calculate(9_999).level)
        assertEquals(2, Progression.calculate(10_000).level)
    }

    @Test fun secondLevelThresholdIsOneHundredTwentyFiveXp() {
        assertEquals(2, Progression.calculate(22_499).level)
        assertEquals(3, Progression.calculate(22_500).level)
    }

    @Test fun multipleLevelUpsAreCalculatedFromTotalXp() {
        val result = Progression.calculate(100_000)
        assertEquals(7, result.level)
    }

    @Test fun habitRewardIsProportionalAndCapped() {
        assertEquals(500L, XpMath.proportional(1_000, 5, 10))
        assertEquals(1_000L, XpMath.proportional(1_000, 10, 10))
        assertEquals(1_000L, XpMath.proportional(1_000, 15, 10))
    }

    @Test fun proportionalRoundingUsesHalfUp() {
        assertEquals(1L, XpMath.proportional(1, 1, 2))
        assertEquals(0L, XpMath.proportional(1, 0, 2))
    }
}
