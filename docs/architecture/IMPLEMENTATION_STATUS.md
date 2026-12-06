# Implementation status and migration boundary

This repository currently contains a single-module MVP baseline. The target directories are architectural organization and documentation; they are not yet Gradle modules.

Known limitations from the project handoff:
- in-memory demo repositories do not persist data;
- selected-date filtering is incomplete in the earlier baseline;
- Today XP/Quest summary is a placeholder;
- Room drafts are not confirmed as integrated and require schema audit;
- Hilt and WorkManager integration is not confirmed;
- backend and sync are deferred;
- build and tests must be run before claiming verified status.

Next sequence: baseline/build → Room audit/schema/migrations → persistence repositories → domain use cases/tests → Today/Tasks/Habits UI → Reward ledger/RPG projections → Quest/Family integration → notifications/backup/accessibility.
