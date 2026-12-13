package maze;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Dungeon rendering surface: floor/walls, pellets &amp; power pellets, ember
 * hazards, glowing exit, spider/skeleton enemies, the Grim Reaper boss,
 * tracer projectiles, and the original cowboy hero — a stickman with a
 * cowboy hat and red poncho (walk-cycle legs, gun arm in facing direction,
 * recoil, smooth slides, invulnerability blink). Also hosts the
 * level-complete overlay and floating score popups.
 */
public class MazeCanvas extends JPanel {
    private static final long serialVersionUID = 1L;

    private Maze maze;
    private int cellSize;
    private int offsetX;
    private int offsetY;

    private static final class ScorePopup {
        final double cellX;
        final double cellY;
        final String text;
        final Color color;
        final long startMillis;

        ScorePopup(double cellX, double cellY, String text, Color color) {
            this.cellX = cellX;
            this.cellY = cellY;
            this.text = text;
            this.color = color;
            this.startMillis = System.currentTimeMillis();
        }
    }

    private final List<ScorePopup> popups = new ArrayList<ScorePopup>();

    public MazeCanvas() {
        setDoubleBuffered(true);
        setBackground(UITheme.BG);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    public void setMaze(Maze maze) {
        this.maze = maze;
        popups.clear();
    }

    /** Floating "+10" style feedback at a cell. */
    public void addScorePopup(double cellX, double cellY, String text, Color color) {
        popups.add(new ScorePopup(cellX, cellY, text, color));
        if (popups.size() > 12) {
            popups.remove(0);
        }
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        recomputeLayout();
    }

    @Override
    public void setSize(int width, int height) {
        super.setSize(width, height);
        recomputeLayout();
    }

    private void recomputeLayout() {
        if (maze == null) {
            return;
        }
        int dim = maze.getDimension();
        int pad = 40;
        int availW = getWidth() - pad * 2;
        int availH = getHeight() - pad * 2;
        if (availW <= 0 || availH <= 0) {
            return;
        }
        cellSize = Math.min(availW / dim, availH / dim);
        if (cellSize < 4) {
            cellSize = 4;
        }
        offsetX = (getWidth() - cellSize * dim) / 2;
        offsetY = (getHeight() - cellSize * dim) / 2;
    }

    private int cellCenterX(double cellCoord) {
        return offsetX + (int) ((cellCoord + 0.5) * cellSize);
    }

    private int cellCenterY(double cellCoord) {
        return offsetY + (int) ((cellCoord + 0.5) * cellSize);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (maze == null || maze.getMaze() == null || cellSize <= 0) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        Cell[][] grid = maze.getMaze();
        int dim = grid.length;
        int boardW = cellSize * dim;
        int boardH = cellSize * dim;
        long now = System.currentTimeMillis();

        // Dungeon floor (subtle checker) + soft outer glow border
        g2.setColor(new Color(UITheme.WALL.getRed(), UITheme.WALL.getGreen(), UITheme.WALL.getBlue(), 70));
        g2.fillRect(offsetX - 3, offsetY - 3, boardW + 6, boardH + 6);
        for (int i = 0; i < dim; i++) {
            for (int j = 0; j < dim; j++) {
                g2.setColor(((i + j) % 2 == 0) ? UITheme.FLOOR : UITheme.FLOOR_ALT);
                g2.fillRect(offsetX + i * cellSize, offsetY + j * cellSize, cellSize, cellSize);
            }
        }

        // Walls (thick dungeon stone with a highlight pass)
        g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(UITheme.WALL);
        for (int i = 0; i < dim; i++) {
            for (int j = 0; j < dim; j++) {
                int x = offsetX + i * cellSize;
                int y = offsetY + j * cellSize;
                Cell c = grid[i][j];
                if (!c.isN()) { g2.drawLine(x, y, x + cellSize, y); }
                if (!c.isS()) { g2.drawLine(x, y + cellSize, x + cellSize, y + cellSize); }
                if (!c.isW()) { g2.drawLine(x, y, x, y + cellSize); }
                if (!c.isE()) { g2.drawLine(x + cellSize, y, x + cellSize, y + cellSize); }
            }
        }
        g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(UITheme.WALL_HI);
        for (int i = 0; i < dim; i++) {
            for (int j = 0; j < dim; j++) {
                int x = offsetX + i * cellSize;
                int y = offsetY + j * cellSize;
                Cell c = grid[i][j];
                if (!c.isN()) { g2.drawLine(x, y + 2, x + cellSize, y + 2); }
                if (!c.isW()) { g2.drawLine(x + 2, y, x + 2, y + cellSize); }
            }
        }

        // Pellets & hazards
        boolean[][] pellets = maze.getPellets();
        boolean[][] powers = maze.getPowerPellets();
        boolean[][] hazards = maze.getHazards();
        double pulse = 0.5 + 0.5 * Math.sin(now / 160.0);
        if (pellets != null && powers != null && hazards != null) {
            for (int i = 0; i < dim; i++) {
                for (int j = 0; j < dim; j++) {
                    int cx = offsetX + i * cellSize + cellSize / 2;
                    int cy = offsetY + j * cellSize + cellSize / 2;
                    if (hazards[i][j]) {
                        drawHazard(g2, offsetX + i * cellSize, offsetY + j * cellSize, now);
                    } else if (powers[i][j]) {
                        int r = (int) (cellSize * (0.22 + 0.07 * pulse));
                        g2.setColor(new Color(UITheme.POWER.getRed(), UITheme.POWER.getGreen(), UITheme.POWER.getBlue(), 90));
                        g2.fillOval(cx - r - 4, cy - r - 4, (r + 4) * 2, (r + 4) * 2);
                        g2.setColor(UITheme.POWER);
                        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                    } else if (pellets[i][j]) {
                        int r = Math.max(3, cellSize / 9);
                        g2.setColor(UITheme.PELLET);
                        g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                    }
                }
            }
        }

        // Start pad
        Cell start = maze.getStartingPoint();
        if (start != null) {
            int sx = offsetX + start.getX() * cellSize;
            int sy = offsetY + start.getY() * cellSize;
            g2.setColor(new Color(UITheme.START.getRed(), UITheme.START.getGreen(), UITheme.START.getBlue(), 110));
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawOval(sx + 4, sy + 4, cellSize - 8, cellSize - 8);
        }

        // Exit (glowing gate)
        Cell goal = maze.getGoal();
        if (goal != null) {
            int gx = offsetX + goal.getX() * cellSize;
            int gy = offsetY + goal.getY() * cellSize;
            int grow = (int) (3 + 2 * pulse);
            g2.setColor(new Color(UITheme.GOAL.getRed(), UITheme.GOAL.getGreen(), UITheme.GOAL.getBlue(), 70));
            g2.fillOval(gx + grow - 2, gy + grow - 2, cellSize - grow * 2 + 4, cellSize - grow * 2 + 4);
            g2.setColor(UITheme.GOAL);
            g2.setStroke(new BasicStroke(3.0f));
            g2.drawOval(gx + 4, gy + 4, cellSize - 8, cellSize - 8);
            g2.setColor(new Color(UITheme.GOAL.getRed(), UITheme.GOAL.getGreen(), UITheme.GOAL.getBlue(), 170));
            int ir = Math.max(4, cellSize / 5);
            g2.fillOval(gx + cellSize / 2 - ir, gy + cellSize / 2 - ir, ir * 2, ir * 2);
        }

        // Enemies, boss, shots, hero (shots under hero so the gun reads well)
        for (Chaser enemy : maze.getChasers()) {
            if (enemy.isActive()) {
                drawEnemy(g2, enemy, now);
            }
        }
        Chaser boss = maze.getBoss();
        if (boss != null && boss.isActive()) {
            drawReaper(g2, boss, now);
        }
        drawProjectiles(g2);
        drawCowboy(g2, maze.getPlayer(), now);
        drawPopups(g2, now);

        g2.dispose();
    }

    private void drawHazard(Graphics2D g2, int x, int y, long now) {
        int cx = x + cellSize / 2;
        int cy = y + cellSize / 2;
        int rOuter = cellSize / 2 - 3;
        int rInner = Math.max(4, cellSize / 4);
        double rot = (now % 2000L) / 2000.0 * Math.PI * 2;
        g2.setColor(UITheme.HAZARD_DK);
        g2.fillOval(x + 3, y + 3, cellSize - 6, cellSize - 6);
        g2.setColor(UITheme.HAZARD);
        java.awt.Polygon star = new java.awt.Polygon();
        for (int k = 0; k < 16; k++) {
            double a = rot + k * Math.PI / 8.0;
            int r = (k % 2 == 0) ? rOuter : rInner;
            star.addPoint(cx + (int) (Math.cos(a) * r), cy + (int) (Math.sin(a) * r));
        }
        g2.fill(star);
        g2.setColor(new Color(255, 200, 120));
        g2.fillOval(cx - rInner / 2, cy - rInner / 2, rInner, rInner);
    }

    private void drawProjectiles(Graphics2D g2) {
        if (maze.getProjectiles() == null) {
            return;
        }
        g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Projectile shot : maze.getProjectiles()) {
            if (!shot.isAlive()) {
                continue;
            }
            int px = offsetX + (int) (shot.getX() * cellSize);
            int py = offsetY + (int) (shot.getY() * cellSize);
            int dx = 0;
            int dy = 0;
            switch (shot.getDirection()) {
                case RIGHT: dx = 1; break;
                case LEFT:  dx = -1; break;
                case DOWN:  dy = 1; break;
                case UP:    dy = -1; break;
                default:    break;
            }
            int trail = Math.max(6, cellSize / 3);
            g2.setColor(new Color(UITheme.PAC.getRed(), UITheme.PAC.getGreen(), UITheme.PAC.getBlue(), 110));
            g2.drawLine(px - dx * trail, py - dy * trail, px, py);
            g2.setColor(Color.WHITE);
            int hr = Math.max(2, cellSize / 8);
            g2.fillOval(px - hr, py - hr, hr * 2, hr * 2);
        }
    }

