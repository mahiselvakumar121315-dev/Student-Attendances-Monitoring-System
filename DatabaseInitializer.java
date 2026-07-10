package attendance.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initializeDatabase() {
        try {
            // 1. Connect to MySQL server (without database name first, to create database if not exists)
            String rawUrl = DBConnection.getDbUrl();
            String serverUrl = rawUrl.substring(0, rawUrl.lastIndexOf("/"));
            String dbName = rawUrl.substring(rawUrl.lastIndexOf("/") + 1);
            if (dbName.contains("?")) {
                dbName = dbName.substring(0, dbName.indexOf("?"));
            }

            try (Connection conn = DBConnection.getDirectConnection(serverUrl, DBConnection.getDbUsername(), DBConnection.getDbPassword())) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
                    System.out.println("Database " + dbName + " verified/created successfully.");
                }
            }

            // 2. Connect to the specific database to create tables
            try (Connection conn = DBConnection.getConnection()) {
                createTables(conn);
                seedData(conn);
            }
        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createTables(Connection conn) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            // Departments Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS departments (" +
                    "department_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "department_name VARCHAR(100) UNIQUE NOT NULL" +
                    ") ENGINE=InnoDB;");

            // Faculty Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS faculty (" +
                    "faculty_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "faculty_name VARCHAR(100) NOT NULL," +
                    "department VARCHAR(100)," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(255) NOT NULL" +
                    ") ENGINE=InnoDB;");

            // Students Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students (" +
                    "student_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "register_no VARCHAR(50) UNIQUE NOT NULL," +
                    "student_name VARCHAR(100) NOT NULL," +
                    "department VARCHAR(100) NOT NULL," +
                    "year INT NOT NULL," +
                    "section VARCHAR(10) NOT NULL," +
                    "email VARCHAR(100)," +
                    "phone VARCHAR(20)" +
                    ") ENGINE=InnoDB;");

            // Subjects Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS subjects (" +
                    "subject_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "subject_name VARCHAR(100) NOT NULL," +
                    "department VARCHAR(100) NOT NULL," +
                    "year INT NOT NULL," +
                    "semester INT NOT NULL," +
                    "faculty_id INT," +
                    "FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE SET NULL" +
                    ") ENGINE=InnoDB;");

            // Attendance Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS attendance (" +
                    "attendance_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "student_id INT NOT NULL," +
                    "faculty_id INT," +
                    "date DATE NOT NULL," +
                    "period VARCHAR(10) NOT NULL," +
                    "subject VARCHAR(100) NOT NULL," +
                    "status VARCHAR(20) NOT NULL," +
                    "UNIQUE KEY unique_attendance (student_id, date, period, subject)," +
                    "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE," +
                    "FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE SET NULL" +
                    ") ENGINE=InnoDB;");

            // Reports Table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS reports (" +
                    "report_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "generated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "report_type VARCHAR(50) NOT NULL," +
                    "created_by INT" +
                    ") ENGINE=InnoDB;");

            // Login / User Accounts Table (For general login system matching prompt)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS login (" +
                    "user_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(255) NOT NULL," +
                    "role VARCHAR(20) NOT NULL" +
                    ") ENGINE=InnoDB;");
            
            System.out.println("All attendance database tables verified/created.");
        }
    }

    private static void seedData(Connection conn) throws Exception {
        // Check if database is empty by querying departments count
        int deptCount = 0;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM departments")) {
            if (rs.next()) {
                deptCount = rs.getInt(1);
            }
        }

        if (deptCount > 0) {
            // Already seeded
            return;
        }

        System.out.println("Database is empty. Seeding dummy data for testing...");

        try (Statement stmt = conn.createStatement()) {
            // Seed Departments
            stmt.executeUpdate("INSERT INTO departments (department_name) VALUES " +
                    "('Computer Science & Engineering')," +
                    "('Information Technology')," +
                    "('Electronics & Communication Engineering');");

            // Seed Faculty
            stmt.executeUpdate("INSERT INTO faculty (faculty_name, department, username, password) VALUES " +
                    "('Dr. K. Srinivasan', 'Computer Science & Engineering', 'faculty', 'password123')," +
                    "('Prof. M. Anitha', 'Information Technology', 'anitha', 'password123');");

            // Seed Login Credentials
            stmt.executeUpdate("INSERT INTO login (username, password, role) VALUES " +
                    "('admin', 'admin123', 'Admin')," +
                    "('faculty', 'password123', 'Faculty')," +
                    "('anitha', 'password123', 'Faculty');");

            // Seed Subjects
            stmt.executeUpdate("INSERT INTO subjects (subject_name, department, year, semester, faculty_id) VALUES " +
                    "('Java Programming', 'Computer Science & Engineering', 3, 5, 1)," +
                    "('Database Management Systems', 'Computer Science & Engineering', 3, 5, 1)," +
                    "('Web Technology', 'Computer Science & Engineering', 3, 5, 1)," +
                    "('Computer Networks', 'Computer Science & Engineering', 3, 6, 1)," +
                    "('Software Engineering', 'Computer Science & Engineering', 3, 5, 1)," +
                    "('Mobile Computing', 'Information Technology', 3, 5, 2);");

            // Seed Students
            stmt.executeUpdate("INSERT INTO students (register_no, student_name, department, year, section, email, phone) VALUES " +
                    "('CS2021001', 'Aravind Swamy', 'Computer Science & Engineering', 3, 'A', 'aravind@gmail.com', '9876543210')," +
                    "('CS2021002', 'Divya Prakash', 'Computer Science & Engineering', 3, 'A', 'divya@gmail.com', '9876543211')," +
                    "('CS2021003', 'Hari Prasad', 'Computer Science & Engineering', 3, 'A', 'hari@gmail.com', '9876543212')," +
                    "('CS2021004', 'Kavitha R', 'Computer Science & Engineering', 3, 'A', 'kavitha@gmail.com', '9876543213')," +
                    "('CS2021005', 'Manoj Kumar', 'Computer Science & Engineering', 3, 'A', 'manoj@gmail.com', '9876543214')," +
                    "('CS2021006', 'Nandhini S', 'Computer Science & Engineering', 3, 'B', 'nandhini@gmail.com', '9876543215')," +
                    "('CS2021007', 'Rahul Roy', 'Computer Science & Engineering', 3, 'B', 'rahul@gmail.com', '9876543216')," +
                    "('CS2021008', 'Sanjay Dutt', 'Information Technology', 3, 'A', 'sanjay@gmail.com', '9876543217')," +
                    "('CS2021009', 'Yasmine J', 'Information Technology', 3, 'A', 'yasmine@gmail.com', '9876543218');");

            // Seed some past attendance to show statistics in the dashboard immediately
            // CS2021001 to CS2021005 - CSE Year 3 Sec A
            // We will seed attendance for the last 5 days
            String[] subjects = {"Java Programming", "Database Management Systems"};
            String[] periods = {"1", "2"};
            java.time.LocalDate today = java.time.LocalDate.now();

            String insertAttSql = "INSERT INTO attendance (student_id, faculty_id, date, period, subject, status) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertAttSql)) {
                for (int i = 1; i <= 5; i++) {
                    java.time.LocalDate pastDate = today.minusDays(i);
                    // Skip weekends
                    if (pastDate.getDayOfWeek().getValue() >= 6) continue;

                    for (int sId = 1; sId <= 5; sId++) {
                        for (int subIdx = 0; subIdx < subjects.length; subIdx++) {
                            ps.setInt(1, sId);
                            ps.setInt(2, 1); // Faculty ID
                            ps.setDate(3, java.sql.Date.valueOf(pastDate));
                            ps.setString(4, periods[subIdx]);
                            ps.setString(5, subjects[subIdx]);
                            
                            // Let student 3 and 5 be absent sometimes to create variation
                            String status = "Present";
                            if (sId == 3 && i % 3 == 0) status = "Absent";
                            if (sId == 5 && i % 2 == 0) status = "Absent";
                            
                            ps.setString(6, status);
                            ps.addBatch();
                        }
                    }
                }
                ps.executeBatch();
            }
        }
        System.out.println("Dummy data seeded successfully.");
    }
}
