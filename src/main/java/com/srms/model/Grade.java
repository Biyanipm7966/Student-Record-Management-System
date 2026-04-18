package com.srms.model;

public class Grade {
    private int id;
    private int studentId;
    private int courseId;
    private String grade;
    private String semester;

    // Denormalized display fields (populated via JOIN)
    private String studentName;
    private String courseCode;
    private String courseName;

    public Grade() {}

    public Grade(int studentId, int courseId, String grade, String semester) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.grade = grade;
        this.semester = semester;
    }

    public Grade(int id, int studentId, int courseId, String grade, String semester) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.grade = grade;
        this.semester = semester;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    @Override
    public String toString() {
        return String.format("Grade[id=%d, student=%s, course=%s, grade=%s, semester=%s]",
                id, studentName != null ? studentName : String.valueOf(studentId),
                courseCode != null ? courseCode : String.valueOf(courseId),
                grade, semester);
    }
}