    private void drawEnemy(Graphics2D g2, Chaser enemy, long now) {
        switch (enemy.getKind()) {
            case SKELETON:
                drawSkeleton(g2, enemy, now);
                break;
            case REAPER:
                drawReaper(g2, enemy, now);
                break;
            case SPIDER:
            default:
                drawSpider(g2, enemy, now);
                break;
        }
    }

    private void drawSpider(Graphics2D g2, Chaser spider, long now) {
        int cx = cellCenterX(spider.getVisualX());
        int cy = cellCenterY(spider.getVisualY());
        int r = Math.max(6, (int) (cellSize * 0.40));
        boolean frightened = spider.isFrightened();
        Color body = frightened ? UITheme.GHOST_BLUE : UITheme.SPIDER_BODY;

        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillOval(cx - r, cy + r * 2 / 3, r * 2, 6);

        // Eight wiggling legs (4 per side)
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(body);
        for (int leg = 0; leg < 8; leg++) {
            int side = leg < 4 ? -1 : 1;
            int idx = leg % 4;
            double wiggle = Math.sin(spider.getAnimTick() * 1.4 + leg * 1.7) * r * 0.18;
            int ox = cx + side * r * 2 / 3;
            int oy = cy - r / 2 + idx * r / 3;
            int kx = ox + side * r * 2 / 3;
            int ky = oy - r / 3;
            int fx = kx + side * r / 2;
            int fy = ky + (int) wiggle + r / 3;
            g2.drawLine(ox, oy, kx, ky);
            g2.drawLine(kx, ky, fx, fy);
        }

        // Abdomen + head (head toward travel)
        int hx = 0;
        int hy = 0;
        switch (spider.getDirection()) {
            case RIGHT: hx = 1; break;
            case LEFT:  hx = -1; break;
            case DOWN:  hy = 1; break;
            case UP:    hy = -1; break;
            default:    break;
        }
        g2.setColor(body);
        g2.fillOval(cx - hx * r / 3 - r * 2 / 3, cy - hy * r / 3 - r * 3 / 5, r * 4 / 3, r * 6 / 5);
        g2.fillOval(cx + hx * r / 2 - r / 2, cy + hy * r / 2 - r / 2, r, r);

        // Eyes (red normally, pale when frightened)
        g2.setColor(frightened ? UITheme.GHOST_FACE : UITheme.HAZARD);
        int er = Math.max(2, r / 6);
        int ex = cx + hx * r * 2 / 3;
        int ey = cy + hy * r * 2 / 3;
        g2.fillOval(ex - r / 3 - er, ey - er, er * 2, er * 2);
        g2.fillOval(ex + r / 3 - er, ey - er, er * 2, er * 2);
    }

