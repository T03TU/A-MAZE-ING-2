package maze;

import edu.princeton.cs.introcs.StdRandom;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * A single Pac-Dungeon level: the wall grid plus pellets, power pellets,
 * ember hazards, spider/skeleton chasers, the Grim Reaper boss (inactive
 * until the controller's timer spawns it at the start cell), and projectiles.
 * <p>
 * Placement is fairness-aware: a BFS solution path from start to goal is
 * computed first and hazards are <b>never</b> placed on it, so every level
 * stays winnable. Pellets/power pellets avoid start, goal and hazards;
 * enemy/boss spawns respect the route-protection rule (see
 * {@link #canChaserEnter}).
 */
public class Maze extends MazeGeneration {
    private int dimension;
    private int level;
    private Cell[][] maze;
    private Cell goal;
    private Cell startingPoint;
    private Player player;

    private final List<Chaser> chasers = new ArrayList<Chaser>();
    private final List<Projectile> projectiles = new ArrayList<Projectile>();
    private Chaser boss;
    private boolean[][] pellets;
    private boolean[][] powerPellets;
    private boolean[][] hazards;
    private int pelletsRemaining;

    // The guaranteed-safe solution route (start -> goal). Hazards are never
    // placed on it, and ghosts may never occupy cells ahead of the player's
    // current progress on it — so a winning route always exists.
    private List<int[]> solutionPathCells = new ArrayList<int[]>();
    private int[][] solutionIndex;
    private int lastVisitedSolutionIndex;

    public Maze(int level) {
        super();
        this.level = level < 1 ? 1 : level;
        dimension = mazeDimension(this.level);
        System.out.println("Initializing maze..... (level " + this.level + ", " + dimension + "x" + dimension + ")");
        init();
    }

    private void init() {
        maze = new Cell[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                maze[i][j] = new Cell(i, j);
            }
        }
        boolean generated = false;
        while (!generated) {
            try {
                maze = generatePath(0, 0, maze);
                generated = true;
            } catch (ArrayIndexOutOfBoundsException e) {
                System.err.println("Error generating maze ");
            }
        }
        startingPoint = spawnCoordinates();
        player = new Player(startingPoint.getX(), startingPoint.getY(), maze);
        goal = goalCoordinates();
        placeEntities();
        spawnChasers();
        boss = new Chaser(startingPoint.getX(), startingPoint.getY(),
                UITheme.REAPER_CLOAK, 2, Chaser.Kind.REAPER);
        boss.deactivate(); // spawns later, on the controller's boss timer
        System.out.println("Starting point: " + startingPoint.getX() + ", " + startingPoint.getY());
        System.out.println("Goal point: " + goal.getX() + ", " + goal.getY());
        System.out.println("Pellets: " + pelletsRemaining + "  Enemies: " + chasers.size());
    }

    // Spawn & Goal coordinates ---------------------------------------------
    private Cell spawnCoordinates() {
        int randomizer = StdRandom.uniform(4);
        Cell spawnLocation = null;
        switch (randomizer) {
            case 0:
                spawnLocation = maze[0][0];
                break;
            case 1:
                spawnLocation = maze[0][maze.length - 1];
                break;
            case 2:
                spawnLocation = maze[maze.length - 1][0];
                break;
            case 3:
                spawnLocation = maze[maze.length - 1][maze.length - 1];
                break;
        }
        return spawnLocation;
    }

    private Cell goalCoordinates() {
        if (startingPoint.getX() == 0 && startingPoint.getY() == 0) {
            goal = maze[dimension - 1][dimension - 1];
        } else if (startingPoint.getX() == dimension - 1 && startingPoint.getY() == 0) {
            goal = maze[0][dimension - 1];
        } else if (startingPoint.getX() == dimension - 1 && startingPoint.getY() == dimension - 1) {
            goal = maze[0][0];
        } else if (startingPoint.getX() == 0 && startingPoint.getY() == dimension - 1) {
            goal = maze[dimension - 1][0];
        }
        return goal;
    }

    public boolean win() {
        return player.getX() == goal.getX() && player.getY() == goal.getY();
    }

    // Walkability & pathfinding --------------------------------------------
    /** True if (nx,ny) is in bounds and a passage exists from (x,y) to it. */
    public boolean canPass(int x, int y, int nx, int ny) {
        if (nx < 0 || ny < 0 || nx >= dimension || ny >= dimension) {
            return false;
        }
        if (nx == x + 1 && ny == y) {
            return maze[x][y].isE() && maze[nx][ny].isW();
        }
        if (nx == x - 1 && ny == y) {
            return maze[x][y].isW() && maze[nx][ny].isE();
        }
        if (nx == x && ny == y + 1) {
            return maze[x][y].isS() && maze[nx][ny].isN();
        }
        if (nx == x && ny == y - 1) {
            return maze[x][y].isN() && maze[nx][ny].isS();
        }
        return false;
    }

    private List<int[]> neighbours(int x, int y) {
        List<int[]> out = new ArrayList<int[]>(4);
        int[][] dirs = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
        for (int[] d : dirs) {
            int nx = x + d[0];
            int ny = y + d[1];
            if (canPass(x, y, nx, ny)) {
                out.add(new int[]{nx, ny});
            }
        }
        return out;
    }

    /** BFS distance map from a cell (-1 = unreachable). Indexed [x][y]. */
    public int[][] distancesFrom(int sx, int sy) {
        int[][] dist = new int[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                dist[i][j] = -1;
            }
        }
        Queue<int[]> q = new ArrayDeque<int[]>();
        dist[sx][sy] = 0;
        q.add(new int[]{sx, sy});
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] n : neighbours(cur[0], cur[1])) {
                if (dist[n[0]][n[1]] < 0) {
                    dist[n[0]][n[1]] = dist[cur[0]][cur[1]] + 1;
                    q.add(n);
                }
            }
        }
        return dist;
    }

    /** Full BFS path from start to target (excluding start, including target), or null. */
    public List<int[]> findPath(int sx, int sy, int tx, int ty) {
        int[][] dist = distancesFrom(sx, sy);
        if (dist[tx][ty] < 0) {
            return null;
        }
        List<int[]> path = new ArrayList<int[]>();
        int cx = tx;
        int cy = ty;
        while (!(cx == sx && cy == sy)) {
            path.add(new int[]{cx, cy});
            boolean moved = false;
            for (int[] n : neighbours(cx, cy)) {
                if (dist[n[0]][n[1]] == dist[cx][cy] - 1) {
                    cx = n[0];
                    cy = n[1];
                    moved = true;
                    break;
                }
            }
            if (!moved) {
                return null;
            }
        }
        Collections.reverse(path);
        return path;
    }

    /** First step of the BFS shortest path, or null if already there/unreachable. */
    public int[] nextStepTowards(int sx, int sy, int tx, int ty) {
        if (sx == tx && sy == ty) {
            return null;
        }
        List<int[]> path = findPath(sx, sy, tx, ty);
        if (path == null || path.isEmpty()) {
            return null;
        }
        return path.get(0);
    }

    /** Neighbour that maximises BFS distance from the threat cell (fleeing). */
    public int[] fleeStep(int sx, int sy, int tx, int ty) {
        int[][] dist = distancesFrom(tx, ty);
        int[] best = null;
        int bestDist = -2;
        for (int[] n : neighbours(sx, sy)) {
            int d = dist[n[0]][n[1]];
            if (d > bestDist) {
                bestDist = d;
                best = n;
            }
        }
        return best;
    }

    // Guaranteed-safe solution route -----------------------------------------
    /** Builds solutionIndex: -1 off-path, else 0 (start) .. n (goal). */
    private void computeSolution() {
        solutionIndex = new int[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                solutionIndex[i][j] = -1;
            }
        }
        solutionPathCells = new ArrayList<int[]>();
        solutionPathCells.add(new int[]{startingPoint.getX(), startingPoint.getY()});
        List<int[]> path = findPath(startingPoint.getX(), startingPoint.getY(), goal.getX(), goal.getY());
        if (path != null) {
            solutionPathCells.addAll(path);
        }
        for (int k = 0; k < solutionPathCells.size(); k++) {
            int[] c = solutionPathCells.get(k);
            solutionIndex[c[0]][c[1]] = k;
        }
        lastVisitedSolutionIndex = 0;
    }

    public int getSolutionIndex(int x, int y) {
        return solutionIndex == null ? -1 : solutionIndex[x][y];
    }

    public int[] getSolutionCellAt(int index) {
        if (index < 0 || index >= solutionPathCells.size()) {
            return null;
        }
        return solutionPathCells.get(index);
    }

    /**
     * Player's progress along the solution route: their index when standing
     * on the route, otherwise the last route cell they stood on (the junction
     * where they detoured). Ghosts may never move ahead of this point.
     */
    public int getPlayerPathIndex() {
        if (player != null && solutionIndex != null) {
            int idx = solutionIndex[player.getX()][player.getY()];
            if (idx >= 0) {
                return idx;
            }
        }
        return lastVisitedSolutionIndex;
    }

    /** Records the player's route progress (call after every successful move). */
    public void syncPlayerProgress() {
        if (player != null && solutionIndex != null) {
            int idx = solutionIndex[player.getX()][player.getY()];
            if (idx >= 0) {
                lastVisitedSolutionIndex = idx;
            }
        }
    }

    /**
     * Ghost legality rule — the core winnability guarantee:
     * ghosts may enter any off-route cell and route cells <b>behind</b> the
     * player's progress (plus the junction cell itself when the player has
     * detoured off-route), but never route cells ahead of the player and
     * never the start or goal cells. The route ahead is therefore always
     * physically clear of ghosts.
     */
    public boolean canChaserEnter(int x, int y) {
        if ((x == startingPoint.getX() && y == startingPoint.getY())
                || (x == goal.getX() && y == goal.getY())) {
            return false;
        }
        int idx = getSolutionIndex(x, y);
        if (idx < 0) {
            return true;
        }
        int progress = getPlayerPathIndex();
        if (idx < progress) {
            return true;
        }
        if (idx == progress) {
            // The junction/current route cell — enterable unless the player
            // is standing on it right now.
            return !(player != null && x == player.getX() && y == player.getY());
        }
        return false;
    }

    /** BFS distances from a target over chaser-enterable cells only. */
    public int[][] distancesFromRestricted(int tx, int ty) {
        int[][] dist = new int[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                dist[i][j] = -1;
            }
        }
        Queue<int[]> q = new ArrayDeque<int[]>();
        dist[tx][ty] = 0;
        q.add(new int[]{tx, ty});
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] n : neighbours(cur[0], cur[1])) {
                if (dist[n[0]][n[1]] < 0 && canChaserEnter(n[0], n[1])) {
                    dist[n[0]][n[1]] = dist[cur[0]][cur[1]] + 1;
                    q.add(n);
                }
            }
        }
        return dist;
    }

    /** First restricted-BFS step toward a target, or null if none exists. */
    public int[] nextStepTowardsRestricted(int sx, int sy, int tx, int ty) {
        if (sx == tx && sy == ty) {
            return null;
        }
        int[][] dist = distancesFromRestricted(tx, ty);
        if (dist[sx][sy] <= 0) {
            return null;
        }
        for (int[] n : neighbours(sx, sy)) {
            if (canChaserEnter(n[0], n[1]) && dist[n[0]][n[1]] == dist[sx][sy] - 1) {
                return n;
            }
        }
        return null;
    }

    /** Fleeing step restricted to chaser-enterable cells. */
    public int[] fleeStepRestricted(int sx, int sy, int tx, int ty) {
        int[][] dist = distancesFrom(tx, ty);
        int[] best = null;
        int bestDist = -2;
        for (int[] n : neighbours(sx, sy)) {
            if (!canChaserEnter(n[0], n[1])) {
                continue;
            }
            int d = dist[n[0]][n[1]];
            if (d > bestDist) {
                bestDist = d;
                best = n;
            }
        }
        return best;
    }

    /** Any enterable neighbour (patrol fallback), or null if boxed in. */
    public int[] anyEnterableStep(int sx, int sy) {
        for (int[] n : neighbours(sx, sy)) {
            if (canChaserEnter(n[0], n[1])) {
                return n;
            }
        }
        return null;
    }

    /** Enterable neighbour minimising full-graph distance to a target (fallback pursuit). */
    public int[] wanderStepTowards(int sx, int sy, int tx, int ty) {
        int[][] dist = distancesFrom(tx, ty);
        int[] best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int[] n : neighbours(sx, sy)) {
            if (!canChaserEnter(n[0], n[1])) {
                continue;
            }
            int d = dist[n[0]][n[1]];
            if (d >= 0 && d < bestDist) {
                bestDist = d;
                best = n;
            }
        }
        return best;
    }

    // Entity placement (fairness-aware) --------------------------------------
    private void placeEntities() {
        pellets = new boolean[dimension][dimension];
        powerPellets = new boolean[dimension][dimension];
        hazards = new boolean[dimension][dimension];

        computeSolution();
        boolean[][] onSolution = new boolean[dimension][dimension];
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                onSolution[i][j] = solutionIndex[i][j] >= 0;
            }
        }

        List<int[]> offSolution = new ArrayList<int[]>();
        List<int[]> allCandidates = new ArrayList<int[]>();
        for (int i = 0; i < dimension; i++) {
            for (int j = 0; j < dimension; j++) {
                if ((i == startingPoint.getX() && j == startingPoint.getY())
                        || (i == goal.getX() && j == goal.getY())) {
                    continue;
                }
                allCandidates.add(new int[]{i, j});
                if (!onSolution[i][j]) {
                    offSolution.add(new int[]{i, j});
                }
            }
        }

        Random rnd = new Random();
        Collections.shuffle(offSolution, rnd);

        // Spicy hazards: 2 + level/2, capped and limited by available cells.
        int hazardCount = Math.min(2 + level / 2, Math.min(offSolution.size(), 16));
        for (int k = 0; k < hazardCount; k++) {
            int[] c = offSolution.get(k);
            hazards[c[0]][c[1]] = true;
        }

        Collections.shuffle(allCandidates, rnd);
        List<int[]> pelletCells = new ArrayList<int[]>();
        for (int[] c : allCandidates) {
            if (!hazards[c[0]][c[1]]) {
                pelletCells.add(c);
            }
        }
        int powerCount = Math.min(2 + level / 6, 6);
        powerCount = Math.min(powerCount, pelletCells.size());
        for (int k = 0; k < powerCount; k++) {
            int[] c = pelletCells.remove(pelletCells.size() - 1);
            powerPellets[c[0]][c[1]] = true;
        }
        int normalCount = Math.min((int) (pelletCells.size() * 0.45), 110);
        normalCount = Math.min(normalCount, pelletCells.size());
        for (int k = 0; k < normalCount; k++) {
            int[] c = pelletCells.get(k);
            pellets[c[0]][c[1]] = true;
        }
        pelletsRemaining = normalCount + powerCount;
    }

    private void spawnChasers() {
        chasers.clear();
        int[][] dist = distancesFrom(startingPoint.getX(), startingPoint.getY());
        int ghostCount = level >= 6 ? 2 : 1;

        // Preferred spawns: corners that are NOT on the solution route,
        // ranked farthest from the player start first.
        List<int[]> spawns = new ArrayList<int[]>();
        int[][] cornerCoords = {{0, 0}, {0, dimension - 1}, {dimension - 1, 0}, {dimension - 1, dimension - 1}};
        for (int[] c : cornerCoords) {
            if ((c[0] == startingPoint.getX() && c[1] == startingPoint.getY())
                    || (c[0] == goal.getX() && c[1] == goal.getY())
                    || getSolutionIndex(c[0], c[1]) >= 0) {
                continue;
            }
            spawns.add(c);
        }
        Collections.sort(spawns, (a, b) -> Integer.compare(dist[b[0]][b[1]], dist[a[0]][a[1]]));

        // Fallback: farthest off-route cells (degenerate mazes where the
        // route passes through the free corners). If the route covers every
        // cell there is no safe ghost spawn — the level simply has no
        // chaser, keeping the guaranteed route clear.
        if (spawns.size() < ghostCount) {
            List<int[]> rest = new ArrayList<int[]>();
            for (int i = 0; i < dimension; i++) {
                for (int j = 0; j < dimension; j++) {
                    if (getSolutionIndex(i, j) >= 0
                            || (i == startingPoint.getX() && j == startingPoint.getY())
                            || (i == goal.getX() && j == goal.getY())) {
                        continue;
                    }
                    boolean taken = false;
                    for (int[] s : spawns) {
                        if (s[0] == i && s[1] == j) { taken = true; break; }
                    }
                    if (!taken) {
                        rest.add(new int[]{i, j});
                    }
                }
            }
            Collections.sort(rest, (a, b) -> Integer.compare(dist[b[0]][b[1]], dist[a[0]][a[1]]));
            for (int[] c : rest) {
                if (spawns.size() >= ghostCount) {
                    break;
                }
                spawns.add(c);
            }
        }

        // Enemy mix by level: L1 spider, L2-5 skeleton, L6+ spider + skeleton.
        Chaser.Kind[] kinds;
        if (level >= 6) {
            kinds = new Chaser.Kind[]{Chaser.Kind.SPIDER, Chaser.Kind.SKELETON};
        } else if (level >= 2) {
            kinds = new Chaser.Kind[]{Chaser.Kind.SKELETON};
        } else {
            kinds = new Chaser.Kind[]{Chaser.Kind.SPIDER};
        }
        int spiderEvery = Math.max(3, 7 - level / 4);       // fast, gets faster
        int skeletonEvery = Math.max(4, spiderEvery + 2);   // steadier, slower
        for (int g = 0; g < kinds.length && g < ghostCount && g < spawns.size(); g++) {
            int[] s = spawns.get(g);
            Chaser.Kind kind = kinds[g];
            Color color = kind == Chaser.Kind.SPIDER ? UITheme.SPIDER_BODY : UITheme.BONE;
            int every = kind == Chaser.Kind.SPIDER ? spiderEvery : skeletonEvery;
            Chaser enemy = new Chaser(s[0], s[1], color, every, kind);
            enemy.resetToSpawn(22); // ~2s grace at level start
            chasers.add(enemy);
        }
    }

    /** Spawns (or respawns) the Grim Reaper at the player's starting cell. */
    public void spawnBoss() {
        if (boss != null) {
            boss.resetToSpawn(16);
        }
    }

    public boolean isBossActive() {
        return boss != null && boss.isActive();
    }

    /** Random enterable neighbour (spider skittering), or null if boxed in. */
    public int[] randomEnterableStep(int sx, int sy, Random rnd) {
        List<int[]> options = new ArrayList<int[]>();
        for (int[] n : neighbours(sx, sy)) {
            if (canChaserEnter(n[0], n[1])) {
                options.add(n);
            }
        }
        if (options.isEmpty()) {
            return null;
        }
        return options.get(rnd.nextInt(options.size()));
    }

    /**
     * True if a projectile moving from (fromX,fromY) to (toX,toY) (continuous
     * cell coordinates) would cross a wall. Same-cell moves never hit.
     */
    public boolean projectileWallHit(double fromX, double fromY, double toX, double toY) {
        int fx = (int) Math.floor(fromX);
        int fy = (int) Math.floor(fromY);
        int tx = (int) Math.floor(toX);
        int ty = (int) Math.floor(toY);
        if (fx == tx && fy == ty) {
            return false;
        }
        return !canPass(fx, fy, tx, ty);
    }

    // Pickups ------------------------------------------------------------------
    /** @return 0 = none, 10 = pellet, 50 = power pellet. */
    public int consumePelletAtPlayer() {
        int x = player.getX();
        int y = player.getY();
        if (powerPellets[x][y]) {
            powerPellets[x][y] = false;
            pelletsRemaining--;
            return 50;
        }
        if (pellets[x][y]) {
            pellets[x][y] = false;
            pelletsRemaining--;
            return 10;
        }
        return 0;
    }

    public boolean isHazardAt(int x, int y) {
        return hazards != null && hazards[x][y];
    }

    public boolean isPelletAt(int x, int y) {
        return pellets != null && pellets[x][y];
    }

    public boolean isPowerAt(int x, int y) {
        return powerPellets != null && powerPellets[x][y];
    }

    /** Respawn helper: player + enemies back to their spawns, brief grace. */
    public void resetAfterHit() {
        player.resetTo(startingPoint);
        lastVisitedSolutionIndex = 0;
        projectiles.clear();
        for (Chaser g : chasers) {
            g.resetToSpawn(14);
        }
        if (boss != null) {
            boss.deactivate();
        }
    }

    // Getters ------------------------------------------------------------------
    public Cell getStartingPoint() { return startingPoint; }
    public Cell getGoal() { return goal; }
    public Player getPlayer() { return player; }
    public int getDimension() { return dimension; }
    public int getLevel() { return level; }
    public Cell[][] getMaze() { return maze; }
    public List<Chaser> getChasers() { return chasers; }
    /** Alias: the chaser list holds spiders/skeletons (not the boss). */
    public List<Chaser> getEnemies() { return chasers; }
    public Chaser getBoss() { return boss; }
    public List<Projectile> getProjectiles() { return projectiles; }
    public boolean[][] getPellets() { return pellets; }
    public boolean[][] getPowerPellets() { return powerPellets; }
    public boolean[][] getHazards() { return hazards; }
    public int getPelletsRemaining() { return pelletsRemaining; }

    // Maze levels --------------------------------------------------------------
    private int mazeDimension(int level) {
        int lvl = level < 1 ? 1 : level;
        return 5 + (lvl - 1) * 1;
    }
}
