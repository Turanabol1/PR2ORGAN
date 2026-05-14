@echo off
echo ================================================
echo   Збірка EXE - Система обліку донорів органів
echo ================================================
echo.

REM Крок 1: Збираємо fat JAR
echo [1/3] Компіляція та збірка JAR...
call mvn clean package -DskipTests
if %ERRORLEVEL% neq 0 (
    echo ПОМИЛКА: Не вдалось зібрати JAR
    pause
    exit /b 1
)
echo OK - JAR зібрано

REM Крок 2: Перевіряємо наявність jpackage
echo.
echo [2/3] Перевірка jpackage...
jpackage --version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ПОМИЛКА: jpackage не знайдено.
    echo Потрібен JDK 17+ (не JRE).
    echo Перевірте: java --version
    pause
    exit /b 1
)
echo OK - jpackage знайдено

REM Крок 3: Створюємо EXE інсталятор
echo.
echo [3/3] Створення EXE інсталятора...
mkdir target\dist 2>nul

jpackage ^
  --input target ^
  --main-jar organ-donor-system-1.0.0.jar ^
  --main-class com.organdonor.Launcher ^
  --name "OrganDonorSystem" ^
  --app-version 1.0.0 ^
  --vendor "OrganDonor" ^
  --dest target\dist ^
  --type exe ^
  --win-dir-chooser ^
  --win-menu ^
  --win-shortcut ^
  --win-menu-group "OrganDonorSystem" ^
  --java-options "--add-opens java.base/java.lang=ALL-UNNAMED" ^
  --java-options "--add-opens java.base/java.util=ALL-UNNAMED"

if %ERRORLEVEL% neq 0 (
    echo.
    echo ПОМИЛКА при створенні EXE.
    echo Можлива причина: не встановлений WiX Toolset.
    echo Завантажте: https://github.com/wixtoolset/wix3/releases
    echo Або використайте JAR файл: target\organ-donor-system-1.0.0.jar
    pause
    exit /b 1
)

echo.
echo ================================================
echo   ГОТОВО!
echo   EXE файл знаходиться у: target\dist\
echo ================================================
pause
