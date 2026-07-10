package attendance.database;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class DBConnection {
    private static final String CONFIG_FILE = "database.properties";
    private static Properties properties = new Properties();
    private static String dbUrl;
    private static String dbUsername;
    private static String dbPassword;

    static {
        loadConfig();
    }

    public static void loadConfig() {
        // Try to load from local file first, then classpath
        File localFile = new File(CONFIG_FILE);
        try {
            if (localFile.exists()) {
                try (InputStream input = new FileInputStream(localFile)) {
                    properties.load(input);
                }
            } else {
                try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                    if (input != null) {
                        properties.load(input);
                    } else {
                        // Default fallback values
                        properties.setProperty("db.url", "jdbc:mysql://localhost:3306/attendance_system");
                        properties.setProperty("db.username", "root");
                        properties.setProperty("db.password", "root");
                        properties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
                    }
                }
            }
            dbUrl = properties.getProperty("db.url");
            dbUsername = properties.getProperty("db.username");
            dbPassword = properties.getProperty("db.password");
            
            // Ensure the JDBC driver is loaded
            Class.forName(properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean saveConfig(String url, String username, String password) {
        try {
            properties.setProperty("db.url", url);
            properties.setProperty("db.username", username);
            properties.setProperty("db.password", password);
            properties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            
            try (FileOutputStream out = new FileOutputStream(CONFIG_FILE)) {
                properties.store(out, "Database configuration overrides");
            }
            
            dbUrl = url;
            dbUsername = username;
            dbPassword = password;
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
        } catch (SQLException e) {
            // If connection fails due to database not existing, but server is accessible,
            // we will need a connection to the server directly to create the database.
            if (e.getErrorCode() == 1049 || e.getMessage().contains("Unknown database")) {
                // Return connection to mysql system database to create attendance_system
                String serverUrl = dbUrl.substring(0, dbUrl.lastIndexOf("/"));
                return DriverManager.getConnection(serverUrl, dbUsername, dbPassword);
            }
            throw e;
        }
    }

    public static Connection getDirectConnection(String url, String user, String pass) throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }

    public static String getDbUrl() {
        return dbUrl;
    }

    public static String getDbUsername() {
        return dbUsername;
    }

    public static String getDbPassword() {
        return dbPassword;
    }
}
