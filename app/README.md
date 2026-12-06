# Android application

Current delivery remains a single Android application module. Kotlin, Jetpack Compose, Coroutines and Flow are the selected stack.

Responsibilities:
- application entry point and navigation;
- composition of feature screens and ViewModels;
- dependency injection composition root when Hilt is integrated;
- Android resources and manifest.

Do not split production code into Gradle modules until package dependencies and build configuration are migrated and verified. Existing MVP code is the baseline; this directory is not evidence that every planned feature is complete.
