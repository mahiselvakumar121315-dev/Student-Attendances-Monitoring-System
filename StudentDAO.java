package attendance.dao;

import attendance.database.DBConnection;
import attendance.model.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean insert(Student student) throws SQLException {
        // Validation: Check duplicate register number
        if (isRegisterNoExists(student.getRegisterNo())) {
            throw new SQLException("Duplicate Register Number: " + student.getRegisterNo() + " already exists.");
        }

        String sql = "INSERT INTO students (register_no, student_name, department, year, section, email, phone) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getRegisterNo());
            ps.setString(2, student.getStudentName());
            ps.setString(3, student.getDepartment());
            ps.setInt(4, student.getYear());
            ps.setString(5, student.getSection());
            ps.setString(6, student.getEmail());
            ps.setString(7, student.getPhone());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        student.setStudentId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Student student) throws SQLException {
        // Validation: Ensure register no doesn't conflict with another student
        String sqlCheck = "SELECT student_id FROM students WHERE register_no = ? AND student_id != ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
            psCheck.setString(1, student.getRegisterNo());
            psCheck.setInt(2, student.getStudentId());
            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    throw new SQLException("Register number " + student.getRegisterNo() + " is already taken by another student.");
                }
            }
        }

        String sql = "UPDATE students SET register_no = ?, student_name = ?, department = ?, year = ?, section = ?, email = ?, phone = ? WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getRegisterNo());
            ps.setString(2, student.getStudentName());
            ps.setString(3, student.getDepartment());
            ps.setInt(4, student.getYear());
            ps.setString(5, student.getSection());
            ps.setString(6, student.getEmail());
            ps.setString(7, student.getPhone());
            ps.setInt(8, student.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    public Student search(String registerNo) throws SQLException {
        String sql = "SELECT * FROM students WHERE register_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registerNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Student> fetchAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY department, year, section, register_no";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Student> fetchByFilter(String department, int year, String section) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE department = ? AND year = ? AND section = ? ORDER BY register_no";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, year);
            ps.setString(3, section);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean isRegisterNoExists(String registerNo) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE register_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, registerNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
            rs.getInt("student_id"),
            rs.getString("register_no"),
            rs.getString("student_name"),
            rs.getString("department"),
            rs.getInt("year"),
            rs.getString("section"),
            rs.getString("email"),
            rs.getString("phone")
        );
    }
}
