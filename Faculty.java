package attendance.model;

public class Faculty {
    private int facultyId;
    private String facultyName;
    private String department;
    private String username;
    private String password;

    public Faculty() {}

    public Faculty(int facultyId, String facultyName, String department, String username, String password) {
        this.facultyId = facultyId;
        this.facultyName = facultyName;
        this.department = department;
        this.username = username;
        this.password = password;
    }

    public Faculty(String facultyName, String department, String username, String password) {
        this.facultyName = facultyName;
        this.department = department;
        this.username = username;
        this.password = password;
    }

    // Getters and Setters
    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return facultyName;
    }
}
