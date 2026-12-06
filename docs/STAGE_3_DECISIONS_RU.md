# Этап 3 — реестр архитектурных решений и открытых вопросов
Дата: 2026-12-06 • Базовый commit: 36c6fc6814e4d417bf262f247ac980b2be1b8ef1

## Решения этапа
| ID | Решение | Статус | Последствие |
|---|---|---|---|
| ADR-301 | Clean Architecture + MVVM как логические границы внутри app-модуля | APPROVED FOR IMPLEMENTATION | Без необоснованного Gradle split |
| ADR-302 | Domain независим от Android/Compose/Room; Presentation → Domain; Data реализует Domain contracts | APPROVED FOR IMPLEMENTATION | Перенос по процессам |
| ADR-303 | Task/Habit/Reward/Quest/Family/RPG — отдельные процессы с явными контрактами | APPROVED FOR IMPLEMENTATION | Без прямых DAO-вызовов соседних доменов |
| ADR-304 | Ledger — источник истины Character XP; append-only + compensation | PRESERVE APPROVED RULE | Нет второго баланса |
| ADR-305 | Room v1 и legacy данные сохраняются; schema change только explicit migration | APPROVED FOR IMPLEMENTATION | На этапе 3 БД не меняется |
| ADR-306 | Backend/accounts/sync остаются deferred | DEFERRED | Не создавать сетевые слои сейчас |
| ADR-307 | Межпроцессные события — типизированные контракты; универсальный EventBus не вводить | APPROVED FOR IMPLEMENTATION | Минимальные связи |
| ADR-308 | UI получает UiState и отправляет UI events; бизнес-логика не в Compose/ViewModel | APPROVED FOR IMPLEMENTATION | QuestLifeRoot переносить постепенно |
| ADR-309 | Retry Reward использует стабильный commandId; UUID на каждую попытку не является идемпотентностью | APPROVED FOR IMPLEMENTATION | Проверки в транзакции и unique key |
| ADR-310 | Legacy записи не преобразовываются без однозначного mapping | APPROVED FOR IMPLEMENTATION | Защита данных |

## Открытые вопросы
| ID | Вопрос | Блокирует |
|---|---|---|
| OPEN-301 | HabitPeriod/periodId для daily/weekly/interval/multiple slots, timezone и DST | Habit schema |
| OPEN-302 | Snapshot format и ключи последовательных Reward adjustments одного source | Reward v2 |
| OPEN-303 | Tie-breaker Largest Remainder при равных остатках | Contribution allocation |
| OPEN-304 | Участники/роли и права подтверждения — точная сверка FQ specs | Family migration |
| OPEN-305 | Полный каталог Achievement criteria/definitions | Achievement schema |
| OPEN-306 | Storage contracts Coins/debt/FIFO/shop/entitlement | Economy persistence |
| OPEN-307 | Legacy quest mapping без изменения source key | Quest migration |

## Не утверждается этим этапом
Не меняются XP/Coins balance values, progression/reward formulas, Q-01..Q-04, FQ-01/03/04/05/06. Не создаются таблицы и миграции. Не добавляются backend, sync, WorkManager, Hilt без отдельной необходимости. Функции и данные не удаляются.

## Следующий шаг
Этап 4: реализация одного процесса за раз. Начать с Task + Reward boundary без изменения Room schema; затем Habit после закрытия OPEN-301.
