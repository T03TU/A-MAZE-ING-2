package maze;




/**
 *
 * @author Toetu Fatu Lafoai
 */
public class Position {
    private boolean TopEdgeCells;
    private boolean BottomEdgeCells;
    private boolean LeftEdgeCells;
    private boolean RightEdgeCells;
    private boolean TopLeftCornerCell;
    private boolean TopRightCornerCell;
    private boolean BottomLeftCornerCell;
    private boolean BottomRightCornerCell;
    private boolean innerCells;
    private final Cell cell;
    private final Cell[][] maze;
//Constructor-------------------------------------------------------------------
    Position(Cell currentCell, Cell[][] maze){
        cell = currentCell;
        this.maze = maze;
    }
//Methods that defines an active Cell's position--------------------------------
    public boolean isTopEdgeCells(){//Check if cell position is within the TopEdge
        if(cell.getY() == 0){
            for(int i = 1; i <= maze.length - 2; i++){
                if(cell.getX() == i){
                    return TopEdgeCells = true;          
                }
            }
        }
        return TopEdgeCells;
    }
    public boolean isBottomEdgeCells() {//Checks if cell position is within the BottomEdge
        if(cell.getY() == maze.length - 1){
            for(int i = 1; i <= maze.length - 2; i++){
                if(cell.getX() == i){
                    return BottomEdgeCells = true;
                }
            }
        }   
        return BottomEdgeCells;
    }
    public boolean isLeftEdgeCells() {//Check if cell position is within the LeftEdge
        if(cell.getX() == 0){
            for(int i = 1; i <= maze.length - 2; i++){
                if(cell.getY() == i){
                    return LeftEdgeCells = true;
                }
            }
        }   
        return LeftEdgeCells;
    }
    public boolean isRightEdgeCells() {//Check if cell position is within the RightEdge
        if(cell.getX() == maze.length - 1){
            for(int i = 1; i <= maze.length - 2; i++){
                if(cell.getY() == i){
                    return RightEdgeCells = true;
                }
            }
        }   
        return RightEdgeCells;
    }
    public boolean isTopLeftCornerCell() {//Check if cell position is on the TopLeftCorner
        if(cell.getX() == 0 && cell.getY() == 0){
           return TopLeftCornerCell = true;
        }
        return TopLeftCornerCell;
    }
    public boolean isTopRightCornerCell() {//Check if cell position is on the TopRightCorner
       if(cell.getX() == maze.length - 1 && cell.getY() == 0){
           return TopRightCornerCell = true;
       }
       return TopRightCornerCell;
    }
    public boolean isBottomLeftCornerCell() {//Check if cell position is on the BottomLeftCorner
        if(cell.getX() == 0 && cell.getY() == maze.length - 1){
            return BottomLeftCornerCell = true;
        }
        return BottomLeftCornerCell;
    }
    public boolean isBottomRightCornerCell() {//Check if cell position is on the BottomeRightCorner
        if(cell.getX()==maze.length -1 && cell.getY() == maze.length -1){
            return BottomRightCornerCell = true;
        }
        return BottomRightCornerCell;
    }
    public boolean isInnerCells() {//Check if cell position is among the innerCells
        for(int i = 1; i <= maze.length - 2; i++){
            if(cell.getY() == i){
                for(int j = 1; i <= maze.length - 2; j++){
                    if(cell.getX() == j){
                        return innerCells = true;
                    }
                }
            }    
        }
        return innerCells;
    }
}
