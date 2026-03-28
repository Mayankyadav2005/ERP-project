package edu.university.erp.model;

/**
 * Student entity (from ERP DB)
 */
public class Student {
    private int studentId;
    private int userId;
    private String rollNo;
    private String firstName;
    private String lastName;
    private String email;
    private String program;
    private int year;

    public Student() {
    }

    public Student(int userId, String rollNo, String firstName, String lastName, String program, int year) {
        this.userId = userId;
        this.rollNo = rollNo;
        this.firstName = firstName;
        this.lastName = lastName;
        this.program = program;
        this.year = year;
    }

    // Getters and Setters
    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId=" + studentId +
                ", rollNo='" + rollNo + '\'' +
                ", name='" + getFullName() + '\'' +
                ", program='" + program + '\'' +
                ", year=" + year +
                '}';
    }
}
