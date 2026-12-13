package maze;

/**
 * A single shot fired by the cowboy hero. Position is continuous in cell
 * coordinates (cell (i,j) spans [i, i+1) x [j, j+1), centre at i+0.5).
 * Moves axis-aligned in small sub-steps so wall crossings are detected
 * exactly against the maze passages; dies on walls or after a max range.
 */
public class Projectile {
    private double x;
    private double y;
    private final Player.Direction direction;
    private final double speed = 0.45; // cells per tick
    private int lifeTicks = 48;
    private boolean alive = true;

    public Projectile(double x, double y, Player.Direction direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    /** Advances one game tick. Returns false when the shot is spent. */
    public boolean step(Maze maze) {
        if (!alive) {
            return false;
        }
        double dx = 0;
        double dy = 0;
        switch (direction) {
            case RIGHT: dx = 1; break;
            case LEFT:  dx = -1; break;
            case DOWN:  dy = 1; break;
            case UP:    dy = -1; break;
            default:    break;
        }
        int substeps = 3;
        double stepLen = speed / substeps;
        for (int s = 0; s < substeps; s++) {
            double nx = x + dx * stepLen;
            double ny = y + dy * stepLen;
            if (maze.projectileWallHit(x, y, nx, ny)) {
                // Clamp to the boundary it struck.
                if (dx > 0) { x = Math.floor(x) + 1 - 0.02; }
                if (dx < 0) { x = Math.floor(x) + 0.02; }
                if (dy > 0) { y = Math.floor(y) + 1 - 0.02; }
                if (dy < 0) { y = Math.floor(y) + 0.02; }
                alive = false;
                return false;
            }
            x = nx;
            y = ny;
        }
        if (--lifeTicks <= 0) {
            alive = false;
        }
        return alive;
    }

    /** Centre distance to an enemy's visual centre (cell coordinates). */
    public double distanceTo(double centerX, double centerY) {
        double ddx = x - centerX;
        double ddy = y - centerY;
        return Math.sqrt(ddx * ddx + ddy * ddy);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public Player.Direction getDirection() { return direction; }
    public boolean isAlive() { return alive; }
    public void kill() { alive = false; }
}
