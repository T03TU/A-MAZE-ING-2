package maze;



import edu.princeton.cs.introcs.StdRandom;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
/**
 *
 * @author Toetu Fatu Lafoai
 */
public class Maze extends MazeGeneration{
    private int dimension;
    private Cell[][] maze;
    private Cell goal;
    private Cell startingPoint;
    private Player player;
    
    public Maze(int level){
        super();
        dimension = mazeDimension(level);
        System.out.println("Initializing maze.....");
        init();
    }
    private void init(){//Initalizes the maze;
        maze  = new Cell[dimension][dimension];
        boolean generated = false;
        for(int i = 0; i < dimension; i++)
        {
            for(int j = 0; j < dimension; j++)
            {
                maze[i][j] = new Cell(i,j);
            }
        }
        while(!generated){
            try{
                maze = generatePath(0,0,maze);//Generates Maze Path
                generated = true;
            }catch(ArrayIndexOutOfBoundsException e){
                System.err.println("Error generating maze ");            
            }
        }
        JOptionPane.showMessageDialog(new JFrame(),"MAZE has been generated. GoodLuck!","Message",JOptionPane.INFORMATION_MESSAGE);
        System.out.println("Maze has been generated...");
        startingPoint = spawnCoordinates();//Randomizes where the user spawns in the beginning of the games
        player = new Player(startingPoint.getX(), startingPoint.getY(), maze);
        goal = goalCoordinates(); //Generates the goal with respect to the user's position    
        System.out.println("Starting point: " + startingPoint.getX() + ", " + startingPoint.getY());
        System.out.println("Goal point: " + goal.getX() + ", " + goal.getY());
    }
    //Spawn &  Goal Coordinate methods-----------------------------------------
    private Cell spawnCoordinates(){
        int randomizer = StdRandom.uniform(4);
        Cell spawnLocation = null;    
        switch(randomizer){
            case 0:
                spawnLocation =  maze[0][0];
                break;
            case 1:
                spawnLocation = maze[0][maze.length -1];
                break;    
            case 2:
                spawnLocation =  maze[maze.length -1][0];
                break;
            case 3:
                spawnLocation =  maze[maze.length -1][maze.length -1];  
                break;
        }
        return spawnLocation;
    }
    private Cell goalCoordinates(){
        if(startingPoint.getX() == 0&&startingPoint.getY() == 0){
            goal = maze[dimension - 1][dimension -1];  
        }
        else if(startingPoint.getX() == dimension - 1
                && startingPoint.getY() == 0){
            goal = maze[0][dimension -1];   
        }
        else if(startingPoint.getX() ==dimension -1
                && startingPoint.getY() == dimension -1){
            goal = maze[0][0];
        }
        else if(startingPoint.getX()==0
                && startingPoint.getY() == dimension -1){
            goal = maze[dimension -1][0];
        }
        return goal;
    }
    public void drawMaze(Graphics g){
        Random rand = new Random();
        Graphics2D g2 = (Graphics2D) g;
        double[] columnDividers = columnDividers();
        double[] rowDividers = rowDividers();
        int c1;
        int c2;
        int c3;
        for(int i = 0; i < maze.length; i++){
            for(int j = 0; j < maze.length; j++){
                if(i == player.getX() && j == player.getY()){
                    g2.setColor(Color.WHITE);
                    g2.setColor(Color.MAGENTA);
                    if(i == 0 && j == 0){
                        g2.setStroke(new BasicStroke(2));
                        g2.drawOval((int)columnDividers[0], (int)rowDividers[0],(int)columnDividers[1],(int)rowDividers[1]);
                        g2.fillOval((int)columnDividers[0], (int)rowDividers[0],(int)columnDividers[1],(int)rowDividers[1]);
                    }
                    if(i == 0 && j == (dimension - 1)){
                        g2.setStroke(new BasicStroke(2));
                        g2.drawOval((int)columnDividers[0], (int)rowDividers[dimension - 1],(int)columnDividers[1],(int)rowDividers[1]);
                        g2.fillOval((int)columnDividers[0], (int)rowDividers[dimension - 1],(int)columnDividers[1],(int)rowDividers[1]);
                    }
                    if(i == dimension - 1 && j == 0){
                        g2.setStroke(new BasicStroke(2));
                        g2.drawOval((int)columnDividers[dimension - 1], (int)rowDividers[0],(int)columnDividers[1],(int)rowDividers[1]);
                        g2.fillOval((int)columnDividers[dimension - 1], (int)rowDividers[0],(int)columnDividers[1],(int)rowDividers[1]);
                    }
                    if(i == dimension - 1 && j == dimension - 1){
                        g2.setStroke(new BasicStroke(2));
                        g2.drawOval((int)columnDividers[dimension - 1], (int)rowDividers[dimension - 1],(int)columnDividers[1],(int)rowDividers[1]);
                        g2.fillOval((int)columnDividers[dimension - 1], (int)rowDividers[dimension - 1],(int)columnDividers[1],(int)rowDividers[1]);
                    }
                    else{
                        g2.setStroke(new BasicStroke(1));
                        g2.drawOval((int)columnDividers[i], (int)rowDividers[j],(int)columnDividers[1],(int)rowDividers[1]);
                        g2.fillOval((int)columnDividers[i], (int)rowDividers[j],(int)columnDividers[1],(int)rowDividers[1]);
                    }
                }
                g2.setColor(Color.WHITE);
                if(maze[i][j].isN() == false){
                    g2.setStroke(new BasicStroke(1));
                    if(i != columnDividers.length - 1)
                        g2.drawLine((int)columnDividers[i], (int)rowDividers[j], (int)columnDividers[i + 1], (int)rowDividers[j]);
                }
                if(maze[i][j].isS() == false){
                    g2.setStroke(new BasicStroke(1));
                    if(j != rowDividers.length - 1 && i != columnDividers.length - 1)
                        g2.drawLine((int)columnDividers[i], (int)rowDividers[j + 1], (int)columnDividers[i + 1], (int)rowDividers[j + 1]);
                }
                if(maze[i][j].isW() == false){
                    g2.setStroke(new BasicStroke(1));
                    if(j != rowDividers.length - 1 && i != columnDividers.length - 1)
                        g2.drawLine((int)columnDividers[i], (int)rowDividers[j], (int)columnDividers[i], (int)rowDividers[j + 1]);    
                }
                if(maze[i][j].isE() == false){
                    g2.setStroke(new BasicStroke(1));
                    if(j != rowDividers.length - 1 && i != columnDividers.length)
                        g2.drawLine((int)columnDividers[i + 1], (int)rowDividers[j], (int)columnDividers[i + 1], (int)rowDividers[j + 1]);      
                }
                
                if(i == goal.getX() && j == goal.getY()){
                    c1 = rand.nextInt(255)+1;
                    c2 = rand.nextInt(255)+1;
                    c3 = rand.nextInt(255)+1;
                    g2.setColor(new Color(c1, c2, c3));
                    if(i == 0 && j == 0)
                        g2.fillRect((int)columnDividers[0], (int)rowDividers[0],(int)columnDividers[1],(int)rowDividers[1]);
                    if(i == 0 && j == dimension - 1)
                        g2.fillRect((int)columnDividers[0], (int)rowDividers[dimension - 1],(int)columnDividers[1],(int)rowDividers[1]);
                    if(i == dimension - 1 && j == 0)
                        g2.fillRect((int)columnDividers[dimension - 1], (int)rowDividers[0],(int)columnDividers[1],(int)rowDividers[1]);
                    if(i == dimension -1 && j == dimension -1)
                        g2.fillRect((int)columnDividers[dimension - 1], (int)rowDividers[dimension - 1],(int)columnDividers[1],(int)rowDividers[1]);
                }
            }
        }
    }
    private double[] columnDividers(){
        double[] ColumnIntervals = new double[this.dimension + 1];
        double interval = GamePanel.WORLD_WIDTH/this.dimension;
        
        for(int i = 0; i < this.dimension + 1; i++){
            if(i != 0)
                ColumnIntervals[i] = interval * i;
            else
                ColumnIntervals[i] = 0;
        }
        return ColumnIntervals;
    }
    private double[] rowDividers(){
        double[] RowIntervals = new double[this.dimension + 1];
        double interval = GamePanel.WORLD_HEIGHT/this.dimension;
        for(int i = 0; i < this.dimension  + 1; i++){
            if(i != 0)
                RowIntervals[i] = interval * i;
            else
                RowIntervals[i] = 0;
        }
        return RowIntervals;
    }
    public boolean win(){
        return player.getX() == goal.getX()&&player.getY() == goal.getY();   
    }
    //Getters and Setters-------------------------------------------------------
    public Cell getStartingPoint() {
        return startingPoint;
    }
    public Cell getGoal() {
        return goal;
    }
    public Player getPlayer() {
        return player;
    }
    
    //Maze Levels---------------------------------------------------------------
    private int mazeDimension(int level) {//Manages game level
        return (5 + (level - 1)*1); //Arithmetic Sequence
    }
}
