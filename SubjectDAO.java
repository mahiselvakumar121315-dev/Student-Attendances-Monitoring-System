package attendance.dao;

import attendance.database.DBConnection;
import attendance.model.Subject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public boolean insert(Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (subject_name, department, year, semester, faculty_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, subject.getSubjectName());
            ps.setString(2, subject.getDepartment());
            ps.setInt(3, subject.getYear());
            ps.setInt(4, subject.getSemesterVal());
            if (subject.getFacultyId() > 0) {
                ps.setInt(5, subject.getFacultyId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        subject.setSubjectId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET subject_name = ?, department = ?, year = ?, semester = ?, faculty_id = ? WHERE subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getSubjectName());
            ps.setString(2, subject.getDepartment());
            ps.setInt(3, subject.getYear());
            ps.setInt(4, subject.getSemesterVal());
            if (subject.getFacultyId() > 0) {
                ps.setInt(5, subject.getFacultyId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            ps.setInt(6, subject.getSubjectId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Subject> fetchAll() throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT * FROM subjects ORDER BY department, year, semester, subject_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Subject(
                    rs.getInt("subject_id"),
                    rs.getString("subject_name"),
                    rs.getString("department"),
                    rs.getInt("year"),
                    rs.getInt("semester"),
                    rs.getInt("faculty_id")
                ));
            }
        }
        return list;
    }
}