    private void drawSkeleton(Graphics2D g2, Chaser skel, long now) {
        int cx = cellCenterX(skel.getVisualX());
        int cy = cellCenterY(skel.getVisualY());
        int r = Math.max(7, (int) (cellSize * 0.44));
        boolean frightened = skel.isFrightened();
        Color bone = frightened ? new Color(150, 170, 255) : UITheme.BONE;

        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillOval(cx - r, cy + r, r * 2, 6);

        int lookX = 0;
        int lookY = 0;
        switch (skel.getDirection()) {
            case RIGHT: lookX = 2; break;
            case LEFT:  lookX = -2; break;
            case DOWN:  lookY = 2; break;
            case UP:    lookY = -2; break;
            default:    break;
        }

        // Leg bones (walking swing)
        double swing = Math.sin(skel.getAnimTick() * 0.9) * r * 0.35;
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(bone);
        g2.drawLine(cx - r / 4, cy + r / 4, cx - r / 4 + (int) swing, cy + r);
        g2.drawLine(cx + r / 4, cy + r / 4, cx + r / 4 - (int) swing, cy + r);

        // Ribcage
        g2.drawLine(cx, cy - r / 3, cx, cy + r / 3);
        for (int rib = 0; rib < 3; rib++) {
            int ry = cy - r / 4 + rib * r / 4;
            int rw = r * 2 / 3 - rib * 2;
            g2.drawLine(cx - rw, ry, cx + rw, ry);
        }

        // Arm bones (counter-swing)
        g2.drawLine(cx - r / 3, cy - r / 4, cx - r * 2 / 3, cy + r / 4 - (int) swing);
        g2.drawLine(cx + r / 3, cy - r / 4, cx + r * 2 / 3, cy + r / 4 + (int) swing);

        // Skull
        int skullR = Math.max(5, r * 2 / 3);
        int headY = cy - r * 2 / 3;
        g2.setColor(bone);
        g2.fillOval(cx - skullR / 2, headY - skullR / 2, skullR, skullR);
        g2.fillRect(cx - skullR / 3, headY + skullR / 3, skullR * 2 / 3, skullR / 3);
        // Eye sockets
        g2.setColor(Color.BLACK);
        int er = Math.max(2, skullR / 6);
        g2.fillOval(cx - skullR / 3 + lookX - er, headY - er + lookY, er * 2, er * 2);
        g2.fillOval(cx + skullR / 3 + lookX - er, headY - er + lookY, er * 2, er * 2);
        // Teeth
        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(Color.BLACK);
        for (int t = -1; t <= 1; t++) {
            int txp = cx + t * skullR / 4;
            g2.drawLine(txp, headY + skullR / 3, txp, headY + skullR / 2);
        }
        if (frightened) {
            g2.setColor(UITheme.GHOST_FACE);
            int fr = Math.max(1, skullR / 10);
            g2.fillOval(cx - skullR / 3 + lookX - fr, headY - fr + lookY, fr * 2, fr * 2);
            g2.fillOval(cx + skullR / 3 + lookX - fr, headY - fr + lookY, fr * 2, fr * 2);
        }
        // HP crack marker for a wounded skeleton
        if (skel.getHp() < skel.getMaxHp()) {
            g2.setColor(UITheme.HAZARD);
            g2.fillOval(cx + skullR / 2 - 2, headY - skullR / 2 - 1, 5, 5);
        }
    }

