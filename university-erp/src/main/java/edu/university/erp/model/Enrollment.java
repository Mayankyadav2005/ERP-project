package edu.university.erp.model;

import java.time.LocalDate;

/**
 * Enrollment entity (from ERP DB)
 */
public class Enrollment {
    private int enrollmentId;
    private int studentId;
    private int sectionId;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private LocalDate droppedDate;

    // For display purposes
    private String courseCode;
    private String courseTitle;
    private String sectionName;
    private String instructorNames;

    public Enrollment() {
    }

    public Enrollment(int studentId, int sectionId, LocalDate enrollmentDate) {
        this.studentId = studentId;
        this.sectionId = sectionId;
        this.enrollmentDate = enrollmentDate;
        this.status = EnrollmentStatus.ENROLLED;
    }

    // Getters and Setters
    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    public LocalDate getDroppedDate() {
        return droppedDate;
    }

    public void setDroppedDate(LocalDate droppedDate) {
        this.droppedDate = droppedDate;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public String getInstructorNames() {
        return instructorNames;
    }

    public void setInstructorNames(String instructorNames) {
        this.instructorNames = instructorNames;
    }

    @Override
    public String toString() {
        return "Enrollment{" +
                "enrollmentId=" + enrollmentId +
                ", courseCode='" + courseCode + '\'' +
                ", sectionName='" + sectionName + '\'' +
                ", status=" + status +
                '}';
    }
}
