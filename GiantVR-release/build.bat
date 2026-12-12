@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle 8.x is required. Install Gradle and add it to PATH.
  exit /b 1
)
java -version 2>&1 | findstr /C:"17." >nul
if errorlevel 1 (
  echo Java 17 is required. Select a JDK 17 installation before building.
  exit /b 1
)
gradle --no-daemon clean build
if errorlevel 1 exit /b %errorlevel%
echo.
echo Build complete. Jar: build\libs\giantvr-1.0.0.jar
