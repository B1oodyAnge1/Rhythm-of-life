# QA status — QuestLife MVP 0.3.1

## Source-level changes
- Room v1 remains unchanged; no new Entity, column, index or migration was introduced in stage 4.
- Task completion now passes through a Domain use case and a Room adapter.
- Task status and its XP ledger adjustment are committed in one Room transaction.
- Missing task ids are reported instead of silently ignored.
- Repeated completion state is a no-op for ledger balance.
- Reward reconciliation uses append-only ledger entries and compensating deltas.
- Source revision is included in deterministic idempotency keys so a later re-completion after reversal is not blocked by an old unique key.
- Added unit tests for the Task use case and instrumentation tests for task completion, reversal, re-completion and missing task.

## Not verified
No Gradle Sync, Kotlin compilation, unit tests, instrumentation tests or APK build has been executed in this environment. Added tests are not evidence of passing tests.

## Required release gate
1. Use JDK 17 and the checked-in Gradle Wrapper (Gradle 8.13).
2. Run `./gradlew --no-daemon :app:testDebugUnitTest`.
3. Run `./gradlew --no-daemon :app:connectedDebugAndroidTest` on an API 26+ emulator/device.
4. Run `./gradlew --no-daemon :app:assembleDebug`.
5. Verify task create/complete/reopen/re-complete, XP total and ledger history.
6. Verify data persists after force-stop/restart.
7. Perform a clean-checkout build.

## Historical note
The version catalog contains AGP 8.11.0, Kotlin 2.3.10, Compose compiler plugin 2.3.10, KSP 2.3.11 and Room 2.8.5. The checked-in wrapper distribution is Gradle 8.13. Older project notes that say Gradle 9.0.0 are stale and should not be used for the current checkout.
