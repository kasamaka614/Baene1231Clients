@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle is not installed or not on PATH. Install Gradle 9.2+ and retry.
  pause
  exit /b 1
)
gradle build
if errorlevel 1 pause
