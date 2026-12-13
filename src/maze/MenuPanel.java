package maze;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Main menu: one centered card with title, subtitle and Play/Quit buttons.
 * A single card in a GridBagLayout wrapper (with explicit constraints) is
 * used instead of stacking several components into one GridBagLayout, which
 * placed them side-by-side and caused overlapping text.
 */
public class MenuPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JButton playButton;
    private final JButton quitButton;

    MenuPanel() {
        super(new BorderLayout());
        setBackground(UITheme.BG);

        JPanel card = new JPanel();
        card.setOpaque(true);
        card.setBackground(UITheme.SURFACE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(36, 44, 36, 44)));
        card.setPreferredSize(new Dimension(460, 360));

        JLabel title = UITheme.centeredLabel("A MAZE ING", UITheme.FONT_TITLE, UITheme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = UITheme.centeredSubtitleLabel("Navigate the maze. Reach the goal.");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        playButton = UITheme.primaryButton("Play");
        quitButton = UITheme.secondaryButton("Quit");
        playButton.setActionCommand(" Play ");
        quitButton.setActionCommand(" Quit ");
        Dimension btn = new Dimension(300, 56);
        playButton.setPreferredSize(btn);
        playButton.setMinimumSize(btn);
        playButton.setMaximumSize(btn);
        quitButton.setPreferredSize(btn);
        quitButton.setMinimumSize(btn);
        quitButton.setMaximumSize(btn);
        playButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        quitButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(sub);
        card.add(Box.createRigidArea(new Dimension(0, 42)));
        card.add(playButton);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(quitButton);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card); // single component: no ambiguous GridBag placement

        add(center, BorderLayout.CENTER);
    }

    public void addActionListener(ActionListener listener) {
        playButton.addActionListener(listener);
        quitButton.addActionListener(listener);
    }

    public void removeActionListener(ActionListener listener) {
        playButton.removeActionListener(listener);
        quitButton.removeActionListener(listener);
    }

    public JButton getPlayButton() {
        return playButton;
    }

    public JButton getQuitButton() {
        return quitButton;
    }
}
