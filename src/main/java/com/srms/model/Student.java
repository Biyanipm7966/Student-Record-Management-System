package com.srms.model;

public class Student {
    private int id;
    private String name;
    private String email;
    private String dateOfBirth;
    private String major;

    public Student() {}

    public Student(String name, String email, String dateOfBirth, String major) {
        this.name = name;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.major = major;
    }

    public Student(int id, String name, String email, String dateOfBirth, String major) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.major = major;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    @Override
    public String toString() {
        return String.format("Student[id=%d, name=%s, email=%s, dob=%s, major=%s]",
                id, name, email, dateOfBirth, major);
    }
}
