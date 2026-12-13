# A MAZE ING

A 20-level Java maze game with a cowboy hero, dot-powered shooting, spiders, skeletons, and a Grim Reaper boss that spawns if you take too long.

> Navigate procedurally generated dungeons, collect dots for points and ammunition, shoot the creatures hunting you, grab power pellets to turn the tables — and reach the glowing exit before the Reaper comes calling. Every level is guaranteed winnable: a safe route from start to goal always exists, no matter the difficulty.

## Features

- **20 levels** of procedurally generated mazes, growing from 5×5 to 24×24
- **Original cowboy hero** — a stickman with a cowboy hat and red poncho, animated walk cycle, direction-facing pistol with recoil, smooth slide movement, and invulnerability blink after a hit
- **Shooting mechanic** — maze dots are ammunition: every dot you collect is one round, every shot spends one
- **Spiders & skeletons** — fast, erratic spiders and sturdy 2-hit skeletons that hunt you through the corridors
- **Grim Reaper boss** — linger too long in a level and he spawns at your starting cell (5 HP, fastest enemy in the game)
- **Power pellets** — temporarily frighten all enemies so they flee and can be eaten for big points
- **Hazard tiles** — ember traps lurking in the side passages
- **Score system** — pellets, enemy kills, combo multiplier, and level-clear time bonus, with per-profile high scores saved in a local Derby database
- **Guaranteed fair mazes** — traps are never placed on the solution route, and enemies/boss may never occupy route cells ahead of you, so a winning path always exists
- **Adaptive difficulty** — enemies get faster, hazards multiply, and the boss comes sooner as levels progress
- **Music & sound** — looping menu/in-game/pause/end-game soundtracks (played exclusively, never overlapping) plus shot and win cues

## How to Play

### Objective

Reach the glowing exit on the far side of the maze to clear the level. Clear all 20 levels to win the game. Collect dots along the way for score and ammo — but remember: every side passage you explore is where the spiders, skeletons, and traps are waiting.

### Controls

| Key | Action |
|---|---|
| `W A S D` or Arrow keys | Move |
| `Space` | Shoot (costs 1 dot of ammunition) |
| `Esc` | Pause / resume |

Tip: you turn to face the direction you last tried to move, even into a wall — so tap a direction, then Space, to shoot that way.

### Rules

- **Lives:** You start with 3 lives per run. Touching a spider, skeleton, the Reaper, or an ember trap costs 1 life and sends you back to the starting cell with a brief invulnerability window. Lose all 3 and the run ends — retry the level from your level-start score.
- **Dots = ammo:** Each dot collected adds 1 round. Each shot spends 1 round. Out of ammo? Go eat dots. Shot cooldown is short, so tapping Space while holding a line of dots is a valid strategy.
- **Combo:** Eating dots in quick succession (5 within ~2 seconds) doubles points until the chain breaks.
- **Power pellets:** The large white dots frighten all enemies (and slow the Reaper) for a few seconds. Frightened spiders/skeletons flee and can be eaten on touch or one-shot for bonus points.
- **Boss timer:** A countdown runs from the moment you enter each level (about 55 seconds on Level 1, tightening to 25 seconds on later levels). At ~5 seconds left, a warning flashes: *"THE REAPER APPROACHES!"* He then spawns at your starting cell and hunts you. Kill him (5 hits) for +1000 and a fresh countdown — or finish the level before he arrives.
- **Pause:** Esc pauses everything — game tick, timer, and music switch to the pause track. Resume, restart the level, or quit to the menu from there. Your progress (level reached) is saved when you quit to menu.

### Scoring

| Action | Points |
|---|---|
| Normal dot | 10 (×2 during combo) |
| Power pellet | 50 (×2 during combo) |
| Eat frightened enemy | 200 |
| Shoot spider | 100 |
| Shoot skeleton | 150 |
| Defeat the Grim Reaper | 1000 |
| Level clear bonus | 250 + up to 400 speed bonus − moves (minimum +50) |

