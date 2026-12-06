# Gradle Wrapper

The wrapper properties file pins Gradle 9.0.0. The wrapper JAR binary still needs to be restored from the source package or regenerated using an installed Gradle 9.0.0:

```powershell
gradle wrapper --gradle-version 9.0.0 --distribution-type bin
```

Run this command from the repository root. Do not create an empty JAR placeholder.
