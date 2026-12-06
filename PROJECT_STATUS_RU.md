# QuestLife — статус MVP 0.3.1

**Статус:** Task + Reward и базовая Domain/Data граница Quest completion реализованы в исходниках. Компиляция, тесты и runtime QA пока не подтверждены.

## Этапы разработки
- Этап 1: Gradle Wrapper и конфигурация сборки восстановлены.
- Этап 2: инвентаризация функциональности — выполнена; [отчёт](docs/FUNCTIONAL_INVENTORY_RU.md).
- Этап 3: архитектурные контракты, бизнес-процессы, зависимости и план миграции — подготовлены; [архитектура](docs/ARCHITECTURE_CONTRACTS_RU.md), [процессы](docs/BUSINESS_PROCESS_CONTRACTS_RU.md), [миграции](docs/DATA_MIGRATION_PLAN_RU.md), [решения](docs/STAGE_3_DECISIONS_RU.md).
- Этап 4: Task + Reward и первый Quest completion slice реализованы; [журнал](docs/STAGE_4_PROGRESS_RU.md). Полные Habit, Quest Offer/Instance, Family/Contribution, RPG и Presentation переносы ещё впереди.

## Реализовано
- Задачи: создание, приоритет, выполнение и отмена выполнения.
- Task completion проходит через Domain use case и Room gateway.
- Task state и XP ledger reconciliation атомарны.
- Отсутствующая задача возвращает ошибку вместо молчаливого no-op.
- Пользовательские квесты MVP: создание, фиксированная награда, завершение и отзыв.
- Quest completion проходит через Domain use case и Room gateway.
- Quest state и XP ledger reconciliation атомарны; неизвестное состояние блокирует операцию.
- Reward reconciliation использует append-only ledger, компенсации и source revision в idempotency key.
- Привычки: Binary / Numeric / Duration / Count, дневная цель, частичный прогресс и история периодов.
- RPG MVP: общий XP персонажа, уровень и прогресс до следующего уровня.
- Семейные цели MVP: локальный вклад и отдельное подтверждение.
- UI: пять разделов, формы задач/привычек/квеста/семейной цели.

## Данные и архитектура
- Room v1, 7 Entity; схема на этапе 4 не менялась.
- XP хранится в сотых долях единицы.
- История XP не переписывается: коррекция добавляется отдельной ledger-записью.
- Backend и синхронизация отложены.
- Reward gateway общий для текущих Task/Habit/Quest путей; полноценные Domain use cases для Habit и полные Quest state models ещё впереди.

## Не реализовано
Полные Habit, Quest Offer/Instance, Achievement, Family Quest и Contribution Engine; Coins/долги/магазин; атрибуты и навыки; уведомления; backup/restore; multi-device sync и аккаунты.

## Проверки
Unit и instrumentation тесты добавлены, но локально не запускались. Gradle Sync, Kotlin compilation, APK и runtime не подтверждены. GitHub Actions для проверки не используются. См. [QA status](docs/QA_STATUS_RU.md).
