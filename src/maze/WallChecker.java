package maze;





import java.util.ArrayList;
import java.util.Stack;
/**
 *
 * @author Toetu Fatu Lafoai
 */
public abstract class WallChecker{
    Stack<Cell> visited = new Stack<>();
    Stack<Cell> popped = new Stack<>();
    ArrayList<Cell> possibleMoves = new ArrayList<>();

    public void checkWalls(Cell currentCell, Cell[][] maze){
        if(new Position(currentCell, maze).isTopLeftCornerCell()){
            if((maze[currentCell.getX()+ 1][currentCell.getY()].isW() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isE() == true )){
                if(!visited.contains(maze[currentCell.getX()+ 1][currentCell.getY()])){
                    if(!popped.contains(maze[currentCell.getX()+ 1][currentCell.getY()])){
                        possibleMoves.add(maze[currentCell.getX()+ 1][currentCell.getY()]);       
                    }
                }
            }
            if((maze[currentCell.getX()][currentCell.getY()+ 1].isN() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isS() == true )){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){    
                         possibleMoves.add(maze[currentCell.getX()][currentCell.getY()+ 1]);
                    }
                }
            }
        }else if(new Position(currentCell, maze).isBottomLeftCornerCell()){
            if((maze[currentCell.getX()][currentCell.getY() - 1].isS() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isN() == true )){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY() - 1])){  
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY() - 1])){
                        possibleMoves.add(maze[currentCell.getX()][currentCell.getY() - 1]);     
                    }
                }
            }
            if((maze[currentCell.getX() + 1][currentCell.getY()].isW() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isE() == true )){
                if(!visited.contains(maze[currentCell.getX() + 1][currentCell.getY()])){  
                    if(!popped.contains(maze[currentCell.getX() + 1][currentCell.getY()])){
                        possibleMoves.add(maze[currentCell.getX() + 1][currentCell.getY()]);     
                    }
                }
            }
        }else if(new Position(currentCell, maze).isTopRightCornerCell()){
            if((maze[currentCell.getX() - 1][currentCell.getY()].isE() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isW() == true )){
                if(!visited.contains(maze[currentCell.getX() - 1][currentCell.getY()])) {
                    if(!popped.contains(maze[currentCell.getX() - 1][currentCell.getY()])){
                         possibleMoves.add(maze[currentCell.getX() - 1][currentCell.getY()]);
                    } 
                }
            }
            if((maze[currentCell.getX()][currentCell.getY() + 1].isN() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isS() == true )){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){    
                         possibleMoves.add(maze[currentCell.getX()][currentCell.getY()+ 1]);
                    }
                }
            }
        }else if(new Position(currentCell, maze).isBottomRightCornerCell()){
            if((maze[currentCell.getX()][currentCell.getY() - 1].isS() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isN() == true)){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY() - 1])){     
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY() - 1])){
                        possibleMoves.add(maze[currentCell.getX()][currentCell.getY() - 1]);                        
                    }
                }
            }
            if((maze[currentCell.getX() - 1][currentCell.getY()].isE() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isW() == true )){
                if(!visited.contains(maze[currentCell.getX() - 1][currentCell.getY()])) {
                    if(!popped.contains(maze[currentCell.getX() - 1][currentCell.getY()])){
                         possibleMoves.add(maze[currentCell.getX() - 1][currentCell.getY()]);
                    } 
                }
            }
        }else if(new Position(currentCell, maze).isTopEdgeCells()){
            if((maze[currentCell.getX()][currentCell.getY() +  1].isN() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isS() == true)){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){    
                         possibleMoves.add(maze[currentCell.getX()][currentCell.getY()+ 1]);
                    }
                }
            }
            if((maze[currentCell.getX() - 1][currentCell.getY()].isE() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isW() == true )){
                if(!visited.contains(maze[currentCell.getX() - 1][currentCell.getY()])) {
                    if(!popped.contains(maze[currentCell.getX() - 1][currentCell.getY()])){
                         possibleMoves.add(maze[currentCell.getX() - 1][currentCell.getY()]);
                    } 
                }
            }
            if((maze[currentCell.getX() + 1][currentCell.getY()].isW() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isE() == true )){
                if(!visited.contains(maze[currentCell.getX() + 1][currentCell.getY()])){  
                    if(!popped.contains(maze[currentCell.getX() + 1][currentCell.getY()])){
                        possibleMoves.add(maze[currentCell.getX() + 1][currentCell.getY()]);     
                    }
                }
            }
        }else if(new Position(currentCell, maze).isBottomEdgeCells()){
            if((maze[currentCell.getX()][currentCell.getY() - 1].isS() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isN() == true)){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY() - 1])){     
                   if(!popped.contains(maze[currentCell.getX()][currentCell.getY() - 1])){
                        possibleMoves.add(maze[currentCell.getX()][currentCell.getY() - 1]);                        
                    }
                }
            }
            if((maze[currentCell.getX() - 1][currentCell.getY()].isE() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isW() == true )){
                if(!visited.contains(maze[currentCell.getX() - 1][currentCell.getY()])) {
                   if(!popped.contains(maze[currentCell.getX() - 1][currentCell.getY()])){
                         possibleMoves.add(maze[currentCell.getX() - 1][currentCell.getY()]);
                    } 
                }
            }
            if((maze[currentCell.getX() + 1][currentCell.getY()].isW() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isE() == true )){
                if(!visited.contains(maze[currentCell.getX() + 1][currentCell.getY()])){  
                    if(!popped.contains(maze[currentCell.getX() + 1][currentCell.getY()])){
                        possibleMoves.add(maze[currentCell.getX() + 1][currentCell.getY()]);     
                    }
                }
            }
        }else if(new Position(currentCell, maze).isLeftEdgeCells()){
            if((maze[currentCell.getX()][currentCell.getY() - 1].isS() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isN() == true)){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY() - 1])){     
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY() - 1])){
                        possibleMoves.add(maze[currentCell.getX()][currentCell.getY() - 1]);                        
                    }
                }
            }
            if((maze[currentCell.getX()][currentCell.getY() + 1].isN() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isS() == true )){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){    
                         possibleMoves.add(maze[currentCell.getX()][currentCell.getY()+ 1]);
                    }
                }
            }
            if((maze[currentCell.getX() + 1][currentCell.getY()].isW() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isE() == true )){
                if(!visited.contains(maze[currentCell.getX() + 1][currentCell.getY()])){  
                    if(!popped.contains(maze[currentCell.getX() + 1][currentCell.getY()])){
                        possibleMoves.add(maze[currentCell.getX() + 1][currentCell.getY()]);     
                    }
                }
            }
        }else if(new Position(currentCell, maze).isRightEdgeCells()){
            if((maze[currentCell.getX()][currentCell.getY() - 1].isS() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isN() == true)){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY() - 1])){     
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY() - 1])){
                        possibleMoves.add(maze[currentCell.getX()][currentCell.getY() - 1]);                        
                    }
                }
            }
            if((maze[currentCell.getX()][currentCell.getY() + 1].isN() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isS() == true )){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){    
                         possibleMoves.add(maze[currentCell.getX()][currentCell.getY()+ 1]);
                    }
                }
            }
            if((maze[currentCell.getX() - 1][currentCell.getY()].isE() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isW() == true )){
                if(!visited.contains(maze[currentCell.getX() - 1][currentCell.getY()])) {
                    if(!popped.contains(maze[currentCell.getX() - 1][currentCell.getY()])){
                         possibleMoves.add(maze[currentCell.getX() - 1][currentCell.getY()]);
                    } 
                }
            }
        }else if(new Position(currentCell, maze).isInnerCells()){
            if((maze[currentCell.getX()][currentCell.getY() - 1].isS() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isN() == true)){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY() - 1])){     
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY() - 1])){
                        possibleMoves.add(maze[currentCell.getX()][currentCell.getY() - 1]);                        
                    }
                }
            }
            if((maze[currentCell.getX()][currentCell.getY() + 1].isN() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isS() == true )){
                if(!visited.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){
                    if(!popped.contains(maze[currentCell.getX()][currentCell.getY()+ 1])){    
                         possibleMoves.add(maze[currentCell.getX()][currentCell.getY()+ 1]);
                    }
                }
            }
            if((maze[currentCell.getX() - 1][currentCell.getY()].isE() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isW() == true )){
                if(!visited.contains(maze[currentCell.getX() - 1][currentCell.getY()])) {
                    if(!popped.contains(maze[currentCell.getX() - 1][currentCell.getY()])){
                         possibleMoves.add(maze[currentCell.getX() - 1][currentCell.getY()]);
                    } 
                }
            }
            if((maze[currentCell.getX() + 1][currentCell.getY()].isW() == true 
                    && maze[currentCell.getX()][currentCell.getY()].isE() == true )){
                if(!visited.contains(maze[currentCell.getX() + 1][currentCell.getY()])){  
                    if(!popped.contains(maze[currentCell.getX() + 1][currentCell.getY()])){
                        possibleMoves.add(maze[currentCell.getX() + 1][currentCell.getY()]);     
                    }
                }
            }
        }
    }
}
