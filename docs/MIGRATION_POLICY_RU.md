# Room migration policy

1. Room database version is currently 1.
2. `exportSchema = true`; KSP schema export path is `app/schemas`.
3. Do not use `fallbackToDestructiveMigration()` or destructive fallback variants.
4. Every schema change increments database version and adds an explicit `Migration(N, N+1)`.
5. Migration tests must start from the previous exported schema and verify retained data, foreign keys, indexes, NOT NULL constraints and unique constraints.
6. Unknown enum-like values are stored as strings. Readers must preserve unknown values rather than crashing on enum deserialization.
7. XP ledger is append-only. Corrections append compensating transactions.
8. Any future projection cache must be rebuildable from the ledger.
