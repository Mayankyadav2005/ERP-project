package edu.university.erp.model;

/**
 * Section entity (from ERP DB)
 */
public class Section {
    private int sectionId;
    private int courseId;
    private String sectionName;      // e.g., "A", "B"
    private String semester;         // e.g., "FALL", "SPRING"
    private int year;
    private String dayTime;          // e.g., "Mon/Wed 10:00-11:30"
    private String room;
    private int capacity;
    private int enrolledCount;
    
    // For display purposes (not in DB)
    private String courseCode;
    private String courseTitle;
    private String instructorNames;  // Comma-separated if multiple

    public Section() {
    }

    public Section(int courseId, String sectionName, String semester, int year, String dayTime, String room, int capacity) {
        this.courseId = courseId;
        this.sectionName = sectionName;
        this.semester = semester;
        this.year = year;
        this.dayTime = dayTime;
        this.room = room;
        this.capacity = capacity;
        this.enrolledCount = 0;
    }

    // Getters and Setters
    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getSectionName() {
        return sectionName;
    }

    public void setSectionName(String sectionName) {
        this.sectionName = sectionName;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getDayTime() {
        return dayTime;
    }

    public void setDayTime(String dayTime) {
        this.dayTime = dayTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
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

    public String getInstructorNames() {
        return instructorNames;
    }

    public void setInstructorNames(String instructorNames) {
        this.instructorNames = instructorNames;
    }

    public int getAvailableSeats() {
        return capacity - enrolledCount;
    }

    public boolean isFull() {
        return enrolledCount >= capacity;
    }

    @Override
    public String toString() {
        return "Section{" +
                "sectionId=" + sectionId +
                ", courseCode='" + courseCode + '\'' +
                ", sectionName='" + sectionName + '\'' +
                ", semester='" + semester + '\'' +
                ", year=" + year +
                ", available=" + getAvailableSeats() + "/" + capacity +
                '}';
    }
}
