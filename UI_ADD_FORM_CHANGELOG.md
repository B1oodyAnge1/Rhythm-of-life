# UI change log — task and habit creation

## 0.3.0
- Rebuilt the task/habit modal bottom sheet to follow the user's supplied two-screen reference.
- Added in-sheet tabs for Task and Habit, with a teal active state and underline.
- Task form: title field with leading icon and four equal priority choices (None, Low, Medium, High) with matching status markers.
- Habit form: title field, four tracking modes (Binary, Count, Duration, Numeric) as selectable rows with descriptions, and target/unit inputs for non-binary modes.
- Added a full-width teal primary action, scrolling, keyboard insets and navigation-bar insets.
- Preserved existing repository calls and Room persistence; no schema or domain behavior changes.
- Corrected the Gradle wrapper distribution URL from the pre-release 9.0-milestone-1 to the documented stable 9.0.0.

## Verification
- Source-level review completed.
- :app:assembleDebug was attempted with the wrapper in offline mode, but Gradle 9.0.0 was not cached and the environment could not resolve services.gradle.org. Compilation and runtime behavior remain unverified.
