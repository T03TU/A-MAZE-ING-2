package maze;

import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Main application window. Owns the screen stack (menu, profiles, game,
 * pause, completion) and switches between them. The content panel uses
 * BorderLayout so each screen fills the window and arranges its own
 * interior with its own layout managers (no stretched/centered fights).
 */
public class MazeView extends JFrame {
    private static final long serialVersionUID = 1L;

    private MenuPanel menu;
    private final JPanel content;
    private UsersPanel users;
    private GamePanel game;
    private PauseScreen pauseScreen;
    private GameCompletePanel complete;

    public MazeView() throws SQLException {
        super("A MAZE ING");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        menu = new MenuPanel();
        content = new JPanel(new BorderLayout());
        content.setBackground(UITheme.BG);
        getContentPane().add(content, BorderLayout.CENTER);

        showMenu();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void switchTo(JPanel panel, int width, int height) {
        content.removeAll();
        content.add(panel, BorderLayout.CENTER);
        setSize(width, height);
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    /** Show the main menu. */
    public void showMenu() {
        menu = new MenuPanel();
        switchTo(menu, 640, 560);
        menu.getPlayButton().requestFocusInWindow();
    }

    /** Show the profile selection screen. */
    public void showUsers() throws SQLException {
        if (users == null) {
            users = new UsersPanel();
        } else {
            users.reloadPlayers();
        }
        switchTo(users, 720, 660);
        users.getPlayer().requestFocusInWindow();
    }

    /** Start a new maze run. */
    public void startMaze(Maze maze, String playerName) {
        game = new GamePanel(maze, playerName);
        switchTo(game, 820, 860);
        game.requestGameFocus();
    }

    /** Show the pause screen over the current game. */
    public void showPause() {
        if (pauseScreen == null) {
            pauseScreen = new PauseScreen();
        }
        switchTo(pauseScreen, 640, 540);
        // Focus the panel itself so Esc (handled by the controller's
        // KeyListener on the panel) resumes; buttons also carry it.
        pauseScreen.requestFocusInWindow();
    }

    /** Return to the running game from pause. */
    public void resumeGame() {
        switchTo(game, 820, 860);
        game.requestGameFocus();
    }

    /** Show the end-of-game completion screen. */
    public void showGameComplete(String player, int level, String time, int moves, int score) {
        complete = new GameCompletePanel(player, level, time, moves, score);
        switchTo(complete, 640, 640);
        complete.getPlayAgain().requestFocusInWindow();
    }

    /*--------------------------------------------------------------------*/
    public MenuPanel getMenu() {
        return menu;
    }

    public UsersPanel getUsers() {
        return users;
    }

    public GamePanel getGame() {
        return game;
    }

    public PauseScreen getPauseScreen() {
        return pauseScreen;
    }

    public GameCompletePanel getComplete() {
        return complete;
    }
}
