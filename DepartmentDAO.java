package attendance.dao;

import attendance.database.DBConnection;
import attendance.model.Department;
import attendance.model.Subject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {

    public List<Department> fetchAllDepartments() throws SQLException {
        List<Department> depts = new ArrayList<>();
        String sql = "SELECT * FROM departments ORDER BY department_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                depts.add(new Department(
                    rs.getInt("department_id"),
                    rs.getString("department_name")
                ));
            }
        }
        return depts;
    }

    public List<Subject> fetchSubjectsByDepartment(String departmentName) throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE department = ? ORDER BY subject_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, departmentName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    subjects.add(new Subject(
                        rs.getInt("subject_id"),
                        rs.getString("subject_name"),
                        rs.getString("department"),
                        rs.getInt("year"),
                        rs.getInt("semester"),
                        rs.getInt("faculty_id")
                    ));
                }
            }
        }
        return subjects;
    }

    public List<Subject> fetchSubjectsByFilter(String department, int year) throws SQLException {
        List<Subject> subjects = new ArrayList<>();
        String sql = "SELECT * FROM subjects WHERE department = ? AND year = ? ORDER BY subject_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    subjects.add(new Subject(
                        rs.getInt("subject_id"),
                        rs.getString("subject_name"),
                        rs.getString("department"),
                        rs.getInt("year"),
                        rs.getInt("semester"),
                        rs.getInt("faculty_id")
                    ));
                }
            }
        }
        return subjects;
    }

    public List<String> fetchSections(String department, int year) throws SQLException {
        List<String> sections = new ArrayList<>();
        String sql = "SELECT DISTINCT section FROM students WHERE department = ? AND year = ? ORDER BY section";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sections.add(rs.getString("section"));
                }
            }
        }
        // Fallback defaults if no students are registered yet to prevent empty selectors in UI
        if (sections.isEmpty()) {
            sections.add("A");
            sections.add("B");
            sections.add("C");
        }
        return sections;
    }

    public boolean insert(Department dept) throws SQLException {
        if (isDepartmentNameExists(dept.getDepartmentName())) {
            throw new SQLException("Department name already exists.");
        }
        String sql = "INSERT INTO departments (department_name) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dept.getDepartmentName());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        dept.setDepartmentId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Department dept) throws SQLException {
        String sqlCheck = "SELECT department_id FROM departments WHERE department_name = ? AND department_id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
            psCheck.setString(1, dept.getDepartmentName());
            psCheck.setInt(2, dept.getDepartmentId());
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    throw new SQLException("Department name already taken by another department.");
                }
            }
        }
        String sql = "UPDATE departments SET department_name = ? WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dept.getDepartmentName());
            ps.setInt(2, dept.getDepartmentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int departmentId) throws SQLException {
        String sql = "DELETE FROM departments WHERE department_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isDepartmentNameExists(String name) throws SQLException {
        String sql = "SELECT 1 FROM departments WHERE department_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
