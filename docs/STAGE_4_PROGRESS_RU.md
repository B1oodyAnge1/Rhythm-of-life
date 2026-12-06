# Этап 4 — журнал реализации бизнес-процессов

Дата: 2026-12-06  
Ветка: Dev  
Статус: первый вертикальный срез Task + Reward реализован в исходниках; компиляция и тесты не подтверждены.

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
- Gateway используется текущими Task/Habit/Quest путями. Для Habit и Quest отдельные Domain use cases пока не созданы.

## Тесты добавлены, но не запущены
- Unit: use case делегирует валидную команду и отклоняет пустой id.
- Instrumentation: повтор completion, reopen/compensation, повторное completion после reopen, отсутствующая задача.
- Существующие Habit/Quest/Family integration tests сохранены.

## Схема и продуктовые правила
- Room schema остаётся v1; Entity, columns, indices и migrations не менялись.
- XP rates и формулы не менялись.
- UI и остальные процессы не переносились целиком.

## CI
Первый запуск остановился на устаревшем Android setup action, второй — потому что sdkmanager не был добавлен в PATH. Workflow теперь использует предустановленный SDK runner напрямую по `/usr/local/lib/android/sdk`, настраивает PATH и вызывает sdkmanager по абсолютному пути. Следующий запуск должен подтвердить Gradle, compilation и tests; до этого всё остаётся NOT VERIFIED.

## Следующие срезы
1. Habit — после закрытия OPEN-301: стабильная модель периода, расписание, типизированный прогресс и Reward.
2. Quest — Offer/Instance state machine и snapshots по Q decisions.
3. Family/Contribution — события вклада, подтверждения, веса и Largest Remainder по FQ decisions.
4. RPG/Reward — атрибуты, навыки, Coins и achievements только после согласованных contracts.
5. Presentation — ViewModel и UiState по одному экрану.
