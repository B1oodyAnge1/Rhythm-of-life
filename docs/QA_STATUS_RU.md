# QA status — QuestLife MVP 0.3.1

## Source-level changes
- Room v1 remains unchanged; no new Entity, column, index or migration was introduced in stage 4.
- Task completion passes through a Domain use case and Room adapter.
- Task status and XP ledger adjustment commit in one Room transaction.
- Missing task ids are reported rather than silently ignored.
- Repeated completion state is a no-op for ledger balance.
- Reward reconciliation uses append-only entries and compensating deltas.
- Deterministic idempotency keys include source revision, allowing a new completion after reversal.
- Unit and instrumentation tests were added for Task completion, reversal and missing tasks.

## CI history
Two CI attempts failed before Gradle execution due to Android SDK setup: first an obsolete setup action attempted to install removed package `tools`; then the runner-provided `sdkmanager` was not in PATH. Workflow now configures the runner's preinstalled SDK at `/usr/local/lib/android/sdk` and invokes its sdkmanager by absolute path. A new run must verify this setup and the actual build.

## Not verified
No successful Gradle Sync, Kotlin compilation, unit tests, instrumentation tests or APK build has yet been confirmed. Added tests are not evidence of passing tests.

## Required release gate
1. Use JDK 17 and checked-in Gradle Wrapper 8.13.
2. Run `./gradlew --no-daemon :app:testDebugUnitTest`.
3. Run `./gradlew --no-daemon :app:connectedDebugAndroidTest` on an API 26+ emulator/device.
4. Run `./gradlew --no-daemon :app:assembleDebug`.
5. Verify task create/complete/reopen/re-complete, XP total and ledger history.
6. Verify data persists after force-stop/restart.
7. Perform a clean-checkout build.

## Build versions
The version catalog contains AGP 8.11.0, Kotlin 2.3.10, Compose compiler plugin 2.3.10, KSP 2.3.11 and Room 2.8.5. The checked-in wrapper distribution is Gradle 8.13. Older notes that say Gradle 9.0.0 are stale for the current checkout.