    private void drawReaper(Graphics2D g2, Chaser reaper, long now) {
        int cx = cellCenterX(reaper.getVisualX());
        int bob = (int) Math.round(Math.sin(now / 220.0) * 2);
        int cy = cellCenterY(reaper.getVisualY()) + bob;
        int r = Math.max(10, (int) (cellSize * 0.58));
        boolean frightened = reaper.isFrightened();
        Color cloak = frightened ? new Color(42, 42, 110) : UITheme.REAPER_CLOAK;

        g2.setColor(new Color(0, 0, 0, 80));
        g2.fillOval(cx - r, cy + r, r * 2, 7);

        // Robe (hood dome + widening body with wavy hem)
        g2.setColor(cloak);
        g2.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 180);
        java.awt.Polygon robe = new java.awt.Polygon();
        robe.addPoint(cx - r, cy);
        robe.addPoint(cx - r - r / 3, cy + r);
        int hemWave = (reaper.getAnimTick() % 2 == 0) ? 2 : -2;
        for (int k = 0; k <= 4; k++) {
            int hx = cx - r - r / 3 + k * (2 * r + 2 * r / 3) / 4;
            int hy = cy + r + ((k % 2 == 0) ? hemWave : -hemWave);
            robe.addPoint(hx, hy);
        }
        robe.addPoint(cx + r + r / 3, cy + r);
        robe.addPoint(cx + r, cy);
        g2.fill(robe);
        g2.setStroke(new BasicStroke(1.6f));
        g2.setColor(new Color(0, 0, 0));
        g2.drawArc(cx - r, cy - r, r * 2, r * 2, 0, 180);

