package maze;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 * Profile screen: pick or create a player profile before starting a run.
 * Replaces the old absolute-positioned layout with a clean, responsive form
 * and inline status feedback.
 */
public class UsersPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public static Database DB;

    private final JList<String> playerList;
    private final DefaultListModel<String> listModel;
    private final JTextField playerField;
    private final JLabel status;
    private HashMap<String, Integer> players;
    private HashMap<String, Integer> highScores;

    JButton createProfile;
    JButton load;
    JButton delete;

    UsersPanel() throws SQLException {
        super(new BorderLayout(0, 0));
        setBackground(UITheme.BG);
        DB = new Database();
        listModel = new DefaultListModel<>();

        playerList = new JList<String>(listModel);
        playerList.setFont(UITheme.FONT_BODY);
        playerList.setForeground(UITheme.TEXT);
        playerList.setBackground(UITheme.SURFACE);
        playerList.setSelectionBackground(UITheme.PRIMARY);
        playerList.setSelectionForeground(UITheme.INK);
        playerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        playerList.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(UITheme.WALL, 1, true),
                new EmptyBorder(6, 6, 6, 6)));
        playerList.setVisibleRowCount(9);
        playerList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateStatus();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(playerList);
        scroll.getViewport().setBackground(UITheme.SURFACE);
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.setPreferredSize(new Dimension(360, 340));
        scroll.setMinimumSize(new Dimension(300, 240));

        playerField = new JTextField(20);
        playerField.setFont(UITheme.FONT_BODY);
        playerField.setBackground(UITheme.SURFACE2);
        playerField.setForeground(UITheme.TEXT);
        playerField.setCaretColor(UITheme.PRIMARY);
        playerField.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(UITheme.WALL, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        playerField.setPreferredSize(new Dimension(240, 42));
        playerField.setMaximumSize(new Dimension(260, 42));

        createProfile = UITheme.primaryButton("Create profile");
        load = UITheme.primaryButton("Load profile");
        delete = UITheme.dangerButton("Delete selected");

        createProfile.setActionCommand(" Create ");
        load.setActionCommand(" Load ");
        delete.setActionCommand(" Delete ");
        Dimension actionBtn = new Dimension(200, 48);
        load.setPreferredSize(actionBtn);
        load.setMinimumSize(actionBtn);
        delete.setPreferredSize(actionBtn);
        delete.setMinimumSize(actionBtn);

        status = UITheme.label("", UITheme.FONT_BODY, UITheme.TEXT_MUT);

        reloadPlayers();

        // ---- North: title ---------------------------------------------
        JPanel north = new JPanel(new BorderLayout(0, 4));
        north.setOpaque(false);
        north.setBorder(new EmptyBorder(18, 30, 6, 30));
        JLabel title = UITheme.titleLabel("Choose your profile");
        JLabel sub = UITheme.subtitleLabel("Create a new profile or load a saved one");
        north.add(title, BorderLayout.NORTH);
        north.add(sub, BorderLayout.SOUTH);

        // ---- Center: list + create form -------------------------------
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(10, 30, 10, 30));

        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setOpaque(false);
        left.add(UITheme.sectionLabel("Saved profiles"),
                BorderLayout.NORTH);
        left.add(scroll, BorderLayout.CENTER);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(new EmptyBorder(0, 10, 0, 0));
        right.setPreferredSize(new Dimension(270, 340));
        right.add(UITheme.sectionLabel("Player name"));
        right.add(Box.createRigidArea(new Dimension(0, 6)));
        right.add(playerField);
        right.add(Box.createRigidArea(new Dimension(0, 18)));
        right.add(createProfile);
        createProfile.setAlignmentX(Component.LEFT_ALIGNMENT);
        createProfile.setPreferredSize(new Dimension(240, 48));
        createProfile.setMinimumSize(new Dimension(240, 48));
        createProfile.setMaximumSize(new Dimension(240, 48));

        center.add(left, BorderLayout.CENTER);
        center.add(right, BorderLayout.EAST);

        // ---- South: status row, then buttons row ----------------------
        // Two stacked rows (instead of status WEST + buttons EAST on one
        // row) so the status text can never collide with the buttons.
        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setOpaque(false);
        south.setBorder(new EmptyBorder(6, 30, 22, 30));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.TRAILING, 10, 0));
        btns.setOpaque(false);
        btns.add(load);
        btns.add(delete);
        south.add(status, BorderLayout.NORTH);
        south.add(btns, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        updateStatus();
    }

    public void addActionListener(ActionListener l) {
        createProfile.addActionListener(l);
        load.addActionListener(l);
        delete.addActionListener(l);
    }

    public void removeActionListener(ActionListener l) {
        createProfile.removeActionListener(l);
        load.removeActionListener(l);
        delete.removeActionListener(l);
    }

    public JTextField getPlayer() {
        return playerField;
    }

    public JList<String> getPlayerList() {
        return playerList;
    }

    public int playerLevel(String player) {
        if (player == null || players == null || !players.containsKey(player)) {
            return 0;
        }
        return players.get(player);
    }

    public boolean hasPlayer(String player) {
        return player != null && players != null && players.containsKey(player);
    }

    public int playerHighScore(String player) {
        if (player == null || highScores == null || !highScores.containsKey(player)) {
            return 0;
        }
        Integer v = highScores.get(player);
        return v != null ? v : 0;
    }

    public void updateDatabase() {
        try {
            players = DB.getPlayers();
        } catch (SQLException ex) {
            Logger.getLogger(UsersPanel.class.getName()).log(Level.SEVERE, null, ex);
        }
        reloadPlayers();
    }

    /** Refresh the profile list from the database. */
    public void reloadPlayers() {
        listModel.clear();
        try {
            highScores = DB.getHighScores();
            players = DB.getPlayers();
            if (players != null) {
                List<String> names = new ArrayList<String>(players.keySet());
                java.util.Collections.sort(names);
                for (String n : names) {
                    listModel.addElement(n);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(UsersPanel.class.getName()).log(Level.SEVERE, null, ex);
            setStatus("Could not load profiles.", UITheme.TEXT_MUT);
        }
        updateStatus();
    }

    private void updateStatus() {
        String sel = playerList.getSelectedValue();
        if (sel == null) {
            setStatus("Select a saved profile, or type a name and create one.",
                    UITheme.TEXT_MUT);
        } else {
            Integer lvl = (players != null) ? players.get(sel) : null;
            setStatus("Selected: " + sel + "  (level " + (lvl != null ? lvl : 0)
                    + "  \u00b7  best " + playerHighScore(sel) + ")",
                    UITheme.TEXT_MUT);
        }
        load.setEnabled(sel != null);
        delete.setEnabled(sel != null);
    }

    public void setStatus(String text, Color color) {
        status.setText(text);
        status.setForeground(color);
    }

    /** Show a confirmation for deletion and return true if confirmed. */
    public boolean confirmDelete(String name) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete profile \"" + name + "\"? This cannot be undone.",
                "Delete profile", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }
}
