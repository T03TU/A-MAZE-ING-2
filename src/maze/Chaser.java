package maze;

import java.awt.Color;
import java.util.Random;

/**
 * A dungeon enemy: a skittering <b>spider</b> (1 HP, fast &amp; erratic), a
 * sturdy <b>skeleton</b> (2 HP, steady), or — when spawned by the boss
 * timer — the <b>Grim Reaper</b> (5 HP, fastest). Moves one cell at a time
 * on its own tick cadence: normally it hunts via BFS shortest path through
 * chaser-enterable cells; spiders occasionally skitter sideways; while
 * frightened (after a power pellet) enemies flee (and the Reaper merely
 * slows its pursuit rather than being edible).
 * <p>
 * The winnability guarantee (see {@link Maze#canChaserEnter}) is preserved
 * for every kind, including the boss: enemies may never occupy
 * solution-route cells ahead of the player's progress.
 */
public class Chaser {

    public enum Kind { SPIDER, SKELETON, REAPER }

    private int x;
    private int y;
    private int spawnX;
    private int spawnY;
    private int prevX;
    private int prevY;
    private float progress = 1f;
    private Player.Direction direction = Player.Direction.LEFT;
    private final Color color;
    private final Kind kind;
    private final int maxHp;
    private int hp;
    private final int moveEveryTicks;
    private int moveCounter;
    private int graceTicks;
    private int frightenedTicks;
    private int stunTicks;
    private int respawnTicks;
    private boolean active = true;
    private int animTick;
    private final Random rnd = new Random();

    public Chaser(int x, int y, Color color, int moveEveryTicks) {
        this(x, y, color, moveEveryTicks, Kind.SPIDER);
    }

    public Chaser(int x, int y, Color color, int moveEveryTicks, Kind kind) {
        this.x = x;
        this.y = y;
        this.spawnX = x;
        this.spawnY = y;
        this.prevX = x;
        this.prevY = y;
        this.color = color;
        this.kind = kind != null ? kind : Kind.SPIDER;
        this.maxHp = maxHpFor(this.kind);
        this.hp = this.maxHp;
        this.moveEveryTicks = Math.max(1, moveEveryTicks);
    }

    private static int maxHpFor(Kind kind) {
        switch (kind) {
            case SKELETON: return 2;
            case REAPER:   return 5;
            case SPIDER:
            default:       return 1;
        }
    }

    /** Returns the enemy to its spawn cell, fully healed and active. */
    public void resetToSpawn(int grace) {
        x = spawnX;
        y = spawnY;
        prevX = x;
        prevY = y;
        progress = 1f;
        moveCounter = 0;
        frightenedTicks = 0;
        stunTicks = 0;
        respawnTicks = 0;
        hp = maxHp;
        active = true;
        graceTicks = Math.max(0, grace);
    }

    /** Removes the enemy from play (boss despawn / before first boss spawn). */
    public void deactivate() {
        active = false;
        respawnTicks = 0;
        frightenedTicks = 0;
        stunTicks = 0;
        hp = maxHp;
    }

    /** Kills the enemy; normal enemies respawn at their spawn after a delay. */
    public void kill(int respawnDelayTicks) {
        active = false;
        respawnTicks = Math.max(0, respawnDelayTicks);
        frightenedTicks = 0;
        stunTicks = 0;
        hp = maxHp;
    }

    /**
     * Applies shot damage.
     * @return true if this damage destroyed the enemy.
     */
    public boolean damage(int amount) {
        if (!active || amount <= 0) {
            return false;
        }
        hp -= amount;
        if (hp <= 0) {
            hp = 0;
            return true;
        }
        // Survived: brief stun (longer for skeletons, short stagger for Reaper).
        stunTicks = kind == Kind.SKELETON ? 12 : kind == Kind.REAPER ? 5 : 0;
        return false;
    }

    public void frighten(int ticks) {
        frightenedTicks = Math.max(0, ticks);
    }

    public boolean isFrightened() {
        return frightenedTicks > 0;
    }

    public boolean isBoss() {
        return kind == Kind.REAPER;
    }