        // Skull face in the hood
        g2.setColor(frightened ? new Color(180, 190, 255) : UITheme.REAPER_FACE);
        g2.fillOval(cx - r / 2, cy - r * 3 / 4, r, r * 5 / 6);
        int lookX = 0;
        int lookY = 0;
        switch (reaper.getDirection()) {
            case RIGHT: lookX = 2; break;
            case LEFT:  lookX = -2; break;
            case DOWN:  lookY = 2; break;
            case UP:    lookY = -2; break;
            default:    break;
        }
        g2.setColor(Color.BLACK);
        int er = Math.max(3, r / 5);
        g2.fillOval(cx - r / 3 + lookX - er / 2, cy - r / 2 + lookY, er, (int) (er * 1.3));
        g2.fillOval(cx + r / 3 + lookX - er / 2, cy - r / 2 + lookY, er, (int) (er * 1.3));
        g2.setColor(UITheme.HAZARD);
        int pr = Math.max(1, r / 10);
        g2.fillOval(cx - r / 3 + lookX - pr, cy - r / 2 + r / 4 + lookY, pr * 2, pr * 2);
        g2.fillOval(cx + r / 3 + lookX - pr, cy - r / 2 + r / 4 + lookY, pr * 2, pr * 2);
        // Grim mouth
        g2.setStroke(new BasicStroke(1.6f));
        g2.setColor(Color.BLACK);
        g2.drawLine(cx - r / 4, cy - r / 6, cx + r / 4, cy - r / 6);

