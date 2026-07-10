package attendance.service;

import attendance.dao.AnalyticsDAO;
import attendance.dao.StudentDAO;
import attendance.database.DBConnection;
import attendance.model.Analytics;
import attendance.model.Student;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceService {
    private final AnalyticsDAO analyticsDAO = new AnalyticsDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    public Analytics getDashboardAnalytics() {
        Analytics analytics = new Analytics();
        try {
            int total = analyticsDAO.getTotalStudentsCount();
            analytics.setTotalStudents(total);

            Date latestDate = analyticsDAO.getLatestAttendanceDate();
            if (latestDate == null) {
                // Default to today if no records exist yet
                latestDate = new Date(System.currentTimeMillis());
            }

            int present = analyticsDAO.getPresentCount(latestDate);
            int absent = analyticsDAO.getAbsentCount(latestDate);
            analytics.setPresentToday(present);
            analytics.setAbsentToday(absent);

            double overall = analyticsDAO.getOverallAttendancePercentage();
            analytics.setOverallPercentage(overall);

            double[] extremes = analyticsDAO.getExtremesAndAverage();
            analytics.setHighestAttendance(extremes[0]);
            analytics.setLowestAttendance(extremes[1]);
            analytics.setAverageAttendance(extremes[2]);

            analytics.setSubjectWiseAttendance(analyticsDAO.fetchSubjectWiseAttendance());
            analytics.setDepartmentWiseAttendance(analyticsDAO.fetchDepartmentWiseAttendance());
            analytics.setYearWiseAttendance(analyticsDAO.fetchYearWiseAttendance());
            analytics.setMonthlyAttendance(analyticsDAO.fetchMonthlyAttendance());

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return analytics;
    }

    // Fetches student records along with their attendance percentage, total classes, and present classes, filtered by class
    public List<Map<String, Object>> getClassAttendanceReports(String department, int year, String section) throws SQLException {
        List<Map<String, Object>> reportList = new ArrayList<>();
        
        String sql = "SELECT s.student_id, s.register_no, s.student_name, " +
                     "COUNT(a.attendance_id) as total_classes, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) as attended_classes " +
                     "FROM students s " +
                     "LEFT JOIN attendance a ON s.student_id = a.student_id " +
                     "WHERE s.department = ? AND s.year = ? AND s.section = ? " +
                     "GROUP BY s.student_id, s.register_no, s.student_name " +
                     "ORDER BY s.register_no";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            ps.setInt(2, year);
            ps.setString(3, section);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("student_id", rs.getInt("student_id"));
                    map.put("register_no", rs.getString("register_no"));
                    map.put("student_name", rs.getString("student_name"));
                    
                    int total = rs.getInt("total_classes");
                    int attended = rs.getInt("attended_classes");
                    map.put("total_classes", total);
                    map.put("attended_classes", attended);
                    
                    double percentage = total > 0 ? (attended * 100.0 / total) : 0.0;
                    map.put("percentage", percentage);
                    
                    boolean hasShortage = total > 0 && percentage < 75.0;
                    map.put("shortage", hasShortage);
                    map.put("eligible", !hasShortage); // Eligible if no shortage
                    
                    reportList.add(map);
                }
            }
        }
        return reportList;
    }

    // Identifies students with attendance shortage (<75%)
    public List<Map<String, Object>> getShortageList() throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT s.register_no, s.student_name, s.department, s.year, s.section, " +
                     "COUNT(a.attendance_id) as total, " +
                     "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) as attended " +
                     "FROM students s " +
                     "JOIN attendance a ON s.student_id = a.student_id " +
                     "GROUP BY s.student_id, s.register_no, s.student_name, s.department, s.year, s.section " +
                     "HAVING total > 0 AND (attended * 100.0 / total) < 75.0 " +
                     "ORDER BY department, year, section, register_no";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("register_no", rs.getString("register_no"));
                map.put("student_name", rs.getString("student_name"));
                map.put("department", rs.getString("department"));
                map.put("year", rs.getInt("year"));
                map.put("section", rs.getString("section"));
                int total = rs.getInt("total");
                int attended = rs.getInt("attended");
                double pct = (attended * 100.0 / total);
                map.put("percentage", pct);
                list.add(map);
            }
        }
        return list;
    }
}
