package attendance.dao;

import attendance.database.DBConnection;
import attendance.model.Attendance;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    public boolean saveOrUpdateAttendance(List<Attendance> attendanceList) throws SQLException {
        if (attendanceList == null || attendanceList.isEmpty()) {
            return false;
        }

        // MySQL ON DUPLICATE KEY UPDATE will update the status if attendance already exists for that student, date, period, and subject.
        String sql = "INSERT INTO attendance (student_id, faculty_id, date, period, subject, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status = VALUES(status), faculty_id = VALUES(faculty_id)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false); // Use transaction for bulk operations
            try {
                for (Attendance att : attendanceList) {
                    ps.setInt(1, att.getStudentId());
                    if (att.getFacultyId() > 0) {
                        ps.setInt(2, att.getFacultyId());
                    } else {
                        ps.setNull(2, java.sql.Types.INTEGER);
                    }
                    ps.setDate(3, att.getDate());
                    ps.setString(4, att.getPeriod());
                    ps.setString(5, att.getSubject());
                    ps.setString(6, att.getStatus());
                    ps.addBatch();
                }
                ps.executeBatch();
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

    public List<Attendance> fetchAttendanceByFilter(String department, int year, String section, String subject, Date date, String period) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        
        // We select from students and LEFT JOIN attendance on our filters.
        // This ensures that all students in that class are returned, even if attendance hasn't been marked yet.
        String sql = "SELECT s.student_id, s.register_no, s.student_name, a.attendance_id, a.faculty_id, a.date, a.period, a.subject, a.status " +
                     "FROM students s " +
                     "LEFT JOIN attendance a ON s.student_id = a.student_id " +
                     "AND a.date = ? AND a.period = ? AND a.subject = ? " +
                     "WHERE s.department = ? AND s.year = ? AND s.section = ? " +
                     "ORDER BY s.register_no";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            ps.setString(2, period);
            ps.setString(3, subject);
            ps.setString(4, department);
            ps.setInt(5, year);
            ps.setString(6, section);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance att = new Attendance();
                    att.setStudentId(rs.getInt("student_id"));
                    att.setRegisterNo(rs.getString("register_no"));
                    att.setStudentName(rs.getString("student_name"));
                    att.setAttendanceId(rs.getInt("attendance_id")); // Will be 0 if NULL
                    att.setFacultyId(rs.getInt("faculty_id"));       // Will be 0 if NULL
                    att.setDate(date);
                    att.setPeriod(period);
                    att.setSubject(subject);
                    
                    String status = rs.getString("status");
                    att.setStatus(status != null ? status : "Absent"); // Default to Absent if unmarked
                    
                    list.add(att);
                }
            }
        }
        return list;
    }

    public boolean checkDuplicateAttendance(int studentId, Date date, String period, String subject) throws SQLException {
        String sql = "SELECT 1 FROM attendance WHERE student_id = ? AND date = ? AND period = ? AND subject = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setDate(2, date);
            ps.setString(3, period);
            ps.setString(4, subject);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