        // Scythe (pole + blade) angled toward travel side
        int side = reaper.getDirection() == Player.Direction.LEFT ? -1 : 1;
        int handX = cx + side * r * 2 / 3;
        int handY = cy + r / 3;
        int tipX = handX + side * r;
        int tipY = handY - r * 2;
        g2.setStroke(new BasicStroke(3.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(101, 67, 33));
        g2.drawLine(handX - side * r / 3, handY + r / 2, tipX, tipY);
        g2.setColor(new Color(200, 205, 215));
        g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(tipX - side * r, tipY, r * 2, r, side > 0 ? 200 : -20, side > 0 ? 110 : -110);

        // Boss HP pips
        int pips = reaper.getMaxHp();
        int pipW = 9;
        int totalW = pips * pipW + (pips - 1) * 3;
        for (int i = 0; i < pips; i++) {
            int px = cx - totalW / 2 + i * (pipW + 3);
            int py = cy - r - 12;
            if (i < reaper.getHp()) {
                g2.setColor(UITheme.HAZARD);
                g2.fillOval(px, py, pipW, 7);
            } else {
                g2.setColor(new Color(90, 90, 100));
                g2.drawOval(px, py, pipW, 7);
            }
        }
    }

    private void drawCowboy(Graphics2D g2, Player player, long now) {
        double vx = player.getVisualX();
        double vy = player.getVisualY();
        double nudge = player.isBumped() ? (1.0 - Math.min(1.0, player.getAnimTick() % 3 / 3.0)) * 0.10 : 0.0;
        switch (player.getDirection()) {
            case RIGHT: vx += nudge; break;
            case LEFT:  vx -= nudge; break;
            case DOWN:  vy += nudge; break;
            case UP:    vy -= nudge; break;
            default:    break;
        }
        int cx = cellCenterX(vx);
        int bob = (int) Math.round(Math.sin(player.getAnimTick() * 0.7) * 1.2);
        int cy = cellCenterY(vy) + bob;
        int r = Math.max(8, (int) (cellSize * 0.46));

        float alpha = 1.0f;
        if (player.isInvulnerable() && (player.getAnimTick() / 2) % 2 == 0) {
            alpha = 0.35f;
        }
        java.awt.Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        int dx = 0;
        int dy = 0;
        switch (player.getDirection()) {
            case RIGHT: dx = 1; break;
            case LEFT:  dx = -1; break;
            case DOWN:  dy = 1; break;
            case UP:    dy = -1; break;
            default:    break;
        }

        // Shadow
        g2.setColor(new Color(0, 0, 0, 70));
        g2.fillOval(cx - r * 3 / 4, cy + r - 3, r * 3 / 2, 6);

        // Walk-cycle legs (stick limbs, boots)
        double swingAmt = player.isMoving() ? 1.0 : 0.25;
        int swing = (int) (Math.sin(player.getAnimTick() * 0.9) * r * 0.38 * swingAmt);
        int hipY = cy + r / 3;
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(52, 38, 24));
        g2.drawLine(cx - r / 5, hipY, cx - r / 5 + swing, cy + r);
        g2.drawLine(cx + r / 5, hipY, cx + r / 5 - swing, cy + r);
        g2.setColor(UITheme.HAT_BROWN);
        g2.drawLine(cx - r / 5 + swing, cy + r, cx - r / 5 + swing + dx * 3, cy + r);
        g2.drawLine(cx + r / 5 - swing, cy + r, cx + r / 5 - swing + dx * 3, cy + r);

        // Trail arm (counter-swing, behind poncho edge)
        int trailHandX = cx - dx * r * 2 / 3 - swing / 2;
        int trailHandY = cy + r / 3;
        g2.setColor(new Color(52, 38, 24));
        g2.drawLine(cx - r / 3, cy, trailHandX, trailHandY);

