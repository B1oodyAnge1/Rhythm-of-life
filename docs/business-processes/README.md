# Business processes

Canonical process boundaries:
1. Tasks: plan → schedule → complete → history.
2. Habits: schedule → period → progress → streak/statistics → reward event.
3. Reward: validate source/idempotency → calculate exact units → append ledger → refresh projections.
4. Quest: offer → accept/decline → instance progress → complete/expire → reward.
5. Family: goal → participant contributions → confirmation → weighted allocation → ledger events.
6. Achievement: evaluate criteria → grant → optional revoke/compensation.

Each process owns its invariants and use cases. Cross-process communication uses explicit domain events/contracts; avoid direct calls into another feature's data layer.
