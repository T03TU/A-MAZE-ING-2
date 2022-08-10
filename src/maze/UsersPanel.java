package maze;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;

/**
 *
 * @author Toetu Fatu Lafoai
 */
public class UsersPanel extends JPanel {
    private final JList PlayerList;
    private final JScrollPane SCROLLPANE;
    public  static Database DB;
    private HashMap<String, Integer> players;
    private List<String> playerInfo;
    private JLabel background;
    private ImageIcon gif;
    JButton createProfile;
    JButton load;
    JButton delete;
    private final JTextField player;

    UsersPanel() throws SQLException{
        super();
        gif = new ImageIcon("./resources/UserPanelBackground.gif");
        background = new JLabel();
        background.setIcon(gif);
        setBackground(Color.BLACK);
        //Database Components---------------------------------------------------
        DB = new Database();
        playerInfo = new ArrayList<>();
        try{
            players = DB.getPlayers();
            players.keySet().forEach(i -> {
                playerInfo.add(i);
            });
            playerInfo.forEach((i) -> {
                System.out.println(i);
            });
        }catch(NullPointerException e){
            System.out.println("No players yet....");
        }
        String[] playerList = new String[playerInfo.size()];
        for(int i = 0; i < playerInfo.size(); i++){
            playerList[i] = playerInfo.get(i);
        }
        PlayerList = new JList(playerList);
        PlayerList.setFont(new Font("Forte", Font.BOLD,20));
        PlayerList.setBackground(Color.red);
        SCROLLPANE = new JScrollPane(PlayerList,
                            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_ALWAYS);
        SCROLLPANE.setOpaque(false);
        SCROLLPANE.setBackground(Color.GRAY);
        SCROLLPANE.setLocation(100, 80);
        SCROLLPANE.setSize(350,300);
        background.add(SCROLLPANE);
        //TextFields------------------------------------------------------------
        player = new JTextField(20);
        player.setBounds(100, 20, 245, 40);
        player.setForeground(Color.WHITE);
        player.setFont(new Font("Forte", Font.BOLD,20));
        player.setOpaque(false);
        player.setBackground(Color.GRAY);
        //Buttons---------------------------------------------------------------
        createProfile = new JButton("Create");
        createProfile.setFont(new Font("Forte", Font.BOLD,20));
        createProfile.setBackground(Color.orange);
        createProfile.setBounds(350, 20, 100, 40);
        load = new JButton("Load");
        load.setFont(new Font("Forte", Font.BOLD,20));
        load.setBackground(Color.orange);
        load.setBounds(350, 400, 100, 40);
        delete = new JButton("Delete");
        delete.setFont(new Font("Forte", Font.BOLD,20));
        delete.setBackground(Color.orange);
        delete.setBounds(225, 400, 100, 40);
        background.add(delete);
        background.add(load);
        background.add(player);
        background.add(createProfile);
        this.add(background, BorderLayout.CENTER);
    }
//Getters------------------------------------------------------------------------
    public void addActionListener(ActionListener l){
        createProfile.addActionListener(l);
        load.addActionListener(l);
        delete.addActionListener(l);
    }
    public JTextField getPlayer() {
        return player;
    }
    public JList getPlayerList() {
        return PlayerList;
    }   
//Methods-----------------------------------------------------------------------
    public int playerLevel(String player){
        return players.get(player);
    }
    public void updateDatabase(){
        try {
            players = DB.getPlayers();
        } catch (SQLException ex) {
            Logger.getLogger(UsersPanel.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
