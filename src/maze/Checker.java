package maze;




/**
 *
 * @author Toetu Fatu Lafoai
 */
public abstract class Checker extends WallChecker{//Contains methods that gets all possible neighbours of the current Cell
   
    public void checkNeighbours(Cell currentCell, Cell[][] maze) {
        Cell possibleMove;
        
        if(new Position(currentCell, maze).isTopLeftCornerCell()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() + 1][currentCell.getY()])){
                if(!popped.contains(possibleMove)){
                    possibleMove.setW(true);
                    possibleMoves.add(possibleMove);
                }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() + 1])){
                if(!popped.contains(possibleMove)){
                    possibleMove.setN(true);
                    possibleMoves.add(possibleMove);
                }
             }
        }else if(new Position(currentCell, maze).isTopRightCornerCell()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() - 1][currentCell.getY()])){
                if(!popped.contains(possibleMove)){
                    possibleMove.setE(true);
                    possibleMoves.add(possibleMove);
                }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() + 1])){
                if(!popped.contains(possibleMove)){
                   possibleMove.setN(true);
                   possibleMoves.add(possibleMove);
                }
             }
        }else if(new Position(currentCell, maze).isBottomLeftCornerCell()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() + 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setW(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() - 1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setS(true);
                    possibleMoves.add(possibleMove);
                 }
             }
        }else if(new Position(currentCell, maze).isBottomRightCornerCell()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() - 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setE(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() - 1])){ 
                 if(!popped.contains(possibleMove)){
                    possibleMove.setS(true);
                    possibleMoves.add(possibleMove);
                 }
             }
        }else if(new Position(currentCell, maze).isTopEdgeCells()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() + 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setW(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX() - 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setE(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() + 1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setN(true);
                    possibleMoves.add(possibleMove);
                 }
             }
        }else if(new Position(currentCell, maze).isBottomEdgeCells()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() + 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setW(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX() - 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setE(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() - 1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setS(true);
                    possibleMoves.add(possibleMove);
                 }
             }
        }else if(new Position(currentCell, maze).isLeftEdgeCells()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() + 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setW(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() + 1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setN(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() - 1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setS(true);
                    possibleMoves.add(possibleMove);
                 }
             }
        }else if(new Position(currentCell, maze).isRightEdgeCells()){
             if(!visited.contains(possibleMove = maze[currentCell.getX() - 1][currentCell.getY()])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setE(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY()+1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setN(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() - 1])){
                 if(!popped.contains(possibleMove)){
                    possibleMove.setS(true);
                    possibleMoves.add(possibleMove);
                 }
             }
        }else if(new Position(currentCell, maze).isInnerCells()){
             if(!visited.contains(possibleMove = maze[currentCell.getX()-1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setE(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()+1][currentCell.getY()])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setW(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() + 1])){
                 if(!popped.contains(possibleMove))
                 {
                    possibleMove.setN(true);
                    possibleMoves.add(possibleMove);
                 }
             }
             if(!visited.contains(possibleMove = maze[currentCell.getX()][currentCell.getY() - 1])){
                if(!popped.contains(possibleMove))
                {
                    possibleMove.setS(true);
                    possibleMoves.add(possibleMove);     
                }
             }
        }
    }
}
