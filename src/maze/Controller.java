package maze;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 *
 * @author Toetu Fatu Lafoai
 */
public class Controller implements ActionListener, KeyListener{
    MazeView view;
    Maze maze;
    String button;
    Soundtracks ost;
    public Controller(MazeView view) throws UnsupportedAudioFileException, IOException {
        this.view = view;
        this.view.getMenu().addActionListener(this);
        ost = new Soundtracks();
        ost.startOST("menu");
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        button = e.getActionCommand();
        String name;
        switch(button){
            case " Start ":
            {
                try {
                    view.usersPanel();
                    view.getUsers().addActionListener(this);
                } catch (SQLException ex) {
                    Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
                break;

            case " Quit ":
                System.exit(0);
                break;
            case "Create":
                name = view.getUsers().getPlayer().getText().trim();
            {
                try {
                    if(UsersPanel.DB.createProfile(name)){
                        view.getUsers().updateDatabase();
                        maze = new Maze(0);
                        ost.stopOST("menu");
                        view.startMaze(maze, name);
                        view.getGame().addKeyListener(this);
                    }else{
                        JOptionPane.showMessageDialog(new JFrame(),"Please click \"Load\" or Create a new profile","Message",JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (SQLException ex) {
                    Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
                break;
            case "Delete":
            {
                try {
                    name = String.valueOf(view.getUsers().getPlayerList().getSelectedValue());
                    System.out.println(name);
                    UsersPanel.DB.deleteProfile(name.trim());
                } catch (SQLException ex) {
                    Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
                }
            try {
                view.usersPanel();
                view.getUsers().addActionListener(this);
            } catch (SQLException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
            }
            break;
            case "Load":
                System.out.println("Loading game.....");
                name =  String.valueOf(view.getUsers().getPlayerList().getSelectedValue());
                if(view.getUsers().playerLevel(name) <= 20){
                    maze = new Maze(view.getUsers().playerLevel(name));
                    view.startMaze(maze, name);
                    ost.stopOST("menu");
                }else{
                    JOptionPane.showMessageDialog(new JFrame(),"YOU HAVE ALREADY COMPLETED THE GAME!","INFORMATION",JOptionPane.INFORMATION_MESSAGE);
                    JOptionPane.showMessageDialog(new JFrame(),"LOADING LAST LEVEL!!!","Message",JOptionPane.INFORMATION_MESSAGE);
                    maze = new Maze(view.getUsers().playerLevel(name) -  1);
                    view.startMaze(maze, name);
                    ost.stopOST("menu");
                }
                view.getGame().addKeyListener(this);
                break;
            case "Resume":
                ost.stopOST("PAUSE");
                view.Resume();
                view.getGame().requestFocusInWindow();
                break;
            case "Quit to menu":
                UsersPanel.DB.quitGame(view.getUsers().playerLevel(view.getGame().getPlayer()), view.getGame().getPlayer());
        {
            try {
                view.dispose();
                ost.stopOST("PAUSE");
                view = new MazeView();
                ost.startOST("menu");
                view.getMenu().addActionListener(this);
            } catch (SQLException | UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                break;
            case "Main Menu":
        {
            try {
                ost.stopOST("endGame");
                view.dispose();
                view = new MazeView();
                view.getMenu().addActionListener(this);
            } catch (SQLException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        switch(e.getKeyChar()){
            case 'W':
            case 'w':
                System.out.println("You have pressed " + e.getKeyChar()); 
                maze.getPlayer().moveUp();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("UP");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

            case 'S':
            case 's':
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveDown();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("DOWN");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

            case 'D':
            case 'd':
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveRight();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("RIGHT");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

            case 'A':
            case 'a':
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveLeft();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("LEFT");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

        }
    }

    @Override
    public void keyPressed(KeyEvent e){        
        switch(e.getKeyCode()){
            case KeyEvent.VK_UP:
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveUp();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("UP");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

            case KeyEvent.VK_DOWN:
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveDown();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("DOWN");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

            case KeyEvent.VK_RIGHT:
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveRight();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("RIGHT");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;

            case KeyEvent.VK_LEFT:
                System.out.println("You have pressed " + e.getKeyChar());
                maze.getPlayer().moveLeft();
                view.getGame().update(maze);
        {
            try {
                ost.startOST("LEFT");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                if(maze.win()){
                    nextLevel();
                }else
                    view.getGame().repaint();
                break;
            case KeyEvent.VK_ESCAPE:
        {
            try {
                ost.startOST("PAUSE");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
                view.pause();
                view.getPauseScreen().addActionListener(this);
                break;

        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch(e.getKeyCode()){
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
                ost.stopOST("UP");
                break;
            case KeyEvent.VK_S:
            case KeyEvent.VK_DOWN:
                ost.stopOST("DOWN");
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                ost.stopOST("RIGHT");
                break;
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                ost.stopOST("LEFT");
                break;
            default:
                break;
        }
    }
    
    private void nextLevel(){
        try {
               ost.startOST("WON");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
            JOptionPane.showMessageDialog(new JFrame(),"YOU HAVE SOLVED THE MAZE!!","CONGRATULATIONS",JOptionPane.INFORMATION_MESSAGE);
            JOptionPane.showMessageDialog(new JFrame(),"Saving data....","Information",JOptionPane.NO_OPTION);
            if(view.getUsers().playerLevel(view.getGame().getPlayer())<= 20){
                UsersPanel.DB.SaveData(view.getGame().getPlayer(), 
                view.getUsers().playerLevel(view.getGame().getPlayer()) + 1);
                view.getUsers().updateDatabase();
                maze = new Maze(view.getUsers().playerLevel(view.getGame().getPlayer()));
                view.startMaze(maze, view.getGame().getPlayer());
                view.getGame().addKeyListener(this);
                System.out.println(view.getGame().getPlayer());
                view.getGame().repaint();
            }else{
            try {
                ost.startOST("endGame");
            } catch (UnsupportedAudioFileException ex) {
                Logger.getLogger(Controller.class.getName()).log(Level.SEVERE, null, ex);
            }
                view.gameComplete();
                view.getMainMenu().addActionListener(this);
            }
    }
}