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

AGP 9.0 не используется: ему требуется Gradle 9.1 или новее. AGP 8.11.0 выбран как поддерживаемая целевая версия. KSP закреплён на 2.3.11: начиная с KSP 2.3.12 минимальное требование к AGP повышено до 8.12.0, поэтому KSP 2.3.12+ несовместим с AGP 8.11.0.

**Оговорка:** release notes AGP 8.11.0 указывают Gradle 8.13 как минимальную/стандартную версию. Поэтому сочетание Gradle 9.0.0 + AGP 8.11.0 требует проверки Gradle Sync и сборкой в целевой Android Studio. Если возникнет ошибка совместимости Gradle/AGP, попробуйте Gradle 8.13, не меняя остальные плагины наугад.

## Создать Wrapper (Windows)

Откройте PowerShell в корне проекта:
```powershell
gradle --version
gradle wrapper --gradle-version 9.0.0 --distribution-type bin
.\gradlew.bat --version
```

Затем в Android Studio выберите Gradle Wrapper и JDK 17.

## Проверка проекта

```powershell
.\gradlew.bat :app:tasks
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:assembleDebug
```

Сборка и тесты в среде подготовки архива не запускались: Android SDK, Gradle и ADB отсутствовали. Compile/runtime verification остаётся обязательной на машине разработчика.
