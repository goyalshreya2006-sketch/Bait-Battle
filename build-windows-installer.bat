@echo off
setlocal
cd /d "%~dp0"
where jpackage >nul 2>nul
if errorlevel 1 (
  echo jpackage was not found. Install JDK 17 or newer and add its bin folder to PATH.
  pause
  exit /b 1
)
if not exist dist mkdir dist
if not exist out mkdir out
javac -encoding UTF-8 -d out src\LANSnakeArena.java
if errorlevel 1 pause & exit /b 1
copy /Y assets\neon-snake-wallpaper.png out\neon-snake-wallpaper.png >nul
copy /Y assets\bait-battle-logo.png out\bait-battle-logo.png >nul
copy /Y assets\bait-battle-icon.png out\bait-battle-icon.png >nul
jar --create --file dist\LANSnakeArena.jar --main-class LANSnakeArena -C out .
if errorlevel 1 pause & exit /b 1
if exist installer rmdir /s /q installer
jpackage --type exe --name BaitBattle --app-version 1.0.0 --input dist --main-jar LANSnakeArena.jar --main-class LANSnakeArena --dest installer --icon assets\BaitBattle.ico --win-menu --win-shortcut --vendor "Student Project"
if errorlevel 1 (
  echo.
  echo Installer creation failed. Check that WiX Toolset 3 is installed and available in PATH.
  pause
  exit /b 1
)
echo.
echo Installer created in installer folder.
pause
