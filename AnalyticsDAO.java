package attendance.dao;

import attendance.database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class AnalyticsDAO {

    public int getTotalStudentsCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public Date getLatestAttendanceDate() throws SQLException {
        String sql = "SELECT MAX(date) FROM attendance";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDate(1);
            }
        }
        return null;
    }

    public int getPresentCount(Date date) throws SQLException {
        if (date == null) return 0;
        String sql = "SELECT COUNT(*) FROM attendance WHERE date = ? AND status = 'Present'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public int getAbsentCount(Date date) throws SQLException {
        if (date == null) return 0;
        String sql = "SELECT COUNT(*) FROM attendance WHERE date = ? AND status = 'Absent'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public double getOverallAttendancePercentage() throws SQLException {
        String sql = "SELECT SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) FROM attendance";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double pct = rs.getDouble(1);
                return rs.wasNull() ? 0.0 : pct;
            }
        }
        return 0.0;
    }

    public Map<String, Double> fetchSubjectWiseAttendance() throws SQLException {
        Map<String, Double> data = new HashMap<>();
        String sql = "SELECT subject, SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS pct " +
                     "FROM attendance GROUP BY subject ORDER BY pct DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("subject"), rs.getDouble("pct"));
            }
        }
        return data;
    }

    public Map<String, Double> fetchDepartmentWiseAttendance() throws SQLException {
        Map<String, Double> data = new HashMap<>();
        String sql = "SELECT s.department, SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) * 100.0 / COUNT(a.attendance_id) AS pct " +
                     "FROM students s " +
                     "JOIN attendance a ON s.student_id = a.student_id " +
                     "GROUP BY s.department ORDER BY pct DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("department"), rs.getDouble("pct"));
            }
        }
        return data;
    }

    public Map<String, Double> fetchYearWiseAttendance() throws SQLException {
        Map<String, Double> data = new HashMap<>();
        String sql = "SELECT s.year, SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) * 100.0 / COUNT(a.attendance_id) AS pct " +
                     "FROM students s " +
                     "JOIN attendance a ON s.student_id = a.student_id " +
                     "GROUP BY s.year ORDER BY s.year";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put("Year " + rs.getInt("year"), rs.getDouble("pct"));
            }
        }
        return data;
    }

    public Map<String, Double> fetchMonthlyAttendance() throws SQLException {
        // LinkedHashMap to maintain chronological order
        Map<String, Double> data = new LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(date, '%b %Y') as month_yr, " +
                     "SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS pct, " +
                     "DATE_FORMAT(date, '%Y-%m') as sort_key " +
                     "FROM attendance " +
                     "GROUP BY month_yr, sort_key " +
                     "ORDER BY sort_key ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                data.put(rs.getString("month_yr"), rs.getDouble("pct"));
            }
        }
        return data;
    }

    // Returns [Highest, Lowest, Average] attendance percentages among all students who have attendance marked
    public double[] getExtremesAndAverage() throws SQLException {
        String sql = "SELECT MIN(pct) as min_pct, MAX(pct) as max_pct, AVG(pct) as avg_pct FROM (" +
                     "  SELECT student_id, SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS pct " +
                     "  FROM attendance GROUP BY student_id" +
                     ") as student_pcts";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double min = rs.getDouble("min_pct");
                double max = rs.getDouble("max_pct");
                double avg = rs.getDouble("avg_pct");
                if (rs.wasNull()) {
                    return new double[]{0.0, 0.0, 0.0};
                }
                return new double[]{max, min, avg};
            }
        }
        return new double[]{0.0, 0.0, 0.0};
    }
}
