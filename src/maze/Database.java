package maze;



import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JOptionPane;


public class Database {

    Connection conn = null;
    String url;
    String dbusername = "pdc_project_2";  
    String dbpassword = "Qwerty12345";   
    public Database() throws SQLException{
        try {
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Apache Derby driver not found. Add lib/derby.jar to the runtime classpath.", ex);
        }
        String databaseDirectory = ResourcePaths.projectDirectory().resolve("A_MAZE_ING").toAbsolutePath().toString();
        url = "jdbc:derby:" + databaseDirectory.replace("\\", "/") + ";create=true";
        dbsetup();
    }
    private void dbsetup() throws SQLException {
        conn = DriverManager.getConnection(url, dbusername, dbpassword);
        String tableName = "PlayerData";
        Statement statement;
        if (!checkTableExisting(tableName)) {
            statement = conn.createStatement();
            statement.executeUpdate("CREATE TABLE " + tableName + " (PlayerID VARCHAR(20), level INT, highScore INT)");
          //statement.executeUpdate("DROP TABLE" + tableName);
            statement.close();
        }else{
            System.out.println("PlayerData exists. Loading data now....");
            ensureHighScoreColumn();
        }
    }
    /**
     *
     * @param playerName
     * @return data
     */
    /** Adds the highScore column to pre-existing databases (idempotent). */
    private void ensureHighScoreColumn() {
        try {
            DatabaseMetaData md = conn.getMetaData();
            ResultSet cols = md.getColumns(null, null, "PLAYERDATA", "HIGHSCORE");
            boolean exists = cols.next();
            cols.close();
            if (!exists) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("ALTER TABLE PlayerData ADD highScore INT");
                }
            }
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE PlayerData SET highScore = 0 WHERE highScore IS NULL");
            }
        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.WARNING,
                    "Could not migrate highScore column; high scores unavailable.", ex);
        }
    }

    private boolean checkName(String playerName) {
        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT PlayerID, level FROM PlayerData WHERE PlayerID = ?")) {
            statement.setString(1, playerName);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    System.out.println("found player");
                    return true;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.SEVERE, null, ex);
        }
        System.out.println("No such player");
        return false;
    }
    public boolean createProfile(String username) throws SQLException{
        Data data = new Data();
        if(!checkName(username)){
            System.out.println("Creating new Profile now....");
            try (PreparedStatement statement = conn.prepareStatement(
                    "INSERT INTO PlayerData (PlayerID, level, highScore) VALUES (?, 1, 0)")) {
                statement.setString(1, username);
                statement.executeUpdate();
                data.level = 1;
                data.loginFlag = true;
                System.out.println("Profile has been created");
                return true;
            }
        }else{
            JOptionPane.showMessageDialog(new JFrame(),"User already exists!","Warning",JOptionPane.WARNING_MESSAGE);
            return false;
        }              
    }
    public void deleteProfile(String username) throws SQLException{
        try (PreparedStatement statement = conn.prepareStatement(
                "DELETE FROM PlayerData WHERE PlayerID = ?")) {
            statement.setString(1, username);
            statement.executeUpdate();
        }
    }
    public HashMap<String, Integer> getPlayers() throws SQLException{
        Statement statement = conn.createStatement();
        HashMap<String, Integer> playerData = new HashMap<>();
        ResultSet rs = statement.executeQuery("SELECT PlayerID, level FROM PlayerData");
        
        while(rs.next()){
            playerData.put(rs.getString("PlayerID"), rs.getInt("level"));
        }
        return playerData;
    }
    public int getLevel(String name) throws SQLException{
        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT level FROM PlayerData WHERE PlayerID = ?")) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("level");
                }
                throw new SQLException("Player not found: " + name);
            }
        }
    }
    public void SaveData(String playerName, int level){
        try (PreparedStatement statement = conn.prepareStatement(
                "UPDATE PlayerData SET level = ? WHERE PlayerID = ?")) {
            statement.setInt(1, level);
            statement.setString(2, playerName);
            statement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private boolean checkTableExisting(String newTableName) throws SQLException {
            System.out.println("check existing tables.... ");
            DatabaseMetaData dbmd = conn.getMetaData();
            ResultSet rs = dbmd.getTables(null, null, newTableName.toUpperCase(), null);//types);
        return rs.next();
    }
    public int getHighScore(String name) {
        try (PreparedStatement statement = conn.prepareStatement(
                "SELECT highScore FROM PlayerData WHERE PlayerID = ?")) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    int v = rs.getInt(1);
                    return rs.wasNull() ? 0 : v;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.WARNING, "getHighScore failed", ex);
        }
        return 0;
    }

    public HashMap<String, Integer> getHighScores() throws SQLException {
        HashMap<String, Integer> map = new HashMap<String, Integer>();
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery("SELECT PlayerID, highScore FROM PlayerData")) {
            while (rs.next()) {
                int v = rs.getInt(2);
                map.put(rs.getString(1), rs.wasNull() ? 0 : v);
            }
        } catch (SQLException ex) {
            // Older DB without the column: treat as no scores rather than failing.
            Logger.getLogger(Database.class.getName()).log(Level.WARNING, "getHighScores failed", ex);
        }
        return map;
    }

    /** Stores the score only if it beats the player's previous best. */
    public void saveHighScore(String playerName, int score) {
        try (PreparedStatement statement = conn.prepareStatement(
                "UPDATE PlayerData SET highScore = ? WHERE PlayerID = ? AND (highScore IS NULL OR highScore < ?)")) {
            statement.setInt(1, score);
            statement.setString(2, playerName);
            statement.setInt(3, score);
            statement.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.WARNING, "saveHighScore failed", ex);
        }
    }

    public void quitGame(int level, String username) {
        try (PreparedStatement statement = conn.prepareStatement(
                "UPDATE PlayerData SET level = ? WHERE PlayerID = ?")) {
            statement.setInt(1, level);
            statement.setString(2, username);
            statement.executeUpdate();

        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
