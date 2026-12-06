# QA status — QuestLife MVP 0.3.2

## Source-level changes
- Room v1 remains unchanged; no new Entity, column, index or migration was introduced.
- Task, Quest and Habit progress operations pass through Domain use cases and Room adapters.
- Task/Quest/Habit source state and their XP ledger adjustments commit or roll back in one Room transaction.
- Missing Task/Quest/Habit ids are reported rather than silently ignored.
- Repeated completion/progress commands reconcile to a target reward instead of adding duplicate XP.
- Negative Habit progress is rejected before persistence.
- Habit progress is preserved above 100%; only its XP target is capped at the full-period reward.
- Habit progress reduction lowers the target reward and appends compensation through the shared reward gateway.
- The current daily MVP key remains compatible with existing habit_progress rows. The key is explicitly not the final universal period model.
- Unit and instrumentation tests cover the added Domain and persistence paths.

## Not verified
No successful local Gradle Sync, Kotlin compilation, unit tests, instrumentation tests or APK build has yet been confirmed. Added tests are not evidence of passing tests.

## Local release gate (GitHub Actions are not used)
1. Use JDK 17 and checked-in Gradle Wrapper 8.13.
2. Run `./gradlew --no-daemon :app:testDebugUnitTest`.
3. Run `./gradlew --no-daemon :app:connectedDebugAndroidTest` on an API 26+ emulator/device.
4. Run `./gradlew --no-daemon :app:assembleDebug`.
5. Verify task/quest/habit create, progress, complete, reopen and correction; verify XP total and ledger history.
6. Verify data persists after force-stop/restart.
7. Perform a clean-checkout build.

## Build versions
The version catalog contains AGP 8.11.0, Kotlin 2.3.10, Compose compiler plugin 2.3.10, KSP 2.3.11 and Room 2.8.5. The checked-in wrapper distribution is Gradle 8.13.
