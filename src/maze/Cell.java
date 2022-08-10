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
public class Cell { 
    private int x;
    private int y;
    private boolean N,S,E,W;
    Cell(int x, int y)
    {
        setX(x);
        setY(y);   
        setN(false);
        setS(false);
        setE(false);
        setW(false);
    }
    //Getters and Setters-------------------------------------------------------
    public boolean isN() {
        return N;
    }

    public void setN(boolean N) {
        this.N = N;
    }

    public boolean isS() {
        return S;
    }

    public void setS(boolean S) {
        this.S = S;
    }

    public boolean isE() {
        return E;
    }

    public void setE(boolean E) {
        this.E = E;
    }

    public boolean isW() {
        return W;
    }

    public void setW(boolean W) {
        this.W = W;
    }
    public void setX(int x) {
        this.x = x;
    }
    public void setY(int y) {
        this.y = y;
    }
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    } 
    
}
