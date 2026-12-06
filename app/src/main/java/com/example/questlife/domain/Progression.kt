package com.example.questlife.domain

import java.math.BigInteger

data class LevelProgress(
    val level: Int,
    val xpIntoLevelUnits: Long,
    val nextLevelRequirementUnits: Long,
    val totalXpUnits: Long
) {
    val fraction: Float
        get() = if (nextLevelRequirementUnits <= 0L) 0f
        else (xpIntoLevelUnits.toDouble() / nextLevelRequirementUnits.toDouble()).toFloat().coerceIn(0f, 1f)
}

object Progression {
    private val hundred = BigInteger.valueOf(100)
    private val twentyFive = BigInteger.valueOf(25)

    // Cumulative XP to reach level L: (L - 1) * (150 + 25L) / 2.
    // The first transition costs 100 XP, then 125, 150, ...
    private fun cumulativeUnits(level: Int): BigInteger {
        require(level >= 1)
        val l = BigInteger.valueOf(level.toLong())
        return l.subtract(BigInteger.ONE)
            .multiply(BigInteger.valueOf(150).add(twentyFive.multiply(l)))
            .multiply(hundred)
            .divide(BigInteger.valueOf(2))
    }

    fun calculate(totalXpUnits: Long): LevelProgress {
        val total = BigInteger.valueOf(totalXpUnits.coerceAtLeast(0L))
        var low = 1
        var high = 2
        while (cumulativeUnits(high) <= total) {
            low = high
            high = (high * 2).coerceAtMost(Int.MAX_VALUE / 2)
            if (high == low) break
        }
        while (low + 1 < high) {
            val mid = low + (high - low) / 2
            if (cumulativeUnits(mid) <= total) low = mid else high = mid
        }
        val into = total.subtract(cumulativeUnits(low))
        val next = cumulativeUnits(low + 1).subtract(cumulativeUnits(low))
        return LevelProgress(
            level = low,
            xpIntoLevelUnits = into.coerceAtMost(BigInteger.valueOf(Long.MAX_VALUE)).toLong(),
            nextLevelRequirementUnits = next.coerceAtMost(BigInteger.valueOf(Long.MAX_VALUE)).toLong(),
            totalXpUnits = total.coerceAtMost(BigInteger.valueOf(Long.MAX_VALUE)).toLong()
        )
    }
}

object XpMath {
    const val UNITS_PER_XP = 100L

    /** HALF_UP for non-negative numerator/denominator; XP is persisted in 0.01 units. */
    fun proportional(fullRewardUnits: Long, progress: Int, target: Int): Long {
        require(fullRewardUnits >= 0 && progress >= 0 && target > 0)
        val capped = progress.coerceAtMost(target)
        val numerator = BigInteger.valueOf(fullRewardUnits)
            .multiply(BigInteger.valueOf(capped.toLong()))
        val denominator = BigInteger.valueOf(target.toLong())
        return numerator.add(denominator.divide(BigInteger.valueOf(2)))
            .divide(denominator).longValueExact()
    }
}
