package maze;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.sql.SQLException;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
/**
 *
 * @author Toetu Fatu Lafoai
 */
public class MazeView extends JFrame {
    private final MenuPanel menu;
    private GamePanel game;
    private UsersPanel users;
    private PauseScreen pauseScreen;
    private JLabel Background; 
    private ImageIcon icon;
    private JButton mainMenu;
    public MazeView() throws SQLException{
        super("A MAZE ING");
        menu = new MenuPanel();
        displayFrame();
    }
    private void displayFrame(){
        getContentPane().add(menu, BorderLayout.CENTER);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        setVisible(true);
        setResizable(false);
    }
    public void usersPanel() throws SQLException{
        users = new UsersPanel();
        this.setSize(500,500);
        this.getContentPane().removeAll();
        add(users, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
    public void startMaze(Maze maze, String playerName){
        icon = new ImageIcon("./resources/Background.jpg");
        icon.getImage().getScaledInstance(682, 670, Image.SCALE_SMOOTH);
        Background = new JLabel();
        Background.setIcon(icon);
        Background.setSize(682, 670);
        setBackground(Color.BLACK);
        setSize(682,690);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().removeAll();
        setBackground(Color.RED);
        game = new GamePanel(maze, playerName);
        game.setSize(600,600);
        game.setBounds(41, 35, 600, 600);
        game.setBackground(Color.BLACK);
        Background.add(game);
        add(Background);
        revalidate();
        repaint();       
    }
    public void gameComplete(){
        icon = new ImageIcon("./resources/aesthetic.gif");
        Background = new JLabel();
        Background.setIcon(icon);
        Background.setSize(682, 670);
        mainMenu = new JButton("Main Menu");
        mainMenu.setForeground(Color.BLACK);
        mainMenu.setBackground(Color.ORANGE);
        mainMenu.setFont(new Font("Forte", Font.BOLD,40));
        mainMenu.setBounds(500, 450, 300,75);
        Background.add(mainMenu);
        setBackground(Color.BLACK);
        setSize(950,600);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().removeAll();
        add(Background);
        revalidate();
        repaint();
    }
    public void pause(){
        pauseScreen = new PauseScreen();
        getContentPane().removeAll();
        setSize(600,600);
        add(pauseScreen, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
    public void Resume(){
        getContentPane().removeAll();
        setSize(682,690);
        Background.add(game);
        System.out.println(game.getPlayer());
        add(Background);
        revalidate();
        repaint();   
    }
    public UsersPanel getUsers() {
        return users;
    }
    public MenuPanel getMenu() {
        return menu;
    }
    public GamePanel getGame() {
        return game;
    }    
    public PauseScreen getPauseScreen() {
        return pauseScreen;
    }
    public JButton getMainMenu() {
        return mainMenu;
    }
    
}
