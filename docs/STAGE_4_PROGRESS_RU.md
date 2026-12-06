# Этап 4 — журнал реализации бизнес-процессов

Дата: 2026-12-07  
Ветка: Dev  
Статус: Task + Reward и базовая граница Quest completion реализованы в исходниках; локальная компиляция и тесты не подтверждены.

## Реализовано

### Task completion
- Domain port `TaskCompletionGateway` и `SetTaskCompletionUseCase`.
- Room adapter `RoomTaskCompletionGateway`.
- Repository сохраняет прежний публичный метод и делегирует use case.
- Task status и XP ledger reconciliation выполняются в одной Room transaction.
- Несуществующая задача возвращает явную ошибку.
- Повторная установка того же состояния не создаёт новую ledger-запись.

### Reward reconciliation
- Общий Room adapter `RoomXpRewardGateway`.
- Начисление/компенсация через target-net reconciliation.
- Ledger append-only.
- Idempotency key включает owner/source/revision/target; revision — количество ledger entries данного источника.
- Повтор после commit приводит к no-op по target balance; новое начисление после revoke получает новую revision.
- Snapshot сохраняет previous net, target и delta.
- Gateway используется текущими Task/Habit/Quest путями. Для Habit отдельный Domain use case пока не создан.

### Quest completion (текущий MVP)
- Domain port `QuestCompletionGateway` и `SetQuestCompletionUseCase`.
- Room adapter `RoomQuestCompletionGateway`.
- Repository сохраняет публичный метод `completeQuest`, но делегирует use case.
- Quest status и XP reconciliation атомарны.
- Поддерживаются только текущие состояния ACTIVE ↔ COMPLETED; неизвестное состояние блокирует операцию.
- Повтор completion не дублирует XP; reopen создаёт compensation; повторное completion после reopen создаёт новую ledger revision.
- Отсутствующий Quest возвращает NotFound-подобную ошибку, ledger не меняется.

## Тесты добавлены, запуск не подтверждён
- Unit: Task и Quest use cases делегируют валидные команды и отклоняют пустые id.
- Instrumentation: Task completion/reopen/re-completion/missing task.
- Instrumentation: Quest completion/reopen/re-completion/missing quest.
- Существующие Habit/Family tests сохранены.

## Схема и продуктовые правила
- Room schema остаётся v1; Entity, columns, indices и migrations не менялись.
- XP rates и формулы не менялись.
- UI и полноценная QuestOffer/QuestInstance модель не переносились.

## Проверка без GitHub Actions
GitHub Actions для проверки проекта не используются. Требуется локально выполнить:
1. `./gradlew --no-daemon :app:testDebugUnitTest`
2. `./gradlew --no-daemon :app:assembleDebug`
3. Instrumentation tests на API 26+ emulator/device.
До выполнения этих команд результаты остаются NOT VERIFIED.

## Следующие срезы
1. Habit — после закрытия OPEN-301: стабильная модель периода, расписание, типизированный прогресс и Reward.
2. Quest Offer/Instance — отдельные состояния, snapshots и DAG после проектирования schema migration.
3. Family/Contribution — события вклада, подтверждения, веса и Largest Remainder по FQ decisions.
4. RPG/Reward — атрибуты, навыки, Coins и achievements только после согласованных contracts.
5. Presentation — ViewModel и UiState по одному экрану.
