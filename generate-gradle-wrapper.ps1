$ErrorActionPreference = "Stop"

$versionOutput = gradle --version 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Gradle не найден. Установи Gradle 9.0.0 и добавь его в PATH."
}

$versionText = $versionOutput | Out-String
if ($versionText -notmatch "Gradle 9\.0\.0") {
    throw "Нужен именно Gradle 9.0.0. Текущий вывод: $versionText"
}

gradle wrapper --gradle-version 9.0.0 --distribution-type bin
if ($LASTEXITCODE -ne 0) {
    throw "Не удалось создать Gradle Wrapper."
}

.\gradlew.bat --version
