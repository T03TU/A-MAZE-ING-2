package maze;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * The in-game screen: maze canvas, HUD (player, level, score, lives, ammo,
 * moves, timer, controls hint), a 90ms game tick, and overlay cards for
 * level complete / game over. Input is handled by {@link Controller}
 * (KeyListener); gameplay ticks arrive via {@link TickListener}.
 */
public final class GamePanel extends JPanel {
    public static int WORLD_WIDTH = 600, WORLD_HEIGHT = 600;
    public static final int MAX_LEVEL = 20;

    /** Called every game tick (~90ms) while the run is active. */
    public interface TickListener {
        void onTick();
    }

    private static final long serialVersionUID = 1L;

    private final Maze maze;
    private final String player;
    private final MazeCanvas canvas;

    private final JLabel hudPlayer;
    private final JLabel hudLevel;
    private final JLabel hudScore;
    private final JLabel hudLives;
    private final JLabel hudAmmo;
    private final JLabel hudMoves;
    private final JLabel hudTime;
    private final JLabel hudControls;

    private final Timer clock;
    private final Timer tickTimer;
    private TickListener tickListener;
    private int tickCount;
    private long startMillis;
    private long accumulatedMillis;
    private boolean clockPaused;
    private int moves;
    private int level;
    private int score;
    private int lives = 3;
    private int comboCount;
    private int lastPickupTick = -1000000;
    private int warningUntilTick = -1;
    private boolean running = true;

    static final String DEFAULT_HINT = "WASD / Arrows move  \u00b7  Space shoot  \u00b7  Esc pause";

    // Level-complete overlay pieces
    private JPanel dimmer;
    private JPanel card;
    private JLabel ovlTitle;
    private JLabel ovlSub;
    private JButton ovlAction;

    public GamePanel(Maze maze, String player) {
        super(new BorderLayout(0, 0));
        setBackground(UITheme.BG);
        this.maze = maze;
        this.player = player;
        this.level = 1;
        this.moves = 0;
        this.startMillis = System.currentTimeMillis();

        // ---- North HUD -------------------------------------------------
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(UITheme.SURFACE);
        top.setBorder(new EmptyBorder(8, 16, 8, 16));
        hudPlayer = UITheme.label("Player:  " + player, UITheme.FONT_HUD, UITheme.TEXT);
        hudLevel = UITheme.label("Level " + level, UITheme.FONT_HUD, UITheme.PRIMARY);
        hudScore = UITheme.label("Score:  0", UITheme.FONT_HUD, UITheme.PAC);
        hudLives = UITheme.label("Lives:  3", UITheme.FONT_HUD, UITheme.TEXT_MUT);
        hudAmmo = UITheme.label("Ammo:  0", UITheme.FONT_HUD, UITheme.PELLET);
        hudMoves = UITheme.label("Moves:  0", UITheme.FONT_HUD, UITheme.TEXT_MUT);
        hudTime = UITheme.label("Time:  0:00", UITheme.FONT_HUD, UITheme.TEXT_MUT);
        // Fixed widths so changing text (timer ticking) cannot resize/clip them.
        hudLevel.setPreferredSize(new Dimension(90, 24));
        hudScore.setPreferredSize(new Dimension(130, 24));
        hudLives.setPreferredSize(new Dimension(90, 24));
        hudAmmo.setPreferredSize(new Dimension(100, 24));
        hudMoves.setPreferredSize(new Dimension(120, 24));
        hudTime.setPreferredSize(new Dimension(120, 24));
        JPanel leftHud = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        leftHud.setBackground(UITheme.SURFACE);
        leftHud.add(hudPlayer);
        leftHud.add(hudLevel);
        JPanel rightHud = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightHud.setBackground(UITheme.SURFACE);
        rightHud.add(hudScore);
        rightHud.add(hudLives);
        rightHud.add(hudAmmo);
        top.add(leftHud, BorderLayout.WEST);
        top.add(rightHud, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // ---- Center: maze canvas --------------------------------------
        canvas = new MazeCanvas();
        canvas.setMaze(maze);
        canvas.setPreferredSize(new Dimension(WORLD_WIDTH, WORLD_HEIGHT));
        canvas.setBackground(UITheme.BG);
        canvas.setLayout(new BorderLayout());
        add(canvas, BorderLayout.CENTER);

        // ---- South HUD: moves/time west, centered controls hint -------
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBackground(UITheme.SURFACE);
        bottom.setBorder(new EmptyBorder(6, 16, 6, 16));
        hudControls = UITheme.centeredHintLabel(DEFAULT_HINT);
        JPanel midHud = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        midHud.setBackground(UITheme.SURFACE);
        midHud.add(hudMoves);
        midHud.add(hudTime);
        bottom.add(midHud, BorderLayout.WEST);
        bottom.add(hudControls, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // ---- Clock ----------------------------------------------------
        clock = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateTime();
            }
        });
        clock.start();

