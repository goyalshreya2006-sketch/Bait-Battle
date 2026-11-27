@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\LANSnakeArena.java
if errorlevel 1 pause & exit /b 1
copy /Y assets\neon-snake-wallpaper.png out\neon-snake-wallpaper.png >nul
copy /Y assets\bait-battle-logo.png out\bait-battle-logo.png >nul
copy /Y assets\bait-battle-icon.png out\bait-battle-icon.png >nul
java -cp out LANSnakeArena
