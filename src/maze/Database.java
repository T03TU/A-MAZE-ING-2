package maze;



import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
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
    String url = "jdbc:derby:A_MAZE_ING;create=true";
    String dbusername = "pdc_project_2";  
    String dbpassword = "Qwerty12345";   
    public Database() throws SQLException{
        dbsetup();
    }
    private void dbsetup() throws SQLException {
        conn = DriverManager.getConnection(url, dbusername, dbpassword);
        String tableName = "PlayerData";
        Statement statement;
        if (!checkTableExisting(tableName)) {
            statement = conn.createStatement();
            statement.executeUpdate("CREATE TABLE " + tableName + " (PlayerID VARCHAR(20), level INT)");
          //statement.executeUpdate("DROP TABLE" + tableName);
            statement.close();
        }else{
            System.out.println("PlayerData exists. Loading data now....");
        }
    }
    /**
     *
     * @param playerName
     * @return data
     */
    private boolean checkName(String playerName) {
        try {
            Statement statement = conn.createStatement();
            ResultSet rs = statement.executeQuery("SELECT PlayerID, level FROM PlayerData "
                    + "WHERE PlayerID = '" + playerName + "'");
            if (rs.next()) {
                System.out.println("found player");
                return true;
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
            Statement statement = conn.createStatement();
            statement.executeUpdate("INSERT INTO PlayerData "
                            + "VALUES('" + username + "', 1)");
            data.level = 1;
            data.loginFlag = true;
            System.out.println("Profile has been created");
            return true;
        }else{
            JOptionPane.showMessageDialog(new JFrame(),"User already exists!","Warning",JOptionPane.WARNING_MESSAGE);
            return false;
        }              
    }
    public void deleteProfile(String username) throws SQLException{
        Statement statement = conn.createStatement();
        statement.executeUpdate("DELETE FROM PlayerData WHERE PlayerID ='" + username + "'");
        statement.close();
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
        Statement statement = conn.createStatement();
        ResultSet rs = statement.executeQuery("SELECT PlayerID FROM PlayerData"
                + "WHERE PlayerID = '" + name + "'");
        int level;
        if(rs.next()){
            level = rs.getInt("level");
            return level;
        }else{
            throw new SQLException();
        }
    }
    public void SaveData(String playerName, int level){
        Statement statement;
        try {
            statement = conn.createStatement();
            statement.executeUpdate("UPDATE PlayerData SET level=" + level + " WHERE PlayerID='" + playerName + "'");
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
    public void quitGame(int level, String username) {
        Statement statement;
        try {
            statement = conn.createStatement();
            statement.executeUpdate("UPDATE PlayerData SET level=" + level + " WHERE PlayerID='" + username + "'");

        } catch (SQLException ex) {
            Logger.getLogger(Database.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
