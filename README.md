# Bait Battle

A neon-themed Snake game written in Java (Swing) with a one-player mode and a two-player mode over a local network (LAN, TCP sockets).

## Features
- **1 Player** mode with a saved **top-5 high score** table
- **2 Player** mode over LAN: one computer hosts, the other joins using the host's IPv4 address
- Player names and a choice of 8 snake colours
- Red food (+10 points) and golden bonus food (+30 points)
- 2-minute timer, pause/resume, restart, and winner/draw messages
- **Back** button on the game screen to return to the menu and switch modes without restarting
- Neon start menu with custom logo and wallpaper

## Requirements
- JDK 17 or newer
- For 2-player: both computers on the same Wi-Fi/LAN, and Java allowed through the firewall on private networks

## Run
**Windows:** double-click `run.bat` (compiles the source and starts the game).

**Manual:**
```
javac -encoding UTF-8 -d out src/LANSnakeArena.java
java -cp out LANSnakeArena
```
Make sure `assets/` images are available on the classpath or in an `assets` folder next to where you run the game (`run.bat` copies them automatically).

## How to play
- Move with the **arrow keys** or **W A S D**.
- Eat food to score. Hitting a wall or a snake ends the round.
- Use **PAUSE** and **RESTART** at the bottom of the screen, and **BACK** (top-left) to return to the menu.

### 1 Player
Choose **PLAY → 1 PLAYER**, enter your name and colour. Your best score is shown live as `BEST`, and the **HIGH SCORES** button shows the top 5. Scores are saved in `LANSnakeArena-highscores.txt` in your user home folder.

### 2 Players (LAN)
1. On Computer 1 choose **2 PLAYERS → HOST GAME**.
2. Find its IPv4 address: open Command Prompt and run `ipconfig`.
3. On Computer 2 choose **2 PLAYERS → JOIN GAME** and enter that address.
4. If you cannot connect, check that both computers are on the same network and that TCP port **5055** is allowed through the host's firewall. Do not expose this port to the public internet.

The host runs the game logic; the joining player sends key presses and displays the state received from the host.

## Project structure
```
src/LANSnakeArena.java   Game source (menus, game window, engine, networking, high scores)
assets/                  Logo, icons and wallpaper
dist/LANSnakeArena.jar   Prebuilt runnable jar
run.bat                  Compile and run on Windows
build-windows-installer.bat   Builds a Windows installer with jpackage
```

Run the prebuilt jar with: `java -jar dist/LANSnakeArena.jar`

## Windows installer (optional)
`build-windows-installer.bat` uses `jpackage` (JDK 17+, plus WiX Toolset on Windows) to create an `.exe` installer that bundles a Java runtime.

## Tech
Java, Swing/AWT, TCP sockets, multithreading, file I/O.
