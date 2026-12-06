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
        require(sourceType.isNotBlank() && sourceId.isNotBlank())
        require(targetUnits >= 0L) { "Reward target cannot be negative" }

        val ledger = db.xpLedger()
        val currentNet = ledger.netForSource(userId, sourceType, sourceId)
        val delta = Math.subtractExact(targetUnits, currentNet)
        if (delta == 0L) return

        // The transaction serializes this read/append sequence. Entry count makes
        // each later correction distinct while a committed retry becomes a no-op.
        val revision = ledger.countForSource(userId, sourceType, sourceId)
        val idempotencyKey = "$userId:$sourceType:$sourceId:$revision:$targetUnits"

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
                calculationSnapshot = """{"sourceType":"$sourceType","sourceId":"$sourceId","targetUnits":$targetUnits,"previousNetUnits":$currentNet,"deltaUnits":$delta}""",
                occurredAt = System.currentTimeMillis()
            )
        )
    }
}
