# Reward posting flow

1. Receive a source event with stable source reference and idempotency key.
2. Validate source state and applicable policy version.
3. Calculate reward using integer minimum units (0.01 XP).
4. Apply HALF_UP only at the ledger transaction boundary.
5. In one transaction, check duplicate key and append immutable ledger entries.
6. Rebuild/update derived character, attribute, skill and Coin projections.
7. On correction or revoke, append compensating entries; never edit prior ledger rows.

Habit, Quest, Achievement and Family remain independent reward sources. Duplicate protection is per source.
