# QA status — QuestLife MVP 0.3.2

## Исправления по аудиту этапа 4
- Task gateway отклоняет неизвестные состояния вместо неявного сброса в OPEN/COMPLETED.
- Reward idempotency key использует length-prefixed поля, исключая коллизии из-за разделителей в sourceType/sourceId.
- Reward calculation snapshot корректно экранирует JSON strings.
- Reward delta рассчитывается через checked arithmetic.
- Family Goal increment не переполняет Int при достижении Int.MAX_VALUE.
- Добавлены instrumentation tests на перечисленные регрессии, сохранены тесты Task/Quest/Habit и компенсаций.

## Source-level status
- Task, Quest и Habit progress операции проходят через Domain use cases и Room adapters.
- Source state и соответствующие XP ledger adjustments выполняются в одной Room transaction.
- Повторные команды согласуют ledger к target reward вместо повторного начисления.
- Ledger append-only; корректировки записываются отдельными compensation entries.
- Habit daily MVP сохраняет прогресс выше 100%, ограничивая только XP.
- Room v1 не менялась; миграции не добавлялись.

## Не подтверждено
Не было подтверждено успешное выполнение Gradle Sync, Kotlin compilation, unit tests, instrumentation tests или APK build. Добавление тестов не означает их прохождение.

## Локальный release gate (GitHub Actions не используются)
1. JDK 17, Gradle Wrapper 8.13.
2. ./gradlew --no-daemon :app:testDebugUnitTest
3. ./gradlew --no-daemon :app:connectedDebugAndroidTest на API 26+ emulator/device.
4. ./gradlew --no-daemon :app:assembleDebug
5. Проверить Task/Quest/Habit create, progress, complete, reopen и compensation; сверить XP total с ledger.
6. Проверить сохранение данных после force-stop/restart.
7. Проверить clean-checkout build.

## Версии
AGP 8.11.0, Kotlin 2.3.10, Compose compiler plugin 2.3.10, KSP 2.3.11, Room 2.8.5, Gradle Wrapper 8.13. App version: 0.3.2-mvp (versionCode 5).
