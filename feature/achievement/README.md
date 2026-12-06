# Achievements

Owns achievement criteria, progress evaluation, grant/revoke lifecycle and cosmetic entitlement events.

Achievement grants must be idempotent and linked to their source evidence. Revocation must not rewrite ledger history; any reward reversal is a compensating Reward Engine transaction. If revoked Coins were already spent, Reward Engine debt rules apply. Cosmetic revocation removes the item and unequips it while preserving ownership history.

Exact entity fields and criteria catalog remain subject to the approved final schema/specification; do not invent them here.
