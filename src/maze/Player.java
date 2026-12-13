package maze;

/**
 * The cowboy hero (stickman with cowboy hat and red poncho — fully original
 * artwork drawn in {@code MazeCanvas}). Grid position is logical
 * (cell-based movement); a separate interpolated visual position
 * ({@link #getVisualX()}/{@link #getVisualY()}) gives smooth, alive motion
 * between cells. The hero also tracks facing direction, an animation frame
 * (walk cycle), a wall-bump flag, a post-hit invulnerability window, and
 * dot ammunition for shooting ({@link #getAmmo()}): every collected maze
 * dot adds one round, every shot spends one.
 */
public class Player extends Cell implements Navigator {

    public enum Direction { UP, DOWN, LEFT, RIGHT }

    Cell[][] mazeMap;
    private Direction direction = Direction.RIGHT;
    private int prevX;
    private int prevY;
    private float progress = 1f;
    private int animTick;
    private boolean bumped;
    private int invulnerableTicks;
    private int ammo;
    private int shootCooldownTicks;
    private int recoilTicks;

    public Player(int x, int y, Cell[][] maze) {
        super(x, y);
        this.mazeMap = maze;
        this.prevX = x;
        this.prevY = y;
    }

    @Override
    public boolean moveDown() {
        direction = Direction.DOWN;
        if (getY() < mazeMap.length - 1
                && mazeMap[getX()][getY()].isS()
                && mazeMap[getX()][getY() + 1].isN()) {
            prevX = getX(); prevY = getY(); progress = 0f; bumped = false;
            setY(getY() + 1);
            return true;
        }
        bumped = true;
        return false;
    }

    @Override
    public boolean moveLeft() {
        direction = Direction.LEFT;
        if (getX() > 0
                && mazeMap[getX()][getY()].isW()
                && mazeMap[getX() - 1][getY()].isE()) {
            prevX = getX(); prevY = getY(); progress = 0f; bumped = false;
            setX(getX() - 1);
            return true;
        }
        bumped = true;
        return false;
    }

    @Override
    public boolean moveRight() {
        direction = Direction.RIGHT;
        if (getX() < mazeMap.length - 1
                && mazeMap[getX()][getY()].isE()
                && mazeMap[getX() + 1][getY()].isW()) {
            prevX = getX(); prevY = getY(); progress = 0f; bumped = false;
            setX(getX() + 1);
            return true;
        }
        bumped = true;
        return false;
    }

    @Override
    public boolean moveUp() {
        direction = Direction.UP;
        if (getY() > 0
                && mazeMap[getX()][getY()].isN()
                && mazeMap[getX()][getY() - 1].isS()) {
            prevX = getX(); prevY = getY(); progress = 0f; bumped = false;
            setY(getY() - 1);
            return true;
        }
        bumped = true;
        return false;
    }

    /** Teleports back to a spawn cell (used after a hit) with no slide. */
    public void resetTo(Cell spawn) {
        setX(spawn.getX());
        setY(spawn.getY());
        prevX = getX();
        prevY = getY();
        progress = 1f;
        bumped = false;
        direction = Direction.RIGHT;
    }

    /**
     * Fires a shot in the facing direction, spending one collected dot as
     * ammunition. Returns null (no shot) when out of ammo or still cooling
     * down between shots.
     */
    public Projectile tryShoot() {
        if (ammo <= 0 || shootCooldownTicks > 0) {
            return null;
        }
        ammo--;
        shootCooldownTicks = 3;
        recoilTicks = 2;
        double dx = 0;
        double dy = 0;
        switch (direction) {
            case RIGHT: dx = 1; break;
            case LEFT:  dx = -1; break;
            case DOWN:  dy = 1; break;
            case UP:    dy = -1; break;
            default:    break;
        }
        double sx = getX() + 0.5 + dx * 0.45;
        double sy = getY() + 0.5 + dy * 0.45;
        return new Projectile(sx, sy, direction);
    }

    public void addAmmo(int rounds) {
        ammo = Math.max(0, ammo + rounds);
    }

    public void setAmmo(int rounds) {
        ammo = Math.max(0, rounds);
    }

    public int getAmmo() { return ammo; }
    public int getShootCooldownTicks() { return shootCooldownTicks; }
    public int getRecoilTicks() { return recoilTicks; }
    public boolean isMoving() { return progress < 1f; }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    /** Advances animation/interpolation by one game tick. Called by the controller. */
    public void tickVisual() {
        animTick++;
        if (progress < 1f) {
            progress = Math.min(1f, progress + 0.34f);
        }
        if (invulnerableTicks > 0) {
            invulnerableTicks--;
        }
        if (shootCooldownTicks > 0) {
            shootCooldownTicks--;
        }
        if (recoilTicks > 0) {
            recoilTicks--;
        }
    }

    public double getVisualX() {
        return prevX + (getX() - prevX) * progress;
    }

    public double getVisualY() {
        return prevY + (getY() - prevY) * progress;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getAnimTick() {
        return animTick;
    }

    public boolean isBumped() {
        return bumped;
    }

    public boolean isInvulnerable() {
        return invulnerableTicks > 0;
    }

    public void setInvulnerableTicks(int ticks) {
        this.invulnerableTicks = Math.max(0, ticks);
    }
}
