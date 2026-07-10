package attendance.model;

import java.sql.Date;

public class Attendance {
    private int attendanceId;
    private int studentId;
    private String studentName; // Helpers for UI rendering
    private String registerNo;  // Helpers for UI rendering
    private int facultyId;
    private Date date;
    private String period;
    private String subject;
    private String status; // "Present" or "Absent"

    public Attendance() {}

    public Attendance(int attendanceId, int studentId, int facultyId, Date date, String period, String subject, String status) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.facultyId = facultyId;
        this.date = date;
        this.period = period;
        this.subject = subject;
        this.status = status;
    }

    public Attendance(int studentId, int facultyId, Date date, String period, String subject, String status) {
        this.studentId = studentId;
        this.facultyId = facultyId;
        this.date = date;
        this.period = period;
        this.subject = subject;
        this.status = status;
    }

    // Getters and Setters
    public int getAttendanceId() { return attendanceId; }
    public void setAttendanceId(int attendanceId) { this.attendanceId = attendanceId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRegisterNo() { return registerNo; }
    public void setRegisterNo(String registerNo) { this.registerNo = registerNo; }

    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
