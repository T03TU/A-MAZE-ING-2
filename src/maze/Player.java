package maze;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


/**
 *
 * @author Toetu Fatu Lafoai
 */
public class Player extends Cell implements Navigator{
    Cell[][] mazeMap;
    public Player(int x, int y, Cell[][] maze) {
        super(x, y);
        this.mazeMap = maze;
    }

    @Override
    public Cell moveDown(){
        if(mazeMap[getX()][getY()].isS() == true
                &&mazeMap[getX()][getY() + 1].isN() == true
                &&getY() < mazeMap.length){  
                 setY(getY() + 1);
                 System.out.println("Moving down");
        }else{
            System.out.println("There is a wall there!");
        }
        return new Cell(getX(), getY());
    }
    @Override
    public Cell moveLeft(){
        if(mazeMap[getX()][getY()].isW() == true
                &&mazeMap[getX() - 1][getY()].isE() == true
                &&getX() >= 0){
                setX(getX() - 1);
                System.out.println("Moving left");
        }else{
            System.out.println("There is a wall there!");
        }
        return new Cell(getY(), getX());
    }
    @Override
    public Cell moveRight(){
        if(mazeMap[getX()][getY()].isE() == true
                &&mazeMap[getX()+1][getY()].isW() == true
                &&getX() < mazeMap.length) {
                setX(getX() + 1);
                System.out.println("Moving right");
        }else{
            System.out.println("There is a wall there!");
        }
        return new Cell(getY(), getX());
    }

    @Override
    public Cell moveUp() {
        if(mazeMap[getX()][getY()].isN() == true
                && mazeMap[getX()][getY() - 1].isS() == true
                && getY() >= 0) {
                setY(getY() - 1);
                System.out.println("Moving up");
        }else{
            System.out.println("There is a wall there!");
        }
        return new Cell(getX(), getY());
    }
    
}
