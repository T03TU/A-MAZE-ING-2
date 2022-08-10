package maze;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

import java.awt.Graphics;
import java.awt.GridBagLayout;
import javax.swing.JPanel;

/**
 *
 * @author Toetu Fatu Lafoai
 */
public final class GamePanel extends JPanel{
    private Maze game;
    private String player;
    public static int WORLD_WIDTH, WORLD_HEIGHT;
    GamePanel(Maze maze, String player){
        super();
        setLayout(new GridBagLayout());
        WORLD_WIDTH = 600;
        WORLD_HEIGHT = 600;
        this.player = player; 
        game = maze;
        setFocusable(true);
    }
//Methods-----------------------------------------------------------------------
    @Override 
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        game.drawMaze(g);
    }
    public void update(Maze maze){
        this.game = maze;
    }
    public String getPlayer() {
        return player;
    }
}
