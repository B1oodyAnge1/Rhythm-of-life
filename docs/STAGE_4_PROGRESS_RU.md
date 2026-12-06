# Этап 4 — журнал реализации бизнес-процессов

Дата: 2026-12-06  
Ветка: Dev  
Статус: первый вертикальный срез Task + Reward реализован в исходниках; проверки CI ещё не подтверждены.

## Реализовано в этом срезе

### Task completion
- Добавлен Domain port `TaskCompletionGateway` и `SetTaskCompletionUseCase`.
- Добавлен Room adapter `RoomTaskCompletionGateway`.
- UI/repository сохраняет прежний публичный метод, но передаёт операцию в use case.
- Task status и XP ledger reconciliation выполняются в одной Room transaction.
- Отсутствующая задача больше не игнорируется: возвращается явная ошибка.
- Повторная установка того же состояния не создаёт новую ledger-запись.

### Reward reconciliation
- Добавлен общий Room adapter `RoomXpRewardGateway`.
- Начисление и компенсация выполняются через target-net reconciliation.
- Ledger остаётся append-only.
- Idempotency key формируется из owner/source/revision/target; revision берётся из количества ledger entries данного источника. Повтор после commit приводит к no-op по net target; повторная новая операция после отмены получает новую revision.
- Reward snapshot сохраняет previous net, target и delta.
- Общий gateway подключён к существующим вызовам Task, Habit и Quest, но новый доменный use case на данном шаге создан только для Task.

## Тесты добавлены
- Use case делегирует валидную команду и отклоняет пустой id.
- Повтор completion не удваивает XP.
- Reopen создаёт compensation.
- Повторное completion после reopen создаёт новую ledger revision.
- Неизвестная задача не создаёт ledger entry.
- Существующие habit/quest/family integration tests сохранены.

Тесты добавлены в исходники, но не считаются пройденными до успешного Android CI.

## Не делалось намеренно
- Room schema осталась v1; миграции и новые Entity не добавлялись.
- Не менялись ставки наград и утверждённые формулы.
- Не переносились Habit, Quest, Family, RPG и Presentation целиком.
- Не добавлялись backend, sync, Hilt, новые Gradle modules.
- Не выполнялась массовая переработка UI.

## Следующие вертикальные срезы этапа 4
1. Habit — после закрытия OPEN-301: стабильный period model, расписание, типизированный прогресс и Reward reconciliation.
2. Quest — Offer/Instance state machine и snapshots по утверждённым Q decisions.
3. Family/Contribution — события вкладов, подтверждения, веса и Largest Remainder по FQ decisions.
4. RPG/Reward — атрибуты/скиллы/coins/achievements только после согласованных contracts.
5. Presentation — перенос экранного состояния и действий в ViewModel по одному экрану.

## Проверка
Схема Room не менялась. Требуется запустить `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest` и `:app:assembleDebug`. До зелёного CI статус — NOT VERIFIED.
