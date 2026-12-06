# QuestLife — статус MVP 0.3.2

**Статус:** Task + Reward, базовый Quest completion и Habit progress vertical slice реализованы в исходниках. Компиляция, тесты и runtime QA не подтверждены.

## Этапы разработки
- Этап 1: Gradle Wrapper и конфигурация сборки восстановлены.
- Этап 2: инвентаризация функциональности — выполнена; [отчёт](docs/FUNCTIONAL_INVENTORY_RU.md).
- Этап 3: архитектурные контракты, бизнес-процессы, зависимости и план миграции — подготовлены.
- Этап 4: Task + Reward, Quest completion и Habit progress vertical slice реализованы; [журнал](docs/STAGE_4_PROGRESS_RU.md). Полные Habit schedule/period, Quest Offer/Instance, Family/Contribution, RPG и Presentation переносы ещё впереди.

## Реализовано
- Задачи: создание, приоритет, выполнение и отмена выполнения.
- Task completion проходит через Domain use case и Room gateway.
- Пользовательские квесты MVP: создание, фиксированная награда, завершение и отзыв.
- Quest completion проходит через Domain use case и Room gateway.
- Привычки: Binary / Numeric / Duration / Count, дневная цель, частичный прогресс и история периодов.
- Запись Habit progress проходит через Domain use case и Room gateway.
- XP reward для привычки пропорционален прогрессу; прогресс выше цели сохраняется, но XP ограничен полной наградой.
- Task/Quest/Habit и XP ledger reconciliation атомарны в Room transaction.
- Reward ledger append-only; отзыв награды создаёт компенсационную запись.
- RPG MVP: общий XP персонажа, уровень и прогресс до следующего уровня.
- Семейные цели MVP: локальный вклад и отдельное подтверждение.

## Ограничения
- Room v1 не менялась на этапе 4.
- Текущий Habit period key остаётся daily MVP key. Универсальная модель OPEN-301 не утверждена.
- Полные расписания, streak, skip credits и Habit statistics не реализованы.
- Полная QuestOffer/QuestInstance, Achievement, Family Quest и Contribution Engine не реализованы.
- Нет Coins, долгов, магазина, атрибутов, навыков и косметики.
- Backend, синхронизация, уведомления, backup/restore и экспорт данных не реализованы.
- Компиляция, unit/instrumentation tests и APK должны быть проверены локально; добавленные тесты не означают, что они уже пройдены.
- GitHub Actions не используются для проверки проекта.

См. [QA status](docs/QA_STATUS_RU.md).