    public Kind getKind() { return kind; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public boolean isActive() { return active; }
    public int getStunTicks() { return stunTicks; }

    /**
     * Advances one game tick. Returns {@code true} if the enemy stepped to a
     * new cell this tick (so the controller can check collisions).
     * <p>
     * Winnability guarantee (see {@link Maze#canChaserEnter}): enemies may
     * never occupy solution-route cells ahead of the player's progress.
     * When the player is on the route, enemies hunt the route cell
     * <b>behind</b> the player (pressure from behind, route ahead stays
     * clear); when the player detours off-route for pellets, they hunt the
     * player directly through the off-route cells.
     */
    public boolean tick(Maze maze, Player player) {
        animTick++;
        if (progress < 1f) {
            progress = Math.min(1f, progress + 0.34f);
        }
        if (!active) {
            // Normal enemies respawn at their (off-route) spawn after a delay.
            if (kind != Kind.REAPER && respawnTicks > 0) {
                respawnTicks--;
                if (respawnTicks <= 0) {
                    resetToSpawn(18);
                }
            }
            return false;
        }
        if (frightenedTicks > 0) {
            frightenedTicks--;
        }
        if (stunTicks > 0) {
            stunTicks--;
            return false;
        }
        if (graceTicks > 0) {
            graceTicks--;
            return false;
        }
        moveCounter++;
        if (moveCounter < moveEveryTicks) {
            return false;
        }
        moveCounter = 0;

        // Stranded ahead of the player on the route (only possible after
        // backtracking): vacate to an enterable neighbour, else respawn at
        // the (off-route) spawn — the route ahead must never stay blocked.
        // (The Reaper's spawn is the player's start cell, index 0, which is
        // never ahead of progress, so respawning there is always safe.)
        int ghostIdx = maze.getSolutionIndex(x, y);
        if (ghostIdx > maze.getPlayerPathIndex()) {
            int[] exit = maze.anyEnterableStep(x, y);
            if (exit == null) {
                resetToSpawn(14);
                return false;
            }
            return applyStep(exit);
        }

        int playerIdx = maze.getSolutionIndex(player.getX(), player.getY());
        int tx;
        int ty;
        if (playerIdx > 0) {
            int[] behind = maze.getSolutionCellAt(playerIdx - 1);
            tx = behind[0];
            ty = behind[1];
        } else {
            tx = player.getX();
            ty = player.getY();
        }

        int[] step;
        if (isFrightened()) {
            step = maze.fleeStepRestricted(x, y, player.getX(), player.getY());
            if (step == null) {
                step = maze.anyEnterableStep(x, y);
            }
        } else if (kind == Kind.SPIDER && rnd.nextInt(4) == 0) {
            // Spiders skitter unpredictably a quarter of the time.
            step = maze.randomEnterableStep(x, y, rnd);
            if (step == null) {
                step = maze.nextStepTowardsRestricted(x, y, tx, ty);
            }
        } else {
            step = maze.nextStepTowardsRestricted(x, y, tx, ty);
            if (step == null) {
                step = maze.wanderStepTowards(x, y, tx, ty);
            }
        }
        if (step == null) {
            return false;
        }
        return applyStep(step);
    }

    private boolean applyStep(int[] step) {
        prevX = x;
        prevY = y;
        int dx = step[0] - x;
        int dy = step[1] - y;
        x = step[0];
        y = step[1];
        progress = 0f;
        if (dx > 0) {
            direction = Player.Direction.RIGHT;
        } else if (dx < 0) {
            direction = Player.Direction.LEFT;
        } else if (dy > 0) {
            direction = Player.Direction.DOWN;
        } else if (dy < 0) {
            direction = Player.Direction.UP;
        }
        return true;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getSpawnX() { return spawnX; }
    public int getSpawnY() { return spawnY; }
    public double getVisualX() { return prevX + (x - prevX) * progress; }
    public double getVisualY() { return prevY + (y - prevY) * progress; }
    public Player.Direction getDirection() { return direction; }
    public Color getColor() { return color; }
    public int getAnimTick() { return animTick; }
    public int getGraceTicks() { return graceTicks; }
    public int getFrightenedTicks() { return frightenedTicks; }
}
