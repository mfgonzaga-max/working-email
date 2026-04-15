package util;

import java.sql.*;

public class DBConnection {
    
    // Connection to Oracle Database (SCMS_System)
    // Both main_personnel and users tables are in this database
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        String url = "jdbc:oracle:thin:@localhost:1521:xe";
        String user = "SYSTEM";
        String pass = "castro12345";
        return DriverManager.getConnection(url, user, pass);
    }
    
    // Alias for main system connection (same database)
    public static Connection getMainSystemConnection() throws SQLException {
        return getConnection();
    }
}