Your best score is saved per profile and shown on the profile screen and the end-of-game summary.

### Enemies

| Enemy | Levels | HP | Behaviour |
|---|---|---|---|
| **Spider** | 1, then 6+ | 1 | Fast, and skitters unpredictably — sometimes a quarter of its steps go sideways |
| **Skeleton** | 2–5, then 6+ | 2 | Slower but relentless; first hit cracks and stuns it, second kills |
| **Grim Reaper (boss)** | Timer-spawned, all levels | 5 | Fastest in the game, hunts you from the start cell; frightened shots deal double damage |

Shot enemies respawn at their home corner after a short delay, so ammo management matters all level long.

### Why every level is always winnable

Each maze's solution route is computed before anything is placed:

- Ember traps are **never** placed on the solution route.
- Enemies and the boss may occupy off-route cells and route cells *behind* your progress — but **never ahead of you**, and never the start or goal cells.
- If a creature ever finds itself stranded ahead of you (e.g. after you backtrack), it vacates the route immediately.

So the direct road to the exit is always physically clear. The risk is a choice: detour for pellets, ammo, and combos — or make a beeline for the exit and score less.

## Getting Started

### Requirements

- A JDK (the project targets Java 8; newer JDKs work — just expect deprecation warnings for `-source 8`)
- No extra installs: Derby (`lib/derby.jar`, `lib/derbyclient.jar`) and the Princeton stdlib (`lib/stdlib-package.jar`) are bundled in `lib/`

### Build (command line)

```powershell
javac -source 1.8 -target 1.8 -cp "lib\derby.jar;lib\derbyclient.jar;lib\stdlib-package.jar" -d build\classes src\maze\*.java

java -cp "build\classes;lib\derby.jar;lib\derbyclient.jar;lib\stdlib-package.jar" maze.Main
```

Or open the project in NetBeans (it's a NetBeans/Ant project — `build.xml`) and press **Run**.

### First run

The game creates its Derby database automatically in the `A_MAZE_ING/` folder on your first launch (existing saves are migrated automatically when new fields are added). Create a profile, and you're off.

## Tech Stack

- **Language:** Java 8
- **UI:** Swing (custom-drawn canvas rendering, no image assets)
- **Database:** Apache Derby (embedded)
- **Build:** NetBeans/Ant (`build.xml`), or plain `javac` as above
- **Audio:** `javax.sound.sampled` clips from `resources/` (original soundtracks included)

## Project Structure

```
src/maze/
  Main.java            entry point
  Controller.java      input, game tick, collisions, scoring, boss timer, music switching
  MazeView.java        main window + screen switching (menu/profiles/game/pause/end)
  Maze.java            level state: walls, pellets, hazards, enemies, solution-route guarantee
  MazeCanvas.java      rendering: dungeon, cowboy hero, spiders, skeletons, Reaper, shots
  Chaser.java          enemy entity (spider/skeleton/Reaper kinds, HP, hunt/flee AI)
  Player.java          cowboy hero state: facing, animation, ammo, shooting
  Projectile.java      tracer shots with exact wall collision
  GamePanel.java       HUD (score/lives/ammo), timers, overlays
  MenuPanel.java / UsersPanel.java / PauseScreen.java / GameCompletePanel.java
  UITheme.java         Pac-Dungeon palette + semantic type/button factories
  Soundtracks.java     exclusive background music + sound effects
  Database.java        Derby profiles, levels, high scores
resources/             music clips and bundled Derby distribution
lib/                   derby.jar, derbyclient.jar, stdlib-package.jar
```

## Credits / Notes

- Soundtracks and artwork are original (all visuals are drawn in code with Swing `Graphics2D`).
- The guaranteed-route algorithm (solution-path protection for hazards and enemy movement) keeps every generated level beatable at any difficulty.
