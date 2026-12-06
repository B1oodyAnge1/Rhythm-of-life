# QuestLife — переход на Gradle 9.0.0

## Зафиксированные версии

| Компонент | Версия |
|---|---:|
| Gradle | 9.0.0 |
| Android Gradle Plugin | 8.11.0 |
| Kotlin Gradle Plugin | 2.3.10 |
| Compose Compiler plugin | 2.3.10 |
| KSP | 2.3.11 |
| Room | 2.8.5 |
| JDK | 17 |

AGP 9.0 не используется: ему требуется Gradle 9.1 или новее. AGP 8.11.0 выбран из-за ограничения версии Android Studio пользователя. KSP зафиксирован на 2.3.11: начиная с KSP 2.3.12 минимальное требование к AGP повышено до 8.12.0, поэтому KSP 2.3.12+ несовместим с AGP 8.11.0. Версия KSP 2.3.11 выбрана до этого изменения.

**Оговорка:** официальная таблица AGP 8.11 указывает Gradle 8.13 как минимальную/стандартную версию. Поэтому связка Gradle 9.0.0 + AGP 8.11.0 всё ещё требует проверки Gradle Sync и сборкой в целевой Android Studio. Если Gradle выдаст отдельную ошибку совместимости Gradle/AGP, это уже не ошибка KSP.

## Создать Wrapper (Windows)

Открой PowerShell в корне `QuestLife_MVP` и выполни:

```powershell
gradle --version
# Проверь, что версия — Gradle 9.0.0
gradle wrapper --gradle-version 9.0.0 --distribution-type bin
.\gradlew.bat --version
```

Затем в Android Studio выбери Gradle Wrapper и JDK 17.

## Проверка проекта

```powershell
.\gradlew.bat :app:tasks
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Сборка и тесты в среде подготовки архива не запускались: Android SDK, Gradle и ADB отсутствовали. Поэтому compile/runtime verification остаётся обязательным на машине разработчика.
