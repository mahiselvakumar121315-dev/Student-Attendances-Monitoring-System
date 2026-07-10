package attendance.model;

public class Student {
    private int studentId;
    private String registerNo;
    private String studentName;
    private String department;
    private int year;
    private String section;
    private String email;
    private String phone;

    public Student() {}

    public Student(int studentId, String registerNo, String studentName, String department, int year, String section, String email, String phone) {
        this.studentId = studentId;
        this.registerNo = registerNo;
        this.studentName = studentName;
        this.department = department;
        this.year = year;
        this.section = section;
        this.email = email;
        this.phone = phone;
    }

    public Student(String registerNo, String studentName, String department, int year, String section, String email, String phone) {
        this.registerNo = registerNo;
        this.studentName = studentName;
        this.department = department;
        this.year = year;
        this.section = section;
        this.email = email;
        this.phone = phone;
    }

    // Getters and Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getRegisterNo() { return registerNo; }
    public void setRegisterNo(String registerNo) { this.registerNo = registerNo; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return studentName + " (" + registerNo + ")";
    }
}
