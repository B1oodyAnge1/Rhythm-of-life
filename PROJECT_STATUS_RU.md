# QuestLife — статус MVP 0.3.1

**Статус:** первый вертикальный срез этапа 4 реализован в исходниках. Компиляция, тесты и runtime QA пока не подтверждены.

## Этапы разработки
- Этап 1: Gradle Wrapper и CI workflow добавлены; статус CI проверяется отдельно.
- Этап 2: инвентаризация функциональности — выполнена; [отчёт](docs/FUNCTIONAL_INVENTORY_RU.md).
- Этап 3: архитектурные контракты, бизнес-процессы, зависимости и план миграции — подготовлены; [архитектура](docs/ARCHITECTURE_CONTRACTS_RU.md), [процессы](docs/BUSINESS_PROCESS_CONTRACTS_RU.md), [миграции](docs/DATA_MIGRATION_PLAN_RU.md), [решения](docs/STAGE_3_DECISIONS_RU.md).
- Этап 4: Task + Reward vertical slice реализован; [журнал](docs/STAGE_4_PROGRESS_RU.md). Habit/Quest/Family/RPG переносы ещё впереди.

## Реализовано
- Задачи: создание, приоритет, выполнение и отмена выполнения.
- Task completion вызывает Domain use case и Room gateway.
- Task state и XP ledger reconciliation атомарны.
- Отсутствующая задача возвращает ошибку вместо молчаливого no-op.
- Reward reconciliation использует append-only ledger, компенсации и source revision в idempotency key.
- Привычки: Binary / Numeric / Duration / Count, дневная цель, частичный прогресс и история периодов.
- RPG MVP: общий XP персонажа, уровень и прогресс до следующего уровня.
- Квесты MVP: пользовательское создание, фиксированная награда, завершение и отзыв.
- Семейные цели MVP: локальный вклад и отдельное подтверждение.
- UI: пять разделов, формы задач/привычек/квеста/семейной цели.

## Данные и архитектура
- Room v1, 7 Entity; схема на этапе 4 не менялась.
- XP хранится в сотых долях единицы.
- История XP не переписывается: коррекция добавляется отдельной ledger-записью.
- Backend и синхронизация отложены.
- Reward gateway теперь общий для текущих Task/Habit/Quest путей; полноценные Domain use cases для остальных процессов будут отдельными срезами.

## Не реализовано
Полные Habit, Quest, Achievement, Family Quest и Contribution Engine; Coins/долги/магазин; атрибуты и навыки; уведомления; backup/restore; multi-device sync и аккаунты.

## Проверки
Unit и instrumentation тесты добавлены, но не запускались в этой среде. Gradle Sync, Kotlin compilation, APK и runtime не подтверждены. См. [QA status](docs/QA_STATUS_RU.md).
