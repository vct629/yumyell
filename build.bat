@echo off
REM Simple build script for Windows
where gradle >nul 2>nul
if %ERRORLEVEL% neq 0 (
  echo Gradle not found. Please install Gradle or use the Gradle wrapper.
  exit /b 1
)
gradle clean shadowJar
echo Build complete. JAR: build\libs\UngratefulBarbers-all.jar
pause