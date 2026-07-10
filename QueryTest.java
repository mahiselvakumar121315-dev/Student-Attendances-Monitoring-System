package attendance.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.io.FileInputStream;
import java.util.Properties;

public class QueryTest {
    public static void main(String[] args) {
        try {
            Properties props = new Properties();
            try (FileInputStream in = new FileInputStream("src/main/resources/database.properties")) {
                props.load(in);
            }
            String url = props.getProperty("db.url");
            String serverUrl = url.substring(0, url.lastIndexOf("/"));
            String dbName = url.substring(url.lastIndexOf("/") + 1);
            if (dbName.contains("?")) {
                dbName = dbName.substring(0, dbName.indexOf("?"));
            }
            String user = props.getProperty("db.username");
            String pass = props.getProperty("db.password");
            System.out.println("Dropping database " + dbName + " to start clean...");
            try (Connection conn = DriverManager.getConnection(serverUrl, user, pass);
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DROP DATABASE IF EXISTS " + dbName);
            }

            System.out.println("Running DatabaseInitializer...");
            DatabaseInitializer.initializeDatabase();
            
            props = new Properties();
            try (FileInputStream in = new FileInputStream("src/main/resources/database.properties")) {
                props.load(in);
            }
            url = props.getProperty("db.url");
            user = props.getProperty("db.username");
            pass = props.getProperty("db.password");
            System.out.println("\nConnecting to: " + url + " as " + user);
            try (Connection conn = DriverManager.getConnection(url, user, pass)) {
                System.out.println("Connection successful!");
                DatabaseMetaData meta = conn.getMetaData();
                dbName = url.substring(url.lastIndexOf("/") + 1);
                if (dbName.contains("?")) {
                    dbName = dbName.substring(0, dbName.indexOf("?"));
                }
                
                // Get tables only for our database catalog/schema
                try (ResultSet rs = meta.getTables(dbName, null, "%", new String[]{"TABLE"})) {
                    while (rs.next()) {
                        String tbl = rs.getString("TABLE_NAME");
                        System.out.print("Table: " + tbl);
                        try (Statement stmt = conn.createStatement();
                             ResultSet countRs = stmt.executeQuery("SELECT COUNT(*) FROM " + tbl)) {
                            if (countRs.next()) {
                                System.out.println(" (Rows: " + countRs.getInt(1) + ")");
                            } else {
                                System.out.println(" (Rows: N/A)");
                            }
                        } catch (Exception e) {
                            System.out.println(" (Error counting: " + e.getMessage() + ")");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