        // ---- Game tick (animation + ghosts + combo), ~90ms -------------
        tickTimer = new Timer(90, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!running) {
                    return;
                }
                tickCount++;
                if (warningUntilTick > 0 && tickCount >= warningUntilTick) {
                    hudControls.setText(DEFAULT_HINT);
                    hudControls.setForeground(UITheme.TEXT_DIM);
                    warningUntilTick = -1;
                }
                if (tickListener != null) {
                    tickListener.onTick();
                }
                canvas.repaint();
            }
        });
        tickTimer.start();
        updateHUD();

        setFocusable(true);
        requestFocusInWindow();
    }

    //------------------------------------------------------------------
    // Level / HUD
    //------------------------------------------------------------------
    public void setLevel(int level) {
        this.level = level;
        updateHUD();
    }

    public int getLevel() {
        return level;
    }

    public Maze getMaze() {
        return maze;
    }

    public String getPlayer() {
        return player;
    }

    private void updateHUD() {
        hudLevel.setText("Level " + level);
        hudScore.setText("Score:  " + score);
        hudLives.setText("Lives:  " + lives);
        hudAmmo.setText("Ammo:  " + (maze != null && maze.getPlayer() != null ? maze.getPlayer().getAmmo() : 0));
        hudMoves.setText("Moves:  " + moves);
        updateTime();
    }

    /** Refreshes HUD values that live in the model (e.g. ammo after a shot). */
    public void refreshHUD() {
        updateHUD();
    }

    /** Temporarily replaces the controls hint with a warning message. */
    public void flashWarning(String message, int ticks) {
        hudControls.setText(message);
        hudControls.setForeground(UITheme.HAZARD);
        warningUntilTick = tickCount + Math.max(1, ticks);
    }

    private long elapsedMillis() {
        if (clockPaused) {
            return accumulatedMillis;
        }
        return accumulatedMillis + (System.currentTimeMillis() - startMillis);
    }

    private void updateTime() {
        long elapsed = elapsedMillis() / 1000L;
        long min = elapsed / 60L;
        long sec = elapsed % 60L;
        hudTime.setText(String.format("Time:  %d:%02d", min, sec));
    }

    public String getElapsedTime() {
        long elapsed = elapsedMillis() / 1000L;
        long min = elapsed / 60L;
        long sec = elapsed % 60L;
        return String.format("%d:%02d", min, sec);
    }

    public int getMoves() {
        return moves;
    }

    /** Called by the controller whenever the player successfully moves. */
    public void moveMade() {
        moves++;
        updateHUD();
        canvas.repaint();
    }

    //------------------------------------------------------------------
    // Score / lives / combo
    //------------------------------------------------------------------
    public void setScore(int score) {
        this.score = Math.max(0, score);
        updateHUD();
    }

    public void addScore(int points) {
        score += points;
        updateHUD();
    }

    public int getScore() {
        return score;
    }

    public void setLives(int lives) {
        this.lives = Math.max(0, lives);
        updateHUD();
    }

    public int loseLife() {
        lives = Math.max(0, lives - 1);
        updateHUD();
        return lives;
    }

    public int getLives() {
        return lives;
    }

    /**
     * Registers a pellet pickup for combo purposes.
     * @return score multiplier (x2 after 5 quick pickups within ~2s).
     */
    public int recordPickup() {
        if (tickCount - lastPickupTick <= 22) {
            comboCount++;
        } else {
            comboCount = 1;
        }
        lastPickupTick = tickCount;
        return comboCount >= 5 ? 2 : 1;
    }

    public int getComboCount() {
        return comboCount;
    }

    public int getTickCount() {
        return tickCount;
    }

    public long getElapsedSeconds() {
        return elapsedMillis() / 1000L;
    }

    //------------------------------------------------------------------
    // Game tick control
    //------------------------------------------------------------------
    public void setTickListener(TickListener listener) {
        this.tickListener = listener;
    }

    public void startTicking() {
        if (running && !tickTimer.isRunning()) {
            tickTimer.start();
        }
    }

    public void pauseTicking() {
        tickTimer.stop();
    }

    public void stopTicking() {
        tickTimer.stop();
    }

    //------------------------------------------------------------------
    // Clock control
    //------------------------------------------------------------------
    /** Resumes the clock (also used to start it after a freeze). */
    public void startClock() {
        if (clockPaused) {
            startMillis = System.currentTimeMillis();
            clockPaused = false;
            clock.start();
            updateTime();
        } else if (!clock.isRunning()) {
            clock.start();
        }
        if (running && !tickTimer.isRunning()) {
            tickTimer.start();
        }
    }

    /** Freezes the clock (and game tick), keeping elapsed time for display. */
    public void stopClock() {
        if (!clockPaused) {
            accumulatedMillis += System.currentTimeMillis() - startMillis;
            clockPaused = true;
        }
        clock.stop();
        tickTimer.stop();
        updateTime();
    }

    /** Pauses the clock while the pause menu is shown. */
    public void pauseClock() {
        stopClock();
    }

    /** Resumes the clock after the pause menu. */
    public void resumeClock() {
        startClock();
    }

    public void requestGameFocus() {
        // Focus the GamePanel itself so its KeyListener receives WASD/arrow
        // events. Do NOT move focus to the canvas — that would steal key
        // events and break movement.
        requestFocusInWindow();
    }

    //------------------------------------------------------------------
    // Win / level-complete overlay
    //------------------------------------------------------------------
    public void showLevelComplete(final Runnable onNext) {
        running = false;
        stopClock();
        String title = "Level complete!";
        String sub = "Score " + getScore() + "  \u00b7  " + getMoves() + " moves  \u00b7  "
                + getElapsedTime();
        showOverlay(title, sub, "Next level", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideOverlay();
                if (onNext != null) {
                    onNext.run();
                }
            }
        });
    }

    public void showGameOver(String title, String sub, final Runnable onRetry,
                             final Runnable onMenu) {
        running = false;
        stopClock();
        showOverlay(title, sub, "Retry level", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideOverlay();
                if (onRetry != null) {
                    onRetry.run();
                }
            }
        }, "Quit to menu", new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hideOverlay();
                if (onMenu != null) {
                    onMenu.run();
                }
            }
        });
    }

    private JButton ovlSecondary;

    private void showOverlay(String title, String sub, String actionText,
                             final ActionListener onAction) {
        showOverlay(title, sub, actionText, onAction, null, null);
    }

    private void showOverlay(String title, String sub, String actionText,
                             final ActionListener onAction,
                             String secondaryText, final ActionListener onSecondary) {
        hideOverlay();

        dimmer = new JPanel(new BorderLayout());
        dimmer.setOpaque(true);
        dimmer.setBackground(new Color(0, 0, 0, 160));

        card = new JPanel(new GridBagLayout());
        card.setOpaque(true);
        card.setBackground(UITheme.SURFACE);
        card.setPreferredSize(new Dimension(460, secondaryText != null ? 310 : 260));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(24, 28, 24, 28)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;
        gbc.gridwidth = 1;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        ovlTitle = UITheme.centeredHeadingLabel(title);
        card.add(ovlTitle, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 22, 0);
        ovlSub = UITheme.centeredSubtitleLabel(sub);
        card.add(ovlSub, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, secondaryText != null ? 12 : 0, 0);
        ovlAction = UITheme.primaryButton(actionText);
        Dimension actBtn = new Dimension(220, 50);
        ovlAction.setPreferredSize(actBtn);
        ovlAction.setMinimumSize(actBtn);
        ovlAction.addActionListener(onAction);
        card.add(ovlAction, gbc);

        if (secondaryText != null) {
            gbc.gridy = 3;
            gbc.insets = new Insets(0, 0, 0, 0);
            ovlSecondary = UITheme.secondaryButton(secondaryText);
            ovlSecondary.setPreferredSize(actBtn);
            ovlSecondary.setMinimumSize(actBtn);
            ovlSecondary.addActionListener(onSecondary);
            card.add(ovlSecondary, gbc);
        }

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card); // single component: centered, never stretched/clipped
        dimmer.add(center, BorderLayout.CENTER);

        canvas.add(dimmer, BorderLayout.CENTER);
        canvas.revalidate();
        canvas.repaint();
        ovlAction.requestFocusInWindow();
    }

    public void hideOverlay() {
        if (dimmer != null) {
            canvas.remove(dimmer);
            dimmer = null;
            card = null;
            ovlTitle = null;
            ovlSub = null;
            ovlAction = null;
            ovlSecondary = null;
            canvas.revalidate();
            canvas.repaint();
            // Return focus to the game panel so WASD/arrows still work.
            requestGameFocus();
        }
    }

    public MazeCanvas getCanvas() {
        return canvas;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
        if (!running) {
            tickTimer.stop();
        }
    }
}