        // Red poncho (triangle with fringe)
        java.awt.Polygon poncho = new java.awt.Polygon();
        poncho.addPoint(cx - r * 2 / 3, cy - r / 5);
        poncho.addPoint(cx + r * 2 / 3, cy - r / 5);
        poncho.addPoint(cx, cy + r * 2 / 3);
        g2.setColor(UITheme.PONCHO);
        g2.fill(poncho);
        g2.setStroke(new BasicStroke(1.4f));
        g2.setColor(UITheme.PONCHO_DK);
        g2.draw(poncho);
        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int f = -2; f <= 2; f++) {
            int fx = cx + f * r / 3;
            int fy = cy + r * 2 / 3 - Math.abs(f) * r / 6;
            g2.drawLine(fx, fy, fx, fy + 3);
        }

        // Gun arm (pointing in facing direction, with recoil kick)
        int recoil = player.getRecoilTicks() > 0 ? 3 : 0;
        int handX = cx + dx * r * 2 / 3 - dx * recoil;
        int handY = cy + r / 6 + dy * r * 2 / 3 - dy * recoil;
        g2.setColor(new Color(52, 38, 24));
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx + r / 3, cy, handX, handY);
        // Pistol
        AffineTransform prev = g2.getTransform();
        g2.translate(handX, handY);
        double ang = Math.atan2(dy, dx);
        g2.rotate(ang);
        g2.setColor(new Color(35, 35, 40));
        g2.fillRect(0, -2, Math.max(8, r * 3 / 4), 4);
        g2.fillRect(-2, 0, 4, 7);
        g2.setColor(new Color(120, 120, 130));
        g2.fillRect(Math.max(8, r * 3 / 4) - 4, -2, 4, 4);
        g2.setTransform(prev);

        // Head
        int headR = Math.max(5, r * 2 / 5);
        int headY = cy - r * 2 / 3;
        g2.setColor(UITheme.SKIN);
        g2.fillOval(cx - headR / 2, headY - headR / 2, headR, headR);
        // Eye + smile toward facing
        g2.setColor(new Color(40, 26, 10));
        int er = Math.max(2, headR / 7);
        g2.fillOval(cx + dx * headR / 4 - er, headY - er + dy * headR / 5, er * 2, er * 2);
        g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawArc(cx + dx * headR / 6 - headR / 4, headY, headR / 2, headR / 3, 200 + (dx < 0 ? 20 : 0), 130);

        // Cowboy hat: brim + crown + band
        int brimW = (int) (r * 1.6);
        int brimH = Math.max(4, r * 2 / 5);
        g2.setColor(UITheme.HAT_BROWN);
        g2.fillOval(cx - brimW / 2, headY - headR / 2 - brimH / 2, brimW, brimH);
        int crownW = headR + 2;
        int crownH = Math.max(5, r * 2 / 5);
        g2.fillArc(cx - crownW / 2, headY - headR / 2 - crownH, crownW, crownH * 2, 0, 180);
        g2.fillRect(cx - crownW / 2, headY - headR / 2 - crownH / 2, crownW, crownH / 2);
        g2.setColor(UITheme.PONCHO_DK);
        g2.fillRect(cx - crownW / 2, headY - headR / 2 - 3, crownW, 3);

        g2.setComposite(old);
    }

    private void drawPopups(Graphics2D g2, long now) {
        if (popups.isEmpty()) {
            return;
        }
        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        Iterator<ScorePopup> it = popups.iterator();
        while (it.hasNext()) {
            ScorePopup p = it.next();
            long age = now - p.startMillis;
            if (age > 900L) {
                it.remove();
                continue;
            }
            float t = age / 900f;
            int alpha = (int) (255 * (1f - t));
            int x = cellCenterX(p.cellX);
            int y = cellCenterY(p.cellY) - (int) (t * 26);
            Color c = new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), alpha);
            g2.setColor(new Color(0, 0, 0, (int) (alpha * 0.7f)));
            g2.drawString(p.text, x - 14 + 1, y + 1);
            g2.setColor(c);
            g2.drawString(p.text, x - 14, y);
        }
    }
}
