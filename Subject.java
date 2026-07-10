package attendance.model;

public class Subject {
    private int subjectId;
    private String subjectName;
    private String department;
    private int year;
    private int semester;
    private int facultyId;

    public Subject() {}

    public Subject(int subjectId, String subjectName, String department, int year, int semester, int facultyId) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.department = department;
        this.year = year;
        this.semester = semester;
        this.facultyId = facultyId;
    }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getSemester() { return String.valueOf(semester); }
    public int getSemesterVal() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    @Override
    public String toString() {
        return subjectName;
    }
}
