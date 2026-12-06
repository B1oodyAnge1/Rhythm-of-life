package com.example.questlife.data.local

import java.util.UUID

/**
 * Room implementation of source-based reward reconciliation.
 *
 * Call inside the same Room transaction as the source business operation.
 * Existing ledger rows are immutable; corrections append a compensating delta.
 */
internal class RoomXpRewardGateway(
    private val db: AppDatabase,
    private val userId: String
) {
    suspend fun reconcile(sourceType: String, sourceId: String, targetUnits: Long) {
        require(sourceType.isNotBlank()) { "Reward source type must not be blank" }
        require(sourceId.isNotBlank()) { "Reward source id must not be blank" }
        require(targetUnits >= 0L) { "Reward target cannot be negative" }

        val ledger = db.xpLedger()
        val currentNet = ledger.netForSource(userId, sourceType, sourceId)
        val delta = Math.subtractExact(targetUnits, currentNet)
        if (delta == 0L) return

        // The transaction serializes this read/append sequence. The revision
        // and length-prefixed tuple make retries deterministic and collision-safe.
        val revision = ledger.countForSource(userId, sourceType, sourceId)
        val idempotencyKey = buildIdempotencyKey(
            userId = userId,
            sourceType = sourceType,
            sourceId = sourceId,
            revision = revision,
            targetUnits = targetUnits
        )

        ledger.append(
            XpLedgerEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                sourceType = sourceType,
                sourceId = sourceId,
                xpUnits = delta,
                transactionType = if (delta > 0L) "CREDIT" else "COMPENSATION",
                idempotencyKey = idempotencyKey,
                policyVersion = com.example.questlife.domain.MvpRewardPolicy.VERSION,
                calculationSnapshot = buildCalculationSnapshot(
                    sourceType = sourceType,
                    sourceId = sourceId,
                    targetUnits = targetUnits,
                    previousNetUnits = currentNet,
                    deltaUnits = delta
                ),
                occurredAt = System.currentTimeMillis()
            )
        )
    }

    private fun buildIdempotencyKey(
        userId: String,
        sourceType: String,
        sourceId: String,
        revision: Int,
        targetUnits: Long
    ): String = buildString {
        appendPart(userId)
        appendPart(sourceType)
        appendPart(sourceId)
        append(revision).append(':')
        append(targetUnits)
    }

    private fun StringBuilder.appendPart(value: String) {
        append(value.length).append(':').append(value).append(':')
    }

    private fun buildCalculationSnapshot(
        sourceType: String,
        sourceId: String,
        targetUnits: Long,
        previousNetUnits: Long,
        deltaUnits: Long
    ): String = buildString {
        append("{\"sourceType\":")
        appendJsonString(sourceType)
        append(",\"sourceId\":")
        appendJsonString(sourceId)
        append(",\"targetUnits\":").append(targetUnits)
        append(",\"previousNetUnits\":").append(previousNetUnits)
        append(",\"deltaUnits\":").append(deltaUnits)
        append('}')
    }

    private fun StringBuilder.appendJsonString(value: String) {
        append('"')
        value.forEach { char ->
            when (char) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (char.code < 0x20) {
                    append("\\u")
                    append(char.code.toString(16).padStart(4, '0'))
                } else {
                    append(char)
                }
            }
        }
        append('"')
    }
}
