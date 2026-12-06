# Reward Engine

Single authority for deterministic XP and Coin ledger transactions.

Rules:
- 1 XP = 100 integer units; minimum 0.01 XP;
- HALF_UP rounding at transaction creation;
- no Float/Double in XP calculations;
- Habit, Quest, Achievement and Family sources accumulate independently; no total per-action cap;
- duplicate protection is scoped by source and idempotency key;
- Coin balances do not expire;
- revoking already-spent Coins creates internal debt, repaid FIFO by future grants;
- ledger history is immutable; corrections are compensating transactions;
- every transaction carries source reference, idempotency key, timestamp and link to its originating record.

Policy changes are versioned. Existing accumulated XP and accepted quest snapshots are not silently recalculated.
