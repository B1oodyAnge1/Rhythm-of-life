# QuestLife — статус MVP 0.3.2

**Статус:** основные Task + Reward, базовый Quest completion и Habit progress vertical slices реализованы. По аудиту этапа 4 исправлены известные дефекты текущей реализации. Полное закрытие этапа 4 и прохождение QA пока не подтверждены.

## Этапы
- Этап 1: Gradle Wrapper и конфигурация сборки восстановлены.
- Этап 2: функциональная инвентаризация выполнена.
- Этап 3: архитектурные контракты, бизнес-процессы и план миграции подготовлены; OPEN-вопросы остаются открытыми.
- Этап 4: Task/Reward, базовый Quest completion, Habit progress; исправления аудита описаны в docs/STAGE_4_PROGRESS_RU.md.

## Исправлено в аудите этапа 4
- Неизвестные Task states больше не перезаписываются как OPEN/COMPLETED.
- Idempotency key Reward защищён от коллизий между составными source identifiers.
- JSON calculation snapshot корректно экранирует строки.
- Reward delta использует checked arithmetic.
- Family Goal increment защищён от переполнения Int.

## Реализовано в текущем MVP
- Создание/выполнение/отмена задач.
- Пользовательские квесты ACTIVE/COMPLETED.
- Привычки Binary/Numeric/Duration/Count с дневным частичным прогрессом.
- XP ledger append-only с компенсациями.
- Family Goal MVP с отдельным подтверждением.
- Общий XP/level projection.

## Не реализовано / заблокировано решениями
- Универсальные Habit schedules/periods, streak, skip credits и statistics — OPEN-301.
- Полная QuestOffer/QuestInstance и миграция legacy quests — OPEN-307.
- Полный Family Contribution Engine — OPEN-303/304.
- Achievements — OPEN-305.
- Coins/debt/shop — OPEN-306.
- Полная RPG projection/use case, ViewModel/UiState и единые UI event boundaries.
- Backend, sync, notifications, backup/restore.
- Локальная компиляция, unit/instrumentation tests и APK build не подтверждены.

Room schema v1 сохранена без изменений. GitHub Actions для QA не используются. См. docs/QA_STATUS_RU.md.
