package maze;



import java.io.FileNotFoundException; 
import java.io.IOException;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.sql.SQLException;

/**
 *
 * @author Toetu Fatu Lafoai
 * @author Joseph Kuluva Avito
 */
public class Main {
    public static void main(String[] args) throws FileNotFoundException, IOException, UnsupportedAudioFileException, LineUnavailableException, SQLException {
        MazeView view = new MazeView();
        new Controller(view);
    }  
}