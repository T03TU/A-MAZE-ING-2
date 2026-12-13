package maze;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * Coordinates the game: menu flow, profiles, input, the Pac-Dungeon game
 * tick (ghost hunting/fleeing, pickups, combo scoring, hazards, lives),
 * level progression and high-score persistence.
 * <p>
 * Background music is switched exclusively through
 * {@link Soundtracks#playBackground(String)} so pause music never plays on
 * top of in-game music (and vice versa).
 */
public class Controller implements ActionListener, KeyListener, GamePanel.TickListener {
    MazeView view;
    Maze maze;
    Soundtracks ost;
    private boolean paused;

    // Run-wide state carried across levels (GamePanel is recreated per level)
    private int runScore;
    private int runLives = 3;
    private int scoreAtLevelStart;

    // Grim Reaper boss timer (in game ticks; ~90ms each)
    private int bossTimerTicks;
    private boolean bossWarningShown;

    public Controller(MazeView view) throws UnsupportedAudioFileException, IOException {
        this.view = view;
        attachMenu();
        ost = new Soundtracks();
        ost.playBackground("menu");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (" Play ".equals(command)) {
            try {
                view.showUsers();
                attachUsers();
            } catch (SQLException ex) {
                log(ex);
            }
            return;
        }

        if (" Quit ".equals(command)) {
            System.exit(0);
            return;
        }

        // ---------- Profile screen ----------
        if (" Create ".equals(command)) {
            handleCreate();
            return;
        }
        if (" Load ".equals(command)) {
            handleLoad();
            return;
        }
        if (" Delete ".equals(command)) {
            handleDelete();
            return;
        }

        // ---------- Pause screen ----------
        if (" Resume ".equals(command)) {
            resumeFromPause();
            return;
        }
        if (" Restart level ".equals(command)) {
            restartCurrentLevel();
            return;
        }
        if (" Quit to menu ".equals(command)) {
            handleQuitToMenu();
            return;
        }

        // ---------- Completion screen ----------
        if (" Play again ".equals(command)) {
            handlePlayAgain();
            return;
        }
        if (" Main menu ".equals(command)) {
            handleBackToMenu();
            return;
        }
    }

    //------------------------------------------------------------------
    // Profile actions
    //------------------------------------------------------------------
    private void handleCreate() {
        UsersPanel up = view.getUsers();
        String name = up.getPlayer().getText().trim();
        if (name.isEmpty()) {
            up.setStatus("Enter a player name.", UITheme.TEXT_MUT);
            return;
        }
        try {
            if (UsersPanel.DB.createProfile(name)) {
                up.updateDatabase();
                startNewGame(name);
            } else {
                up.setStatus("Profile \"" + name + "\" already exists.", UITheme.TEXT_MUT);
            }
        } catch (SQLException ex) {
            log(ex);
        }
    }

    private void handleLoad() {
        UsersPanel up = view.getUsers();
        String name = String.valueOf(up.getPlayerList().getSelectedValue());
        if ("null".equals(name) || name == null || !up.hasPlayer(name)) {
            up.setStatus("Please select a saved profile.", UITheme.TEXT_MUT);
            return;
        }
        int level = up.playerLevel(name);
        if (level > GamePanel.MAX_LEVEL) {
            ost.playBackground("endGame");
            view.showGameComplete(name, GamePanel.MAX_LEVEL, "0:00", 0, up.playerHighScore(name));
            attachComplete();
            return;
        }
        beginRun(name, level);
    }

    private void handleDelete() {
        UsersPanel up = view.getUsers();
        String name = String.valueOf(up.getPlayerList().getSelectedValue());
        if ("null".equals(name) || name == null) {
            up.setStatus("Please select a profile to delete.", UITheme.TEXT_MUT);
            return;
        }
        if (!up.confirmDelete(name)) {
            return;
        }
        try {
            UsersPanel.DB.deleteProfile(name.trim());
            up.reloadPlayers();
            up.setStatus("Profile \"" + name + "\" deleted.", UITheme.TEXT_MUT);
        } catch (SQLException ex) {
            log(ex);
        }
    }

    //------------------------------------------------------------------
    // Game flow
    //------------------------------------------------------------------
    /** Starts (or restarts) a fresh run at the given level with score 0. */
    private void beginRun(String playerName, int level) {
        runScore = 0;
        runLives = 3;
        paused = false;
        ost.playBackground("ingame");
        maze = new Maze(level);
        view.startMaze(maze, playerName);
        GamePanel game = view.getGame();
        game.setLevel(level);
        game.setScore(runScore);
        game.setLives(runLives);
        scoreAtLevelStart = runScore;
        resetBossTimer(level);
        game.setTickListener(this);
        attachGameKeys();
        game.requestGameFocus();
    }

    private void startNewGame(String playerName) {
        beginRun(playerName, 1);
    }

    private void proceedToNextLevel() {
        GamePanel old = view.getGame();
        String playerName = old.getPlayer();
        runScore = old.getScore();
        runLives = Math.max(1, old.getLives());
        int next = old.getLevel() + 1;
        old.stopTicking();
        saveHighScore(playerName, runScore);
        UsersPanel.DB.SaveData(playerName, next);
        if (view.getUsers() != null) {
            view.getUsers().updateDatabase();
        }
        ost.playBackground("ingame");
        maze = new Maze(next);
        view.startMaze(maze, playerName);
        GamePanel game = view.getGame();
        game.setLevel(next);
        game.setScore(runScore);
        game.setLives(runLives);
        scoreAtLevelStart = runScore;
        resetBossTimer(next);
        game.setTickListener(this);
        attachGameKeys();
        game.requestGameFocus();
    }

    private void restartCurrentLevel() {
        GamePanel old = view.getGame();
        if (old == null) {
            return;
        }
        String playerName = old.getPlayer();
        int level = old.getLevel();
        old.stopTicking();
        paused = false;
        runScore = scoreAtLevelStart;
        runLives = 3;
        ost.playBackground("ingame");
        maze = new Maze(level);
        view.startMaze(maze, playerName);
        GamePanel game = view.getGame();
        game.setLevel(level);
        game.setScore(runScore);
        game.setLives(runLives);
        resetBossTimer(level);
        game.setTickListener(this);
        attachGameKeys();
        game.requestGameFocus();
    }

    private void onWin() {
        GamePanel game = view.getGame();
        game.stopClock();
        int level = game.getLevel();
        long seconds = game.getElapsedSeconds();
        int bonus = 250 + (int) Math.max(0, 400 - seconds * 6) - game.getMoves();
        if (bonus < 50) {
            bonus = 50;
        }
        game.addScore(bonus);
        try {
            ost.startOST("WON");
        } catch (UnsupportedAudioFileException ex) {
            log(ex);
        }
        saveHighScore(game.getPlayer(), game.getScore());
        if (level >= GamePanel.MAX_LEVEL) {
            game.setRunning(false);
            ost.playBackground("endGame");
            view.showGameComplete(game.getPlayer(), level,
                    game.getElapsedTime(), game.getMoves(), game.getScore());
            attachComplete();
        } else {
            ost.stopBackground();
            game.showLevelComplete(new Runnable() {
                @Override
                public void run() {
                    proceedToNextLevel();
                }
            });
        }
    }

    private void onGameOver(GamePanel game) {
        saveHighScore(game.getPlayer(), game.getScore());
        ost.stopBackground();
        game.showGameOver("Caught!",
                "The dungeon's creatures got you on level " + game.getLevel()
                        + ". Score: " + game.getScore(),
                new Runnable() {
                    @Override
                    public void run() {
                        restartCurrentLevel();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        handleQuitToMenu();
                    }
                });
    }

    private void handleQuitToMenu() {
        try {
            if (view.getGame() != null && UsersPanel.DB != null) {
                saveHighScore(view.getGame().getPlayer(), view.getGame().getScore());
                UsersPanel.DB.quitGame(view.getGame().getLevel(), view.getGame().getPlayer());
            }
        } catch (Exception ex) {
            log(ex);
        }
        paused = false;
        if (view.getGame() != null) {
            view.getGame().stopTicking();
            view.getGame().stopClock();
        }
        ost.playBackground("menu");
        view.showMenu();
        attachMenu();
    }

    private void handlePlayAgain() {
        String player = view.getGame().getPlayer();
        view.getGame().stopTicking();
        beginRun(player, 1);
    }

    private void handleBackToMenu() {
        paused = false;
        ost.playBackground("menu");
        view.showMenu();
        attachMenu();
    }

    private void saveHighScore(String player, int score) {
        if (UsersPanel.DB != null && player != null) {
            UsersPanel.DB.saveHighScore(player, score);
        }
    }

    //------------------------------------------------------------------
    // Pause / resume (music + clock + tick stay in sync with the state)
    //------------------------------------------------------------------
    private void pauseGame() {
        GamePanel game = view.getGame();
        if (game == null || paused) {
            return;
        }
        paused = true;
        game.pauseClock();
        ost.playBackground("PAUSE");
        view.showPause();
        attachPauseKeys();
    }

    private void resumeFromPause() {
        GamePanel game = view.getGame();
        if (game == null || !paused) {
            return;
        }
        paused = false;
        ost.playBackground("ingame");
        view.resumeGame();
        game.resumeClock();
        game.requestGameFocus();
    }

    //------------------------------------------------------------------
    // Boss timer: linger too long and the Grim Reaper spawns at the start
    //------------------------------------------------------------------
    private int bossDelayTicks(int level) {
        int seconds = Math.max(25, 55 - (level - 1) * 2); // L1 ~55s -> L16+ 25s
        return (int) (seconds / 0.09);
    }

    private void resetBossTimer(int level) {
        bossTimerTicks = bossDelayTicks(level);
        bossWarningShown = false;
    }

    private void updateBossTimer(GamePanel game, Player player) {
        Chaser boss = maze.getBoss();
        if (boss == null || boss.isActive()) {
            return;
        }
        bossTimerTicks--;
        if (!bossWarningShown && bossTimerTicks <= 55) {
            bossWarningShown = true;
            game.flashWarning("THE REAPER APPROACHES!", 55);
        }
        if (bossTimerTicks <= 0) {
            // Never spawn on top of the player: wait until they have moved
            // away from the starting cell, then retry shortly after.
            Cell start = maze.getStartingPoint();
            int manhattan = Math.abs(player.getX() - start.getX()) + Math.abs(player.getY() - start.getY());
            if (manhattan > 1) {
                maze.spawnBoss();
                game.getCanvas().addScorePopup(start.getX(), start.getY(), "THE REAPER!", UITheme.HAZARD);
                try {
                    ost.startOST("DOWN");
                } catch (UnsupportedAudioFileException ex) {
                    log(ex);
                }
            } else {
                bossTimerTicks = 10;
            }
        }
    }

    //------------------------------------------------------------------
    // Game tick: enemies hunt/flee, boss, projectiles, collisions
    //------------------------------------------------------------------
    @Override
    public void onTick() {
        GamePanel game = view.getGame();
        if (paused || game == null || !game.isRunning() || maze == null) {
            return;
        }
        maze.syncPlayerProgress();
        Player player = maze.getPlayer();
        player.tickVisual();
        updateBossTimer(game, player);

        for (Chaser enemy : maze.getChasers()) {
            boolean stepped = enemy.tick(maze, player);
            if (stepped && enemy.isActive()
                    && enemy.getX() == player.getX() && enemy.getY() == player.getY()) {
                if (enemy.isFrightened()) {
                    eatEnemy(game, enemy);
                } else if (!player.isInvulnerable()) {
                    hitPlayer(game);
                    return;
                }
            }
        }

        Chaser boss = maze.getBoss();
        if (boss != null && boss.isActive()) {
            boolean stepped = boss.tick(maze, player);
            if (stepped && boss.getX() == player.getX() && boss.getY() == player.getY()
                    && !boss.isFrightened() && !player.isInvulnerable()) {
                hitPlayer(game);
                return;
            }
        }

        updateProjectiles(game, player);
    }

    private void eatEnemy(GamePanel game, Chaser enemy) {
        game.addScore(200);
        game.getCanvas().addScorePopup(enemy.getX(), enemy.getY(), "+200", UITheme.GHOST_CYAN);
        enemy.kill(120);
    }

    /** Advances shots, applies wall impacts and enemy hits. */
    private void updateProjectiles(GamePanel game, Player player) {
        java.util.Iterator<Projectile> it = maze.getProjectiles().iterator();
        while (it.hasNext()) {
            Projectile shot = it.next();
            boolean flying = shot.step(maze);
            if (!flying) {
                it.remove();
                continue;
            }
            Chaser hit = null;
            double hitDist = Double.MAX_VALUE;
            for (Chaser enemy : maze.getChasers()) {
                if (!enemy.isActive()) {
                    continue;
                }
                double d = shot.distanceTo(enemy.getVisualX() + 0.5, enemy.getVisualY() + 0.5);
                if (d < 0.55 && d < hitDist) {
                    hitDist = d;
                    hit = enemy;
                }
            }
            Chaser boss = maze.getBoss();
            if (boss != null && boss.isActive()) {
                double d = shot.distanceTo(boss.getVisualX() + 0.5, boss.getVisualY() + 0.5);
                if (d < 0.65 && d < hitDist) {
                    hitDist = d;
                    hit = boss;
                }
            }
            if (hit != null) {
                it.remove();
                damageEnemyByShot(game, hit);
            }
        }
    }

    private void damageEnemyByShot(GamePanel game, Chaser enemy) {
        boolean frightened = enemy.isFrightened();
        int damage = frightened ? (enemy.isBoss() ? 2 : 99) : 1;
        boolean died = enemy.damage(damage);
        if (died) {
            int points;
            if (enemy.isBoss()) {
                points = 1000;
            } else if (frightened) {
                points = 200;
            } else {
                points = enemy.getKind() == Chaser.Kind.SKELETON ? 150 : 100;
            }
            game.addScore(points);
            game.getCanvas().addScorePopup(enemy.getVisualX(), enemy.getVisualY(),
                    "+" + points, enemy.isBoss() ? UITheme.HAZARD : UITheme.PELLET);
            if (enemy.isBoss()) {
                game.getCanvas().addScorePopup(enemy.getVisualX(), enemy.getVisualY() - 0.7,
                        "REAPER DOWN!", UITheme.POWER);
                enemy.deactivate();
                resetBossTimer(game.getLevel());
            } else {
                enemy.kill(120);
            }
        } else {
            String text = enemy.isBoss() ? "HIT!" : "CRACK!";
            game.getCanvas().addScorePopup(enemy.getVisualX(), enemy.getVisualY(), text, UITheme.PELLET);
            try {
                ost.startOST("DOWN");
            } catch (UnsupportedAudioFileException ex) {
                log(ex);
            }
        }
        game.refreshHUD();
    }

    /** Fires one shot (Space), spending a collected dot as ammunition. */
    private void shoot(GamePanel game) {
        Projectile shot = maze.getPlayer().tryShoot();
        if (shot == null) {
            return;
        }
        maze.getProjectiles().add(shot);
        try {
            switch (shot.getDirection()) {
                case UP:    ost.startOST("UP");    break;
                case DOWN:  ost.startOST("DOWN");  break;
                case LEFT:  ost.startOST("LEFT");  break;
                case RIGHT:
                default:    ost.startOST("RIGHT"); break;
            }
        } catch (UnsupportedAudioFileException ex) {
            log(ex);
        }
        game.refreshHUD();
        game.getCanvas().repaint();
    }

    private void hitPlayer(GamePanel game) {
        Player player = maze.getPlayer();
        game.getCanvas().addScorePopup(player.getX(), player.getY(), "OUCH!", UITheme.HAZARD);
        try {
            ost.startOST("DOWN");
        } catch (UnsupportedAudioFileException ex) {
            log(ex);
        }
        int remaining = game.loseLife();
        runLives = remaining;
        if (remaining <= 0) {
            onGameOver(game);
            return;
        }
        maze.resetAfterHit();
        resetBossTimer(game.getLevel());
        player.setInvulnerableTicks(16);
    }

    /** Checks pickups / hazards / ghosts / goal after a successful step. */
    private void afterPlayerMove(GamePanel game) {
        maze.syncPlayerProgress();
        Player player = maze.getPlayer();

        if (maze.win()) {
            onWin();
            return;
        }

        int pelletValue = maze.consumePelletAtPlayer();
        if (pelletValue > 0) {
            player.addAmmo(1); // every collected dot is one round of ammunition
            int multiplier = game.recordPickup();
            int points = pelletValue * multiplier;
            game.addScore(points);
            String text = "+" + points + (multiplier > 1 ? " x2" : "");
            java.awt.Color popupColor = pelletValue >= 50 ? UITheme.POWER : UITheme.PELLET;
            game.getCanvas().addScorePopup(player.getX(), player.getY(), text, popupColor);
            if (pelletValue >= 50) {
                for (Chaser enemy : maze.getChasers()) {
                    enemy.frighten(55);
                }
                Chaser boss = maze.getBoss();
                if (boss != null && boss.isActive()) {
                    boss.frighten(55);
                }
                game.getCanvas().addScorePopup(player.getX(), player.getY() - 0.6, "RUN!", UITheme.GHOST_PINK);
            }
        }

        if (!player.isInvulnerable() && maze.isHazardAt(player.getX(), player.getY())) {
            hitPlayer(game);
            return;
        }

        Chaser boss = maze.getBoss();
        if (boss != null && boss.isActive()
                && boss.getX() == player.getX() && boss.getY() == player.getY()
                && !boss.isFrightened() && !player.isInvulnerable()) {
            hitPlayer(game);
            return;
        }

        for (Chaser enemy : maze.getChasers()) {
            if (!enemy.isActive()) {
                continue;
            }
            if (enemy.getX() == player.getX() && enemy.getY() == player.getY()) {
                if (enemy.isFrightened()) {
                    eatEnemy(game, enemy);
                } else if (!player.isInvulnerable()) {
                    hitPlayer(game);
                }
                break;
            }
        }
    }

    //------------------------------------------------------------------
    // Listener wiring (idempotent: remove before add)
    //------------------------------------------------------------------
    private void attachGameKeys() {
        GamePanel game = view.getGame();
        if (game == null) {
            return;
        }
        game.removeKeyListener(this);
        game.getCanvas().removeKeyListener(this);
        game.addKeyListener(this);
        game.getCanvas().addKeyListener(this);
    }

    private void attachPauseKeys() {
        PauseScreen pause = view.getPauseScreen();
        if (pause == null) {
            return;
        }
        pause.removeKeyListener(this);
        pause.getResume().removeKeyListener(this);
        pause.getRestart().removeKeyListener(this);
        pause.getQuitToMenu().removeKeyListener(this);
        pause.addKeyListener(this);
        pause.getResume().addKeyListener(this);
        pause.getRestart().addKeyListener(this);
        pause.getQuitToMenu().addKeyListener(this);
        pause.removeActionListener(this);
        pause.addActionListener(this);
    }

    private void attachMenu() {
        if (view.getMenu() != null) {
            view.getMenu().removeActionListener(this);
            view.getMenu().addActionListener(this);
        }
    }

    private void attachUsers() {
        if (view.getUsers() != null) {
            view.getUsers().removeActionListener(this);
            view.getUsers().addActionListener(this);
        }
    }

    private void attachComplete() {
        if (view.getComplete() != null) {
            view.getComplete().removeActionListener(this);
            view.getComplete().addActionListener(this);
        }
    }

    //------------------------------------------------------------------
    // Keyboard input (movement + pause)
    //------------------------------------------------------------------
    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_ESCAPE) {
            if (paused) {
                resumeFromPause();
            } else if (view.getGame() != null && view.getGame().isRunning()) {
                pauseGame();
            }
            return;
        }

        GamePanel game = view.getGame();
        if (paused || game == null || !game.isRunning() || maze == null) {
            return;
        }
        boolean moved = false;
        switch (code) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                moved = maze.getPlayer().moveUp();
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                moved = maze.getPlayer().moveDown();
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                moved = maze.getPlayer().moveLeft();
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                moved = maze.getPlayer().moveRight();
                break;
            case KeyEvent.VK_SPACE:
                shoot(game);
                break;
            default:
                break;
        }
        if (moved) {
            game.moveMade();
            afterPlayerMove(game);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    //------------------------------------------------------------------
    // Helpers
    //------------------------------------------------------------------
    private void log(Exception ex) {
        Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
    }
}
