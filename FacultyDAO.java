package attendance.dao;

import attendance.database.DBConnection;
import attendance.model.Faculty;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FacultyDAO {

    public String validateUserRole(String username, String password) throws SQLException {
        String sql = "SELECT role FROM login WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("role");
                }
            }
        }
        return null;
    }

    public Faculty validateFaculty(String username, String password) throws SQLException {
        String sql = "SELECT * FROM faculty WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Faculty(
                        rs.getInt("faculty_id"),
                        rs.getString("faculty_name"),
                        rs.getString("department"),
                        rs.getString("username"),
                        rs.getString("password")
                    );
                }
            }
        }
        return null;
    }

    public boolean changePassword(String username, String oldPassword, String newPassword) throws SQLException {
        // First check old password
        String sqlCheck = "SELECT 1 FROM login WHERE username = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setString(1, username);
            ps.setString(2, oldPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false; // Old password doesn't match
                }
            }
        }

        // Update in both login and faculty tables
        String sqlLogin = "UPDATE login SET password = ? WHERE username = ?";
        String sqlFaculty = "UPDATE faculty SET password = ? WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psLogin = conn.prepareStatement(sqlLogin);
                 PreparedStatement psFaculty = conn.prepareStatement(sqlFaculty)) {
                
                psLogin.setString(1, newPassword);
                psLogin.setString(2, username);
                psLogin.executeUpdate();
                
                psFaculty.setString(1, newPassword);
                psFaculty.setString(2, username);
                psFaculty.executeUpdate();
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean registerFaculty(Faculty faculty) throws SQLException {
        String sqlFaculty = "INSERT INTO faculty (faculty_name, department, username, password) VALUES (?, ?, ?, ?)";
        String sqlLogin = "INSERT INTO login (username, password, role) VALUES (?, ?, 'Faculty')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psFaculty = conn.prepareStatement(sqlFaculty, PreparedStatement.RETURN_GENERATED_KEYS);
                 PreparedStatement psLogin = conn.prepareStatement(sqlLogin)) {
                
                psFaculty.setString(1, faculty.getFacultyName());
                psFaculty.setString(2, faculty.getDepartment());
                psFaculty.setString(3, faculty.getUsername());
                psFaculty.setString(4, faculty.getPassword());
                
                int affected = psFaculty.executeUpdate();
                if (affected > 0) {
                    try (ResultSet rs = psFaculty.getGeneratedKeys()) {
                        if (rs.next()) {
                            faculty.setFacultyId(rs.getInt(1));
                        }
                    }
                }

                psLogin.setString(1, faculty.getUsername());
                psLogin.setString(2, faculty.getPassword());
                psLogin.executeUpdate();
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public java.util.List<Faculty> fetchAll() throws SQLException {
        java.util.List<Faculty> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM faculty ORDER BY faculty_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Faculty(
                    rs.getInt("faculty_id"),
                    rs.getString("faculty_name"),
                    rs.getString("department"),
                    rs.getString("username"),
                    rs.getString("password")
                ));
            }
        }
        return list;
    }

    public boolean update(Faculty faculty, String oldUsername) throws SQLException {
        if (!faculty.getUsername().equalsIgnoreCase(oldUsername)) {
            String sqlCheck = "SELECT 1 FROM login WHERE username = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, faculty.getUsername());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new SQLException("Username '" + faculty.getUsername() + "' is already taken.");
                    }
                }
            }
        }

        String sqlFaculty = "UPDATE faculty SET faculty_name = ?, department = ?, username = ?, password = ? WHERE faculty_id = ?";
        String sqlLogin = "UPDATE login SET username = ?, password = ? WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psFaculty = conn.prepareStatement(sqlFaculty);
                 PreparedStatement psLogin = conn.prepareStatement(sqlLogin)) {
                
                psFaculty.setString(1, faculty.getFacultyName());
                psFaculty.setString(2, faculty.getDepartment());
                psFaculty.setString(3, faculty.getUsername());
                psFaculty.setString(4, faculty.getPassword());
                psFaculty.setInt(5, faculty.getFacultyId());
                psFaculty.executeUpdate();

                psLogin.setString(1, faculty.getUsername());
                psLogin.setString(2, faculty.getPassword());
                psLogin.setString(3, oldUsername);
                psLogin.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean delete(int facultyId, String username) throws SQLException {
        String sqlFaculty = "DELETE FROM faculty WHERE faculty_id = ?";
        String sqlLogin = "DELETE FROM login WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psFaculty = conn.prepareStatement(sqlFaculty);
                 PreparedStatement psLogin = conn.prepareStatement(sqlLogin)) {
                
                psFaculty.setInt(1, facultyId);
                psFaculty.executeUpdate();

                psLogin.setString(1, username);
                psLogin.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
