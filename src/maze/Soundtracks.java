/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package maze;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 *
 * @author Toetu Fatu Lafoai
 */
public class Soundtracks {
   Clip upClip, downClip, rightClip, leftClip, menuClip, endgameClip, winnerClip, pauseClip;
   File endGameOST , menuOST, winOST, upOST, downOST, rightOST, leftOST, pauseOST;
   AudioInputStream upStream, downStream, rightStream, leftStream, menuStream, winnerStream, inGameStream, pauseStream;
   
   public Soundtracks() throws UnsupportedAudioFileException, IOException{
        menuOST = new File("./resources/Dream a little - Toetu.wav");
        endGameOST= new File("./resources/endgameOST.wav");
        winOST = new File("./resources/WIN.wav");
        upOST = new File("./resources/UP.wav");
        downOST = new File("./resources/DOWN.wav");
        rightOST = new File("./resources/RIGHT.wav");
        leftOST = new File("./resources/LEFT.wav");
        pauseOST = new File("./resources/Japanese type beat - Toetu.wav");
        menuOST();
        moveUpSound();
        moveLeftSound();
        moveRightSound();
        moveDownSound();
        winnerOST();
        endgameOST();
        pauseOST();
   }
   private void pauseOST() throws UnsupportedAudioFileException{
       try {
           pauseStream = AudioSystem.getAudioInputStream(pauseOST);
           pauseClip = AudioSystem.getClip();
           pauseClip.open(pauseStream);
       } catch (IOException | LineUnavailableException ex) {
           Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
       }
   }
    private void moveUpSound() throws UnsupportedAudioFileException{
        try {
            upStream = AudioSystem.getAudioInputStream(upOST);
            upClip = AudioSystem.getClip();
            upClip.open(upStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void moveDownSound() throws UnsupportedAudioFileException{
        try {
            downStream = AudioSystem.getAudioInputStream(downOST);
            downClip = AudioSystem.getClip();
            downClip.open(downStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void moveRightSound() throws UnsupportedAudioFileException{
        try {
            rightStream = AudioSystem.getAudioInputStream(rightOST);
            rightClip = AudioSystem.getClip();
            rightClip.open(rightStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void moveLeftSound() throws UnsupportedAudioFileException{
        try {
            leftStream = AudioSystem.getAudioInputStream(leftOST);
            leftClip = AudioSystem.getClip();
            leftClip.open(leftStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void menuOST() throws UnsupportedAudioFileException{
        try {
            menuStream = AudioSystem.getAudioInputStream(menuOST);
            menuClip = AudioSystem.getClip();
            menuClip.open(menuStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
         
     }
    private void endgameOST() throws UnsupportedAudioFileException{
        try {
            inGameStream = AudioSystem.getAudioInputStream(endGameOST);
            endgameClip = AudioSystem.getClip();
            endgameClip.open(inGameStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void winnerOST() throws UnsupportedAudioFileException{
        try {
            winnerStream = AudioSystem.getAudioInputStream(winOST);
            winnerClip = AudioSystem.getClip();
            winnerClip.open(winnerStream);
        } catch (LineUnavailableException | IOException ex) {
            Logger.getLogger(Soundtracks.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
     public void startOST(String screen) throws UnsupportedAudioFileException{
        switch(screen){
            case "menu":
                menuClip.setFramePosition(0);
                menuClip.start();
                menuClip.loop(100);
                break;
            case "endGame":
                endgameClip.setFramePosition(0);
                endgameClip.start();
                endgameClip.loop(100);
                break;
            case "UP":
                upClip.setFramePosition(0);
                upClip.start();
                break;
            case "DOWN":
                downClip.setFramePosition(0);
                downClip.start();
                break;
            case "LEFT":
                leftClip.setFramePosition(0);
                leftClip.start();
                break;
            case "RIGHT":
                rightClip.setFramePosition(0);
                rightClip.start();
                break;
            case "WON":
                winnerClip.setFramePosition(0);
                winnerClip.start();
                break;
            case "PAUSE":
                pauseClip.setFramePosition(0);
                pauseClip.start();
            default:
                break;                
        }
     }
     public void stopOST(String screen){
         switch(screen){
             case "menu":
                menuClip.stop();
                break;
             case "endGame":
                endgameClip.stop();
                break;
             case "UP":
                upClip.stop();
                 break;
             case "DOWN":
                downClip.stop();
                 break;
             case "RIGHT":
                rightClip.stop();
                 break;
             case "LEFT":
                leftClip.stop();
                 break;
             case "WON":
                 winnerClip.stop();
                 break;
             case "PAUSE":
                 pauseClip.stop();
             default:
                break;
         }
     }    
}
