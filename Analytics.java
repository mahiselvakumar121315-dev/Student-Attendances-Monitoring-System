package attendance.model;

import java.util.HashMap;
import java.util.Map;

public class Analytics {
    private int totalStudents;
    private int presentToday;
    private int absentToday;
    private double overallPercentage;
    
    private double highestAttendance;
    private double lowestAttendance;
    private double averageAttendance;

    private Map<String, Double> subjectWiseAttendance = new HashMap<>();
    private Map<String, Double> departmentWiseAttendance = new HashMap<>();
    private Map<String, Double> yearWiseAttendance = new HashMap<>();
    private Map<String, Double> monthlyAttendance = new HashMap<>(); // Month -> %

    public Analytics() {}

    // Getters and Setters
    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public int getPresentToday() { return presentToday; }
    public void setPresentToday(int presentToday) { this.presentToday = presentToday; }

    public int getAbsentToday() { return absentToday; }
    public void setAbsentToday(int absentToday) { this.absentToday = absentToday; }

    public double getOverallPercentage() { return overallPercentage; }
    public void setOverallPercentage(double overallPercentage) { this.overallPercentage = overallPercentage; }

    public double getHighestAttendance() { return highestAttendance; }
    public void setHighestAttendance(double highestAttendance) { this.highestAttendance = highestAttendance; }

    public double getLowestAttendance() { return lowestAttendance; }
    public void setLowestAttendance(double lowestAttendance) { this.lowestAttendance = lowestAttendance; }

    public double getAverageAttendance() { return averageAttendance; }
    public void setAverageAttendance(double averageAttendance) { this.averageAttendance = averageAttendance; }

    public Map<String, Double> getSubjectWiseAttendance() { return subjectWiseAttendance; }
    public void setSubjectWiseAttendance(Map<String, Double> subjectWiseAttendance) { this.subjectWiseAttendance = subjectWiseAttendance; }

    public Map<String, Double> getDepartmentWiseAttendance() { return departmentWiseAttendance; }
    public void setDepartmentWiseAttendance(Map<String, Double> departmentWiseAttendance) { this.departmentWiseAttendance = departmentWiseAttendance; }

    public Map<String, Double> getYearWiseAttendance() { return yearWiseAttendance; }
    public void setYearWiseAttendance(Map<String, Double> yearWiseAttendance) { this.yearWiseAttendance = yearWiseAttendance; }

    public Map<String, Double> getMonthlyAttendance() { return monthlyAttendance; }
    public void setMonthlyAttendance(Map<String, Double> monthlyAttendance) { this.monthlyAttendance = monthlyAttendance; }
}
