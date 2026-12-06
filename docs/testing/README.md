# Testing strategy

Required layers:
- Domain unit tests for business rules, calculations, state transitions and edge cases;
- repository tests for persistence mapping and transaction behavior;
- Room migration tests for every schema transition;
- idempotency and ledger integrity tests;
- Compose/ViewModel tests for Loading, Content, Empty and Error states;
- end-to-end scenarios for Habit → Reward → RPG and Quest/Family → Contribution → Reward.

Never report build or test success unless commands were actually run and passed. No destructive Room fallback. Test corrections as compensating transactions and replay/recovery from the ledger.
