package maze;



import java.util.Collections;
/**
 *
 * @author Toetu Fatu Lafoai
 * @author Joseph Kuluva Avito
 */
public abstract class MazeGeneration extends Checker implements Solver
{
    //Using Depth-First-Search
    public Cell[][] generatePath(int x, int y, Cell[][] maze) {       
        //Add code to generate
        visited.push(maze[x][y]);
      
        while(!visited.isEmpty()){
            checkNeighbours( maze[x][y], maze);
            if(!possibleMoves.isEmpty()){
                Collections.shuffle(possibleMoves);
                x = possibleMoves.get(0).getX();
                y = possibleMoves.get(0).getY();
                maze[x][y] = possibleMoves.get(0);
                visited.push(maze[possibleMoves.get(0).getX()][possibleMoves.get(0).getY()]);
            }else {
                popped.push(visited.pop());
                
                if(!visited.isEmpty()) {
                    if(popped.peek().getX() > visited.peek().getX()) {
                        maze[visited.peek().getX()][visited.peek().getY()].setE(true);
                    }else if(popped.peek().getX() < visited.peek().getX()){
                        maze[visited.peek().getX()][visited.peek().getY()].setW(true);
                    }else if(popped.peek().getY() > visited.peek().getY()){
                        maze[visited.peek().getX()][visited.peek().getY()].setS(true);
                    }else if(popped.peek().getY() < visited.peek().getY()){
                        maze[visited.peek().getX()][visited.peek().getY()].setN(true);
                    }
                    x = visited.peek().getX();
                    y = visited.peek().getY();
                }
            }
             possibleMoves.clear();
        } 
        popped.clear();
        return maze;
    }
    @Override
    public void solveMaze(Cell start, Cell goal, Cell[][] maze) {
        Cell currentCell = start;
        visited.push(currentCell);
        while(!visited.isEmpty()){
            checkWalls(currentCell, maze);
            if(!possibleMoves.isEmpty()){
                Collections.shuffle(possibleMoves);
                currentCell = possibleMoves.get(0);
                visited.push(currentCell);
            }
            if(currentCell == goal){
                while(!possibleMoves.isEmpty()){
                    if(!visited.isEmpty()){
                        visited.pop();   
                    }else{
                        break;
                    }
                }
            }else if(currentCell != goal&& possibleMoves.isEmpty()){
                popped.push(visited.pop());
                currentCell = visited.peek();
            }
            possibleMoves.clear();
        }   
        popped.clear();
        System.out.println("Maze Solved!!");
    } 
   
}    