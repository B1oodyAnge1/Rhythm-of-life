# Architecture

Target: Clean Architecture + MVVM, organized by business process.

Dependency direction:
Presentation → Domain ← Data.
Domain must not depend on Android, Compose, Room or UI classes. Data implements domain repository contracts. Compose renders UiState and emits UiEvent; ViewModels orchestrate use cases and expose Flow/StateFlow.

Current state: supplied MVP code is in a single app module. The folders at repository root are a target organization, not yet enabled Gradle modules. Migrate incrementally and keep the app buildable after each step.

Local-first MVP. Backend and synchronization are deferred.
