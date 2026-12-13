package maze;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * End-of-game screen shown when the player completes the final level:
 * one centered card with a stats summary and Play again / Main menu.
 */
public class GameCompletePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JButton playAgain;
    private final JButton mainMenu;

    GameCompletePanel(String player, int level, String time, int moves, int score) {
        super(new BorderLayout());
        setBackground(UITheme.BG);

        JLabel title = UITheme.centeredLabel("Congratulations!", UITheme.FONT_TITLE, UITheme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = UITheme.centeredSubtitleLabel("You completed every level of the maze.");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Stats panel (label left, value right on each row)
        JPanel stats = new JPanel();
        stats.setOpaque(true);
        stats.setBackground(UITheme.SURFACE2);
        stats.setLayout(new BoxLayout(stats, BoxLayout.Y_AXIS));
        stats.setBorder(new EmptyBorder(16, 20, 16, 20));
        stats.setPreferredSize(new Dimension(380, 182));
        stats.setMaximumSize(new Dimension(380, 182));
        stats.setAlignmentX(Component.CENTER_ALIGNMENT);
        addStat(stats, "Player", player);
        addStat(stats, "Final level", String.valueOf(level));
        addStat(stats, "Final score", String.valueOf(score));
        addStat(stats, "Total moves", String.valueOf(moves));
        addStat(stats, "Time", time);

        playAgain = UITheme.primaryButton("Play again");
        mainMenu = UITheme.secondaryButton("Main menu");
        playAgain.setActionCommand(" Play again ");
        mainMenu.setActionCommand(" Main menu ");
        Dimension btn = new Dimension(280, 54);
        playAgain.setPreferredSize(btn);
        playAgain.setMinimumSize(btn);
        playAgain.setMaximumSize(btn);
        mainMenu.setPreferredSize(btn);
        mainMenu.setMinimumSize(btn);
        mainMenu.setMaximumSize(btn);
        playAgain.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainMenu.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel card = new JPanel();
        card.setOpaque(true);
        card.setBackground(UITheme.SURFACE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(30, 40, 30, 40)));
        card.setPreferredSize(new Dimension(520, 500));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(sub);
        card.add(Box.createRigidArea(new Dimension(0, 26)));
        card.add(stats);
        card.add(Box.createRigidArea(new Dimension(0, 26)));
        card.add(playAgain);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(mainMenu);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card); // single component: no ambiguous GridBag placement

        add(center, BorderLayout.CENTER);
    }

    private void addStat(JPanel card, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(340, 28));
        row.setMaximumSize(new Dimension(340, 28));
        JLabel l = UITheme.label(label, UITheme.FONT_LABEL, UITheme.TEXT_DIM);
        JLabel v = UITheme.label(value, UITheme.FONT_VALUE, UITheme.TEXT);
        row.add(l, BorderLayout.WEST);
        row.add(v, BorderLayout.EAST);
        card.add(row);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    public void addActionListener(ActionListener l) {
        playAgain.addActionListener(l);
        mainMenu.addActionListener(l);
    }

    public void removeActionListener(ActionListener l) {
        playAgain.removeActionListener(l);
        mainMenu.removeActionListener(l);
    }

    public JButton getPlayAgain() {
        return playAgain;
    }

    public JButton getMainMenu() {
        return mainMenu;
    }
}
