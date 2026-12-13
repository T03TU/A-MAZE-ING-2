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
 * Pause screen: one centered card with Resume (primary) and Quit to Menu.
 * Focusable so the controller can receive Esc to resume.
 */
public class PauseScreen extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JButton resume;
    private final JButton restart;
    private final JButton quitToMenu;

    PauseScreen() {
        super(new BorderLayout());
        setBackground(UITheme.BG);
        setFocusable(true);

        JLabel title = UITheme.centeredHeadingLabel("Paused");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel hint = UITheme.centeredHintLabel("Press Esc or Resume to continue");
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        resume = UITheme.primaryButton("Resume");
        restart = UITheme.secondaryButton("Restart level");
        quitToMenu = UITheme.secondaryButton("Quit to menu");
        resume.setActionCommand(" Resume ");
        restart.setActionCommand(" Restart level ");
        quitToMenu.setActionCommand(" Quit to menu ");
        Dimension btn = new Dimension(280, 54);
        resume.setPreferredSize(btn);
        resume.setMinimumSize(btn);
        resume.setMaximumSize(btn);
        restart.setPreferredSize(btn);
        restart.setMinimumSize(btn);
        restart.setMaximumSize(btn);
        quitToMenu.setPreferredSize(btn);
        quitToMenu.setMinimumSize(btn);
        quitToMenu.setMaximumSize(btn);
        resume.setAlignmentX(Component.CENTER_ALIGNMENT);
        restart.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitToMenu.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel card = new JPanel();
        card.setOpaque(true);
        card.setBackground(UITheme.SURFACE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(32, 40, 32, 40)));
        card.setPreferredSize(new Dimension(420, 390));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(hint);
        card.add(Box.createRigidArea(new Dimension(0, 28)));
        card.add(resume);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(restart);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(quitToMenu);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card); // single component: no ambiguous GridBag placement

        add(center, BorderLayout.CENTER);
    }

    public void addActionListener(ActionListener l) {
        resume.addActionListener(l);
        restart.addActionListener(l);
        quitToMenu.addActionListener(l);
    }

    public void removeActionListener(ActionListener l) {
        resume.removeActionListener(l);
        restart.removeActionListener(l);
        quitToMenu.removeActionListener(l);
    }

    public JButton getRestart() {
        return restart;
    }

    public JButton getResume() {
        return resume;
    }

    public JButton getQuitToMenu() {
        return quitToMenu;
    }
}
